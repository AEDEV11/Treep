import { fileURLToPath } from "node:url";
import { defineConfig, loadEnv } from "vite";
import react from "@vitejs/plugin-react";

const envDir = fileURLToPath(new URL("../../config/firebase", import.meta.url));

export default defineConfig(({ mode }) => {
  if (mode === "live-development") {
    const env = loadEnv(mode, envDir);
    const required = [
      "VITE_TREEP_FIREBASE_STORAGE_BUCKET",
      "VITE_TREEP_FIREBASE_AUTH_DOMAIN",
      "VITE_TREEP_PUBLIC_APPLICATION_ID",
      "VITE_TREEP_PUBLIC_API_KEY",
      "VITE_TREEP_PUBLIC_APP_CHECK_SITE_KEY",
    ];
    if (env.VITE_TREEP_FIREBASE_PROJECT_ID !== "treep-c0e36"
      || env.VITE_TREEP_FIREBASE_USE_EMULATORS !== "false"
      || required.some((key) => !env[key]?.trim())) {
      throw new Error("Configure the registered Treep Public app before building for live development.");
    }
  }

  return {
    envDir,
    plugins: [react()],
    server: {
      host: "127.0.0.1",
      port: 5174,
      strictPort: true,
    },
  };
});
