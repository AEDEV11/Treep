import { readFile } from "node:fs/promises";
import { after, before, test } from "node:test";
import {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} from "@firebase/rules-unit-testing";
import {
  collection,
  doc,
  getDoc,
  getDocs,
  query,
  setDoc,
  where,
} from "firebase/firestore";
import { getBytes, ref, uploadBytes } from "firebase/storage";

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

async function seed(values) {
  await testEnvironment.withSecurityRulesDisabled(async (context) => {
    const firestore = context.firestore();
    for (const [path, data] of Object.entries(values)) {
      await setDoc(doc(firestore, path), data);
    }
  });
}

function reviewerContext(uid = "reviewer-identity", role = "VERIFICATION_STAFF") {
  return testEnvironment.authenticatedContext(uid, { platformRole: role, roleVersion: 4 });
}

test("owners can read their own profile but cannot write roles or protected fields", async () => {
  await seed({
    "users/passenger-identity": { uid: "passenger-identity", accountStatus: "ACTIVE", platformRole: null, platformRoleVersion: 0 },
  });
  const owner = testEnvironment.authenticatedContext("passenger-identity");
  const other = testEnvironment.authenticatedContext("other-identity");

  await assertSucceeds(getDoc(doc(owner.firestore(), "users/passenger-identity")));
  await assertFails(getDoc(doc(other.firestore(), "users/passenger-identity")));
  await assertFails(setDoc(doc(owner.firestore(), "users/passenger-identity"), { platformRole: "SUPER_ADMIN" }, { merge: true }));
  await assertFails(getDocs(collection(owner.firestore(), "users")));
});

test("public profile reads expose only completed public profile documents", async () => {
  await seed({
    "publicProfiles/visible-user": { uid: "visible-user", displayName: "Synthetic Passenger", profileCompleted: true },
    "publicProfiles/incomplete-user": { uid: "incomplete-user", displayName: "Draft", profileCompleted: false },
  });
  const guest = testEnvironment.unauthenticatedContext();
  await assertSucceeds(getDoc(doc(guest.firestore(), "publicProfiles/visible-user")));
  await assertFails(getDoc(doc(guest.firestore(), "publicProfiles/incomplete-user")));
  await assertFails(setDoc(doc(guest.firestore(), "publicProfiles/visible-user"), { displayName: "Injected" }, { merge: true }));
});

test("operator membership and verification reads remain tenant-scoped", async () => {
  await seed({
    "users/driver-a": { uid: "driver-a", accountStatus: "ACTIVE", platformRole: null, platformRoleVersion: 0 },
    "users/driver-b": { uid: "driver-b", accountStatus: "ACTIVE", platformRole: null, platformRoleVersion: 0 },
    "operators/operator-a": { ownerUid: "owner-a", status: "ACTIVE", publicProfileEnabled: false },
    "operators/operator-b": { ownerUid: "owner-b", status: "ACTIVE", publicProfileEnabled: false },
    "operators/operator-public-flag": { ownerUid: "owner-c", status: "ACTIVE", publicProfileEnabled: true, onboardingData: { legalName: "Private synthetic identity" } },
    "operatorMembers/operator-a_driver-a": { operatorId: "operator-a", uid: "driver-a", role: "ASSIGNED_DRIVER", status: "ACTIVE" },
    "verificationRequests/request-a": { applicantUid: "driver-a", status: "DRAFT", assignedReviewerUid: null },
    "verificationRequests/request-b": { applicantUid: "driver-b", status: "DRAFT", assignedReviewerUid: null },
  });
  const driverA = testEnvironment.authenticatedContext("driver-a");
  const driverB = testEnvironment.authenticatedContext("driver-b");
  await assertSucceeds(getDoc(doc(driverA.firestore(), "operators/operator-a")));
  await assertFails(getDoc(doc(driverA.firestore(), "operators/operator-b")));
  await assertFails(getDoc(doc(driverA.firestore(), "operators/operator-public-flag")));
  await assertFails(getDoc(doc(testEnvironment.unauthenticatedContext().firestore(), "operators/operator-public-flag")));
  await assertSucceeds(getDoc(doc(driverA.firestore(), "verificationRequests/request-a")));
  await assertFails(getDoc(doc(driverA.firestore(), "verificationRequests/request-b")));
  await assertSucceeds(getDocs(query(collection(driverA.firestore(), "verificationRequests"), where("applicantUid", "==", "driver-a"))));
  await assertFails(getDocs(query(collection(driverA.firestore(), "verificationRequests"), where("applicantUid", "==", "driver-b"))));
  await assertFails(setDoc(doc(driverA.firestore(), "operatorMembers/operator-b_driver-a"), { role: "OPERATOR_OWNER", status: "ACTIVE" }));
  await assertFails(setDoc(doc(driverA.firestore(), "verificationRequests/request-a"), { status: "APPROVED" }, { merge: true }));
});

