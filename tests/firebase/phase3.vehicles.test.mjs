import assert from "node:assert/strict";
import { randomUUID } from "node:crypto";
import { createRequire } from "node:module";
import { test } from "node:test";
import { initializeApp, deleteApp } from "firebase/app";
import { connectAuthEmulator, getAuth, createUserWithEmailAndPassword, signInWithEmailAndPassword } from "firebase/auth";
import { connectFirestoreEmulator, doc, getDoc, getFirestore, setDoc } from "firebase/firestore";
import { connectFunctionsEmulator, getFunctions, httpsCallable } from "firebase/functions";

const require = createRequire(new URL("../../firebase/functions/package.json", import.meta.url));
const projectId = "demo-treep";

test("vehicle callable scopes and revision conflicts", async (t) => {
  assert.equal(process.env.FIRESTORE_EMULATOR_HOST, "127.0.0.1:8080");
  const { initializeApp: initializeAdminApp, deleteApp: deleteAdminApp } = require("firebase-admin/app");
  const { getFirestore: getAdminFirestore } = require("firebase-admin/firestore");
  const { getAuth: getAdminAuth } = require("firebase-admin/auth");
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
  const driverEmail = `driver-${operatorId}@example.test`;
  const { uid: driverUid } = await getAdminAuth(adminApp).createUser({ email: driverEmail, password: "Local-test-password" });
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
      status: "ACTIVE", revision: 0, eligible: true, assigned: false,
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
  assert.deepEqual(await setDriverStatus("INACTIVE", 0), { revision: 1 });
  await assert.rejects(setDriverStatus("ACTIVE", 0), code("aborted"));
  assert.equal((await directory()).drivers[0].eligible, false);
  await assert.rejects(call("listOperatorDrivers", { operatorId: "outsider" }), code("permission-denied"));
  await member.update({ role: "ASSIGNED_DRIVER" });
  await assert.rejects(directory(), code("permission-denied"));
  await assert.rejects(setDriverStatus("ACTIVE", 1), code("permission-denied"));
  await member.update({ role: "OPERATOR_OWNER" });

  const create = (overrides = {}) => call("createOperatorDriverAssignment", {
    driverUid, plate: "TST123", requestId: randomUUID(), ...overrides,
  });
  const list = () => call("listOperatorDriverAssignments");
  const end = (id, expectedRevision = 1) => call("endOperatorDriverAssignment", {
    assignmentId: id, expectedRevision,
  });
  await assert.rejects(create(), code("failed-precondition"));
  await assert.rejects(create({ operatorId: "outsider" }), code("permission-denied"));
  assert.deepEqual(await setDriverStatus("ACTIVE", 1), { revision: 2 });
  await assert.rejects(create(), code("failed-precondition"));
  assert.deepEqual(await save({ expectedRevision: 3 }), { id: "TST123", revision: 4 });
  await assert.rejects(create({ plate: "TST999" }), code("failed-precondition"));
  const attempts = await Promise.allSettled([create(), create()]);
  assert.equal(attempts.filter(({ status }) => status === "fulfilled").length, 1);
  assert.equal(attempts.find(({ status }) => status === "rejected").reason.code, "functions/already-exists");
  const created = attempts.find(({ status }) => status === "fulfilled").value;
  assert.deepEqual(await create({ requestId: created.id }), created);
  await assert.rejects(create({ requestId: created.id, plate: "TST999" }), code("already-exists"));
  await assert.rejects(end(created.id, 2), code("aborted"));
  await assert.rejects(setDriverStatus("INACTIVE", 2), code("failed-precondition"));
  await assert.rejects(save({ expectedRevision: 4, status: "INACTIVE" }), code("failed-precondition"));
  await assert.rejects(call("revokeOperatorMembership", { memberUid: driverUid, reason: "Synthetic test" }),
    code("failed-precondition"));
  const assignmentDoc = doc(firestore, `operators/${operatorId}/driverAssignments/${created.id}`);
  await assert.rejects(setDoc(assignmentDoc, { status: "ENDED" }, { merge: true }), { code: "permission-denied" });
  await assert.rejects(getDoc(assignmentDoc), { code: "permission-denied" });

  const driverApp = initializeApp({ projectId, apiKey: "demo-api-key" }, "assigned-driver");
  t.after(() => deleteApp(driverApp));
  const driverAuth = getAuth(driverApp);
  connectAuthEmulator(driverAuth, "http://127.0.0.1:9099", { disableWarnings: true });
  const driverFunctions = getFunctions(driverApp, "asia-southeast1");
  connectFunctionsEmulator(driverFunctions, "127.0.0.1", 5001);
  await signInWithEmailAndPassword(driverAuth, driverEmail, "Local-test-password");
  const driverCall = async (name, data = {}) =>
    (await httpsCallable(driverFunctions, name, { timeout: 180_000 })({ operatorId, ...data })).data;
  assert.deepEqual((await driverCall("listOperatorDriverAssignments")).assignments.map(row => row.id), [created.id]);
  await assert.rejects(driverCall("endOperatorDriverAssignment", { assignmentId: created.id, expectedRevision: 1 }),
    code("permission-denied"));

  const ended = { id: created.id, revision: 2, status: "ENDED" };
  assert.deepEqual(await end(created.id), ended);
  assert.deepEqual(await end(created.id), ended);
  assert.deepEqual(await create({ requestId: created.id }), ended);
  const replacement = await create();
  assert.notEqual(replacement.id, created.id);
  await end(replacement.id);
  assert.equal((await list()).assignments.filter(row => row.status === "ENDED").length, 2);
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
