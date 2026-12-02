import { getApps, initializeApp, type FirebaseApp, type FirebaseOptions } from "firebase/app";
import { initializeAppCheck, ReCaptchaEnterpriseProvider, type AppCheck } from "firebase/app-check";
import { connectAuthEmulator, getAuth, type Auth } from "firebase/auth";
import { connectFirestoreEmulator, getFirestore, type Firestore } from "firebase/firestore";
import { connectFunctionsEmulator, getFunctions, type Functions } from "firebase/functions";
import { connectStorageEmulator, getStorage, type FirebaseStorage } from "firebase/storage";

export interface TreepWebFirebaseConfig {
  mode: string;
  authDomain?: string;
  apiKey?: string;
  applicationId?: string;
  projectId?: string;
  storageBucket?: string;
  useEmulators?: boolean;
  emulatorHost?: string;
  appCheckSiteKey?: string;
}

export interface TreepWebFirebaseServices {
  app: FirebaseApp;
  auth: Auth;
  firestore: Firestore;
  functions: Functions;
  storage: FirebaseStorage;
  appCheck: AppCheck | null;
}

const emulatorPorts = {
  auth: 9099,
  firestore: 8080,
  functions: 5001,
  storage: 9199,
} as const;

export function initializeTreepFirebase(config: TreepWebFirebaseConfig): TreepWebFirebaseServices | null {
  const values = [config.apiKey, config.applicationId, config.projectId, config.storageBucket];
  const configuredCount = values.filter((value) => Boolean(value?.trim())).length;

  if (configuredCount === 0) return null;
  if (configuredCount !== values.length) {
    throw new Error("Treep Firebase configuration is incomplete for this web environment.");
  }

  const projectId = config.projectId!.trim();
  const firebaseOptions: FirebaseOptions = {
    apiKey: config.apiKey!.trim(),
    appId: config.applicationId!.trim(),
    projectId,
    storageBucket: config.storageBucket!.trim(),
    authDomain: config.authDomain?.trim(),
  };

  const local = config.mode === "development" || config.mode === "emulator";
  const live = config.mode === "live-development";
  if (local ? (!config.useEmulators || projectId !== "demo-treep") :
    (config.useEmulators || projectId.startsWith("demo-") || (projectId === "treep-c0e36") !== live)) {
    throw new Error("Firebase project and emulator settings do not match the selected Treep web mode.");
  }
  if (!local && !firebaseOptions.authDomain) {
    throw new Error("A Firebase Authentication domain is required outside the emulator environment.");
  }
  if (!config.useEmulators && !config.appCheckSiteKey?.trim()) {
    throw new Error("A web App Check site key is required outside the emulator environment.");
  }

  const app = getApps().find((candidate) => candidate.name === "[DEFAULT]")
    ?? initializeApp(firebaseOptions);
  const appCheck = config.useEmulators
    ? null
    : initializeAppCheck(app, { provider: new ReCaptchaEnterpriseProvider(config.appCheckSiteKey!.trim()), isTokenAutoRefreshEnabled: true });
  const auth = getAuth(app);
  const firestore = getFirestore(app);
  const functions = getFunctions(app, "asia-southeast1");
  const storage = getStorage(app);

  if (config.useEmulators) {
    const host = config.emulatorHost?.trim();
    if (!host) throw new Error("A Firebase emulator host is required for local development.");

    connectAuthEmulator(auth, `http://${host}:${emulatorPorts.auth}`, {
      disableWarnings: true,
    });
    connectFirestoreEmulator(firestore, host, emulatorPorts.firestore);
    connectFunctionsEmulator(functions, host, emulatorPorts.functions);
    connectStorageEmulator(storage, host, emulatorPorts.storage);
  }

  return { app, auth, firestore, functions, storage, appCheck };
}
