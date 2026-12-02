import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import App from "./App";

const firebaseConfig = {
  mode: import.meta.env.MODE,
  authDomain: import.meta.env.VITE_TREEP_FIREBASE_AUTH_DOMAIN,
  apiKey: import.meta.env.MODE === "live-development"
    ? import.meta.env.VITE_TREEP_PUBLIC_API_KEY
    : import.meta.env.VITE_TREEP_FIREBASE_API_KEY,
  applicationId: import.meta.env.MODE === "live-development"
    ? import.meta.env.VITE_TREEP_PUBLIC_APPLICATION_ID
    : import.meta.env.VITE_TREEP_FIREBASE_APPLICATION_ID,
  projectId: import.meta.env.VITE_TREEP_FIREBASE_PROJECT_ID,
  storageBucket: import.meta.env.VITE_TREEP_FIREBASE_STORAGE_BUCKET,
  useEmulators: import.meta.env.VITE_TREEP_FIREBASE_USE_EMULATORS === "true",
  emulatorHost: import.meta.env.VITE_TREEP_FIREBASE_EMULATOR_HOST,
  appCheckSiteKey: import.meta.env.MODE === "live-development"
    ? import.meta.env.VITE_TREEP_PUBLIC_APP_CHECK_SITE_KEY
    : import.meta.env.VITE_TREEP_FIREBASE_APP_CHECK_SITE_KEY,
};

if (
  firebaseConfig.apiKey &&
  firebaseConfig.applicationId &&
  firebaseConfig.projectId &&
  firebaseConfig.storageBucket
) {
  void import("@treep/firebase-web").then(({ initializeTreepFirebase }) => {
    initializeTreepFirebase(firebaseConfig);
  }).catch(() => console.warn("Treep Public Firebase configuration is unavailable."));
}

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
