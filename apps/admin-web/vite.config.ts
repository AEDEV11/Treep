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
      "VITE_TREEP_ADMIN_APPLICATION_ID",
      "VITE_TREEP_ADMIN_API_KEY",
      "VITE_TREEP_ADMIN_APP_CHECK_SITE_KEY",
    ];
    if (env.VITE_TREEP_FIREBASE_PROJECT_ID !== "treep-c0e36"
      || env.VITE_TREEP_FIREBASE_USE_EMULATORS !== "false"
      || required.some((key) => !env[key]?.trim())) {
      throw new Error("Configure the registered Treep Admin app before building for live development.");
    }
  }

  return {
    envDir,
    plugins: [react()],
    build: {
      rolldownOptions: {
        output: {
          codeSplitting: {
            groups: [
              { name: "react-vendor", test: /node_modules[\\/](react|react-dom|scheduler)[\\/]/, priority: 20, maxSize: 240 * 1024 },
              { name: "firebase-vendor", test: /node_modules[\\/](?:firebase|@firebase)[\\/]/, priority: 15, maxSize: 360 * 1024 },
              { name: "vendor", test: /node_modules[\\/]/, priority: 1, maxSize: 350 * 1024 },
            ],
          },
        },
      },
    },
    server: {
      host: "127.0.0.1",
      port: 5173,
      strictPort: true,
    },
  };
});
