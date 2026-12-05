import { createHash, randomBytes } from "node:crypto";
import { getApps, initializeApp } from "firebase-admin/app";
import { getAuth, type DecodedIdToken, type UserRecord } from "firebase-admin/auth";
import {
  FieldPath,
  FieldValue,
  Timestamp,
  getFirestore,
  type DocumentData,
  type Query,
  type Transaction,
} from "firebase-admin/firestore";
import { getStorage } from "firebase-admin/storage";
import { logger } from "firebase-functions";
import { createAssignmentCallables } from "./assignments.js";
import { createManualBookingCallables } from "./manualBookings.js";
import { createRouteCallables } from "./routes.js";
import { createTripCallables } from "./trips.js";
import { createVehicleCallables } from "./vehicles.js";
import { HttpsError, onCall, type CallableRequest } from "firebase-functions/v2/https";
import {
  assertVerificationTransition,
  isVerificationStatus,
  type VerificationStatus,
} from "./domain/verification.js";

const app = getApps()[0] ?? initializeApp();
const db = getFirestore(app);
const auth = getAuth(app);
const storage = getStorage(app);
const isEmulator = process.env.FUNCTIONS_EMULATOR === "true" && process.env.GCLOUD_PROJECT === "demo-treep";
const callableOptions = { region: "asia-southeast1", enforceAppCheck: !isEmulator, minInstances: 0, maxInstances: 2 };
const MAX_DOCUMENT_BYTES = 10 * 1024 * 1024;
const MAX_PROFILE_PHOTO_BYTES = 5 * 1024 * 1024;
const allowedDocumentTypes = new Set(["DRIVERS_LICENSE", "AUTHORITY_TO_OPERATE", "VEHICLE_REGISTRATION", "INSURANCE", "BUSINESS_REGISTRATION"]);
const platformRoles = new Set(["SUPER_ADMIN", "VERIFICATION_STAFF", "SUPPORT_STAFF"]);
const termsSettings = db.collection("platformSettings").doc("policyVersions");
const verificationSettings = db.collection("platformSettings").doc("verificationRequirements");

type AuthenticatedRequest = CallableRequest<unknown> & { auth: NonNullable<CallableRequest<unknown>["auth"]> };
type Identity = { uid: string; profile: DocumentData; token: DecodedIdToken };

function record(value: unknown): Record<string, unknown> {
  if (!value || typeof value !== "object" || Array.isArray(value)) {
    throw new HttpsError("invalid-argument", "Request data must be an object.");
  }
  return value as Record<string, unknown>;
}

function stringValue(value: unknown, field: string, max = 256, required = true): string {
  if (typeof value !== "string") {
    if (!required && value == null) return "";
    throw new HttpsError("invalid-argument", `${field} must be text.`);
  }
  const normalized = value.trim();
  if ((required && normalized.length === 0) || normalized.length > max) {
    throw new HttpsError("invalid-argument", `${field} is required and must be at most ${max} characters.`);
  }
  return normalized;
}

function requiredUid(request: CallableRequest<unknown>): string {
  if (!request.auth?.uid) throw new HttpsError("unauthenticated", "Sign in to continue.");
  return request.auth.uid;
}

function safeMessage(error: unknown): string {
  return error instanceof Error ? error.message.slice(0, 160) : "Unknown operation failure.";
}

function logOutcome(action: string, uid: string, outcome: "success" | "denied" | "error", targetId?: string): void {
  logger.info("treep.identity.operation", { action, uid, outcome, ...(targetId ? { targetId } : {}) });
}

async function requireActiveIdentity(request: CallableRequest<unknown>): Promise<Identity> {
  const uid = requiredUid(request);
  const profileSnapshot = await db.collection("users").doc(uid).get();
  if (!profileSnapshot.exists) throw new HttpsError("failed-precondition", "Complete profile initialization first.");
  const profile = profileSnapshot.data()!;
  if (profile.accountStatus !== "ACTIVE") throw new HttpsError("permission-denied", "This account is suspended or inactive.");
  return { uid, profile, token: request.auth!.token };
}

async function requirePlatformRole(
  request: CallableRequest<unknown>,
  permittedRoles: readonly string[],
): Promise<Identity & { role: string }> {
  const identity = await requireActiveIdentity(request);
  const role = identity.token.platformRole;
  const roleVersion = identity.token.roleVersion;
  if (typeof role !== "string" || !permittedRoles.includes(role) || !platformRoles.has(role)) {
    throw new HttpsError("permission-denied", "A platform role is required for this action.");
  }
  const [userRecord, profileSnapshot] = await Promise.all([
    auth.getUser(identity.uid),
    db.collection("users").doc(identity.uid).get(),
  ]);
  const latestRole = userRecord.customClaims?.platformRole;
  const latestRoleVersion = userRecord.customClaims?.roleVersion;
  if (
    latestRole !== role ||
    latestRoleVersion !== roleVersion ||
    profileSnapshot.get("platformRole") !== role ||
    profileSnapshot.get("platformRoleVersion") !== roleVersion
  ) {
    throw new HttpsError("permission-denied", "Platform permissions changed. Refresh your sign-in and try again.");
  }
  return { ...identity, role };
}

function validateId(value: unknown, field: string): string {
  const id = stringValue(value, field, 80);
  if (!/^[A-Za-z0-9_-]{6,80}$/.test(id)) throw new HttpsError("invalid-argument", `${field} has an invalid format.`);
  return id;
}

function requestRef(requestId: string) {
  return db.collection("verificationRequests").doc(requestId);
}

function appendAudit(
  transaction: Transaction,
  input: { actorUid: string; actorRole: string; action: string; targetType: string; targetId: string; reason?: string; operatorId?: string },
): void {
  const auditRef = db.collection("auditLogs").doc();
  transaction.create(auditRef, {
    ...input,
    eventAt: FieldValue.serverTimestamp(),
    source: "PHASE2_IDENTITY",
  });
}

function appendVerificationEvent(
  transaction: Transaction,
  requestId: string,
  input: { applicantUid: string; actorUid: string; action: string; fromStatus?: string; toStatus?: string; reason?: string; revision: number },
): void {
  const eventRef = db.collection("verificationEvents").doc();
  transaction.create(eventRef, {
    requestId,
    ...input,
    createdAt: FieldValue.serverTimestamp(),
  });
}

async function consumeRateLimit(uid: string, operation: string, limit: number, windowMs = 60_000): Promise<void> {
  const key = createHash("sha256").update(`${uid}:${operation}`).digest("hex");
  const ref = db.collection("_rateLimits").doc(key);
  const now = Date.now();
  await db.runTransaction(async (transaction) => {
    const snapshot = await transaction.get(ref);
    const startedAt = snapshot.get("windowStartedAtMs") as number | undefined;
    const currentCount = startedAt !== undefined && now - startedAt < windowMs ? Number(snapshot.get("count") ?? 0) : 0;
    if (currentCount >= limit) throw new HttpsError("resource-exhausted", "Too many requests. Try again later.");
    transaction.set(ref, {
      operation,
      windowStartedAtMs: currentCount === 0 ? now : startedAt,
      count: currentCount + 1,
      expiresAt: Timestamp.fromMillis(now + windowMs),
    });
  });
}

async function readPolicyVersions(): Promise<{ termsVersion: string; privacyVersion: string }> {
  const snapshot = await termsSettings.get();
  const data = snapshot.data();
  if (!data || typeof data.termsVersion !== "string" || typeof data.privacyVersion !== "string") {
    throw new HttpsError("failed-precondition", "Terms and privacy versions are not configured for this environment.");
  }
  return { termsVersion: data.termsVersion, privacyVersion: data.privacyVersion };
}

function validateLocale(value: unknown): "en" | "fil" {
  if (value !== "en" && value !== "fil") throw new HttpsError("invalid-argument", "Choose English or Filipino.");
  return value;
}

function validatePartnerType(value: unknown): "INDEPENDENT_DRIVER" | "FLEET_OPERATOR" {
  if (value !== "INDEPENDENT_DRIVER" && value !== "FLEET_OPERATOR") {
    throw new HttpsError("invalid-argument", "Choose independent driver or fleet operator. Assigned drivers must use an invitation.");
  }
  return value;
}

function hashIdempotency(uid: string, operation: string, key: string): string {
  return createHash("sha256").update(`${uid}:${operation}:${key}`).digest("hex");
}

function verifyFileSignature(mimeType: string, bytes: Buffer): boolean {
  if (mimeType === "application/pdf") {
    return bytes.length >= 10 && bytes.subarray(0, 5).toString("ascii") === "%PDF-" &&
      bytes.subarray(Math.max(0, bytes.length - 1024)).includes(Buffer.from("%%EOF"));
  }
  if (mimeType === "image/jpeg") {
    return bytes.length >= 4 && bytes[0] === 0xff && bytes[1] === 0xd8 && bytes[2] === 0xff &&
      bytes[bytes.length - 2] === 0xff && bytes[bytes.length - 1] === 0xd9;
  }
  if (mimeType === "image/png") {
    return bytes.length >= 16 && bytes.subarray(0, 8).equals(Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]));
  }
  return false;
}

function isProfileComplete(data: DocumentData, termsVersion: string, privacyVersion: string): boolean {
  return typeof data.displayName === "string" && data.displayName.trim().length > 0 &&
    data.acceptedTermsVersion === termsVersion && data.acceptedPrivacyVersion === privacyVersion;
}

