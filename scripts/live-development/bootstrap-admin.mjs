import { createHash } from "node:crypto";
import { createRequire } from "node:module";
import { parseArgs } from "node:util";

const projectId = "treep-c0e36";
const { values } = parseArgs({ options: {
  project: { type: "string" },
  uid: { type: "string" },
  "owner-approval": { type: "string" },
  apply: { type: "boolean", default: false },
} });

if (values.project !== projectId || !/^[A-Za-z0-9:_-]{4,128}$/.test(values.uid ?? "")
  || Object.keys(process.env).some((key) => key.endsWith("_EMULATOR_HOST"))) {
  throw new Error("Supply the exact live development project and an existing Auth UID with emulator variables unset.");
}
if (values.apply && !/^[A-Za-z0-9_.-]{4,80}$/.test(values["owner-approval"] ?? "")) {
  throw new Error("Apply requires a recorded owner approval reference.");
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
const profile = await ref.get();
if (user.disabled || !profile.exists || profile.get("uid") !== uid || profile.get("accountStatus") !== "ACTIVE") {
  throw new Error("The selected UID must have an enabled Auth account and an initialized, active Treep profile.");
}

if (!values.apply) {
  console.log("Verified the selected UID and its active profile. No changes applied.");
} else {
  const approval = values["owner-approval"];
  const auditId = createHash("sha256").update(`${uid}:${approval}`).digest("hex");
  const audit = db.collection("auditLogs").doc(auditId);
  const latestVersion = Number(user.customClaims?.roleVersion ?? 0);
  const { version, complete } = await db.runTransaction(async (tx) => {
    const [current, existing] = await Promise.all([tx.get(ref), tx.get(audit)]);
    if (current.get("accountStatus") !== "ACTIVE") throw new Error("Profile is inactive.");
    if (existing.exists) {
      const version = existing.get("roleVersion");
      if (current.get("platformRoleVersion") !== version || current.get("platformRole") !== "SUPER_ADMIN") {
        throw new Error("A subsequent role change superseded this bootstrap.");
      }
      return { version, complete: existing.get("completedAt") != null };
    }
    if (current.get("platformRole") === "SUPER_ADMIN" && user.customClaims?.platformRole === "SUPER_ADMIN"
      && current.get("platformRoleVersion") === latestVersion) {
      return { version: latestVersion, complete: true };
    }
    const version = Math.max(Number(current.get("platformRoleVersion") ?? 0), latestVersion) + 1;
    tx.update(ref, { platformRole: "SUPER_ADMIN", platformRoleVersion: version, updatedAt: FieldValue.serverTimestamp() });
    tx.create(audit, {
      actorUid: "LIVE_DEVELOPMENT_OWNER_BOOTSTRAP",
      actorRole: "TRUSTED_ADMINISTRATOR",
      action: "PLATFORM_ROLE_BOOTSTRAPPED",
      targetType: "user",
      targetId: uid,
      roleVersion: version,
      approvalReference: approval,
      source: "PHASE2_1_IDENTITY",
      eventAt: FieldValue.serverTimestamp(),
    });
    return { version, complete: false };
  });
  if (!complete) {
    const [latest, current] = await Promise.all([auth.getUser(uid), ref.get()]);
    if (latest.disabled || current.get("accountStatus") !== "ACTIVE" || current.get("platformRole") !== "SUPER_ADMIN"
      || current.get("platformRoleVersion") !== version || Number(latest.customClaims?.roleVersion ?? 0) > version) {
      throw new Error("Account or role changed during bootstrap. Inspect the audit record before retrying.");
    }
    await auth.setCustomUserClaims(uid, { ...(latest.customClaims ?? {}), platformRole: "SUPER_ADMIN", roleVersion: version });
    await auth.revokeRefreshTokens(uid);
    await audit.update({ completedAt: FieldValue.serverTimestamp() });
  }
  console.log("Super Admin setup is complete. Sign in again to refresh claims.");
}
