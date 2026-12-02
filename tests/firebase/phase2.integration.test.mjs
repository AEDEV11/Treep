import assert from "node:assert/strict";
import { createRequire } from "node:module";
import { after, before, test } from "node:test";
import { initializeApp, deleteApp } from "firebase/app";
import { connectAuthEmulator, createUserWithEmailAndPassword, getAuth, signInWithCustomToken, signInWithEmailAndPassword } from "firebase/auth";
import { connectFirestoreEmulator, doc, getDoc, getFirestore, setDoc } from "firebase/firestore";
import { connectFunctionsEmulator, getFunctions, httpsCallable } from "firebase/functions";
import { connectStorageEmulator, getStorage, ref, uploadBytes } from "firebase/storage";

process.env.GCLOUD_PROJECT = "demo-treep";
process.env.FIREBASE_AUTH_EMULATOR_HOST = "127.0.0.1:9099";
process.env.FIRESTORE_EMULATOR_HOST = "127.0.0.1:8080";
process.env.STORAGE_EMULATOR_HOST = "127.0.0.1:9199";

const require = createRequire(new URL("../../firebase/functions/package.json", import.meta.url));
const { initializeApp: initializeAdminApp } = require("firebase-admin/app");
const { getAuth: getAdminAuth } = require("firebase-admin/auth");
const { FieldValue, Timestamp, getFirestore: getAdminFirestore } = require("firebase-admin/firestore");

const projectId = "demo-treep";
const generatedSuffix = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
let clientApp;
let adminApp;
let auth;
let firestore;
let functions;
let storage;
let adminAuth;
let adminFirestore;

before(async () => {
  clientApp = initializeApp({
    apiKey: "demo-api-key",
    appId: "1:000000000000:web:0000000000000000",
    projectId,
    storageBucket: "demo-treep.appspot.com",
  }, `phase2-${generatedSuffix}`);
  auth = getAuth(clientApp);
  connectAuthEmulator(auth, "http://127.0.0.1:9099", { disableWarnings: true });
  firestore = getFirestore(clientApp);
  connectFirestoreEmulator(firestore, "127.0.0.1", 8080);
  functions = getFunctions(clientApp, "asia-southeast1");
  connectFunctionsEmulator(functions, "127.0.0.1", 5001);
  storage = getStorage(clientApp);
  connectStorageEmulator(storage, "127.0.0.1", 9199);

  adminApp = initializeAdminApp({ projectId, storageBucket: "demo-treep.appspot.com" }, `phase2-admin-${generatedSuffix}`);
  adminAuth = getAdminAuth(adminApp);
  adminFirestore = getAdminFirestore(adminApp);
  await adminFirestore.collection("platformSettings").doc("policyVersions").set({
    termsVersion: "local-draft-1",
    privacyVersion: "local-draft-1",
    termsTitle: "Local test terms",
    termsText: "SYNTHETIC LOCAL TEST COPY. Not approved for any real user.",
    privacyTitle: "Local test privacy notice",
    privacyText: "SYNTHETIC LOCAL TEST COPY. Do not upload real identity documents.",
    policyState: "LOCAL_TEST_ONLY",
  });
  await adminFirestore.collection("platformSettings").doc("verificationRequirements").set({
    version: "local-checklist-1",
    policyState: "LOCAL_TEST_ONLY",
    partnerTypes: {
      INDEPENDENT_DRIVER: { requiredDocuments: ["DRIVERS_LICENSE"] },
      FLEET_OPERATOR: { requiredDocuments: ["BUSINESS_REGISTRATION"] },
    },
  });
});

after(async () => {
  await Promise.allSettled([clientApp && deleteApp(clientApp), adminApp && adminApp.delete()]);
});

async function createAccount(label, { phoneNumber, emailVerified = true, displayName = label } = {}) {
  const email = `${label.replaceAll(/[^a-z0-9]/gi, "").toLowerCase()}-${generatedSuffix}@example.test`;
  const password = `Local-${generatedSuffix}-Password!`;
  const credential = await createUserWithEmailAndPassword(auth, email, password);
  await adminAuth.updateUser(credential.user.uid, {
    displayName,
    emailVerified,
    ...(phoneNumber ? { phoneNumber } : {}),
  });
  return { credential, email, password, uid: credential.user.uid };
}

async function call(name, data = {}) {
  // Allow for emulator cold starts on shared development hosts. The asserted server error codes stay unchanged.
  const callable = httpsCallable(functions, name, { timeout: 180_000 });
  return (await callable(data)).data;
}

async function expectCallableError(action, code) {
  await assert.rejects(action, (error) => error?.code === `functions/${code}`);
}

async function completeProfile(account, displayName) {
  await call("ensureUserProfile");
  await call("updateUserProfile", { displayName, preferredLanguage: "en" });
  await call("recordUserConsent", { termsVersion: "local-draft-1", privacyVersion: "local-draft-1" });
}