export const ensureUserProfile = onCall(callableOptions, async (request) => {
  const uid = requiredUid(request);
  try {
    await consumeRateLimit(uid, "ensureUserProfile", 30);
    const user = await auth.getUser(uid);
    const policyVersions = await readPolicyVersions();
    const ref = db.collection("users").doc(uid);
    const publicProfileRef = db.collection("publicProfiles").doc(uid);
    await db.runTransaction(async (transaction) => {
      const existing = await transaction.get(ref);
      const providerIds = user.providerData.map((provider) => provider.providerId);
      const profile = {
        uid,
        email: user.email ?? null,
        emailVerified: user.emailVerified,
        phoneNumber: user.phoneNumber ?? null,
        phoneVerified: user.phoneNumber !== null,
        providerIds,
        accountStatus: existing.get("accountStatus") ?? "ACTIVE",
        displayName: existing.get("displayName") ?? user.displayName ?? "",
        preferredLanguage: existing.get("preferredLanguage") ?? "en",
        profileCompleted: false,
        acceptedTermsVersion: existing.get("acceptedTermsVersion") ?? null,
        acceptedPrivacyVersion: existing.get("acceptedPrivacyVersion") ?? null,
        platformRole: existing.get("platformRole") ?? null,
        platformRoleVersion: existing.get("platformRoleVersion") ?? 0,
        notificationPreferences: existing.get("notificationPreferences") ?? {
          bookingUpdates: true,
          partnerUpdates: true,
          productNews: false,
        },
        createdAt: existing.get("createdAt") ?? FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
        lastLoginAt: FieldValue.serverTimestamp(),
      };
      const value = {
        ...profile,
        profileCompleted: isProfileComplete(profile as DocumentData, policyVersions.termsVersion, policyVersions.privacyVersion),
      };
      transaction.set(ref, value, { merge: true });
      transaction.set(publicProfileRef, {
        uid,
        displayName: value.displayName,
        profileCompleted: value.profileCompleted,
        updatedAt: FieldValue.serverTimestamp(),
      }, { merge: true });
    });
    logOutcome("ensureUserProfile", uid, "success");
    return { uid, initialized: true };
  } catch (error) {
    logOutcome("ensureUserProfile", uid, "error");
    if (error instanceof HttpsError) throw error;
    throw new HttpsError("internal", "Unable to initialize the profile.");
  }
});

export const updateUserProfile = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  await consumeRateLimit(identity.uid, "updateUserProfile", 20);
  const data = record(request.data);
  const displayName = stringValue(data.displayName, "displayName", 100);
  const preferredLanguage = validateLocale(data.preferredLanguage);
  const versions = await readPolicyVersions();
  const profileRef = db.collection("users").doc(identity.uid);
  const publicProfileRef = db.collection("publicProfiles").doc(identity.uid);
  let completed = false;
  await db.runTransaction(async (transaction) => {
    const profile = await transaction.get(profileRef);
    const next = { ...profile.data(), displayName, preferredLanguage };
    const profileCompleted = isProfileComplete(next, versions.termsVersion, versions.privacyVersion);
    completed = profileCompleted;
    transaction.update(profileRef, {
      displayName,
      preferredLanguage,
      profileCompleted,
      updatedAt: FieldValue.serverTimestamp(),
    });
    transaction.set(publicProfileRef, {
      uid: identity.uid,
      displayName,
      profileCompleted,
      updatedAt: FieldValue.serverTimestamp(),
    }, { merge: true });
  });
  logOutcome("updateUserProfile", identity.uid, "success");
  return { profileCompleted: completed };
});

export const getPolicyDocuments = onCall(callableOptions, async (request) => {
  await requireActiveIdentity(request);
  const snapshot = await termsSettings.get();
  const policy = snapshot.data();
  if (!policy || typeof policy.termsVersion !== "string" || typeof policy.privacyVersion !== "string") {
    throw new HttpsError("failed-precondition", "Terms and privacy notices are not configured for this environment.");
  }
  if (!isEmulator && policy.policyState !== "APPROVED_FOR_ENVIRONMENT") {
    throw new HttpsError("failed-precondition", "Current legal notices are not approved for this environment.");
  }
  return {
    termsVersion: policy.termsVersion,
    privacyVersion: policy.privacyVersion,
    termsTitle: policy.termsTitle ?? "Terms of use",
    termsText: policy.termsText ?? "",
    privacyTitle: policy.privacyTitle ?? "Privacy notice",
    privacyText: policy.privacyText ?? "",
    policyState: policy.policyState ?? "UNREVIEWED",
  };
});

export const recordUserConsent = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  await consumeRateLimit(identity.uid, "recordUserConsent", 10);
  const data = record(request.data);
  const termsVersion = stringValue(data.termsVersion, "termsVersion", 64);
  const privacyVersion = stringValue(data.privacyVersion, "privacyVersion", 64);
  const activeVersions = await readPolicyVersions();
  if (termsVersion !== activeVersions.termsVersion || privacyVersion !== activeVersions.privacyVersion) {
    throw new HttpsError("failed-precondition", "Review the current terms and privacy notice before accepting.");
  }
  const userRef = db.collection("users").doc(identity.uid);
  await db.runTransaction(async (transaction) => {
    const user = await transaction.get(userRef);
    if (!user.exists) throw new HttpsError("failed-precondition", "Complete profile initialization first.");
    const termsRef = db.collection("consentRecords").doc(`${identity.uid}_TERMS_${termsVersion}`);
    const privacyRef = db.collection("consentRecords").doc(`${identity.uid}_PRIVACY_${privacyVersion}`);
    transaction.set(termsRef, {
      uid: identity.uid,
      consentType: "TERMS",
      version: termsVersion,
      acceptedAt: FieldValue.serverTimestamp(),
      source: "ANDROID_OR_WEB",
    }, { merge: true });
    transaction.set(privacyRef, {
      uid: identity.uid,
      consentType: "PRIVACY",
      version: privacyVersion,
      acceptedAt: FieldValue.serverTimestamp(),
      source: "ANDROID_OR_WEB",
    }, { merge: true });
    const next = { ...user.data(), acceptedTermsVersion: termsVersion, acceptedPrivacyVersion: privacyVersion };
    transaction.update(userRef, {
      acceptedTermsVersion: termsVersion,
      acceptedPrivacyVersion: privacyVersion,
      profileCompleted: isProfileComplete(next, activeVersions.termsVersion, activeVersions.privacyVersion),
      updatedAt: FieldValue.serverTimestamp(),
    });
  });
  logOutcome("recordUserConsent", identity.uid, "success");
  return { accepted: true, termsVersion, privacyVersion };
});

export const updateNotificationPreferences = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  await consumeRateLimit(identity.uid, "updateNotificationPreferences", 30);
  const data = record(request.data);
  const allowed = ["bookingUpdates", "partnerUpdates", "productNews"] as const;
  const preferences: Record<string, boolean> = {};
  for (const key of allowed) {
    if (typeof data[key] !== "boolean") throw new HttpsError("invalid-argument", `${key} must be a boolean.`);
    preferences[key] = data[key] as boolean;
  }
  await db.collection("users").doc(identity.uid).update({
    notificationPreferences: preferences,
    updatedAt: FieldValue.serverTimestamp(),
  });
  logOutcome("updateNotificationPreferences", identity.uid, "success");
  return { updated: true };
});

export const requestAccountDeletion = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  await consumeRateLimit(identity.uid, "requestAccountDeletion", 3);
  const data = record(request.data);
  if (data.confirmed !== true) throw new HttpsError("invalid-argument", "Confirm the account deletion request.");
  const authTime = Number(identity.token.auth_time ?? 0);
  if (!authTime || Math.floor(Date.now() / 1000) - authTime > 600) {
    throw new HttpsError("failed-precondition", "RECENT_LOGIN_REQUIRED: Sign in again before requesting account deletion.");
  }
  const ref = db.collection("accountDeletionRequests").doc(identity.uid);
  await db.runTransaction(async (transaction) => {
    const existing = await transaction.get(ref);
    if (!existing.exists) {
      transaction.create(ref, {
        uid: identity.uid,
        status: "REQUESTED",
        requestedAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
      });
      appendAudit(transaction, {
        actorUid: identity.uid,
        actorRole: "ACCOUNT_OWNER",
        action: "ACCOUNT_DELETION_REQUESTED",
        targetType: "accountDeletionRequest",
        targetId: identity.uid,
      });
    }
  });
  logOutcome("requestAccountDeletion", identity.uid, "success");
  return { requestId: identity.uid, status: "REQUESTED" };
});

export const getVerificationRequirements = onCall(callableOptions, async (request) => {
  await requireActiveIdentity(request);
  const snapshot = await verificationSettings.get();
  const settings = snapshot.data();
  if (!settings) throw new HttpsError("failed-precondition", "Verification requirements are not configured for this environment.");
  if (!isEmulator && settings.policyState !== "APPROVED_FOR_ENVIRONMENT") {
    throw new HttpsError("failed-precondition", "Verification requirements require owner and regulatory approval before use outside emulators.");
  }
  return {
    version: settings.version,
    policyState: settings.policyState,
    partnerTypes: settings.partnerTypes,
    documentSizeLimitBytes: MAX_DOCUMENT_BYTES,
    allowedContentTypes: ["image/jpeg", "image/png", "application/pdf"],
  };
});

