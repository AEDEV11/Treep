import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import App from "./App";

const firebaseConfig = {
  apiKey: import.meta.env.VITE_TREEP_FIREBASE_API_KEY,
  applicationId: import.meta.env.VITE_TREEP_FIREBASE_APPLICATION_ID,
  projectId: import.meta.env.VITE_TREEP_FIREBASE_PROJECT_ID,
  storageBucket: import.meta.env.VITE_TREEP_FIREBASE_STORAGE_BUCKET,
  useEmulators: import.meta.env.VITE_TREEP_FIREBASE_USE_EMULATORS === "true",
  emulatorHost: import.meta.env.VITE_TREEP_FIREBASE_EMULATOR_HOST,
  appCheckSiteKey: import.meta.env.VITE_TREEP_FIREBASE_APP_CHECK_SITE_KEY,
};

if (
  firebaseConfig.apiKey &&
  firebaseConfig.applicationId &&
  firebaseConfig.projectId &&
  firebaseConfig.storageBucket
) {
  void import("@treep/firebase-web").then(({ initializeTreepFirebase }) => {
    initializeTreepFirebase(firebaseConfig);
  });
}

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
