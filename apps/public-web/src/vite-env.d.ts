/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_TREEP_FIREBASE_API_KEY?: string;
  readonly VITE_TREEP_FIREBASE_APPLICATION_ID?: string;
  readonly VITE_TREEP_FIREBASE_PROJECT_ID?: string;
  readonly VITE_TREEP_FIREBASE_STORAGE_BUCKET?: string;
  readonly VITE_TREEP_FIREBASE_USE_EMULATORS?: string;
  readonly VITE_TREEP_FIREBASE_EMULATOR_HOST?: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