export const createVerificationDraft = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  const data = record(request.data);
  const partnerType = validatePartnerType(data.partnerType);
  const idempotencyKey = stringValue(data.idempotencyKey, "idempotencyKey", 120);
  const user = await auth.getUser(identity.uid);
  const activePolicy = await readPolicyVersions();
  if (
    !identity.profile.profileCompleted ||
    identity.profile.acceptedTermsVersion !== activePolicy.termsVersion ||
    identity.profile.acceptedPrivacyVersion !== activePolicy.privacyVersion
  ) throw new HttpsError("failed-precondition", "Complete your profile and accept the current policies before partner onboarding.");
  if (!user.phoneNumber) throw new HttpsError("failed-precondition", "Verify a phone number before partner onboarding.");
  await consumeRateLimit(identity.uid, "createVerificationDraft", 5, 60_000);

  const idempotencyRef = db.collection("_idempotency").doc(hashIdempotency(identity.uid, "createVerificationDraft", idempotencyKey));
  const applicantRef = db.collection("verificationApplicants").doc(identity.uid);
  const operatorRef = db.collection("operators").doc();
  const newRequestRef = db.collection("verificationRequests").doc();
  const settings = (await verificationSettings.get()).data();
  if (!settings) throw new HttpsError("failed-precondition", "Verification requirements are not configured for this environment.");
  if (!isEmulator && settings.policyState !== "APPROVED_FOR_ENVIRONMENT") {
    throw new HttpsError("failed-precondition", "Verification requirements require owner approval before use outside emulators.");
  }
  const partnerPolicy = (settings.partnerTypes as Record<string, { requiredDocuments?: unknown }> | undefined)?.[partnerType];
  if (!partnerPolicy) throw new HttpsError("failed-precondition", "This partner type is not enabled for onboarding.");

  let createdRequestId = newRequestRef.id;
  await db.runTransaction(async (transaction) => {
    const [idempotency, applicantIndex] = await Promise.all([
      transaction.get(idempotencyRef),
      transaction.get(applicantRef),
    ]);
    if (idempotency.exists && typeof idempotency.get("requestId") === "string") {
      createdRequestId = idempotency.get("requestId") as string;
      return;
    }
    const existingId = applicantIndex.get("requestId") as string | undefined;
    if (existingId) {
      const existingRef = requestRef(existingId);
      const existing = await transaction.get(existingRef);
      const status = existing.get("status") as VerificationStatus | undefined;
      if (existing.exists && status && ["DRAFT", "SUBMITTED", "UNDER_REVIEW", "ADDITIONAL_INFORMATION_REQUIRED", "APPROVED", "SUSPENDED"].includes(status)) {
        createdRequestId = existingId;
        transaction.create(idempotencyRef, { uid: identity.uid, operation: "createVerificationDraft", requestId: existingId, createdAt: FieldValue.serverTimestamp() });
        return;
      }
    }

    const now = FieldValue.serverTimestamp();
    transaction.create(operatorRef, {
      operatorId: operatorRef.id,
      ownerUid: identity.uid,
      partnerType,
      status: "DRAFT",
      verificationStatus: "DRAFT",
      createdAt: now,
      updatedAt: now,
    });
    transaction.create(newRequestRef, {
      requestId: newRequestRef.id,
      applicantUid: identity.uid,
      applicantName: identity.profile.displayName ?? user.displayName ?? "",
      applicantNameSearch: String(identity.profile.displayName ?? user.displayName ?? "").toLocaleLowerCase("en"),
      applicantEmail: user.email ?? null,
      applicantPhone: user.phoneNumber,
      operatorId: operatorRef.id,
      partnerType,
      status: "DRAFT",
      revision: 1,
      requirementsVersion: settings.version,
      requiredDocuments: partnerPolicy.requiredDocuments ?? [],
      onboardingData: {},
      assignedReviewerUid: null,
      decisionReason: null,
      additionalInformation: null,
      createdAt: now,
      updatedAt: now,
      submittedAt: null,
      documentCount: 0,
    });
    transaction.set(applicantRef, { uid: identity.uid, requestId: newRequestRef.id, updatedAt: now });
    transaction.create(idempotencyRef, { uid: identity.uid, operation: "createVerificationDraft", requestId: newRequestRef.id, createdAt: now });
    appendVerificationEvent(transaction, newRequestRef.id, {
      applicantUid: identity.uid,
      actorUid: identity.uid,
      action: "DRAFT_CREATED",
      toStatus: "DRAFT",
      revision: 1,
    });
  });
  logOutcome("createVerificationDraft", identity.uid, "success", createdRequestId);
  return { requestId: createdRequestId, status: "DRAFT" };
});

export const getMyVerificationRequest = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  await consumeRateLimit(identity.uid, "getMyVerificationRequest", 120);
  const applicant = await db.collection("verificationApplicants").doc(identity.uid).get();
  const requestId = applicant.get("requestId");
  if (typeof requestId !== "string") return { request: null, documents: [] };
  const snapshot = await requestRef(requestId).get();
  if (!snapshot.exists || snapshot.get("applicantUid") !== identity.uid) {
    throw new HttpsError("data-loss", "The verification request is unavailable. Contact Treep support.");
  }
  const documents = await db.collection("verificationDocuments").where("requestId", "==", requestId)
    .orderBy("createdAt", "asc").get();
  return {
    request: {
      requestId,
      operatorId: snapshot.get("operatorId"),
      partnerType: snapshot.get("partnerType"),
      status: snapshot.get("status"),
      revision: snapshot.get("revision"),
      requirementsVersion: snapshot.get("requirementsVersion"),
      requiredDocuments: snapshot.get("requiredDocuments"),
      onboardingData: snapshot.get("onboardingData"),
      decisionReason: snapshot.get("decisionReason"),
      additionalInformation: snapshot.get("additionalInformation"),
      updatedAt: snapshot.get("updatedAt")?.toMillis?.() ?? null,
      submittedAt: snapshot.get("submittedAt")?.toMillis?.() ?? null,
    },
    documents: documents.docs.map((document) => ({
      documentId: document.id,
      category: document.get("category"),
      revision: document.get("revision"),
      status: document.get("status"),
      contentType: document.get("contentType"),
      sizeBytes: document.get("sizeBytes"),
      malwareScanStatus: document.get("malwareScanStatus"),
      createdAt: document.get("createdAt")?.toMillis?.() ?? null,
    })),
  };
});

export const updateVerificationDraft = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  await consumeRateLimit(identity.uid, "updateVerificationDraft", 30);
  const data = record(request.data);
  const requestId = validateId(data.requestId, "requestId");
  const onboarding = record(data.onboarding);
  const verifiedUser = await auth.getUser(identity.uid);
  if (onboarding.phoneNumber != null && onboarding.phoneNumber !== verifiedUser.phoneNumber) {
    throw new HttpsError("permission-denied", "Use the verified phone number on your Treep account.");
  }
  if (onboarding.email != null && typeof onboarding.email === "string" && verifiedUser.email && onboarding.email.toLocaleLowerCase("en") !== verifiedUser.email.toLocaleLowerCase("en")) {
    throw new HttpsError("permission-denied", "Use the email address on your Treep account.");
  }
  const allowedFields = new Set([
    "legalName", "email", "phoneNumber", "addressLine", "barangay", "cityOrMunicipality", "province", "postalCode",
    "operatorName", "operatorContactName", "operatorContactEmail", "operatorContactPhone", "operatingAddress",
    "registrationType", "registrationReference", "declarationAccepted",
  ]);
  for (const key of Object.keys(onboarding)) {
    if (!allowedFields.has(key)) throw new HttpsError("invalid-argument", `The onboarding field ${key} is not supported.`);
  }
  const sanitized: Record<string, unknown> = {};
  for (const [key, value] of Object.entries(onboarding)) {
    if (typeof value === "string") sanitized[key] = stringValue(value, key, 240, false);
    else if (key === "declarationAccepted" && typeof value === "boolean") sanitized[key] = value;
    else throw new HttpsError("invalid-argument", `The onboarding field ${key} has an invalid value.`);
  }
  const ref = requestRef(requestId);
  let revision = 1;
  await db.runTransaction(async (transaction) => {
    const snapshot = await transaction.get(ref);
    if (!snapshot.exists || snapshot.get("applicantUid") !== identity.uid) throw new HttpsError("permission-denied", "This verification request does not belong to your account.");
    const status = snapshot.get("status") as VerificationStatus;
    const startResubmission = data.startResubmission === true;
    const canStartRevision = ["ADDITIONAL_INFORMATION_REQUIRED", "REJECTED", "EXPIRED"].includes(status);
    if (!["DRAFT", "ADDITIONAL_INFORMATION_REQUIRED"].includes(status) && !(startResubmission && canStartRevision)) {
      throw new HttpsError("failed-precondition", "Only a draft or an application requesting more information can be edited.");
    }
    const reopening = status === "REJECTED" || status === "EXPIRED" || (status === "ADDITIONAL_INFORMATION_REQUIRED" && startResubmission);
    if (reopening) assertVerificationTransition(status, "DRAFT");
    const nextRevision = Number(snapshot.get("revision") ?? 1) + (reopening ? 1 : 0);
    revision = nextRevision;
    const oldData = (snapshot.get("onboardingData") ?? {}) as Record<string, unknown>;
    const nextData = { ...oldData, ...sanitized };
    const partnerType = snapshot.get("partnerType");
    const operatorRef = db.collection("operators").doc(snapshot.get("operatorId") as string);
    transaction.update(ref, {
      ...(reopening ? {
        status: "DRAFT",
        revision: nextRevision,
        assignedReviewerUid: null,
        decisionReason: null,
        additionalInformation: null,
      } : {}),
      onboardingData: nextData,
      applicantName: nextData.legalName ?? snapshot.get("applicantName"),
      applicantNameSearch: String(nextData.legalName ?? snapshot.get("applicantName") ?? "").toLocaleLowerCase("en"),
      updatedAt: FieldValue.serverTimestamp(),
    });
    transaction.update(operatorRef, {
      ...(reopening ? { status: "DRAFT", verificationStatus: "DRAFT" } : {}),
      onboardingData: nextData,
      displayName: partnerType === "FLEET_OPERATOR" ? nextData.operatorName ?? null : nextData.legalName ?? null,
      updatedAt: FieldValue.serverTimestamp(),
    });
    appendVerificationEvent(transaction, requestId, {
      applicantUid: identity.uid,
      actorUid: identity.uid,
      action: reopening ? "RESUBMISSION_DRAFT_CREATED" : "DRAFT_UPDATED",
      fromStatus: status,
      toStatus: reopening ? "DRAFT" : status,
      revision: nextRevision,
    });
  });
  logOutcome("updateVerificationDraft", identity.uid, "success", requestId);
  return { requestId, revision, saved: true };
});

