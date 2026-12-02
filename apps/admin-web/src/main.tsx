import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { initializeTreepFirebase, type TreepWebFirebaseServices } from "@treep/firebase-web";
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

let firebase: TreepWebFirebaseServices | null = null;
let configError: string | null = null;
try {
  firebase = initializeTreepFirebase(firebaseConfig);
  if (!firebase) configError = "Treep Admin Firebase configuration is missing for this environment.";
} catch (error) {
  configError = error instanceof Error ? error.message : "Treep Admin Firebase configuration is invalid.";
}

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <App firebase={firebase} configError={configError} />
  </StrictMode>,
);
