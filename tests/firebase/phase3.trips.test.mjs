import assert from "node:assert/strict";
import { randomUUID } from "node:crypto";
import { createRequire } from "node:module";
import { test } from "node:test";
import { initializeApp, deleteApp } from "firebase/app";
import { connectAuthEmulator, getAuth, createUserWithEmailAndPassword } from "firebase/auth";
import { connectFirestoreEmulator, doc, getFirestore, setDoc } from "firebase/firestore";
import { connectFunctionsEmulator, getFunctions, httpsCallable } from "firebase/functions";

const require = createRequire(new URL("../../firebase/functions/package.json", import.meta.url));
const projectId = "demo-treep";
const minute = 60_000;

test("trip draft, explicit turnaround, publication contention and cancellation", async (t) => {
  assert.equal(process.env.FIRESTORE_EMULATOR_HOST, "127.0.0.1:8080");
  assert.equal(process.env.FIREBASE_AUTH_EMULATOR_HOST, "127.0.0.1:9099");
  const { initializeApp: initializeAdminApp, deleteApp: deleteAdminApp } = require("firebase-admin/app");
  const { getFirestore: getAdminFirestore } = require("firebase-admin/firestore");
  const admin = initializeAdminApp({ projectId });
  t.after(() => deleteAdminApp(admin));
  const db = getAdminFirestore(admin);
  const code = value => ({ code: `functions/${value}` });
  const localityId = "synthetic-trip-locality";
  await db.doc(`serviceLocalities/${localityId}`).set({ name: "Synthetic locality", status: "ACTIVE" });
  const config = db.doc("platformSettings/tripOperations");
  await config.delete();

  async function operator(label, plate) {
    const app = initializeApp({ projectId, apiKey: "demo-api-key" }, label);
    t.after(() => deleteApp(app));
    const auth = getAuth(app);
    connectAuthEmulator(auth, "http://127.0.0.1:9099", { disableWarnings: true });
    const functions = getFunctions(app, "asia-southeast1");
    connectFunctionsEmulator(functions, "127.0.0.1", 5001);
    const firestore = getFirestore(app);
    connectFirestoreEmulator(firestore, "127.0.0.1", 8080);
    const operatorId = `trip-operator-${label}`;
    const call = async (name, data = {}) =>
      (await httpsCallable(functions, name, { timeout: 90_000 })({ operatorId, ...data })).data;
    await assert.rejects(call("listOperatorTrips"), code("unauthenticated"));
    const { user } = await createUserWithEmailAndPassword(auth, `${operatorId}@example.test`, "Local-test-password");
    const root = db.collection("operators").doc(operatorId);
    const assignmentId = randomUUID();
    const routeId = randomUUID();
    const member = db.doc(`operatorMembers/${operatorId}_${user.uid}`);
    const vehicle = root.collection("vehicles").doc(plate);
    await Promise.all([
      db.doc(`users/${user.uid}`).set({ accountStatus: "ACTIVE", displayName: "Synthetic driver" }),
      root.set({ ownerUid: user.uid, partnerType: "INDEPENDENT_DRIVER", status: "ACTIVE", verificationStatus: "APPROVED" }),
      member.set({ operatorId, uid: user.uid, role: "INDEPENDENT_DRIVER", status: "ACTIVE", activeAssignmentId: assignmentId }),
      vehicle.set({ plate, label: "Synthetic vehicle", seatCapacity: 8, status: "ACTIVE", revision: 1, activeAssignmentId: assignmentId }),
      root.collection("driverAssignments").doc(assignmentId).set({
        operatorId, driverUid: user.uid, plate, driverName: "Synthetic driver", status: "ACTIVE", revision: 1,
      }),
      root.collection("routes").doc(routeId).set({
        name: "Synthetic route", revision: 1, status: "ACTIVE",
        stops: [{ localityId, label: "First stop" }, { localityId, label: "Second stop" }],
        fares: [{ from: 0, to: 1, centavos: 12500 }],
      }),
    ]);
    return { call, firestore, root, routeId, assignmentId, member, account: db.doc(`users/${user.uid}`) };
  }

  const primary = await operator("one", "TST123");
  const secondary = await operator("two", "TST123");
  const departureAt = (Math.floor(Date.now() / 86_400_000) + 2) * 86_400_000 - 30 * minute;
  const arrivalAt = departureAt + 60 * minute;
  const cutoffAt = departureAt - 30 * minute;
  const draft = (operation, tripId, data = {}) => operation.call("saveOperatorTripDraft", {
    tripId, routeId: operation.routeId, routeRevision: 1, assignmentId: operation.assignmentId,
    expectedRevision: 0, departureAt, arrivalAt, cutoffAt, capacity: 8, ...data,
  });
  const publish = (operation, tripId, expectedRevision = 1) => operation.call("publishOperatorTrip", { tripId, expectedRevision });
  const firstId = randomUUID();
  const secondId = randomUUID();
  await assert.rejects(primary.call("listOperatorTrips", { operatorId: secondary.root.id }), code("permission-denied"));
  await primary.member.update({ role: "ASSIGNED_DRIVER" });
  await assert.rejects(draft(primary, firstId), code("permission-denied"));
  await primary.member.update({ role: "INDEPENDENT_DRIVER" });
  await primary.account.update({ accountStatus: "SUSPENDED" });
  await assert.rejects(draft(primary, firstId), code("permission-denied"));
  await primary.account.update({ accountStatus: "ACTIVE" });
  await assert.rejects(draft(primary, firstId, { capacity: 9 }), code("failed-precondition"));
  await assert.rejects(draft(primary, firstId, { arrivalAt: departureAt }), code("invalid-argument"));
  await assert.rejects(draft(primary, firstId, { routeRevision: 2 }), code("aborted"));
  await assert.rejects(draft(primary, firstId, { assignmentId: secondary.assignmentId }), code("failed-precondition"));
  assert.deepEqual(await draft(primary, firstId), { id: firstId, revision: 1, status: "DRAFT" });
  assert.deepEqual(await draft(primary, firstId), { id: firstId, revision: 1, status: "DRAFT" });
  await assert.rejects(draft(primary, firstId, { capacity: 7 }), code("aborted"));
  await assert.rejects(publish(primary, firstId), code("failed-precondition"));
  await config.set({ turnaroundMinutes: 30 });
  const shiftedDeparture = arrivalAt + 15 * minute;
  assert.deepEqual(await draft(secondary, secondId, {
    departureAt: shiftedDeparture, arrivalAt: shiftedDeparture + 60 * minute, cutoffAt: shiftedDeparture - 30 * minute,
  }), { id: secondId, revision: 1, status: "DRAFT" });

  const results = await Promise.allSettled([publish(primary, firstId), publish(secondary, secondId)]);
  assert.equal(results.filter(result => result.status === "fulfilled").length, 1);
  assert.equal(results.find(result => result.status === "rejected").reason.code, "functions/already-exists");
  const winner = results[0].status === "fulfilled" ? primary : secondary;
  const winningId = results[0].status === "fulfilled" ? firstId : secondId;
  const loser = winner === primary ? secondary : primary;
  const losingId = winner === primary ? secondId : firstId;
  assert.deepEqual(await publish(winner, winningId), { id: winningId, revision: 2, status: "PUBLISHED" });
  const published = await winner.root.collection("trips").doc(winningId).get();
  assert.equal(published.get("turnaroundMinutes"), 30);
  assert.equal(published.get("reservedUntil"), arrivalAt + 30 * minute);
  assert.equal(published.get("availableSeats"), 8);
  assert.equal(published.get("manualConfirmedSeats"), 0);
  assert.deepEqual(published.get("routeSnapshot").fares, [{ from: 0, to: 1, centavos: 12500 }]);
  await assert.rejects(draft(winner, winningId, { expectedRevision: 2 }), code("failed-precondition"));
  await assert.rejects(winner.call("endOperatorDriverAssignment", {
    assignmentId: winner.assignmentId, expectedRevision: 1,
  }), code("failed-precondition"));
  await assert.rejects(winner.call("saveOperatorVehicle", {
    plate: "TST123", label: "Synthetic vehicle", seatCapacity: 7, status: "ACTIVE", expectedRevision: 1,
  }), code("failed-precondition"));
  await assert.rejects(setDoc(doc(winner.firestore, `operators/${winner.root.id}/trips/${winningId}`), {
    availableSeats: 50,
  }, { merge: true }), { code: "permission-denied" });

  const cancel = () => winner.call("cancelOperatorTrip", {
    tripId: winningId, expectedRevision: 2, reason: "Synthetic cancellation",
  });
  assert.deepEqual(await cancel(), { id: winningId, revision: 3, status: "CANCELLED" });
  assert.deepEqual(await cancel(), { id: winningId, revision: 3, status: "CANCELLED" });
  assert.deepEqual(await publish(loser, losingId), { id: losingId, revision: 2, status: "PUBLISHED" });
  const list = (await winner.call("listOperatorTrips")).trips;
  assert.equal(list[0].status, "CANCELLED");

  const scheduledDriver = (await loser.root.collection("trips").doc(losingId).get()).get("driverUid");
  const fleet = await operator("three", "TST999");
  await Promise.all([
    fleet.root.update({ partnerType: "FLEET_OPERATOR" }),
    fleet.member.update({ role: "OPERATOR_OWNER" }),
    fleet.root.collection("driverAssignments").doc(fleet.assignmentId).update({ driverUid: scheduledDriver }),
    db.doc(`operatorMembers/${fleet.root.id}_${scheduledDriver}`).set({
      operatorId: fleet.root.id, uid: scheduledDriver, role: "ASSIGNED_DRIVER",
      status: "ACTIVE", activeAssignmentId: fleet.assignmentId,
    }),
  ]);
  const driverConflictId = randomUUID();
  assert.deepEqual(await draft(fleet, driverConflictId), { id: driverConflictId, revision: 1, status: "DRAFT" });
  await assert.rejects(publish(fleet, driverConflictId), code("already-exists"));
});