export const registerVerificationDocument = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  const data = record(request.data);
  const requestId = validateId(data.requestId, "requestId");
  const documentId = validateId(data.documentId, "documentId");
  const fileId = validateId(data.fileId, "fileId");
  const category = stringValue(data.category, "category", 64);
  if (!allowedDocumentTypes.has(category)) throw new HttpsError("invalid-argument", "That document category is not supported.");
  await consumeRateLimit(identity.uid, "registerVerificationDocument", 20);

  const ref = requestRef(requestId);
  const requestSnapshot = await ref.get();
  if (!requestSnapshot.exists || requestSnapshot.get("applicantUid") !== identity.uid) throw new HttpsError("permission-denied", "This verification request does not belong to your account.");
  if (!["DRAFT", "ADDITIONAL_INFORMATION_REQUIRED"].includes(String(requestSnapshot.get("status")))) {
    throw new HttpsError("failed-precondition", "Documents can only be added to an editable application.");
  }
  const revision = Number(requestSnapshot.get("revision") ?? 1);
  const requiredDocuments = requestSnapshot.get("requiredDocuments");
  if (!Array.isArray(requiredDocuments) || !requiredDocuments.includes(category)) {
    throw new HttpsError("invalid-argument", "This document category is not part of the current application checklist.");
  }
  const storagePath = `verification/${identity.uid}/${requestId}/${documentId}/${fileId}`;
  const file = storage.bucket().file(storagePath);
  const [exists] = await file.exists();
  if (!exists) throw new HttpsError("failed-precondition", "The uploaded document could not be found. Retry the upload.");
  const [metadata] = await file.getMetadata();
  const mimeType = metadata.contentType ?? "";
  const sizeBytes = Number(metadata.size ?? 0);
  if (!new Set(["image/jpeg", "image/png", "application/pdf"]).has(mimeType)) {
    throw new HttpsError("invalid-argument", "Upload a JPEG, PNG, or PDF document.");
  }
  if (sizeBytes <= 0 || sizeBytes > MAX_DOCUMENT_BYTES) throw new HttpsError("invalid-argument", "The document must be 10 MB or smaller.");
  const [bytes] = await file.download();
  if (!verifyFileSignature(mimeType, bytes)) throw new HttpsError("invalid-argument", "The file contents do not match the declared document type.");
  const fileHash = createHash("sha256").update(bytes).digest("hex");
  const documentRef = db.collection("verificationDocuments").doc(documentId);
  await db.runTransaction(async (transaction) => {
    const [requestInTransaction, existingDocument, previousDocuments] = await Promise.all([
      transaction.get(ref),
      transaction.get(documentRef),
      transaction.get(db.collection("verificationDocuments")
        .where("requestId", "==", requestId)
        .where("revision", "==", revision)
        .where("category", "==", category)
        .where("status", "==", "QUARANTINED")),
    ]);
    if (requestInTransaction.get("applicantUid") !== identity.uid || !["DRAFT", "ADDITIONAL_INFORMATION_REQUIRED"].includes(String(requestInTransaction.get("status")))) {
      throw new HttpsError("failed-precondition", "The application is no longer editable.");
    }
    if (existingDocument.exists) {
      if (existingDocument.get("fileHash") === fileHash && existingDocument.get("requestId") === requestId) return;
      throw new HttpsError("already-exists", "This document identifier has already been used.");
    }
    for (const previous of previousDocuments.docs) {
      transaction.update(previous.ref, { status: "REPLACED", replacedAt: FieldValue.serverTimestamp() });
    }
    transaction.create(documentRef, {
      documentId,
      requestId,
      applicantUid: identity.uid,
      operatorId: requestInTransaction.get("operatorId"),
      revision,
      category,
      storagePath,
      contentType: mimeType,
      sizeBytes,
      fileHash,
      status: "QUARANTINED",
      serverValidationStatus: "VALIDATED_SIGNATURE_AND_SIZE",
      malwareScanStatus: "NOT_SCANNED",
      createdAt: FieldValue.serverTimestamp(),
    });
    transaction.update(ref, { documentCount: FieldValue.increment(1), updatedAt: FieldValue.serverTimestamp() });
    appendVerificationEvent(transaction, requestId, {
      applicantUid: identity.uid,
      actorUid: identity.uid,
      action: "DOCUMENT_REGISTERED",
      revision,
    });
  });
  logOutcome("registerVerificationDocument", identity.uid, "success", requestId);
  return { documentId, status: "QUARANTINED", malwareScanStatus: "NOT_SCANNED" };
});

export const submitVerification = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  await consumeRateLimit(identity.uid, "submitVerification", 5);
  const data = record(request.data);
  const requestId = validateId(data.requestId, "requestId");
  if (data.declarationAccepted !== true) throw new HttpsError("invalid-argument", "Confirm the declarations before submitting.");
  const settingsSnapshot = await verificationSettings.get();
  const settings = settingsSnapshot.data();
  if (!settings) throw new HttpsError("failed-precondition", "Verification requirements are not configured.");
  if (!isEmulator && settings.policyState !== "APPROVED_FOR_ENVIRONMENT") {
    throw new HttpsError("failed-precondition", "Verification requirements require owner approval before use outside emulators.");
  }
  const ref = requestRef(requestId);
  const authUser = await auth.getUser(identity.uid);
  let submittedStatus: VerificationStatus = "SUBMITTED";
  await db.runTransaction(async (transaction) => {
    const requestSnapshot = await transaction.get(ref);
    if (!requestSnapshot.exists || requestSnapshot.get("applicantUid") !== identity.uid) throw new HttpsError("permission-denied", "This verification request does not belong to your account.");
    const status = requestSnapshot.get("status") as VerificationStatus;
    if (status === "SUBMITTED" || status === "UNDER_REVIEW") {
      submittedStatus = status;
      return;
    }
    if (status !== "DRAFT" && status !== "ADDITIONAL_INFORMATION_REQUIRED") {
      throw new HttpsError("failed-precondition", "This application cannot be submitted from its current status.");
    }
    const onboarding = (requestSnapshot.get("onboardingData") ?? {}) as Record<string, unknown>;
    const requiredFields = ["legalName", "phoneNumber", "addressLine", "barangay", "cityOrMunicipality", "province"];
    if (requestSnapshot.get("partnerType") === "FLEET_OPERATOR") requiredFields.push("operatorName", "operatorContactName", "operatingAddress");
    if (requiredFields.some((field) => typeof onboarding[field] !== "string" || !(onboarding[field] as string).trim())) {
      throw new HttpsError("failed-precondition", "Complete the required onboarding information before submission.");
    }
    if (onboarding.declarationAccepted !== true) throw new HttpsError("failed-precondition", "Review and accept the declarations before submission.");
    if (!authUser.phoneNumber || onboarding.phoneNumber !== authUser.phoneNumber) {
      throw new HttpsError("failed-precondition", "The onboarding phone number must match your verified Treep phone number.");
    }

    const revision = Number(requestSnapshot.get("revision") ?? 1);
    const documentsQuery = db.collection("verificationDocuments")
      .where("requestId", "==", requestId)
      .where("revision", "==", revision)
      .where("status", "==", "QUARANTINED");
    const documents = await transaction.get(documentsQuery);
    const partnerType = String(requestSnapshot.get("partnerType"));
    const policy = (settings.partnerTypes as Record<string, { requiredDocuments?: unknown }>)[partnerType];
    const requiredCategories = Array.isArray(policy?.requiredDocuments) ? policy.requiredDocuments.map(String) : [];
    const uploadedCategories = new Set(documents.docs.map((document) => String(document.get("category"))));
    const missing = requiredCategories.filter((category) => !uploadedCategories.has(category));
    if (missing.length > 0) throw new HttpsError("failed-precondition", "Upload each document required by the current onboarding checklist.");

    assertVerificationTransition(status, "SUBMITTED");
    const operatorRef = db.collection("operators").doc(requestSnapshot.get("operatorId") as string);
    transaction.update(ref, {
      status: "SUBMITTED",
      assignedReviewerUid: null,
      submittedAt: FieldValue.serverTimestamp(),
      decisionReason: null,
      additionalInformation: null,
      onboardingData: { ...onboarding, declarationAcceptedAt: FieldValue.serverTimestamp() },
      updatedAt: FieldValue.serverTimestamp(),
    });
    transaction.update(operatorRef, { status: "SUBMITTED", verificationStatus: "SUBMITTED", updatedAt: FieldValue.serverTimestamp() });
    appendVerificationEvent(transaction, requestId, {
      applicantUid: identity.uid,
      actorUid: identity.uid,
      action: "APPLICATION_SUBMITTED",
      fromStatus: status,
      toStatus: "SUBMITTED",
      revision,
    });
    appendAudit(transaction, {
      actorUid: identity.uid,
      actorRole: "PARTNER_APPLICANT",
      action: "VERIFICATION_SUBMITTED",
      targetType: "verificationRequest",
      targetId: requestId,
    });
  });
  logOutcome("submitVerification", identity.uid, "success", requestId);
  return { requestId, status: submittedStatus };
});

export const startVerificationReview = onCall(callableOptions, async (request) => {
  const reviewer = await requirePlatformRole(request, ["SUPER_ADMIN", "VERIFICATION_STAFF"]);
  await consumeRateLimit(reviewer.uid, "startVerificationReview", 60);
  const requestId = validateId(record(request.data).requestId, "requestId");
  const ref = requestRef(requestId);
  let status: VerificationStatus = "UNDER_REVIEW";
  await db.runTransaction(async (transaction) => {
    const snapshot = await transaction.get(ref);
    if (!snapshot.exists) throw new HttpsError("not-found", "Verification request not found.");
    const fromStatus = snapshot.get("status") as VerificationStatus;
    const assignedReviewerUid = snapshot.get("assignedReviewerUid") as string | null;
    if (fromStatus === "UNDER_REVIEW" && assignedReviewerUid === reviewer.uid) return;
    if (assignedReviewerUid && assignedReviewerUid !== reviewer.uid) throw new HttpsError("permission-denied", "This request is assigned to another reviewer.");
    assertVerificationTransition(fromStatus, "UNDER_REVIEW");
    transaction.update(ref, {
      status: "UNDER_REVIEW",
      assignedReviewerUid: reviewer.uid,
      reviewStartedAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    });
    transaction.update(db.collection("operators").doc(snapshot.get("operatorId") as string), {
      verificationStatus: "UNDER_REVIEW",
      updatedAt: FieldValue.serverTimestamp(),
    });
    appendVerificationEvent(transaction, requestId, {
      applicantUid: snapshot.get("applicantUid") as string,
      actorUid: reviewer.uid,
      action: "REVIEW_STARTED",
      fromStatus,
      toStatus: "UNDER_REVIEW",
      revision: Number(snapshot.get("revision") ?? 1),
    });
    appendAudit(transaction, {
      actorUid: reviewer.uid,
      actorRole: reviewer.role,
      action: "VERIFICATION_REVIEW_STARTED",
      targetType: "verificationRequest",
      targetId: requestId,
    });
  });
  logOutcome("startVerificationReview", reviewer.uid, "success", requestId);
  return { requestId, status };
});

