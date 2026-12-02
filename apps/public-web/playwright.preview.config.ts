import { defineConfig, devices } from "@playwright/test";

const previewUrl = process.env.TREEP_PUBLIC_PREVIEW_URL;
if (!previewUrl) {
  throw new Error("Set TREEP_PUBLIC_PREVIEW_URL to the deployed Treep Public preview URL.");
}
const parsedPreviewUrl = new URL(previewUrl);
if (parsedPreviewUrl.protocol !== "https:" || !parsedPreviewUrl.hostname.endsWith(".web.app")) {
  throw new Error("TREEP_PUBLIC_PREVIEW_URL must be an HTTPS Firebase Hosting preview URL.");
}

export default defineConfig({
  testDir: "./tests/e2e",
  fullyParallel: true,
  workers: 1,
  forbidOnly: Boolean(process.env.CI),
  reporter: [["list"]],
  expect: { timeout: 20_000 },
  use: {
    baseURL: parsedPreviewUrl.origin,
    trace: "retain-on-failure",
    screenshot: "only-on-failure",
    ...devices["Desktop Chrome"],
  },
});
