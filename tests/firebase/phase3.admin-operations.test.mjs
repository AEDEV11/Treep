import assert from "node:assert/strict";
import { createRequire } from "node:module";
import { test } from "node:test";
import { initializeApp, deleteApp } from "firebase/app";
import { connectAuthEmulator, getAuth, createUserWithEmailAndPassword } from "firebase/auth";
import { connectFunctionsEmulator, getFunctions, httpsCallable } from "firebase/functions";

const require = createRequire(new URL("../../firebase/functions/package.json", import.meta.url));
const projectId = "demo-treep";

test("operations oversight requires current Super Admin authorization and returns a limited projection", async (t) => {
  assert.equal(process.env.FIRESTORE_EMULATOR_HOST, "127.0.0.1:8080");
  assert.equal(process.env.FIREBASE_AUTH_EMULATOR_HOST, "127.0.0.1:9099");
  const { initializeApp: initializeAdminApp, deleteApp: deleteAdminApp } = require("firebase-admin/app");
  const { getFirestore, Timestamp } = require("firebase-admin/firestore");
  const { getAuth: getAdminAuth } = require("firebase-admin/auth");
  const admin = initializeAdminApp({ projectId });
  const app = initializeApp({ projectId, apiKey: "demo-api-key" });
  t.after(async () => { await Promise.all([deleteApp(app), deleteAdminApp(admin)]); });
  const db = getFirestore(admin);
  const auth = getAuth(app);
  connectAuthEmulator(auth, "http://127.0.0.1:9099", { disableWarnings: true });
  const functions = getFunctions(app, "asia-southeast1");
  connectFunctionsEmulator(functions, "127.0.0.1", 5001);
  const call = async (name, data = {}) => (await httpsCallable(functions, name, { timeout: 90_000 })(data)).data;
  const code = value => ({ code: `functions/${value}` });
  const operatorId = "oversight-synthetic-fleet";
  const records = (section, overrides = {}) => call("listAdminOperatorRecords", { operatorId, section, ...overrides });
  const operators = () => call("listAdminOperators");
  await assert.rejects(operators(), code("unauthenticated"));
  const { user } = await createUserWithEmailAndPassword(auth, `oversight-${Date.now()}@example.test`, "Local-test-password");
  const account = db.doc(`users/${user.uid}`);
  async function role(platformRole, roleVersion) {
    await account.set({ accountStatus: "ACTIVE", platformRole, platformRoleVersion: roleVersion });
    await getAdminAuth(admin).setCustomUserClaims(user.uid, { platformRole, roleVersion });
    await user.getIdToken(true);
  }

  await role("VERIFICATION_STAFF", 1);
  await assert.rejects(operators(), code("permission-denied"));
  await assert.rejects(records("vehicles"), code("permission-denied"));
  await role("SUPER_ADMIN", 2);
  const root = db.collection("operators").doc(operatorId);
  const departure = Date.now() + 60_000;
  await Promise.all([
    root.set({ displayName: "Synthetic Oversight Fleet", partnerType: "FLEET_OPERATOR", status: "ACTIVE",
      verificationStatus: "APPROVED", onboardingData: { phoneNumber: "private-owner-contact" } }),
    root.collection("vehicles").doc("TST876").set({ plate: "TST876", label: "Synthetic van", status: "ACTIVE" }),
    root.collection("routes").doc("test-route").set({ name: "Synthetic route", status: "ACTIVE",
      origin: { label: "Origin" }, destination: { label: "Destination" } }),
    root.collection("trips").doc("test-trip").set({ routeName: "Synthetic route", plate: "TST876",
      status: "PUBLISHED", departureAt: departure, passengerName: "private rider" }),
    root.collection("trips").doc("test-trip").collection("manualBookings").doc("private-booking").set({ passengerName: "private rider" }),
    db.doc(`operatorMembers/${operatorId}_synthetic-driver`).set({
      operatorId, uid: "synthetic-driver", role: "ASSIGNED_DRIVER", status: "ACTIVE",
    }),
    db.doc("users/synthetic-driver").set({
      accountStatus: "ACTIVE", displayName: "Synthetic driver", phoneNumber: "private-driver-contact",
    }),
    db.doc("auditLogs/synthetic-older").set({ operatorId, action: "TRIP_DRAFT_CREATED", eventAt: Timestamp.fromMillis(departure - 1000) }),
    db.doc("auditLogs/synthetic-newer").set({ operatorId, action: "TRIP_PUBLISHED", eventAt: Timestamp.fromMillis(departure), reason: "private audit note" }),
    db.doc("auditLogs/synthetic-other").set({ operatorId: "other-operator", action: "OTHER_EVENT", eventAt: Timestamp.fromMillis(departure + 1000) }),
  ]);
  assert.deepEqual((await operators()).rows[0], {
    id: operatorId, label: "Synthetic Oversight Fleet", status: "ACTIVE", detail: "APPROVED", kind: "FLEET_OPERATOR", time: null,
  });
  assert.equal((await records("vehicles")).rows[0].detail, "TST876");
  assert.equal((await records("drivers")).rows[0].label, "Synthetic driver");
  assert.equal((await records("routes")).rows[0].detail, "Origin → Destination");
  assert.deepEqual((await records("trips")).rows[0], {
    id: "test-trip", label: "Synthetic route", status: "PUBLISHED", detail: "TST876", kind: null, time: departure,
  });
  const audit = (await records("audit")).rows;
  assert.deepEqual(audit.map(row => row.label), ["TRIP_PUBLISHED", "TRIP_DRAFT_CREATED"]);
  assert.equal("reason" in audit[0], false);
  await assert.rejects(records("audit", { after: "synthetic-other" }), code("invalid-argument"));
  await assert.rejects(records("manualBookings"), code("invalid-argument"));
  await account.update({ platformRoleVersion: 3 });
  await assert.rejects(operators(), code("permission-denied"));
  await assert.rejects(records("trips"), code("permission-denied"));
});