async function reviewDecision(
  request: CallableRequest<unknown>,
  toStatus: VerificationStatus,
  reasonField: "reason" | "additionalInformation",
): Promise<{ requestId: string; status: VerificationStatus }> {
  const reviewer = await requirePlatformRole(request, ["SUPER_ADMIN", "VERIFICATION_STAFF"]);
  await consumeRateLimit(reviewer.uid, `review:${toStatus}`, 60);
  const data = record(request.data);
  const requestId = validateId(data.requestId, "requestId");
  const reason = stringValue(data[reasonField], reasonField, 1000);
  const ref = requestRef(requestId);
  await db.runTransaction(async (transaction) => {
    const snapshot = await transaction.get(ref);
    if (!snapshot.exists) throw new HttpsError("not-found", "Verification request not found.");
    if (snapshot.get("assignedReviewerUid") !== reviewer.uid && reviewer.role !== "SUPER_ADMIN") {
      throw new HttpsError("permission-denied", "This request is not assigned to your review queue.");
    }
    const fromStatus = snapshot.get("status") as VerificationStatus;
    assertVerificationTransition(fromStatus, toStatus);
    const operatorId = snapshot.get("operatorId") as string;
    const operatorRef = db.collection("operators").doc(operatorId);
    transaction.update(ref, {
      status: toStatus,
      ...(toStatus === "ADDITIONAL_INFORMATION_REQUIRED" ? { additionalInformation: reason } : { decisionReason: reason }),
      decisionByUid: reviewer.uid,
      decisionAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    });
    if (toStatus === "APPROVED") {
      transaction.update(operatorRef, {
        status: "ACTIVE",
        verificationStatus: "APPROVED",
        approvedAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
      });
      const membershipRef = db.collection("operatorMembers").doc(`${operatorId}_${snapshot.get("applicantUid")}`);
      transaction.set(membershipRef, {
        membershipId: membershipRef.id,
        operatorId,
        uid: snapshot.get("applicantUid"),
        role: snapshot.get("partnerType") === "INDEPENDENT_DRIVER" ? "INDEPENDENT_DRIVER" : "OPERATOR_OWNER",
        scopes: ["profile:view"],
        status: "ACTIVE",
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
      }, { merge: true });
    } else if (toStatus === "REJECTED") {
      transaction.update(operatorRef, { status: "REJECTED", verificationStatus: "REJECTED", updatedAt: FieldValue.serverTimestamp() });
    } else if (toStatus === "ADDITIONAL_INFORMATION_REQUIRED") {
      transaction.update(operatorRef, { status: "ADDITIONAL_INFORMATION_REQUIRED", verificationStatus: "ADDITIONAL_INFORMATION_REQUIRED", updatedAt: FieldValue.serverTimestamp() });
    }
    appendVerificationEvent(transaction, requestId, {
      applicantUid: snapshot.get("applicantUid") as string,
      actorUid: reviewer.uid,
      action: toStatus,
      fromStatus,
      toStatus,
      reason,
      revision: Number(snapshot.get("revision") ?? 1),
    });
    appendAudit(transaction, {
      actorUid: reviewer.uid,
      actorRole: reviewer.role,
      action: `VERIFICATION_${toStatus}`,
      targetType: "verificationRequest",
      targetId: requestId,
      reason,
    });
  });
  logOutcome(`verification:${toStatus}`, reviewer.uid, "success", requestId);
  return { requestId, status: toStatus };
}

export const requestAdditionalInformation = onCall(callableOptions, async (request) =>
  reviewDecision(request, "ADDITIONAL_INFORMATION_REQUIRED", "additionalInformation"));

export const approveVerification = onCall(callableOptions, async (request) =>
  reviewDecision(request, "APPROVED", "reason"));

export const rejectVerification = onCall(callableOptions, async (request) =>
  reviewDecision(request, "REJECTED", "reason"));

export const suspendOperator = onCall(callableOptions, async (request) => {
  const reviewer = await requirePlatformRole(request, ["SUPER_ADMIN"]);
  await consumeRateLimit(reviewer.uid, "suspendOperator", 20);
  const data = record(request.data);
  const requestId = validateId(data.requestId, "requestId");
  const reason = stringValue(data.reason, "reason", 1000);
  const ref = requestRef(requestId);
  await db.runTransaction(async (transaction) => {
    const snapshot = await transaction.get(ref);
    if (!snapshot.exists) throw new HttpsError("not-found", "Verification request not found.");
    const fromStatus = snapshot.get("status") as VerificationStatus;
    assertVerificationTransition(fromStatus, "SUSPENDED");
    transaction.update(ref, {
      status: "SUSPENDED",
      decisionReason: reason,
      decisionByUid: reviewer.uid,
      decisionAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    });
    transaction.update(db.collection("operators").doc(snapshot.get("operatorId") as string), {
      status: "SUSPENDED",
      verificationStatus: "SUSPENDED",
      suspendedAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    });
    appendVerificationEvent(transaction, requestId, {
      applicantUid: snapshot.get("applicantUid") as string,
      actorUid: reviewer.uid,
      action: "SUSPENDED",
      fromStatus,
      toStatus: "SUSPENDED",
      reason,
      revision: Number(snapshot.get("revision") ?? 1),
    });
    appendAudit(transaction, {
      actorUid: reviewer.uid,
      actorRole: reviewer.role,
      action: "OPERATOR_SUSPENDED",
      targetType: "operator",
      targetId: snapshot.get("operatorId") as string,
      reason,
    });
  });
  return { requestId, status: "SUSPENDED" };
});

export const listVerificationRequests = onCall(callableOptions, async (request) => {
  const reviewer = await requirePlatformRole(request, ["SUPER_ADMIN", "VERIFICATION_STAFF"]);
  await consumeRateLimit(reviewer.uid, "listVerificationRequests", 120);
  const data = record(request.data ?? {});
  const pageSize = Math.min(50, Math.max(1, Number(data.pageSize ?? 20)));
  let query: Query = db.collection("verificationRequests");
  const status = data.status;
  const partnerType = data.partnerType;
  const search = typeof data.search === "string" ? data.search.trim().toLocaleLowerCase("en") : "";
  if (status && status !== "ALL") {
    if (!isVerificationStatus(status)) throw new HttpsError("invalid-argument", "Invalid verification status filter.");
    query = query.where("status", "==", status);
  }
  if (partnerType && partnerType !== "ALL") {
    if (partnerType !== "INDEPENDENT_DRIVER" && partnerType !== "FLEET_OPERATOR") throw new HttpsError("invalid-argument", "Invalid partner type filter.");
    query = query.where("partnerType", "==", partnerType);
  }
  if (data.submittedAfter != null) query = query.where("submittedAt", ">=", Timestamp.fromMillis(Number(data.submittedAfter)));
  if (data.submittedBefore != null) query = query.where("submittedAt", "<=", Timestamp.fromMillis(Number(data.submittedBefore)));
  if (search) {
    if (search.length < 2 || search.length > 60 || data.submittedAfter != null || data.submittedBefore != null) {
      throw new HttpsError("invalid-argument", "Name search requires 2–60 characters and cannot be combined with a submission date range.");
    }
    query = query.where("applicantNameSearch", ">=", search)
      .where("applicantNameSearch", "<=", `${search}\uf8ff`)
      .orderBy("applicantNameSearch", "asc");
  } else {
    query = query.orderBy("submittedAt", "desc");
  }
  if (typeof data.cursor === "string" && data.cursor) {
    const cursorSnapshot = await db.collection("verificationRequests").doc(validateId(data.cursor, "cursor")).get();
    if (!cursorSnapshot.exists) throw new HttpsError("invalid-argument", "The page cursor is no longer available.");
    query = query.startAfter(cursorSnapshot);
  }
  const snapshot = await query.limit(pageSize + 1).get();
  const hasMore = snapshot.docs.length > pageSize;
  const documents = snapshot.docs.slice(0, pageSize);
  return {
    items: documents.map((document) => ({
      requestId: document.id,
      applicantUid: document.get("applicantUid"),
      applicantName: document.get("applicantName"),
      applicantEmail: document.get("applicantEmail"),
      applicantPhone: document.get("applicantPhone"),
      partnerType: document.get("partnerType"),
      status: document.get("status"),
      submittedAt: document.get("submittedAt")?.toMillis?.() ?? null,
      updatedAt: document.get("updatedAt")?.toMillis?.() ?? null,
      assignedReviewerUid: document.get("assignedReviewerUid"),
      documentCount: document.get("documentCount") ?? 0,
    })),
    nextCursor: hasMore ? documents.at(-1)?.id ?? null : null,
    pageSize,
    reviewerUid: reviewer.uid,
  };
});

export const getVerificationDashboard = onCall(callableOptions, async (request) => {
  const reviewer = await requirePlatformRole(request, ["SUPER_ADMIN", "VERIFICATION_STAFF"]);
  await consumeRateLimit(reviewer.uid, "getVerificationDashboard", 60);
  const statuses: VerificationStatus[] = ["SUBMITTED", "UNDER_REVIEW", "ADDITIONAL_INFORMATION_REQUIRED", "APPROVED", "REJECTED", "SUSPENDED"];
  const counts = await Promise.all(statuses.map(async (status) => {
    const result = await db.collection("verificationRequests").where("status", "==", status).count().get();
    return [status, result.data().count] as const;
  }));
  return { counts: Object.fromEntries(counts), generatedAt: Date.now() };
});

