import { test, expect } from "@playwright/test";
import AxeBuilder from "@axe-core/playwright";
import path from "node:path";

const fixtureScreen = (testInfo: { project: { name: string } }, name: string) =>
  path.resolve(process.cwd().endsWith("/apps/partner-web")
    ? "../../docs/screenshots/partner-web"
    : "docs/screenshots/partner-web", testInfo.project.name, "fixtures", name);

test("approved owner can navigate protected operations", async ({ page }, testInfo) => {
  await page.goto("http://127.0.0.1:4175", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Overview" })).toBeVisible();

  const labels = testInfo.project.name === "mobile"
    ? ["Overview", "Trips", "Vehicles", "Drivers", "Assignments"]
    : ["Vehicles", "Drivers", "Assignments", "Routes", "Trips", "Manifest", "Profile & settings"];
  for (const label of labels) {
    const navigation = page.getByRole("button", { name: label, exact: true }).first();
    await navigation.click();
    if (label === "Profile & settings") {
      await expect(page.getByRole("heading", { level: 2, name: "Profile & settings" }).first()).toBeVisible();
    } else {
      await expect(page.getByRole("heading", { level: 1, name: label === "Overview" ? "Overview" : label }).first()).toBeVisible();
    }
    const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
    expect(overflow, `horizontal overflow on ${label}`).toBeLessThanOrEqual(1);
  }

  await page.goto("http://127.0.0.1:4175", { waitUntil: "domcontentloaded" });
  await page.screenshot({ path: fixtureScreen(testInfo, "approved-dashboard.png"), fullPage: true });
});

test("applicant verification and assigned-driver restrictions are visible", async ({ page }, testInfo) => {
  await page.goto("http://127.0.0.1:4176", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Verify your Partner details" })).toBeVisible();
  await page.screenshot({ path: fixtureScreen(testInfo, "applicant-verification.png"), fullPage: true });

  await page.goto("http://127.0.0.1:4177", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Overview" })).toBeVisible();
  await expect(page.getByRole("button", { name: "Vehicles", exact: true })).toHaveCount(0);
  await expect(page.getByRole("button", { name: "Drivers", exact: true })).toHaveCount(0);
  await page.screenshot({ path: fixtureScreen(testInfo, "assigned-driver-dashboard.png"), fullPage: true });
});

test("suspended and revoked accounts cannot enter operations", async ({ page }, testInfo) => {
  await page.goto("http://127.0.0.1:4178", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Account suspended" })).toBeVisible();
  await page.screenshot({ path: fixtureScreen(testInfo, "suspended-account.png"), fullPage: true });

  await page.goto("http://127.0.0.1:4179", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Account revoked" })).toBeVisible();
  const scan = await new AxeBuilder({ page }).withTags(["wcag2a", "wcag2aa", "wcag21aa", "wcag22aa"]).analyze();
  expect(scan.violations).toEqual([]);
  await page.screenshot({ path: fixtureScreen(testInfo, "revoked-account.png"), fullPage: true });
});
