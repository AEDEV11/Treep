import assert from "node:assert/strict";
import { randomUUID } from "node:crypto";
import { createRequire } from "node:module";
import { test } from "node:test";
import { initializeApp, deleteApp } from "firebase/app";
import { connectAuthEmulator, getAuth, createUserWithEmailAndPassword } from "firebase/auth";
import { connectFunctionsEmulator, getFunctions, httpsCallable } from "firebase/functions";

const require = createRequire(new URL("../../firebase/functions/package.json", import.meta.url));
const projectId = "demo-treep";

test("manifest access follows the trip and current assignment", async (t) => {
  assert.equal(process.env.FIRESTORE_EMULATOR_HOST, "127.0.0.1:8080");
  const { initializeApp: initializeAdminApp, deleteApp: deleteAdminApp } = require("firebase-admin/app");
  const { getFirestore } = require("firebase-admin/firestore");
  const admin = initializeAdminApp({ projectId });
  t.after(() => deleteAdminApp(admin));
  const db = getFirestore(admin);
  const code = value => ({ code: `functions/${value}` });
  const operatorId = `manifest-op-${Date.now()}`;
  const root = db.collection("operators").doc(operatorId);
  const tripId = randomUUID();
  const assignmentId = randomUUID();
  const trip = root.collection("trips").doc(tripId);

  async function actor(role) {
    const app = initializeApp({ projectId, apiKey: "demo-api-key" }, role);
    t.after(() => deleteApp(app));
    const auth = getAuth(app);
    connectAuthEmulator(auth, "http://127.0.0.1:9099", { disableWarnings: true });
    const functions = getFunctions(app, "asia-southeast1");
    connectFunctionsEmulator(functions, "127.0.0.1", 5001);
    const call = async (name, data = {}) =>
      (await httpsCallable(functions, name, { timeout: 90_000 })({ operatorId, tripId, ...data })).data;
    await assert.rejects(call("getOperatorTripManifest"), code("unauthenticated"));
    const { user } = await createUserWithEmailAndPassword(auth, `${role}-${operatorId}@example.test`, "Local-test-password");
    const account = db.doc(`users/${user.uid}`);
    const member = db.doc(`operatorMembers/${operatorId}_${user.uid}`);
    await account.set({ accountStatus: "ACTIVE" });
    await member.set({ operatorId, uid: user.uid, role, status: "ACTIVE",
      ...(role === "ASSIGNED_DRIVER" ? { activeAssignmentId: assignmentId, scopes: ["assigned_trips:view"] } : {}),
    });
    return { uid: user.uid, call, account, member };
  }

  const owner = await actor("OPERATOR_OWNER");
  const driver = await actor("ASSIGNED_DRIVER");
  const assignment = root.collection("driverAssignments").doc(assignmentId);
  const info = {
    routeId: "synthetic-route", routeRevision: 1, routeName: "Synthetic route", status: "PUBLISHED",
    departureAt: Date.now() + 3600000, arrivalAt: Date.now() + 7200000, cutoffAt: Date.now() + 1800000,
    revision: 2, driverName: "Synthetic driver", driverUid: driver.uid, plate: "TST899", assignmentId,
    capacity: 6, availableSeats: 4, confirmedOnlineSeats: 0, manualConfirmedSeats: 2,
  };
  const otherTrip = root.collection("trips").doc(randomUUID());
  const draft = root.collection("trips").doc(randomUUID());
  await Promise.all([
    root.set({ ownerUid: owner.uid, partnerType: "FLEET_OPERATOR", status: "ACTIVE", verificationStatus: "APPROVED" }),
    assignment.set({ driverUid: driver.uid, status: "ACTIVE" }),
    trip.set(info),
    otherTrip.set({ ...info, driverUid: "another-driver", assignmentId: randomUUID() }),
    draft.set({ ...info, status: "DRAFT" }),
    trip.collection("manualBookings").doc("active-booking").set({
      status: "CONFIRMED", passengerName: "Synthetic rider", seats: 2,
      contact: "synthetic-private-contact", pickup: "Pickup landmark", dropoff: "Drop-off landmark",
      totalFareCentavos: 24000,
    }),
    trip.collection("manualBookings").doc("cancelled-booking").set({
      status: "CANCELLED", passengerName: "Cancelled synthetic rider", seats: 1,
      pickup: "private cancelled pickup", dropoff: "private cancelled drop-off",
    }),
  ]);

  const manifest = await driver.call("getOperatorTripManifest");
  assert.equal(manifest.trip.bookedSeats, 2);
  assert.equal(manifest.trip.availableSeats, 4);
  assert.deepEqual(manifest.passengers, [{
    id: "active-booking", passengerName: "Synthetic rider", status: "CONFIRMED", seats: 2,
    pickup: "Pickup landmark", dropoff: "Drop-off landmark",
  }]);
  const ownerManifest = await owner.call("getOperatorTripManifest");
  assert.deepEqual(ownerManifest.passengers[1], {
    id: "cancelled-booking", passengerName: "Cancelled synthetic rider", status: "CANCELLED",
    seats: 1, pickup: null, dropoff: null,
  });
  assert.deepEqual((await driver.call("listOperatorTrips")).trips.map(row => row.id), [tripId]);
  await assert.rejects(driver.call("getOperatorTripManifest", { tripId: otherTrip.id }), code("permission-denied"));
  await assert.rejects(driver.call("getOperatorTripManifest", { tripId: draft.id }), code("permission-denied"));
  await assert.rejects(owner.call("getOperatorTripManifest", { operatorId: "other-operator" }), code("permission-denied"));
  await assert.rejects(driver.call("listOperatorManualBookings"), code("permission-denied"));
  await driver.account.update({ accountStatus: "SUSPENDED" });
  await assert.rejects(driver.call("getOperatorTripManifest"), code("permission-denied"));
  await driver.account.update({ accountStatus: "ACTIVE" });
  await assignment.update({ status: "ENDED" });
  await assert.rejects(driver.call("getOperatorTripManifest"), code("permission-denied"));
  await assignment.update({ status: "ACTIVE" });
  await driver.member.update({ status: "REVOKED" });
  await assert.rejects(driver.call("getOperatorTripManifest"), code("permission-denied"));
});