export const getVerificationDetail = onCall(callableOptions, async (request) => {
  const reviewer = await requirePlatformRole(request, ["SUPER_ADMIN", "VERIFICATION_STAFF"]);
  await consumeRateLimit(reviewer.uid, "getVerificationDetail", 120);
  const requestId = validateId(record(request.data).requestId, "requestId");
  const ref = requestRef(requestId);
  const snapshot = await ref.get();
  if (!snapshot.exists) throw new HttpsError("not-found", "Verification request not found.");
  if (reviewer.role !== "SUPER_ADMIN" && snapshot.get("assignedReviewerUid") !== reviewer.uid) {
    throw new HttpsError("permission-denied", "This request is not assigned to your review queue.");
  }
  const [documents, events, applicant] = await Promise.all([
    db.collection("verificationDocuments").where("requestId", "==", requestId).orderBy("createdAt", "asc").get(),
    db.collection("verificationEvents").where("requestId", "==", requestId).orderBy("createdAt", "desc").limit(100).get(),
    db.collection("users").doc(snapshot.get("applicantUid") as string).get(),
  ]);
  return {
    request: {
      requestId,
      applicantUid: snapshot.get("applicantUid"),
      applicantName: snapshot.get("applicantName"),
      applicantEmail: snapshot.get("applicantEmail"),
      applicantPhone: snapshot.get("applicantPhone"),
      partnerType: snapshot.get("partnerType"),
      status: snapshot.get("status"),
      revision: snapshot.get("revision"),
      requirementsVersion: snapshot.get("requirementsVersion"),
      requiredDocuments: snapshot.get("requiredDocuments"),
      onboardingData: snapshot.get("onboardingData"),
      assignedReviewerUid: snapshot.get("assignedReviewerUid"),
      decisionReason: snapshot.get("decisionReason"),
      additionalInformation: snapshot.get("additionalInformation"),
      createdAt: snapshot.get("createdAt")?.toMillis?.() ?? null,
      updatedAt: snapshot.get("updatedAt")?.toMillis?.() ?? null,
      submittedAt: snapshot.get("submittedAt")?.toMillis?.() ?? null,
      decisionAt: snapshot.get("decisionAt")?.toMillis?.() ?? null,
      documentCount: snapshot.get("documentCount") ?? 0,
    },
    applicantProfile: applicant.exists ? {
      uid: applicant.id,
      displayName: applicant.get("displayName"),
      email: applicant.get("email"),
      phoneNumber: applicant.get("phoneNumber"),
      emailVerified: applicant.get("emailVerified"),
      phoneVerified: applicant.get("phoneVerified"),
      accountStatus: applicant.get("accountStatus"),
    } : null,
    documents: documents.docs.map((document) => ({
      documentId: document.id,
      category: document.get("category"),
      status: document.get("status"),
      contentType: document.get("contentType"),
      sizeBytes: document.get("sizeBytes"),
      storagePath: document.get("storagePath"),
      revision: document.get("revision"),
      malwareScanStatus: document.get("malwareScanStatus"),
      createdAt: document.get("createdAt")?.toMillis?.() ?? null,
    })),
    events: events.docs.map((event) => ({
      action: event.get("action"),
      actorUid: event.get("actorUid"),
      fromStatus: event.get("fromStatus") ?? null,
      toStatus: event.get("toStatus") ?? null,
      reason: event.get("reason") ?? null,
      createdAt: event.get("createdAt")?.toMillis?.() ?? null,
    })),
  };
});

async function requireFleetAccess(transaction: Transaction, uid: string, operatorId: string) {
  const [account, operator, member] = await transaction.getAll(
    db.collection("users").doc(uid),
    db.collection("operators").doc(operatorId),
    db.collection("operatorMembers").doc(`${operatorId}_${uid}`),
  );
  const role = member.get("role");
  const expectedRole: "INDEPENDENT_DRIVER" | "OPERATOR_OWNER" = operator.get("partnerType") === "INDEPENDENT_DRIVER"
    ? "INDEPENDENT_DRIVER" : "OPERATOR_OWNER";
  if (
    account.get("accountStatus") !== "ACTIVE" ||
    operator.get("ownerUid") !== uid ||
    operator.get("status") !== "ACTIVE" ||
    operator.get("verificationStatus") !== "APPROVED" ||
    !["INDEPENDENT_DRIVER", "FLEET_OPERATOR"].includes(operator.get("partnerType")) ||
    member.get("operatorId") !== operatorId || member.get("uid") !== uid ||
    member.get("status") !== "ACTIVE" || role !== expectedRole
  ) {
    throw new HttpsError("permission-denied", "Approved operator ownership is required.");
  }
  return { role: expectedRole, member };
}

export const listOperatorDrivers = onCall(callableOptions, async (request) => {
  const uid = requiredUid(request);
  const data = record(request.data);
  const operatorId = validateId(data.operatorId, "operatorId");
  const after = data.after == null ? null : stringValue(data.after, "after", 220);
  if (after !== null && (!after.startsWith(`${operatorId}_`) || after.includes("/"))) {
    throw new HttpsError("invalid-argument", "Invalid driver cursor.");
  }
  await consumeRateLimit(uid, "listOperatorDrivers", 120);
  return db.runTransaction(async (transaction) => {
    const owner = await requireFleetAccess(transaction, uid, operatorId);
    const query = db.collection("operatorMembers").where("operatorId", "==", operatorId)
      .orderBy(FieldPath.documentId()).limit(26);
    const page = owner.role === "INDEPENDENT_DRIVER" ? null
      : await transaction.get(after ? query.startAfter(after) : query);
    const members = (page?.docs.slice(0, 25) ?? [owner.member])
      .filter(member => ["ASSIGNED_DRIVER", "INDEPENDENT_DRIVER"].includes(member.get("role")));
    const accounts = members.length === 0 ? [] : await transaction.getAll(
      ...members.map(member => db.collection("users").doc(member.get("uid"))),
    );
    return {
      drivers: members.map((member, index) => ({
        uid: member.get("uid"),
        displayName: accounts[index].get("displayName") ?? "",
        membershipStatus: member.get("status"),
        status: member.get("driverStatus") ?? "ACTIVE",
        revision: member.get("driverRevision") ?? 0,
        assigned: Boolean(member.get("activeAssignmentId")),
        eligible: member.get("status") === "ACTIVE" && member.get("driverStatus") !== "INACTIVE"
          && accounts[index].get("accountStatus") === "ACTIVE",
      })),
      next: page && page.size > 25 ? page.docs[24].id : null,
    };
  }, { readOnly: true });
});

export const setOperatorDriverStatus = onCall(callableOptions, async (request) => {
  const uid = requiredUid(request);
  const data = record(request.data);
  const operatorId = validateId(data.operatorId, "operatorId");
  const driverUid = stringValue(data.driverUid, "driverUid", 128);
  const { status, expectedRevision } = data;
  if (driverUid.includes("/") || (status !== "ACTIVE" && status !== "INACTIVE") ||
      typeof expectedRevision !== "number" || !Number.isSafeInteger(expectedRevision) || expectedRevision < 0) {
    throw new HttpsError("invalid-argument", "Invalid driver status change.");
  }
  await consumeRateLimit(uid, "setOperatorDriverStatus", 60);
  return db.runTransaction(async (transaction) => {
    const owner = await requireFleetAccess(transaction, uid, operatorId);
    const membership = db.collection("operatorMembers").doc(`${operatorId}_${driverUid}`);
    const [member, account] = await transaction.getAll(membership, db.collection("users").doc(driverUid));
    if (owner.role === "INDEPENDENT_DRIVER" && uid !== driverUid) {
      throw new HttpsError("permission-denied", "Independent drivers may manage only their own status.");
    }
    const role = owner.role === "INDEPENDENT_DRIVER" ? "INDEPENDENT_DRIVER" : "ASSIGNED_DRIVER";
    if (member.get("role") !== role || member.get("status") !== "ACTIVE" ||
        member.get("operatorId") !== operatorId || member.get("uid") !== driverUid) {
      throw new HttpsError("not-found", "Active driver membership not found.");
    }
    if (status === "ACTIVE" && account.get("accountStatus") !== "ACTIVE") {
      throw new HttpsError("failed-precondition", "The driver account must be active.");
    }
    if (status === "INACTIVE" && member.get("activeAssignmentId")) {
      throw new HttpsError("failed-precondition", "End the driver assignment before deactivating this driver.");
    }
    const revision = member.get("driverRevision") ?? 0;
    const currentStatus = member.get("driverStatus") ?? "ACTIVE";
    if (revision !== expectedRevision) {
      if (revision === expectedRevision + 1 && currentStatus === status) return { revision };
      throw new HttpsError("aborted", "Driver status changed. Refresh and try again.");
    }
    if (currentStatus === status) return { revision };
    transaction.update(membership, {
      driverStatus: status,
      driverRevision: revision + 1,
      updatedAt: FieldValue.serverTimestamp(),
    });
    appendAudit(transaction, {
      actorUid: uid, actorRole: owner.role, operatorId, action: "OPERATOR_DRIVER_STATUS_CHANGED",
      targetType: "operatorMembership", targetId: membership.id,
    });
    return { revision: revision + 1 };
  });
});

