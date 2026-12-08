import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import type { TreepWebFirebaseServices } from "@treep/firebase-web";

const firebaseConfig = {
  mode: import.meta.env.MODE,
  authDomain: import.meta.env.VITE_TREEP_FIREBASE_AUTH_DOMAIN,
  apiKey: import.meta.env.MODE === "live-development"
    ? import.meta.env.VITE_TREEP_PARTNER_API_KEY
    : import.meta.env.VITE_TREEP_FIREBASE_API_KEY,
  applicationId: import.meta.env.MODE === "live-development"
    ? import.meta.env.VITE_TREEP_PARTNER_APPLICATION_ID
    : import.meta.env.VITE_TREEP_FIREBASE_APPLICATION_ID,
  projectId: import.meta.env.VITE_TREEP_FIREBASE_PROJECT_ID,
  storageBucket: import.meta.env.VITE_TREEP_FIREBASE_STORAGE_BUCKET,
  useEmulators: import.meta.env.VITE_TREEP_FIREBASE_USE_EMULATORS === "true",
  emulatorHost: import.meta.env.VITE_TREEP_FIREBASE_EMULATOR_HOST,
  appCheckSiteKey: import.meta.env.MODE === "live-development"
    ? import.meta.env.VITE_TREEP_PARTNER_APP_CHECK_SITE_KEY
    : import.meta.env.VITE_TREEP_FIREBASE_APP_CHECK_SITE_KEY,
};

async function startPartner() {
  const [{ initializeTreepFirebase }, { default: App }] = await Promise.all([
    import("@treep/firebase-web"),
    import("./App"),
  ]);
  let firebase: TreepWebFirebaseServices | null = null;
  let configError: string | null = null;
  try {
    firebase = initializeTreepFirebase(firebaseConfig);
    if (!firebase) configError = "Treep Partner Firebase configuration is missing for this environment.";
  } catch (error) {
    configError = error instanceof Error ? error.message : "Treep Partner Firebase configuration is invalid.";
  }
  const fixtureEnabled =
    import.meta.env.DEV
    && import.meta.env.VITE_TREEP_PARTNER_FIXTURES === "true";
  const fixtureRole = fixtureEnabled
    ? import.meta.env.VITE_TREEP_PARTNER_FIXTURE_ROLE
    : undefined;
  const acceptedFixtureRole = fixtureRole === "APPLICANT"
    || fixtureRole === "NEW_APPLICANT"
    || fixtureRole === "INDEPENDENT"
    || fixtureRole === "FLEET"
    || fixtureRole === "ASSIGNED"
    || fixtureRole === "APPROVED_OWNER"
    || fixtureRole === "SUSPENDED"
    || fixtureRole === "REVOKED"
    ? fixtureRole
    : undefined;
  createRoot(document.getElementById("root")!).render(
    <StrictMode><App firebase={firebase} configError={configError} fixtureRole={acceptedFixtureRole} /></StrictMode>,
  );
}

void startPartner();

if ("serviceWorker" in navigator && import.meta.env.PROD) {
  window.addEventListener("load", () => {
    void navigator.serviceWorker.register("/sw.js").catch(() => {
      // The app remains usable when service workers are unsupported or blocked.
    });
  });
}
