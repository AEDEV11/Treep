import { createHash } from "node:crypto";
import { createRequire } from "node:module";
import { parseArgs } from "node:util";
import { buildAdminProfileSeed, normalizeEmail } from "./admin-profile.mjs";

const projectId = "treep-c0e36";
const { values } = parseArgs({ options: {
  project: { type: "string" },
  uid: { type: "string" },
  "expected-email": { type: "string" },
  "owner-approval": { type: "string" },
  apply: { type: "boolean", default: false },
} });

const expectedEmail = normalizeEmail(values["expected-email"]);
if (values.project !== projectId || !/^[A-Za-z0-9:_-]{4,128}$/.test(values.uid ?? "")
  || Object.keys(process.env).some((key) => key.endsWith("_EMULATOR_HOST"))) {
  throw new Error("Supply the live development project and exact existing Auth UID, and leave emulator variables unset.");
}
if (values.apply && (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(expectedEmail)
  || !/^[A-Za-z0-9_.-]{4,100}$/.test(values["owner-approval"] ?? ""))) {
  throw new Error("Apply requires the exact verified Auth email and a recorded owner-authorization reference.");
}
for (const key of ["GCLOUD_PROJECT", "GOOGLE_CLOUD_PROJECT"]) {
  if (process.env[key] && process.env[key] !== projectId) throw new Error(`${key} targets a different project.`);
}
if (process.env.FIREBASE_CONFIG) throw new Error("Unset FIREBASE_CONFIG before running this administrative script.");

const require = createRequire(new URL("../../firebase/functions/package.json", import.meta.url));
const { initializeApp, applicationDefault } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { FieldValue, getFirestore } = require("firebase-admin/firestore");
const app = initializeApp({ projectId, credential: applicationDefault() });
const auth = getAuth(app);
const db = getFirestore(app);
const uid = values.uid;
const ref = db.collection("users").doc(uid);

const user = await auth.getUser(uid);
if (user.disabled || !user.emailVerified || (expectedEmail && normalizeEmail(user.email) !== expectedEmail)
  || !user.providerData.some((provider) => provider.providerId === "google.com")) {
  throw new Error("The enabled, verified Google Auth account must match the supplied UID and, when provided, exact email.");
}
const profile = await ref.get();
if (profile.exists && profile.get("accountStatus") !== "ACTIVE") {
  throw new Error("The existing profile is not active; bootstrap will not reactivate or overwrite it.");
}

