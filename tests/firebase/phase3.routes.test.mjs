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

test("route locality, fare and revision validation", async (t) => {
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

  const operatorId = `route-op-${Date.now()}`;
  const call = async (name, data = {}) =>
    (await httpsCallable(functions, name, { timeout: 90_000 })({ operatorId, ...data })).data;
  const code = (value) => ({ code: `functions/${value}` });
  await assert.rejects(call("listOperatorRoutes"), code("unauthenticated"));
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
  const firstLocality = db.doc("serviceLocalities/synthetic-origin");
  const secondLocality = db.doc("serviceLocalities/synthetic-destination");
  await Promise.all([
    firstLocality.set({ name: "Synthetic Origin", status: "ACTIVE" }),
    secondLocality.set({ name: "Synthetic Destination", status: "ACTIVE" }),
  ]);
  const localities = (await call("listRouteLocalities")).localities;
  assert.ok(localities.some(locality => locality.id === firstLocality.id));
  await member.update({ role: "ASSIGNED_DRIVER" });
  await assert.rejects(call("listOperatorRoutes"), code("permission-denied"));
  await member.update({ role: "OPERATOR_OWNER" });
  const routeId = randomUUID();
  const stops = [
    { localityId: firstLocality.id, label: "Origin stop" },
    { localityId: secondLocality.id, label: "Destination stop" },
  ];
  const fares = [{ from: 0, to: 1, centavos: 12500 }];
  const saveRoute = (overrides = {}) => call("saveOperatorRoute", {
    routeId, stops, fares, name: "Synthetic Route", status: "ACTIVE", expectedRevision: 0, ...overrides,
  });
  await assert.rejects(saveRoute({ operatorId: "outsider" }), code("permission-denied"));
  await assert.rejects(saveRoute({ fares: [{ from: 0, to: 1, centavos: 1.5 }] }), code("invalid-argument"));
  await assert.rejects(saveRoute({ fares: [{ from: 1, to: 0, centavos: 1200 }] }), code("invalid-argument"));
  await assert.rejects(saveRoute({ stops: [{ ...stops[0], localityId: "unknown-locality" }, stops[1]] }),
    code("failed-precondition"));
  assert.deepEqual(await saveRoute(), { id: routeId, revision: 1 });
  assert.deepEqual(await saveRoute(), { id: routeId, revision: 1 });
  const routeDoc = doc(firestore, `operators/${operatorId}/routes/${routeId}`);
  await assert.rejects(setDoc(routeDoc, { status: "INACTIVE" }, { merge: true }), { code: "permission-denied" });
  await assert.rejects(getDoc(routeDoc), { code: "permission-denied" });
  const fareUpdates = await Promise.allSettled([
    saveRoute({ expectedRevision: 1, fares: [{ from: 0, to: 1, centavos: 12000 }] }),
    saveRoute({ expectedRevision: 1, fares: [{ from: 0, to: 1, centavos: 13000 }] }),
  ]);
  assert.equal(fareUpdates.filter(({ status }) => status === "fulfilled").length, 1);
  assert.equal(fareUpdates.find(({ status }) => status === "rejected").reason.code, "functions/aborted");
  await secondLocality.update({ status: "INACTIVE" });
  await assert.rejects(saveRoute({ expectedRevision: 2 }), code("failed-precondition"));
  assert.deepEqual(await saveRoute({ expectedRevision: 2, status: "INACTIVE" }), { id: routeId, revision: 3 });
  const { routes } = await call("listOperatorRoutes");
  assert.equal(routes[0].status, "INACTIVE");
  assert.equal(routes[0].stops[0].localityName, "Synthetic Origin");
  assert.deepEqual(routes[0].fares, fares);

});