export const getOperatorOperationsDashboard = onCall(callableOptions, async request => {
  const uid = requiredUid(request);
  const operatorId = validateId(record(request.data).operatorId, "operatorId");
  await consumeRateLimit(uid, "getOperatorOperationsDashboard", 30);
  return db.runTransaction(async transaction => {
    const owner = await requireFleetAccess(transaction, uid, operatorId);
    const operator = db.collection("operators").doc(operatorId);
    const [vehicles, routes, upcoming, turnaround] = await Promise.all([
      transaction.get(operator.collection("vehicles").count()),
      transaction.get(operator.collection("routes").where("status", "==", "ACTIVE").count()),
      transaction.get(operator.collection("trips").where("departureAt", ">=", Date.now())),
      transaction.get(db.collection("platformSettings").doc("tripOperations")),
    ]);
    const activeMembers = owner.role === "INDEPENDENT_DRIVER" ? [owner.member] :
      (await transaction.get(db.collection("operatorMembers").where("operatorId", "==", operatorId))).docs
        .filter(member => member.get("role") === "ASSIGNED_DRIVER" && member.get("status") === "ACTIVE");
    const drivers = activeMembers.filter(member => member.get("driverStatus") !== "INACTIVE");
    const profiles = drivers.length === 0 ? [] : await transaction.getAll(
      ...drivers.map(member => db.collection("users").doc(member.get("uid"))),
    );
    const scheduled = upcoming.docs.filter(trip => ["PUBLISHED", "BOOKING_CLOSED"].includes(trip.get("status")));
    const counts = await Promise.all(scheduled.map(trip =>
      transaction.get(trip.ref.collection("manualBookings").where("status", "==", "CONFIRMED").count())));
    const buffer = turnaround.get("turnaroundMinutes");
    return {
      registeredVehicles: vehicles.data().count,
      activeDrivers: profiles.filter(profile => profile.get("accountStatus") === "ACTIVE").length,
      activeRoutes: routes.data().count,
      scheduledTrips: scheduled.length,
      publishedTrips: scheduled.filter(trip => trip.get("status") === "PUBLISHED").length,
      passengerBookings: counts.reduce((total, snapshot) => total + snapshot.data().count, 0),
      availableSeats: scheduled.reduce((total, trip) => total + trip.get("availableSeats"), 0),
      hasTurnaround: Number.isSafeInteger(buffer) && buffer >= 0 && buffer <= 7 * 24 * 60,
    };
  }, { readOnly: true });
});

export const inviteOperatorMember = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  await consumeRateLimit(identity.uid, "inviteOperatorMember", 10);
  const data = record(request.data);
  const operatorId = validateId(data.operatorId, "operatorId");
  const contactType = data.contactType;
  if (contactType !== "EMAIL" && contactType !== "PHONE") throw new HttpsError("invalid-argument", "Choose email or phone invitation.");
  const contact = stringValue(data.contact, "contact", 254).toLocaleLowerCase("en");
  const role = data.role;
  if (role !== "ASSIGNED_DRIVER") throw new HttpsError("invalid-argument", "Only assigned driver invitations are available in Phase 2.");
  if (contactType === "PHONE" && !/^\+639\d{9}$/.test(contact)) {
    throw new HttpsError("invalid-argument", "Enter a Philippine mobile number in E.164 format.");
  }
  if (contactType === "EMAIL" && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(contact)) {
    throw new HttpsError("invalid-argument", "Enter a valid email address.");
  }
  const token = randomBytes(32).toString("base64url");
  const tokenHash = createHash("sha256").update(token).digest("hex");
  const invitationRef = db.collection("operatorInvitations").doc();
  const now = Timestamp.now();
  await db.runTransaction(async (transaction) => {
    const owner = await requireFleetAccess(transaction, identity.uid, operatorId);
    if (owner.role !== "OPERATOR_OWNER") {
      throw new HttpsError("permission-denied", "Only fleet owners may invite drivers.");
    }
    transaction.create(invitationRef, {
      invitationId: invitationRef.id,
      tokenHash,
      operatorId,
      invitedByUid: identity.uid,
      contactType,
      contact,
      role,
      status: "PENDING",
      expiresAt: Timestamp.fromMillis(now.toMillis() + 48 * 60 * 60 * 1000),
      createdAt: FieldValue.serverTimestamp(),
    });
    appendAudit(transaction, {
      actorUid: identity.uid,
      actorRole: "OPERATOR_OWNER",
      action: "OPERATOR_INVITATION_CREATED",
      operatorId,
      targetType: "operatorInvitation",
      targetId: invitationRef.id,
    });
  });
  return { invitationId: invitationRef.id, token, expiresAt: now.toMillis() + 48 * 60 * 60 * 1000 };
});

export const acceptOperatorInvitation = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  await consumeRateLimit(identity.uid, "acceptOperatorInvitation", 10);
  const token = stringValue(record(request.data).token, "token", 128);
  if (token.length < 32) throw new HttpsError("invalid-argument", "The invitation token is invalid.");
  const tokenHash = createHash("sha256").update(token).digest("hex");
  const invitationQuery = await db.collection("operatorInvitations").where("tokenHash", "==", tokenHash).limit(1).get();
  const invitation = invitationQuery.docs[0];
  if (!invitation) throw new HttpsError("not-found", "Invitation not found or already used.");
  const user = await auth.getUser(identity.uid);
  const verifiedContact = invitation.get("contactType") === "EMAIL"
    ? user.emailVerified && user.email?.toLocaleLowerCase("en") === invitation.get("contact")
    : user.phoneNumber !== null && user.phoneNumber === invitation.get("contact");
  if (!verifiedContact) throw new HttpsError("permission-denied", "Sign in with the verified contact address or number that received this invitation.");
  const operatorId = invitation.get("operatorId") as string;
  const membershipRef = db.collection("operatorMembers").doc(`${operatorId}_${identity.uid}`);
  await db.runTransaction(async (transaction) => {
    const fresh = await transaction.get(invitation.ref);
    if (fresh.get("status") !== "PENDING") throw new HttpsError("already-exists", "This invitation has already been used.");
    const expiresAt = fresh.get("expiresAt") as Timestamp;
    if (expiresAt.toMillis() <= Date.now()) throw new HttpsError("deadline-exceeded", "This invitation has expired.");
    const operator = await transaction.get(db.collection("operators").doc(operatorId));
    if (!operator.exists || operator.get("verificationStatus") !== "APPROVED" || operator.get("status") !== "ACTIVE") {
      throw new HttpsError("failed-precondition", "This operator is not active.");
    }
    const [currentMembership, account] = await transaction.getAll(
      membershipRef,
      db.collection("users").doc(identity.uid),
    );
    if (account.get("accountStatus") !== "ACTIVE" || operator.get("ownerUid") === identity.uid) {
      throw new HttpsError("permission-denied", "This account cannot accept the driver invitation.");
    }
    if (currentMembership.exists && (currentMembership.get("status") !== "REVOKED" ||
        currentMembership.get("role") !== "ASSIGNED_DRIVER" ||
        currentMembership.get("operatorId") !== operatorId ||
        currentMembership.get("uid") !== identity.uid)) {
      throw new HttpsError("already-exists", "You already belong to this operator.");
    }
    transaction.set(membershipRef, {
      membershipId: membershipRef.id,
      operatorId,
      uid: identity.uid,
      role: "ASSIGNED_DRIVER",
      scopes: ["assigned_trips:view"],
      status: "ACTIVE",
      driverStatus: "ACTIVE",
      driverRevision: currentMembership.exists ? (currentMembership.get("driverRevision") ?? 0) + 1 : 0,
      createdAt: currentMembership.get("createdAt") ?? FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    }, { merge: true });
    transaction.update(invitation.ref, {
      status: "ACCEPTED",
      acceptedByUid: identity.uid,
      acceptedAt: FieldValue.serverTimestamp(),
    });
    appendAudit(transaction, {
      actorUid: identity.uid,
      actorRole: "ASSIGNED_DRIVER",
      action: "OPERATOR_INVITATION_ACCEPTED",
      operatorId,
      targetType: "operatorMembership",
      targetId: membershipRef.id,
    });
  });
  return { operatorId, membershipId: membershipRef.id, role: "ASSIGNED_DRIVER" };
});

export const revokeOperatorMembership = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  await consumeRateLimit(identity.uid, "revokeOperatorMembership", 30);
  const data = record(request.data);
  const operatorId = validateId(data.operatorId, "operatorId");
  const memberUid = stringValue(data.memberUid, "memberUid", 128);
  const reason = stringValue(data.reason, "reason", 500);
  if (memberUid.includes("/")) throw new HttpsError("invalid-argument", "Invalid member UID.");
  const memberRef = db.collection("operatorMembers").doc(`${operatorId}_${memberUid}`);
  await db.runTransaction(async (transaction) => {
    const owner = await requireFleetAccess(transaction, identity.uid, operatorId);
    if (owner.role !== "OPERATOR_OWNER") {
      throw new HttpsError("permission-denied", "Only fleet owners may revoke driver memberships.");
    }
    const member = await transaction.get(memberRef);
    if (member.get("status") !== "ACTIVE" || member.get("role") !== "ASSIGNED_DRIVER" ||
        member.get("operatorId") !== operatorId || member.get("uid") !== memberUid) {
      throw new HttpsError("not-found", "Active assigned driver membership not found.");
    }
    if (member.get("activeAssignmentId")) {
      throw new HttpsError("failed-precondition", "End the driver assignment before revoking the membership.");
    }
    transaction.update(memberRef, { status: "REVOKED", revokedAt: FieldValue.serverTimestamp(), updatedAt: FieldValue.serverTimestamp() });
    appendAudit(transaction, {
      actorUid: identity.uid,
      actorRole: "OPERATOR_OWNER",
      action: "OPERATOR_MEMBERSHIP_REVOKED",
      operatorId,
      targetType: "operatorMembership",
      targetId: memberRef.id,
      reason,
    });
  });
  return { membershipId: memberRef.id, status: "REVOKED" };
});

export const getMyOperatorMemberships = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  await consumeRateLimit(identity.uid, "getMyOperatorMemberships", 120);
  const snapshot = await db.collection("operatorMembers").where("uid", "==", identity.uid)
    .where("status", "==", "ACTIVE").get();
  const memberships = await Promise.all(snapshot.docs.map(async (membership) => {
    const operator = await db.collection("operators").doc(membership.get("operatorId") as string).get();
    return {
      operatorId: membership.get("operatorId"),
      role: membership.get("role"),
      scopes: membership.get("scopes") ?? [],
      operatorStatus: operator.get("status"),
      verificationStatus: operator.get("verificationStatus"),
    };
  }));
  return { memberships };
});

