import assert from "node:assert/strict";
import { createRequire } from "node:module";
import { test } from "node:test";
import { initializeApp, deleteApp } from "firebase/app";
import { connectAuthEmulator, getAuth, createUserWithEmailAndPassword } from "firebase/auth";
import { connectFirestoreEmulator, doc, getDoc, getFirestore, setDoc } from "firebase/firestore";
import { connectFunctionsEmulator, getFunctions, httpsCallable } from "firebase/functions";

const require = createRequire(new URL("../../firebase/functions/package.json", import.meta.url));
const projectId = "demo-treep";

test("vehicle callable scopes and revision conflicts", async (t) => {
  assert.equal(process.env.FIRESTORE_EMULATOR_HOST, "127.0.0.1:8080");
  const { initializeApp: initializeAdminApp, deleteApp: deleteAdminApp } = require("firebase-admin/app");
  const { getFirestore: getAdminFirestore } = require("firebase-admin/firestore");
  const app = initializeApp({ projectId, apiKey: "demo-api-key" });
  const adminApp = initializeAdminApp({ projectId });
  t.after(async () => { await Promise.all([deleteApp(app), deleteAdminApp(adminApp)]); });
  const auth = getAuth(app);
  const firestore = getFirestore(app);
  const functions = getFunctions(app, "asia-southeast1");
  connectAuthEmulator(auth, "http://127.0.0.1:9099", { disableWarnings: true });
  connectFirestoreEmulator(firestore, "127.0.0.1", 8080);
  connectFunctionsEmulator(functions, "127.0.0.1", 5001);

  const operatorId = `op-${Date.now()}`;
  const call = async (name, data = {}) =>
    (await httpsCallable(functions, name, { timeout: 180_000 })({ operatorId, ...data })).data;
  const code = (value) => ({ code: `functions/${value}` });
  await assert.rejects(call("listOperatorVehicles"), code("unauthenticated"));
  await assert.rejects(call("listOperatorDrivers"), code("unauthenticated"));
  const { user } = await createUserWithEmailAndPassword(auth, `${operatorId}@example.test`, "Local-test-password");
  const db = getAdminFirestore(adminApp);
  const operator = db.doc(`operators/${operatorId}`);
  const member = db.doc(`operatorMembers/${operatorId}_${user.uid}`);
  await Promise.all([
    db.doc(`users/${user.uid}`).set({ accountStatus: "ACTIVE" }),
    operator.set({ ownerUid: user.uid, status: "ACTIVE", verificationStatus: "APPROVED", partnerType: "FLEET_OPERATOR" }),
    member.set({ uid: user.uid, operatorId, status: "ACTIVE", role: "ASSIGNED_DRIVER" }),
  ]);
  await assert.rejects(call("listOperatorVehicles"), code("permission-denied"));
  await member.update({ role: "OPERATOR_OWNER" });
  await assert.rejects(call("listOperatorVehicles", { operatorId: "outsider" }), code("permission-denied"));
  await operator.update({ verificationStatus: "SUBMITTED" });
  await assert.rejects(call("listOperatorVehicles"), code("permission-denied"));
  await operator.update({ verificationStatus: "APPROVED" });
  assert.deepEqual(await call("listOperatorVehicles"), { vehicles: [], next: null });

  const vehicle = { plate: "tst-123", label: "Synthetic test vehicle", seatCapacity: 4, status: "ACTIVE", expectedRevision: 0 };
  const save = (overrides) => call("saveOperatorVehicle", { ...vehicle, ...overrides });
  await assert.rejects(save({ seatCapacity: 1.5 }), code("invalid-argument"));
  const direct = doc(firestore, `operators/${operatorId}/vehicles/TST123`);
  await assert.rejects(setDoc(direct, vehicle), { code: "permission-denied" });
  const registered = await save();
  assert.deepEqual(registered, { id: "TST123", revision: 1 });
  assert.deepEqual(await save(), registered);
  await assert.rejects(save({ plate: "TST 123", label: "Duplicate plate" }), code("already-exists"));
  await assert.rejects(save({ plate: "TST999", expectedRevision: 1 }), code("aborted"));
  await assert.rejects(getDoc(direct), { code: "permission-denied" });

  const edits = await Promise.allSettled([
    save({ expectedRevision: 1, seatCapacity: 6 }),
    save({ expectedRevision: 1, status: "INACTIVE" }),
  ]);
  assert.equal(edits.filter(({ status }) => status === "fulfilled").length, 1);
  assert.equal(edits.find(({ status }) => status === "rejected").reason.code, "functions/aborted");
  const { vehicles } = await call("listOperatorVehicles");
  assert.equal(vehicles[0].revision, 2);
  assert.deepEqual(await save({ expectedRevision: 2, status: "INACTIVE" }), { id: "TST123", revision: 3 });
  assert.equal((await call("listOperatorVehicles")).vehicles[0].status, "INACTIVE");
  const account = db.doc(`users/${user.uid}`);
  await account.update({ accountStatus: "SUSPENDED" });
  await assert.rejects(call("listOperatorVehicles"), code("permission-denied"));
  await assert.rejects(save({ expectedRevision: 3 }), code("permission-denied"));
  await account.update({ accountStatus: "ACTIVE" });
  const directory = () => call("listOperatorDrivers");
  const driverUid = "synthetic-directory-driver";
  const driver = db.doc(`operatorMembers/${operatorId}_${driverUid}`);
  await Promise.all([
    db.doc(`users/${driverUid}`).set({
      accountStatus: "ACTIVE", displayName: "Synthetic Driver", email: "private@example.test",
    }),
    driver.set({ operatorId, uid: driverUid, role: "ASSIGNED_DRIVER", status: "ACTIVE" }),
  ]);
  assert.deepEqual(await directory(), {
    drivers: [{
      uid: driverUid, displayName: "Synthetic Driver", membershipStatus: "ACTIVE",
      status: "ACTIVE", revision: 0, eligible: true,
    }],
    next: null,
  });
  const setDriverStatus = (status, expectedRevision) =>
    call("setOperatorDriverStatus", { driverUid, status, expectedRevision });
  await assert.rejects(setDoc(doc(firestore, driver.path), { driverStatus: "INACTIVE" }, { merge: true }),
    { code: "permission-denied" });
  await account.update({ accountStatus: "SUSPENDED" });
  await assert.rejects(directory(), code("permission-denied"));
  await assert.rejects(setDriverStatus("INACTIVE", 0), code("permission-denied"));
  await account.update({ accountStatus: "ACTIVE" });
  assert.deepEqual(await setDriverStatus("INACTIVE", 0), { revision: 1 });
  await assert.rejects(setDoc(doc(firestore, driver.path), { driverStatus: "INACTIVE" }, { merge: true }),
    { code: "permission-denied" });
  await account.update({ accountStatus: "SUSPENDED" });
  await assert.rejects(directory(), code("permission-denied"));
  await assert.rejects(setDriverStatus("INACTIVE", 0), code("permission-denied"));
  await account.update({ accountStatus: "ACTIVE" });
  assert.deepEqual(await setDriverStatus("INACTIVE", 0), { revision: 1 });
  await assert.rejects(setDriverStatus("ACTIVE", 0), code("aborted"));
  assert.equal((await directory()).drivers[0].eligible, false);
  await assert.rejects(call("listOperatorDrivers", { operatorId: "outsider" }), code("permission-denied"));
  await member.update({ role: "ASSIGNED_DRIVER" });
  await assert.rejects(directory(), code("permission-denied"));
  await assert.rejects(setDriverStatus("ACTIVE", 1), code("permission-denied"));
  await member.update({ role: "OPERATOR_OWNER" });
  await call("revokeOperatorMembership", { memberUid: driverUid, reason: "Synthetic test" });
  await assert.rejects(setDriverStatus("ACTIVE", 1), code("not-found"));
  await operator.update({ partnerType: "INDEPENDENT_DRIVER" });
  await member.update({ role: "INDEPENDENT_DRIVER" });
  assert.deepEqual((await directory()).drivers.map((row) => row.uid), [user.uid]);
  assert.deepEqual(await call("setOperatorDriverStatus", {
    driverUid: user.uid, status: "INACTIVE", expectedRevision: 0,
  }), { revision: 1 });
  await assert.rejects(setDriverStatus("ACTIVE", 1), code("permission-denied"));
  await member.update({ status: "REVOKED" });
  await assert.rejects(call("listOperatorVehicles"), code("permission-denied"));
  await assert.rejects(save({ expectedRevision: 3 }), code("permission-denied"));
});