async function exerciseEmulatorPhoneOtp() {
  const phoneNumber = "+639171234509";
  const response = await fetch("http://127.0.0.1:9099/identitytoolkit.googleapis.com/v1/accounts:sendVerificationCode?key=demo-api-key", {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ phoneNumber, recaptchaToken: "local-emulator-test-token" }),
  });
  if (!response.ok) throw new Error(`Phone OTP request failed: ${await response.text()}`);
  const { sessionInfo } = await response.json();
  const codeResponse = await fetch("http://127.0.0.1:9099/emulator/v1/projects/demo-treep/verificationCodes");
  assert.equal(codeResponse.ok, true);
  const { verificationCodes } = await codeResponse.json();
  const codeEntry = verificationCodes.find((entry) => entry.phoneNumber === phoneNumber);
  const code = codeEntry?.code ?? codeEntry?.sessionCode;
  assert.ok(sessionInfo);
  assert.ok(code);
  const wrongCode = code === "000000" ? "000001" : "000000";
  const verifyUrl = "http://127.0.0.1:9099/identitytoolkit.googleapis.com/v1/accounts:signInWithPhoneNumber?key=demo-api-key";
  const verifyCode = (candidate) => fetch(verifyUrl, {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ sessionInfo, code: candidate }),
  });
  assert.equal((await verifyCode(wrongCode)).ok, false);
  const verifiedResponse = await verifyCode(code);
  if (!verifiedResponse.ok) throw new Error(`Phone OTP verification failed: ${await verifiedResponse.text()}`);
  const verifiedAccount = await verifiedResponse.json();
  const credential = await signInWithCustomToken(auth, await adminAuth.createCustomToken(verifiedAccount.localId));
  assert.equal(credential.user.phoneNumber, phoneNumber);
  await call("ensureUserProfile");
  const profile = (await getDoc(doc(firestore, "users", credential.user.uid))).data();
  assert.equal(profile.phoneNumber, phoneNumber);
  assert.equal(profile.phoneVerified, true);
  await auth.signOut();
}

async function uploadLicenseDocument(account, requestId, revision) {
  const documentId = `synthetic-doc-${revision}-${generatedSuffix}`;
  const fileId = `synthetic-file-${revision}-${generatedSuffix}`;
  const path = `verification/${account.uid}/${requestId}/${documentId}/${fileId}`;
  const validSyntheticPdf = new TextEncoder().encode("%PDF-1.4\n% synthetic fixture for emulator tests only\n1 0 obj\n<<>>\nendobj\n%%EOF\n");
  await uploadBytes(ref(storage, path), validSyntheticPdf, { contentType: "application/pdf" });
  await call("registerVerificationDocument", { requestId, documentId, fileId, category: "DRIVERS_LICENSE" });
  return { documentId, path };
}

