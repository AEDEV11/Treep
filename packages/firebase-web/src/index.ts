import { getApps, initializeApp, type FirebaseApp, type FirebaseOptions } from "firebase/app";
import { connectAuthEmulator, getAuth } from "firebase/auth";
import { connectFirestoreEmulator, getFirestore } from "firebase/firestore";
import { connectFunctionsEmulator, getFunctions } from "firebase/functions";
import { connectStorageEmulator, getStorage } from "firebase/storage";

export interface TreepWebFirebaseConfig {
  apiKey?: string;
  applicationId?: string;
  projectId?: string;
  storageBucket?: string;
  useEmulators?: boolean;
  emulatorHost?: string;
}

const emulatorPorts = {
  auth: 9099,
  firestore: 8080,
  functions: 5001,
  storage: 9199,
} as const;

export function initializeTreepFirebase(config: TreepWebFirebaseConfig): FirebaseApp | null {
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
  };

  if (config.useEmulators && !projectId.startsWith("demo-")) {
    throw new Error("Firebase emulators require a demo-* project ID to prevent cloud access.");
  }

  const app = getApps().find((candidate) => candidate.name === "[DEFAULT]")
    ?? initializeApp(firebaseOptions);

  if (config.useEmulators) {
    const host = config.emulatorHost?.trim();
    if (!host) throw new Error("A Firebase emulator host is required for local development.");

    connectAuthEmulator(getAuth(app), `http://${host}:${emulatorPorts.auth}`, {
      disableWarnings: true,
    });
    connectFirestoreEmulator(getFirestore(app), host, emulatorPorts.firestore);
    connectFunctionsEmulator(
      getFunctions(app, "asia-southeast1"),
      host,
      emulatorPorts.functions,
    );
    connectStorageEmulator(getStorage(app), host, emulatorPorts.storage);
  }

  return app;
}
