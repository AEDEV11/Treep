import { defineConfig, devices } from "@playwright/test";

export default defineConfig({
  testDir: "./test/e2e",
  fullyParallel: true,
  reporter: "line",
  use: {
    baseURL: "http://127.0.0.1:4174",
    trace: "retain-on-failure",
  },
  projects: [
    { name: "desktop", use: { ...devices["Desktop Chrome"], viewport: { width: 1440, height: 900 } } },
    { name: "mobile", use: { ...devices["Pixel 7"], viewport: { width: 390, height: 844 } } },
  ],
  webServer: [
    {
      command: "npm run dev -- --port 4174 --bypass-lock",
      url: "http://127.0.0.1:4174",
      reuseExistingServer: true,
    },
    ...[
      ["4175", "APPROVED_OWNER"],
      ["4176", "APPLICANT"],
      ["4177", "ASSIGNED"],
      ["4178", "SUSPENDED"],
      ["4179", "REVOKED"],
      ["4180", "INDEPENDENT"],
      ["4181", "NEW_APPLICANT"],
    ].map(([port, role]) => ({
      command: `VITE_TREEP_PARTNER_FIXTURES=true VITE_TREEP_PARTNER_FIXTURE_ROLE=${role} npm run dev -- --port ${port} --bypass-lock`,
      url: `http://127.0.0.1:${port}`,
      reuseExistingServer: true,
    })),
  ],
});