if (!values.apply) {
  console.log(JSON.stringify({
    projectId,
    uid,
    email: user.email,
    provider: "google.com",
    enabled: true,
    profile: profile.exists ? "ACTIVE" : "MISSING; minimal private Admin profile will be initialized",
    currentPlatformRole: profile.get("platformRole") ?? user.customClaims?.platformRole ?? null,
    changesApplied: false,
  }));
} else {
  const approval = values["owner-approval"];
  const auditId = createHash("sha256").update(`${uid}:${approval}`).digest("hex");
  const audit = db.collection("auditLogs").doc(auditId);
  const latestVersion = Number(user.customClaims?.roleVersion ?? 0);
  const result = await db.runTransaction(async (tx) => {
    const [current, existingAudit] = await Promise.all([tx.get(ref), tx.get(audit)]);
    if (current.exists && current.get("accountStatus") !== "ACTIVE") {
      throw new Error("The existing profile is inactive; refusing to grant privileges.");
    }
    if (existingAudit.exists) {
      if (existingAudit.get("targetId") !== uid || existingAudit.get("approvalReference") !== approval
        || existingAudit.get("action") !== "PLATFORM_ROLE_BOOTSTRAPPED") {
        throw new Error("The deterministic audit record does not match this bootstrap request.");
      }
      if (!current.exists || current.get("platformRole") !== "SUPER_ADMIN"
        || current.get("platformRoleVersion") !== existingAudit.get("roleVersion")) {
        throw new Error("A subsequent role change superseded this bootstrap.");
      }
      return { version: existingAudit.get("roleVersion"), complete: existingAudit.get("completedAt") != null };
    }

    const profileRole = current.exists ? current.get("platformRole") ?? null : null;
    const profileVersion = current.exists ? Number(current.get("platformRoleVersion") ?? 0) : 0;
    const claimsAlreadyMatch = profileRole === "SUPER_ADMIN"
      && user.customClaims?.platformRole === "SUPER_ADMIN"
      && profileVersion === Number(user.customClaims?.roleVersion ?? 0);
    const version = claimsAlreadyMatch
      ? profileVersion
      : Math.max(profileVersion, latestVersion) + 1;

    if (current.exists) {
      tx.update(ref, {
        platformRole: "SUPER_ADMIN",
        platformRoleVersion: version,
        updatedAt: FieldValue.serverTimestamp(),
      });
    } else {
      tx.create(ref, {
        ...buildAdminProfileSeed(user, FieldValue.serverTimestamp()),
        platformRole: "SUPER_ADMIN",
        platformRoleVersion: version,
      });
    }
    tx.create(audit, {
      actorUid: "LIVE_DEVELOPMENT_OWNER_BOOTSTRAP",
      actorRole: "TRUSTED_ADMINISTRATOR",
      action: "PLATFORM_ROLE_BOOTSTRAPPED",
      targetType: "user",
      targetId: uid,
      roleVersion: version,
      approvalReference: approval,
      source: "TRUSTED_LIVE_DEVELOPMENT_BOOTSTRAP",
      eventAt: FieldValue.serverTimestamp(),
    });
    return { version, complete: false };
  });

  const [latest, current, auditRecord] = await Promise.all([auth.getUser(uid), ref.get(), audit.get()]);
  if (latest.disabled || normalizeEmail(latest.email) !== expectedEmail || !latest.emailVerified
    || current.get("accountStatus") !== "ACTIVE" || current.get("platformRole") !== "SUPER_ADMIN"
    || current.get("platformRoleVersion") !== result.version
    || !auditRecord.exists || auditRecord.get("targetId") !== uid
    || auditRecord.get("roleVersion") !== result.version) {
    throw new Error("Account or role changed during bootstrap. Inspect the audit record before retrying.");
  }
  const claimsMatch = latest.customClaims?.platformRole === "SUPER_ADMIN"
    && Number(latest.customClaims?.roleVersion ?? 0) === result.version;
  if (result.complete && !claimsMatch) {
    throw new Error("The completed bootstrap audit conflicts with current Auth claims; inspect the role records before retrying.");
  }
  if (!result.complete) {
    if (Number(latest.customClaims?.roleVersion ?? 0) > result.version) {
      throw new Error("A later custom-claim version superseded this bootstrap.");
    }
    await auth.setCustomUserClaims(uid, {
      ...(latest.customClaims ?? {}),
      platformRole: "SUPER_ADMIN",
      roleVersion: result.version,
    });
    await auth.revokeRefreshTokens(uid);
    await audit.update({ completedAt: FieldValue.serverTimestamp() });
  }
  const [verifiedUser, verifiedProfile, verifiedAudit] = await Promise.all([auth.getUser(uid), ref.get(), audit.get()]);
  if (verifiedUser.disabled || normalizeEmail(verifiedUser.email) !== expectedEmail
    || verifiedUser.customClaims?.platformRole !== "SUPER_ADMIN"
    || Number(verifiedUser.customClaims?.roleVersion ?? 0) !== result.version
    || verifiedProfile.get("accountStatus") !== "ACTIVE"
    || verifiedProfile.get("platformRole") !== "SUPER_ADMIN"
    || verifiedProfile.get("platformRoleVersion") !== result.version
    || !verifiedAudit.exists || verifiedAudit.get("targetId") !== uid
    || verifiedAudit.get("roleVersion") !== result.version || verifiedAudit.get("completedAt") == null) {
    throw new Error("Final Auth, profile, or audit readback did not match the authorized grant.");
  }
  console.log(JSON.stringify({
    projectId,
    uid,
    email: user.email,
    role: "SUPER_ADMIN",
    roleVersion: result.version,
    canonicalProfileStatus: verifiedProfile.get("accountStatus"),
    auditEventId: auditId,
    refreshTokensRevoked: !result.complete,
    idempotentReplay: result.complete,
  }));
}