test("reviewer access requires active matching platform role and cannot be self-assigned", async () => {
  await seed({
    "users/reviewer-identity": { uid: "reviewer-identity", accountStatus: "ACTIVE", platformRole: "VERIFICATION_STAFF", platformRoleVersion: 4 },
    "users/stale-reviewer": { uid: "stale-reviewer", accountStatus: "ACTIVE", platformRole: "VERIFICATION_STAFF", platformRoleVersion: 3 },
    "users/other-reviewer": { uid: "other-reviewer", accountStatus: "ACTIVE", platformRole: "VERIFICATION_STAFF", platformRoleVersion: 4 },
    "verificationRequests/review-request": { applicantUid: "applicant-identity", status: "UNDER_REVIEW", assignedReviewerUid: "reviewer-identity" },
    "verificationRequests/other-review-request": { applicantUid: "other-applicant", status: "UNDER_REVIEW", assignedReviewerUid: "other-reviewer" },
    "verificationDocuments/review-document": { requestId: "review-request", applicantUid: "applicant-identity", storagePath: "verification/applicant-identity/review-request/document123456789/file1234567890123456" },
    "auditLogs/audit-event": { actorUid: "system" },
  });
  const reviewer = reviewerContext();
  const stale = reviewerContext("stale-reviewer");
  const otherReviewer = reviewerContext("other-reviewer");
  await assertSucceeds(getDoc(doc(reviewer.firestore(), "verificationRequests/review-request")));
  await assertFails(getDoc(doc(reviewer.firestore(), "verificationRequests/other-review-request")));
  await assertSucceeds(getDoc(doc(otherReviewer.firestore(), "verificationRequests/other-review-request")));
  await assertFails(getDoc(doc(stale.firestore(), "verificationRequests/review-request")));
  await assertFails(setDoc(doc(reviewer.firestore(), "verificationRequests/review-request"), { status: "APPROVED" }, { merge: true }));
  await assertFails(setDoc(doc(reviewer.firestore(), "auditLogs/audit-event"), { actorUid: "reviewer-identity" }, { merge: true }));
});

