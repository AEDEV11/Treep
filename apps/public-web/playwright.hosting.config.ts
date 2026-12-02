import { defineConfig, devices } from "@playwright/test";

export default defineConfig({
  testDir: "./tests/e2e",
  fullyParallel: true,
  workers: 1,
  forbidOnly: Boolean(process.env.CI),
  reporter: [["list"]],
  expect: { timeout: 20_000 },
  use: {
    baseURL: "http://127.0.0.1:5005",
    trace: "retain-on-failure",
    screenshot: "only-on-failure",
    ...devices["Desktop Chrome"],
  },
  webServer: {
    command: "npx firebase emulators:start --only hosting --project demo-treep",
    url: "http://127.0.0.1:5005",
    reuseExistingServer: !process.env.CI,
    timeout: 60_000,
  },
});
