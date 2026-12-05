import assert from "node:assert/strict";
import { randomUUID } from "node:crypto";
import { createRequire } from "node:module";
import { test } from "node:test";
import { initializeApp, deleteApp } from "firebase/app";
import { connectAuthEmulator, getAuth, createUserWithEmailAndPassword } from "firebase/auth";
import { connectFirestoreEmulator, doc, getDoc, getFirestore, setDoc } from "firebase/firestore";
import { connectFunctionsEmulator, getFunctions, httpsCallable } from "firebase/functions";

const require = createRequire(new URL("../../firebase/functions/package.json", import.meta.url));
const projectId = "demo-treep";

test("manual bookings preserve whole-trip inventory under contention", async (t) => {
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

  const operatorId = `booking-op-${Date.now()}`;
  const call = async (name, data = {}) =>
    (await httpsCallable(functions, name, { timeout: 90_000 })({ operatorId, ...data })).data;
  const code = (value) => ({ code: `functions/${value}` });
  await assert.rejects(call("listOperatorManualBookings"), code("unauthenticated"));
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
  await assert.rejects(call("listOperatorManualBookings", { tripId: "synthetic-trip" }), code("not-found"));
  const tripId = randomUUID();
  const trip = db.doc(`operators/${operatorId}/trips/${tripId}`);
  await trip.set({
    routeName: "Synthetic route", status: "PUBLISHED", departureAt: Date.now() + 3600000, capacity: 3,
    availableSeats: 3, heldSeats: 0, confirmedOnlineSeats: 0, manualConfirmedSeats: 0,
    routeSnapshot: {
      stops: [{ label: "Origin" }, { label: "Destination" }, { label: "Another destination" }],
      fares: [{ from: 0, to: 1, centavos: 10550 }, { from: 0, to: 2, centavos: 15000 }],
    },
  });
  const row = (label, name = label) => ({
    bookingId: randomUUID(), expectedRevision: 0, passengerName: name, contact: "", seats: 2, from: 0, to: 1,
    pickup: `Synthetic pickup ${label}`, dropoff: "Synthetic drop-off",
  });
  const save = (data) => call("saveOperatorManualBooking", { tripId, ...data });
  const list = () => call("listOperatorManualBookings", { tripId });
  const first = row("Passenger One");
  const second = row("Passenger Two");
  await assert.rejects(save({ ...first, operatorId: "outsider" }), code("permission-denied"));
  await member.update({ role: "ASSIGNED_DRIVER" });
  await assert.rejects(list(), code("permission-denied"));
  await assert.rejects(save(first), code("permission-denied"));
  await member.update({ role: "OPERATOR_OWNER" });
  const account = db.doc(`users/${user.uid}`);
  await account.update({ accountStatus: "SUSPENDED" });
  await assert.rejects(list(), code("permission-denied"));
  await assert.rejects(save(first), code("permission-denied"));
  await account.update({ accountStatus: "ACTIVE" });
  const race = await Promise.allSettled([save(first), save(second)]);
  assert.equal(race.filter(result => result.status === "fulfilled").length, 1);
  assert.equal(race.find(result => result.status === "rejected").reason.code, "functions/resource-exhausted");
  const winner = race[0].status === "fulfilled" ? first : second;
  assert.deepEqual(await save(winner), { id: winner.bookingId, revision: 1, status: "CONFIRMED" });
  await assert.rejects(save({ ...winner, seats: 1 }), code("already-exists"));
  await assert.rejects(save({ ...winner, bookingId: randomUUID(), passengerName: winner.passengerName.toUpperCase(), seats: 1 }),
    code("already-exists"));
  const bookingPath = `${trip.path}/manualBookings/${winner.bookingId}`;
  await assert.rejects(setDoc(doc(firestore, bookingPath), { seats: 0 }, { merge: true }), { code: "permission-denied" });
  await assert.rejects(getDoc(doc(firestore, bookingPath)), { code: "permission-denied" });
  let inventory = (await trip.get()).data();
  assert.equal(inventory.availableSeats, 1);
  assert.equal(inventory.manualConfirmedSeats, 2);
  const stored = (await db.doc(bookingPath).get()).data();
  assert.equal(stored.platformFeeCentavos, 0);
  assert.equal(stored.totalFareCentavos, 21100);
  assert.equal(stored.paymentStatus, "NOT_APPLICABLE");

  await assert.rejects(save({ ...winner, expectedRevision: 1, to: 2 }), code("failed-precondition"));
  assert.deepEqual(await save({ ...winner, expectedRevision: 1, seats: 3 }),
    { id: winner.bookingId, revision: 2, status: "CONFIRMED" });
  await assert.rejects(save({ ...winner, expectedRevision: 1, seats: 1 }), code("aborted"));
  await assert.rejects(save(row("Another passenger")), code("resource-exhausted"));
  inventory = (await trip.get()).data();
  assert.equal(inventory.availableSeats, 0);
  assert.equal(inventory.manualConfirmedSeats, 3);

  const cancel = () => call("cancelOperatorManualBooking", { tripId, bookingId: winner.bookingId, expectedRevision: 2 });
  const cancelled = { id: winner.bookingId, revision: 3, status: "CANCELLED" };
  assert.deepEqual(await cancel(), cancelled);
  assert.deepEqual(await cancel(), cancelled);
  const result = await list();
  assert.equal(result.trip.availableSeats, 3);
  assert.equal(result.bookings[0].status, "CANCELLED");
  assert.equal((await trip.get()).get("manualConfirmedSeats"), 0);
  await assert.rejects(save({ ...row("Reversed pair"), from: 1, to: 0 }), code("invalid-argument"));
  await trip.update({ availableSeats: 2 });
  await assert.rejects(save(row("Inconsistent inventory")), code("failed-precondition"));
});
