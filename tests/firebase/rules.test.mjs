import { readFile } from "node:fs/promises";
import { after, before, test } from "node:test";
import {
  assertFails,
  initializeTestEnvironment,
} from "@firebase/rules-unit-testing";
import { doc, getDoc, setDoc } from "firebase/firestore";
import { ref, uploadBytes } from "firebase/storage";

const projectId = "demo-treep";
let testEnvironment;

before(async () => {
  const [firestoreRules, storageRules] = await Promise.all([
    readFile(new URL("../../firebase/firestore.rules", import.meta.url), "utf8"),
    readFile(new URL("../../firebase/storage.rules", import.meta.url), "utf8"),
  ]);

  testEnvironment = await initializeTestEnvironment({
    projectId,
    firestore: { rules: firestoreRules },
    storage: { rules: storageRules },
  });
});

after(async () => {
  await testEnvironment?.cleanup();
});

test("Firestore denies unauthenticated and authenticated reads and writes", async () => {
  const contexts = [
    testEnvironment.unauthenticatedContext(),
    testEnvironment.authenticatedContext("passenger-1"),
  ];

  for (const context of contexts) {
    await assertFails(getDoc(doc(context.firestore(), "users/passenger-1")));
    await assertFails(setDoc(doc(context.firestore(), "users/passenger-1"), { role: "admin" }));
  }
});

test("Cloud Storage denies unauthenticated and authenticated uploads", async () => {
  const contexts = [
    testEnvironment.unauthenticatedContext(),
    testEnvironment.authenticatedContext("passenger-1"),
  ];

  for (const context of contexts) {
    await assertFails(
      uploadBytes(ref(context.storage(), "verification/passenger-1/license.jpg"), new Uint8Array([1])),
    );
  }
});