export const setPlatformRole = onCall(callableOptions, async (request) => {
  const actor = await requirePlatformRole(request, ["SUPER_ADMIN"]);
  await consumeRateLimit(actor.uid, "setPlatformRole", 10);
  const data = record(request.data);
  const targetUid = stringValue(data.targetUid, "targetUid", 128);
  const role = data.role;
  if (role !== null && (typeof role !== "string" || !platformRoles.has(role))) {
    throw new HttpsError("invalid-argument", "Choose a supported platform role or null to revoke it.");
  }
  const reason = stringValue(data.reason, "reason", 500);
  if (targetUid === actor.uid) throw new HttpsError("failed-precondition", "A super admin cannot change their own platform role.");
  const target = await auth.getUser(targetUid);
  const userRef = db.collection("users").doc(targetUid);
  const profile = await userRef.get();
  if (!profile.exists || profile.get("accountStatus") !== "ACTIVE") throw new HttpsError("failed-precondition", "The target must have an active Treep profile.");
  const oldClaims = target.customClaims ?? {};
  const oldVersion = Number(profile.get("platformRoleVersion") ?? 0);
  const nextVersion = oldVersion + 1;
  const nextClaims = { ...oldClaims, roleVersion: nextVersion } as Record<string, unknown>;
  if (role === null) delete nextClaims.platformRole;
  else nextClaims.platformRole = role;
  await auth.setCustomUserClaims(targetUid, nextClaims);
  try {
    await db.runTransaction(async (transaction) => {
      const fresh = await transaction.get(userRef);
      if (Number(fresh.get("platformRoleVersion") ?? 0) !== oldVersion) throw new HttpsError("aborted", "The platform role changed concurrently. Retry the request.");
      transaction.update(userRef, {
        platformRole: role,
        platformRoleVersion: nextVersion,
        updatedAt: FieldValue.serverTimestamp(),
      });
      appendAudit(transaction, {
        actorUid: actor.uid,
        actorRole: actor.role,
        action: role ? "PLATFORM_ROLE_GRANTED" : "PLATFORM_ROLE_REVOKED",
        targetType: "user",
        targetId: targetUid,
        reason,
      });
    });
  } catch (error) {
    await auth.setCustomUserClaims(targetUid, oldClaims);
    throw error;
  }
  await auth.revokeRefreshTokens(targetUid);
  return { targetUid, role, roleVersion: nextVersion, tokenRefreshRequired: true };
});

export const listAdminOperators = onCall(callableOptions, async request => {
  const actor = await requirePlatformRole(request, ["SUPER_ADMIN"]);
  const data = record(request.data);
  const after = data.after == null ? null : validateId(data.after, "after");
  await consumeRateLimit(actor.uid, "listAdminOperators", 60);
  const query = db.collection("operators").orderBy(FieldPath.documentId()).limit(26);
  const page = await (after ? query.startAfter(after) : query).get();
  return {
    rows: page.docs.slice(0, 25).map(operator => ({
      id: operator.id, label: operator.get("displayName") ?? operator.id,
      status: operator.get("status") ?? "UNKNOWN",
      detail: operator.get("verificationStatus") ?? "UNKNOWN",
      kind: operator.get("partnerType") ?? null, time: null,
    })),
    next: page.size > 25 ? page.docs[24].id : null,
  };
});

export const listAdminOperatorRecords = onCall(callableOptions, async request => {
  const actor = await requirePlatformRole(request, ["SUPER_ADMIN"]);
  const data = record(request.data);
  const operatorId = validateId(data.operatorId, "operatorId");
  const after = data.after == null ? null : validateId(data.after, "after");
  const section = data.section;
  if (section !== "vehicles" && section !== "drivers" && section !== "routes" &&
      section !== "trips" && section !== "audit") {
    throw new HttpsError("invalid-argument", "Choose an operational section.");
  }
  await consumeRateLimit(actor.uid, "listAdminOperatorRecords", 120);
  const operatorRef = db.collection("operators").doc(operatorId);
  return db.runTransaction(async transaction => {
    const operator = await transaction.get(operatorRef);
    if (!operator.exists) throw new HttpsError("not-found", "Operator not found.");
    let query: Query;
    if (section === "audit") {
      const events = db.collection("auditLogs");
      query = events.where("operatorId", "==", operatorId).orderBy("eventAt", "desc")
        .orderBy(FieldPath.documentId(), "desc").limit(26);
      if (after) {
        const cursor = await transaction.get(events.doc(after));
        if (!cursor.exists || cursor.get("operatorId") !== operatorId) {
          throw new HttpsError("invalid-argument", "Invalid audit cursor.");
        }
        query = query.startAfter(cursor);
      }
    } else {
      const collection = section === "drivers" ? db.collection("operatorMembers").where("operatorId", "==", operatorId)
        : operatorRef.collection(section);
      query = collection.orderBy(FieldPath.documentId()).limit(26);
      if (after) query = query.startAfter(after);
    }

    const page = await transaction.get(query);
    const documents = page.docs.slice(0, 25);
    const drivers = section === "drivers" ? documents.filter(row => ["INDEPENDENT_DRIVER", "ASSIGNED_DRIVER"].includes(row.get("role"))) : [];
    const accounts = drivers.length === 0 ? [] : await transaction.getAll(
      ...drivers.map(row => db.collection("users").doc(row.get("uid"))),
    );
    const rows = section === "drivers" ? drivers.map((row, index) => ({
      id: row.id, label: accounts[index].get("displayName") ?? row.get("uid"),
      status: row.get("status") !== "ACTIVE" ? row.get("status") :
        accounts[index].get("accountStatus") !== "ACTIVE" ? accounts[index].get("accountStatus") ?? "UNAVAILABLE" : row.get("driverStatus") ?? "ACTIVE",
      detail: row.get("status"), kind: row.get("role"), time: null,
    })) : documents.map(row => {
      if (section === "vehicles") return {
        id: row.id, label: row.get("label"), status: row.get("status"), detail: row.get("plate"),
        kind: null, time: null,
      };
      if (section === "routes") return {
        id: row.id, label: row.get("name"), status: row.get("status"),
        detail: [row.get("origin")?.label, row.get("destination")?.label].filter(Boolean).join(" → "),
        kind: null, time: null,
      };
      if (section === "trips") return {
        id: row.id, label: row.get("routeName"), status: row.get("status"), detail: row.get("plate"),
        kind: null, time: row.get("departureAt"),
      };
      return {
        id: row.id, label: row.get("action"), status: null, detail: row.get("targetId"),
        kind: row.get("actorRole") ?? null, time: row.get("eventAt")?.toMillis?.() ?? null,
      };
    });
    return { rows, next: page.size > 25 ? page.docs[24].id : null };
  }, { readOnly: true });
});

export const setProfilePhotoPath = onCall(callableOptions, async (request) => {
  const identity = await requireActiveIdentity(request);
  await consumeRateLimit(identity.uid, "setProfilePhotoPath", 10);
  const data = record(request.data);
  const fileId = validateId(data.fileId, "fileId");
  const storagePath = `profilePhotos/${identity.uid}/${fileId}`;
  const file = storage.bucket().file(storagePath);
  const [exists] = await file.exists();
  if (!exists) throw new HttpsError("failed-precondition", "The uploaded image could not be found.");
  const [metadata] = await file.getMetadata();
  const mimeType = metadata.contentType ?? "";
  const sizeBytes = Number(metadata.size ?? 0);
  if (!new Set(["image/jpeg", "image/png"]).has(mimeType) || sizeBytes <= 0 || sizeBytes > MAX_PROFILE_PHOTO_BYTES) {
    throw new HttpsError("invalid-argument", "Use a JPEG or PNG profile photo up to 5 MB.");
  }
  const [bytes] = await file.download();
  if (!verifyFileSignature(mimeType, bytes)) throw new HttpsError("invalid-argument", "The image contents do not match its declared type.");
  await db.collection("users").doc(identity.uid).update({ photoPath: storagePath, updatedAt: FieldValue.serverTimestamp() });
  return { photoPath: storagePath };
});

export const { listOperatorDriverAssignments, createOperatorDriverAssignment, endOperatorDriverAssignment } =
  createAssignmentCallables({ db, callableOptions, requiredUid, record, validateId, stringValue, consumeRateLimit, requireFleetAccess });

export const { listRouteLocalities, listOperatorRoutes, saveOperatorRoute } = createRouteCallables({
  db, callableOptions, requiredUid, record, validateId, stringValue, consumeRateLimit, requireFleetAccess,
});

export const {
  listOperatorTrips, saveOperatorTripDraft, publishOperatorTrip, cancelOperatorTrip, getOperatorTripManifest,
} = createTripCallables({
  db, callableOptions, requiredUid, record, validateId, stringValue, consumeRateLimit, requireFleetAccess,
});

export const { listOperatorManualBookings, saveOperatorManualBooking, cancelOperatorManualBooking } =
  createManualBookingCallables({ db, callableOptions, requiredUid, record, validateId, stringValue, consumeRateLimit, requireFleetAccess });

export const { listOperatorVehicles, saveOperatorVehicle } = createVehicleCallables({
  db, callableOptions, requiredUid, record, validateId, stringValue, consumeRateLimit,
});

export const expireVerificationRequests = isEmulator ? onCall(callableOptions, async (request) => {
  const role = await requirePlatformRole(request, ["SUPER_ADMIN"]);
  const cutoff = Timestamp.fromMillis(Date.now() - 365 * 24 * 60 * 60 * 1000);
  const snapshot = await db.collection("verificationRequests").where("status", "in", ["DRAFT", "SUBMITTED"]).where("updatedAt", "<=", cutoff).limit(100).get();
  let count = 0;
  for (const document of snapshot.docs) {
    await db.runTransaction(async (transaction) => {
      const fresh = await transaction.get(document.ref);
      const fromStatus = fresh.get("status") as VerificationStatus;
      if (!["DRAFT", "SUBMITTED"].includes(fromStatus) || (fresh.get("updatedAt") as Timestamp).toMillis() > cutoff.toMillis()) return;
      assertVerificationTransition(fromStatus, "EXPIRED");
      transaction.update(document.ref, { status: "EXPIRED", updatedAt: FieldValue.serverTimestamp() });
      appendVerificationEvent(transaction, document.id, {
        applicantUid: fresh.get("applicantUid") as string,
        actorUid: role.uid,
        action: "EXPIRED",
        fromStatus,
        toStatus: "EXPIRED",
        revision: Number(fresh.get("revision") ?? 1),
      });
    });
    count += 1;
  }
  return { expiredCount: count };
}) : undefined;
