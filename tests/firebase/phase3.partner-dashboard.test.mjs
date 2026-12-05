import assert from "node:assert/strict";
import { createRequire } from "node:module";
import { test } from "node:test";
import { initializeApp, deleteApp } from "firebase/app";
import { connectAuthEmulator, getAuth, createUserWithEmailAndPassword } from "firebase/auth";
import { connectFirestoreEmulator, getFirestore } from "firebase/firestore";
import { connectFunctionsEmulator, getFunctions, httpsCallable } from "firebase/functions";

const require = createRequire(new URL("../../firebase/functions/package.json", import.meta.url));
const projectId = "demo-treep";

test("dashboard aggregates only the current operator's operational records", async (t) => {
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

  const operatorId = `dashboard-op-${Date.now()}`;
  const call = async (name, data = {}) =>
    (await httpsCallable(functions, name, { timeout: 90_000 })({ operatorId, ...data })).data;
  const code = (value) => ({ code: `functions/${value}` });
  await assert.rejects(call("getOperatorOperationsDashboard"), code("unauthenticated"));
  const { user } = await createUserWithEmailAndPassword(auth, `${operatorId}@example.test`, "Local-test-password");
  const db = getAdminFirestore(adminApp);
  const member = db.doc(`operatorMembers/${operatorId}_${user.uid}`);
  await Promise.all([
    db.doc(`users/${user.uid}`).set({ accountStatus: "ACTIVE" }),
    db.doc(`operators/${operatorId}`).set({
      ownerUid: user.uid, status: "ACTIVE", verificationStatus: "APPROVED", partnerType: "FLEET_OPERATOR",
    }),
    member.set({ uid: user.uid, operatorId, status: "ACTIVE", role: "OPERATOR_OWNER" }),
  ]);
  const dashboard = (overrides = {}) => call("getOperatorOperationsDashboard", overrides);
  const root = db.collection("operators").doc(operatorId);
  const config = db.doc("platformSettings/tripOperations");
  await config.delete();
  assert.deepEqual(await dashboard(), {
    registeredVehicles: 0, activeDrivers: 0, activeRoutes: 0, scheduledTrips: 0,
    publishedTrips: 0, passengerBookings: 0, availableSeats: 0, hasTurnaround: false,
  });
  const now = Date.now();
  const trip = root.collection("trips").doc("published-upcoming");
  const closed = root.collection("trips").doc("closed-upcoming");
  const past = root.collection("trips").doc("past-published");
  await Promise.all([
    config.set({ turnaroundMinutes: 0 }),
    root.collection("vehicles").doc("TST111").set({ status: "ACTIVE" }),
    root.collection("vehicles").doc("TST222").set({ status: "INACTIVE" }),
    root.collection("routes").doc("active-route").set({ status: "ACTIVE" }),
    root.collection("routes").doc("inactive-route").set({ status: "INACTIVE" }),
    trip.set({ status: "PUBLISHED", departureAt: now + 3600000, availableSeats: 3 }),
    closed.set({ status: "BOOKING_CLOSED", departureAt: now + 7200000, availableSeats: 5 }),
    past.set({ status: "PUBLISHED", departureAt: now - 3600000, availableSeats: 7 }),
    root.collection("trips").doc("cancelled-trip").set({ status: "CANCELLED", departureAt: now + 3600000, availableSeats: 12 }),
    db.doc("operators/another-operator/vehicles/TST333").set({ status: "ACTIVE" }),
    trip.collection("manualBookings").doc("booking-1").set({ status: "CONFIRMED" }),
    trip.collection("manualBookings").doc("booking-2").set({ status: "CANCELLED" }),
    closed.collection("manualBookings").doc("booking-1").set({ status: "CONFIRMED" }),
    past.collection("manualBookings").doc("booking-1").set({ status: "CONFIRMED" }),
    ...[
      ["active-driver", "ACTIVE", "ACTIVE"],
      ["inactive-driver", "INACTIVE", "ACTIVE"],
      ["suspended-driver", "ACTIVE", "SUSPENDED"],
    ].flatMap(([uid, driverStatus, accountStatus]) => [
      db.doc(`operatorMembers/${operatorId}_${uid}`).set({ operatorId, uid, role: "ASSIGNED_DRIVER", status: "ACTIVE", driverStatus }),
      db.doc(`users/${uid}`).set({ accountStatus }),
    ]),
  ]);
  assert.deepEqual(await dashboard(), {
    registeredVehicles: 2, activeDrivers: 1, activeRoutes: 1, scheduledTrips: 2,
    publishedTrips: 1, passengerBookings: 2, availableSeats: 8, hasTurnaround: true,
  });
  await assert.rejects(dashboard({ operatorId: "another-operator" }), code("permission-denied"));
  await member.update({ role: "ASSIGNED_DRIVER" });
  await assert.rejects(dashboard(), code("permission-denied"));
});