test("local passenger, partner verification, Admin review, and invitation workflow", async () => {
  const passenger = await createAccount("synthetic-passenger");
  const passengerProfile = await call("ensureUserProfile");
  assert.equal(passengerProfile.uid, passenger.uid);
  await call("ensureUserProfile");
  await call("updateUserProfile", { displayName: "Synthetic Passenger", preferredLanguage: "fil" });
  await call("recordUserConsent", { termsVersion: "local-draft-1", privacyVersion: "local-draft-1" });
  await call("updateNotificationPreferences", { bookingUpdates: true, partnerUpdates: false, productNews: true });
  const passengerData = (await getDoc(doc(firestore, "users", passenger.uid))).data();
  assert.equal(passengerData.displayName, "Synthetic Passenger");
  assert.equal(passengerData.platformRole, null);
  assert.equal(passengerData.profileCompleted, true);
  await call("requestAccountDeletion", { confirmed: true });

  await exerciseEmulatorPhoneOtp();

  const partner = await createAccount("synthetic-partner", { phoneNumber: "+639171234501", displayName: "Synthetic Partner" });
  await completeProfile(partner, "Synthetic Partner");
  const policy = await call("getPolicyDocuments");
  assert.equal(policy.policyState, "LOCAL_TEST_ONLY");
  const requirements = await call("getVerificationRequirements");
  assert.equal(requirements.version, "local-checklist-1");
  const draftResult = await call("createVerificationDraft", {
    partnerType: "INDEPENDENT_DRIVER",
    idempotencyKey: `draft-${generatedSuffix}`,
  });
  const requestId = draftResult.requestId;
  const duplicateDraft = await call("createVerificationDraft", {
    partnerType: "INDEPENDENT_DRIVER",
    idempotencyKey: `draft-${generatedSuffix}`,
  });
  assert.equal(duplicateDraft.requestId, requestId);
  await call("updateVerificationDraft", {
    requestId,
    onboarding: {
      legalName: "Synthetic Partner",
      phoneNumber: "+639171234501",
      addressLine: "Synthetic Test Street",
      barangay: "Test Barangay",
      cityOrMunicipality: "Quezon City",
      province: "Metro Manila",
      declarationAccepted: true,
    },
  });
  const firstDocument = await uploadLicenseDocument(partner, requestId, 1);
  await call("submitVerification", { requestId, declarationAccepted: true });
  await call("submitVerification", { requestId, declarationAccepted: true });
  await expectCallableError(call("approveVerification", { requestId, reason: "Applicant cannot approve their own request." }), "permission-denied");

  const admin = await createAccount("synthetic-super-admin", { displayName: "Local Emulator Super Admin" });
  await adminAuth.setCustomUserClaims(admin.uid, { platformRole: "SUPER_ADMIN", roleVersion: 1 });
  await adminFirestore.collection("users").doc(admin.uid).set({
    uid: admin.uid,
    accountStatus: "ACTIVE",
    displayName: "Local Emulator Super Admin",
    platformRole: "SUPER_ADMIN",
    platformRoleVersion: 1,
    createdAt: FieldValue.serverTimestamp(),
  });
  const reviewerAccount = await createAccount("synthetic-reviewer", { displayName: "Local Verification Reviewer" });
  const unassignedReviewerAccount = await createAccount("synthetic-unassigned-reviewer", { displayName: "Unassigned Local Reviewer" });
  await adminFirestore.collection("users").doc(reviewerAccount.uid).set({
    uid: reviewerAccount.uid,
    accountStatus: "ACTIVE",
    displayName: "Local Verification Reviewer",
    platformRole: null,
    platformRoleVersion: 0,
    createdAt: FieldValue.serverTimestamp(),
  });
  await adminFirestore.collection("users").doc(unassignedReviewerAccount.uid).set({
    uid: unassignedReviewerAccount.uid,
    accountStatus: "ACTIVE",
    displayName: "Unassigned Local Reviewer",
    platformRole: null,
    platformRoleVersion: 0,
    createdAt: FieldValue.serverTimestamp(),
  });
  await signInWithEmailAndPassword(auth, admin.email, admin.password);
  await auth.currentUser.getIdToken(true);
  await expectCallableError(call("setPlatformRole", { targetUid: admin.uid, role: "VERIFICATION_STAFF", reason: "A super admin cannot promote themself." }), "failed-precondition");
  const roleGrant = await call("setPlatformRole", { targetUid: reviewerAccount.uid, role: "VERIFICATION_STAFF", reason: "Synthetic local review account setup." });
  assert.equal(roleGrant.roleVersion, 1);
  await call("setPlatformRole", { targetUid: unassignedReviewerAccount.uid, role: "VERIFICATION_STAFF", reason: "Synthetic unassigned reviewer access test." });

  await signInWithEmailAndPassword(auth, passenger.email, passenger.password);
  await expectCallableError(call("setPlatformRole", { targetUid: reviewerAccount.uid, role: "SUPER_ADMIN", reason: "A passenger cannot grant platform roles." }), "permission-denied");

  await signInWithEmailAndPassword(auth, reviewerAccount.email, reviewerAccount.password);
  await auth.currentUser.getIdToken(true);
  await signInWithEmailAndPassword(auth, unassignedReviewerAccount.email, unassignedReviewerAccount.password);
  await auth.currentUser.getIdToken(true);
  await expectCallableError(call("getVerificationDetail", { requestId }), "permission-denied");
  await signInWithEmailAndPassword(auth, reviewerAccount.email, reviewerAccount.password);
  await auth.currentUser.getIdToken(true);
  const dashboard = await call("getVerificationDashboard");
  assert.ok(dashboard.counts.SUBMITTED >= 1);
  const queue = await call("listVerificationRequests", { status: "SUBMITTED", partnerType: "INDEPENDENT_DRIVER", pageSize: 20 });
  assert.ok(queue.items.some((item) => item.requestId === requestId));
  await call("startVerificationReview", { requestId });
  let details = await call("getVerificationDetail", { requestId });
  assert.equal(details.request.status, "UNDER_REVIEW");
  assert.equal(details.documents.length, 1);
  assert.equal(details.documents[0].documentId, firstDocument.documentId);
  await signInWithEmailAndPassword(auth, unassignedReviewerAccount.email, unassignedReviewerAccount.password);
  await auth.currentUser.getIdToken(true);
  await expectCallableError(call("getVerificationDetail", { requestId }), "permission-denied");
  await signInWithEmailAndPassword(auth, reviewerAccount.email, reviewerAccount.password);
  await auth.currentUser.getIdToken(true);
  await expectCallableError(call("requestAdditionalInformation", { requestId, additionalInformation: "" }), "invalid-argument");
  await call("requestAdditionalInformation", { requestId, additionalInformation: "Upload a clearer synthetic test scan." });

  await signInWithEmailAndPassword(auth, partner.email, partner.password);
  await call("updateVerificationDraft", {
    requestId,
    startResubmission: true,
    onboarding: { legalName: "Synthetic Partner", phoneNumber: "+639171234501", addressLine: "Synthetic Test Street" },
  });
  await uploadLicenseDocument(partner, requestId, 2);
  await call("submitVerification", { requestId, declarationAccepted: true });
  await signInWithEmailAndPassword(auth, reviewerAccount.email, reviewerAccount.password);
  await auth.currentUser.getIdToken(true);
  await call("startVerificationReview", { requestId });
  await call("rejectVerification", { requestId, reason: "Synthetic test rejection for exercising the resubmission workflow." });

  await signInWithEmailAndPassword(auth, partner.email, partner.password);
  await call("updateVerificationDraft", {
    requestId,
    startResubmission: true,
    onboarding: { legalName: "Synthetic Partner", phoneNumber: "+639171234501", addressLine: "Synthetic Test Street" },
  });
  await uploadLicenseDocument(partner, requestId, 3);
  await call("submitVerification", { requestId, declarationAccepted: true });
  await signInWithEmailAndPassword(auth, reviewerAccount.email, reviewerAccount.password);
  await auth.currentUser.getIdToken(true);
  await call("startVerificationReview", { requestId });
  await call("approveVerification", { requestId, reason: "Synthetic fixture accepted for local emulator workflow coverage." });
  await signInWithEmailAndPassword(auth, partner.email, partner.password);
  const reflected = await call("getMyVerificationRequest");
  assert.equal(reflected.request.status, "APPROVED");
  assert.equal(reflected.request.revision, 3);
  await signInWithEmailAndPassword(auth, reviewerAccount.email, reviewerAccount.password);
  await auth.currentUser.getIdToken(true);
  details = await call("getVerificationDetail", { requestId });
  assert.equal(details.request.status, "APPROVED");
  assert.equal(details.documents.length, 3);
  assert.deepEqual(new Set(details.documents.map((document) => document.revision)), new Set([1, 2, 3]));

  const operatorId = `operator-${generatedSuffix}`;
  const owner = await createAccount("synthetic-fleet-owner", { displayName: "Synthetic Fleet Owner" });
  await completeProfile(owner, "Synthetic Fleet Owner");
  await adminFirestore.collection("operators").doc(operatorId).set({
    operatorId,
    ownerUid: owner.uid,
    partnerType: "FLEET_OPERATOR",
    status: "ACTIVE",
    verificationStatus: "APPROVED",
  });
  await adminFirestore.collection("operatorMembers").doc(`${operatorId}_${owner.uid}`).set({
    operatorId, uid: owner.uid, role: "OPERATOR_OWNER", status: "ACTIVE", scopes: ["profile:view"],
  });
  const assignedDriver = await createAccount("synthetic-assigned-driver");
  await completeProfile(assignedDriver, "Synthetic Assigned Driver");
  await signInWithEmailAndPassword(auth, owner.email, owner.password);
  const invitation = await call("inviteOperatorMember", {
    operatorId,
    contactType: "EMAIL",
    contact: assignedDriver.email,
    role: "ASSIGNED_DRIVER",
  });
  await signInWithEmailAndPassword(auth, assignedDriver.email, assignedDriver.password);
  const membership = await call("acceptOperatorInvitation", { token: invitation.token });
  assert.equal(membership.role, "ASSIGNED_DRIVER");
  await expectCallableError(call("acceptOperatorInvitation", { token: invitation.token }), "already-exists");
  await signInWithEmailAndPassword(auth, owner.email, owner.password);
  await call("revokeOperatorMembership", { operatorId, memberUid: assignedDriver.uid, reason: "Synthetic local revocation test." });
  await signInWithEmailAndPassword(auth, assignedDriver.email, assignedDriver.password);
  await assert.rejects(getDoc(doc(firestore, "operators", operatorId)));

  const expiringInvitee = await createAccount("synthetic-expiring-driver");
  await completeProfile(expiringInvitee, "Synthetic Expiring Driver");
  await signInWithEmailAndPassword(auth, owner.email, owner.password);
  const expiringInvitation = await call("inviteOperatorMember", {
    operatorId,
    contactType: "EMAIL",
    contact: expiringInvitee.email,
    role: "ASSIGNED_DRIVER",
  });
  await adminFirestore.collection("operatorInvitations").doc(expiringInvitation.invitationId).update({
    expiresAt: Timestamp.fromMillis(Date.now() - 1_000),
  });
  await signInWithEmailAndPassword(auth, expiringInvitee.email, expiringInvitee.password);
  await expectCallableError(call("acceptOperatorInvitation", { token: expiringInvitation.token }), "deadline-exceeded");
});
