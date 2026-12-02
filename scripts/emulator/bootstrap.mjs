import { createRequire } from "node:module";

const require = createRequire(new URL("../../firebase/functions/package.json", import.meta.url));
const { initializeApp, getApps } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { FieldValue, getFirestore } = require("firebase-admin/firestore");

const projectId = process.env.GCLOUD_PROJECT ?? "";
const authHost = process.env.FIREBASE_AUTH_EMULATOR_HOST ?? "";
const firestoreHost = process.env.FIRESTORE_EMULATOR_HOST ?? "";
const loopbackHost = /^(localhost|127\.0\.0\.1|\[::1\]):\d+$/;

if (projectId !== "demo-treep" || !loopbackHost.test(authHost) || !loopbackHost.test(firestoreHost)) {
  throw new Error(
    "Refusing to run: set GCLOUD_PROJECT=demo-treep and loopback Auth/Firestore emulator hosts. This script never bootstraps cloud projects.",
  );
}

const app = getApps()[0] ?? initializeApp({ projectId });
const auth = getAuth(app);
const db = getFirestore(app);
const command = process.argv[2];

if (command === "seed") {
  const batch = db.batch();
  batch.set(db.collection("platformSettings").doc("policyVersions"), {
    termsVersion: "local-draft-1",
    privacyVersion: "local-draft-1",
    termsTitle: "Treep terms — local development draft",
    termsText: "LOCAL TEST COPY ONLY. This text is not legal advice, is not approved for production, and must be replaced after owner and Philippine legal review.",
    privacyTitle: "Treep privacy notice — local development draft",
    privacyText: "LOCAL TEST COPY ONLY. Retention periods and lawful bases are unresolved. Do not use real identity data in the emulator.",
    policyState: "LOCAL_TEST_ONLY",
    updatedAt: FieldValue.serverTimestamp(),
  });
  batch.set(db.collection("platformSettings").doc("verificationRequirements"), {
    version: "local-checklist-1",
    policyState: "LOCAL_TEST_ONLY",
    partnerTypes: {
      INDEPENDENT_DRIVER: { requiredDocuments: ["DRIVERS_LICENSE"] },
      FLEET_OPERATOR: { requiredDocuments: ["BUSINESS_REGISTRATION"] },
    },
    updatedAt: FieldValue.serverTimestamp(),
  });
  await batch.commit();
  process.stdout.write("Seeded emulator-only policy drafts and provisional verification checklists.\n");
} else if (command === "admin") {
  const uid = process.argv[3] ?? "";
  const role = process.argv[4] ?? "SUPER_ADMIN";
  if (!/^[A-Za-z0-9:_-]{4,128}$/.test(uid)) throw new Error("Pass the UID of an existing emulator Auth user.");
  if (!["SUPER_ADMIN", "VERIFICATION_STAFF", "SUPPORT_STAFF"].includes(role)) {
    throw new Error("Role must be SUPER_ADMIN, VERIFICATION_STAFF, or SUPPORT_STAFF.");
  }
  const user = await auth.getUser(uid);
  const userRef = db.collection("users").doc(uid);
  const existing = await userRef.get();
  const roleVersion = Number(existing.get("platformRoleVersion") ?? 0) + 1;
  await auth.setCustomUserClaims(uid, { ...(user.customClaims ?? {}), platformRole: role, roleVersion });
  await userRef.set({
    uid,
    accountStatus: "ACTIVE",
    displayName: existing.get("displayName") ?? user.displayName ?? "",
    email: user.email ?? null,
    emailVerified: user.emailVerified,
    phoneNumber: user.phoneNumber ?? null,
    phoneVerified: user.phoneNumber !== null,
    platformRole: role,
    platformRoleVersion: roleVersion,
    createdAt: existing.get("createdAt") ?? FieldValue.serverTimestamp(),
    updatedAt: FieldValue.serverTimestamp(),
  }, { merge: true });
  await db.collection("auditLogs").add({
    actorUid: "LOCAL_EMULATOR_BOOTSTRAP",
    actorRole: "LOCAL_EMULATOR_OWNER",
    action: "EMULATOR_PLATFORM_ROLE_GRANTED",
    targetType: "user",
    targetId: uid,
    reason: "Local emulator bootstrap command.",
    eventAt: FieldValue.serverTimestamp(),
  });
  await auth.revokeRefreshTokens(uid);
  process.stdout.write(`Granted ${role} to the existing emulator account ${uid}. Sign in again to refresh claims.\n`);
} else {
  throw new Error("Usage: node scripts/emulator/bootstrap.mjs seed | admin <existing-auth-uid> [role]");
}