test("verification storage permits owner upload only during an editable request", async () => {
  await seed({
    "users/storage-owner": { uid: "storage-owner", accountStatus: "ACTIVE", platformRole: null, platformRoleVersion: 0 },
    "users/storage-other": { uid: "storage-other", accountStatus: "ACTIVE", platformRole: null, platformRoleVersion: 0 },
    "verificationRequests/storage-draft": { applicantUid: "storage-owner", status: "DRAFT", assignedReviewerUid: null },
    "verificationRequests/storage-submitted": { applicantUid: "storage-owner", status: "SUBMITTED", assignedReviewerUid: "storage-reviewer" },
  });
  const owner = testEnvironment.authenticatedContext("storage-owner");
  const other = testEnvironment.authenticatedContext("storage-other");
  const guest = testEnvironment.unauthenticatedContext();
  const documentPath = "verification/storage-owner/storage-draft/document123456789/file1234567890123456";
  const uploaded = ref(owner.storage(), documentPath);
  await assertSucceeds(uploadBytes(uploaded, new Uint8Array([37, 80, 68, 70, 45, 49]), { contentType: "application/pdf" }));
  await assertSucceeds(getBytes(uploaded));
  await assertFails(getBytes(ref(other.storage(), documentPath)));
  await assertFails(getBytes(ref(guest.storage(), documentPath)));
  await assertFails(uploadBytes(ref(other.storage(), "verification/storage-owner/storage-draft/document223456789/file2234567890123456"), new Uint8Array([1]), { contentType: "application/pdf" }));
  await assertFails(uploadBytes(ref(owner.storage(), "verification/storage-owner/storage-draft/document323456789/file3234567890123456"), new Uint8Array([1]), { contentType: "application/x-msdownload" }));
  await assertFails(uploadBytes(ref(owner.storage(), "verification/storage-owner/storage-submitted/document423456789/file4234567890123456"), new Uint8Array([1]), { contentType: "application/pdf" }));
  await assertFails(uploadBytes(ref(owner.storage(), "verification/storage-owner/storage-draft/document523456789/file5234567890123456"), new Uint8Array(10 * 1024 * 1024 + 1), { contentType: "application/pdf" }));
  await assertFails(uploadBytes(ref(owner.storage(), "verification/another-user/storage-draft/document623456789/file6234567890123456"), new Uint8Array([1]), { contentType: "application/pdf" }));
});

test("reviewers can read assigned verification files, while clients cannot overwrite them", async () => {
  await seed({
    "users/storage-owner-2": { uid: "storage-owner-2", accountStatus: "ACTIVE", platformRole: null, platformRoleVersion: 0 },
    "users/reviewer-identity": { uid: "reviewer-identity", accountStatus: "ACTIVE", platformRole: "VERIFICATION_STAFF", platformRoleVersion: 4 },
    "users/super-admin": { uid: "super-admin", accountStatus: "ACTIVE", platformRole: "SUPER_ADMIN", platformRoleVersion: 7 },
    "users/unassigned-reviewer": { uid: "unassigned-reviewer", accountStatus: "ACTIVE", platformRole: "VERIFICATION_STAFF", platformRoleVersion: 3 },
    "verificationRequests/reviewable-request": { applicantUid: "storage-owner-2", status: "DRAFT", assignedReviewerUid: null },
  });
  const owner = testEnvironment.authenticatedContext("storage-owner-2");
  const reviewer = reviewerContext();
  const superAdmin = testEnvironment.authenticatedContext("super-admin", { platformRole: "SUPER_ADMIN", roleVersion: 7 });
  const unassignedReviewer = reviewerContext("unassigned-reviewer");
  await assertSucceeds(getDoc(doc(reviewer.firestore(), "users/reviewer-identity")));
  await assertFails(getDoc(doc(reviewer.firestore(), "verificationRequests/reviewable-request")));
  const path = "verification/storage-owner-2/reviewable-request/document723456789/file7234567890123456";
  const ownerRef = ref(owner.storage(), path);
  await assertSucceeds(uploadBytes(ownerRef, new Uint8Array([37, 80, 68, 70, 45, 49]), { contentType: "application/pdf" }));
  await testEnvironment.withSecurityRulesDisabled(async (context) => {
    await setDoc(doc(context.firestore(), "verificationRequests/reviewable-request"), {
      applicantUid: "storage-owner-2",
      status: "UNDER_REVIEW",
      assignedReviewerUid: "reviewer-identity",
    });
  });
  await assertSucceeds(getDoc(doc(reviewer.firestore(), "verificationRequests/reviewable-request")));
  await assertSucceeds(getBytes(ref(reviewer.storage(), path)));
  await assertSucceeds(getBytes(ref(superAdmin.storage(), path)));
  await assertFails(getBytes(ref(unassignedReviewer.storage(), path)));
  await assertFails(uploadBytes(ref(reviewer.storage(), path), new Uint8Array([37, 80, 68, 70, 45, 50]), { contentType: "application/pdf" }));
});
