import { test, expect } from "@playwright/test";
import fs from "node:fs/promises";
import path from "node:path";

const screenshotRoot = path.resolve(
  process.cwd().endsWith("/apps/partner-web")
    ? "../../docs/screenshots/partner-web"
    : "docs/screenshots/partner-web",
  process.env.PARTNER_SCREENSHOT_PHASE === "before" ? "before" : "after",
);

async function capture(page: import("@playwright/test").Page, project: string, name: string) {
  const directory = path.join(screenshotRoot, project);
  await fs.mkdir(directory, { recursive: true });
  await page.screenshot({
    path: path.join(directory, `${name}.png`),
    fullPage: project !== "mobile",
    timeout: 60_000,
  });
}

async function navigateView(page: import("@playwright/test").Page, label: string, mobile: boolean) {
  const mobileLabel = label === "Overview" ? "Home" : label === "Vehicles" ? "Fleet" : label;
  const mobileItems = ["Home", "Trips", "Bookings", "Fleet"];
  if (mobile && !mobileItems.includes(mobileLabel)) {
    await page.getByRole("button", { name: "More", exact: true }).click();
    await page.getByRole("dialog").getByRole("link", { name: label, exact: true }).click();
    return;
  }

  await page.getByRole("link", { name: mobile ? mobileLabel : label, exact: true }).first().click();
}

test("captures the operator workspace screens", async ({ page }, testInfo) => {
  test.setTimeout(180_000);
  const project = testInfo.project.name;
  const mobile = project === "mobile";
  await page.setViewportSize(mobile ? { width: 390, height: 844 } : { width: 1440, height: 900 });
  await page.goto("http://127.0.0.1:4175", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Overview" })).toBeVisible({ timeout: 15_000 });
  await capture(page, project, "operator-dashboard");

  for (const label of ["Trips", "Vehicles", "Drivers", "Assignments", "Routes and fares", "Bookings", "Manifest", "Profile & settings"]) {
    await navigateView(page, label, mobile);
    if (label === "Profile & settings") {
      await expect(page.getByRole("heading", { name: "Profile & settings" }).first()).toBeVisible({ timeout: 15_000 });
    } else {
      await expect(page.getByRole("heading", { level: 1, name: label })).toBeVisible({ timeout: 15_000 });
    }

    if (label === "Bookings" || label === "Manifest") {
      await page.getByLabel("Choose trip").selectOption({ index: 1 });
    }

    await capture(page, project, label.toLowerCase().replaceAll(" & ", "-").replaceAll(" ", "-"));
    if (label === "Trips") await capture(page, project, "create-trip");
  }
});

test("captures the sign-in screen", async ({ page }, testInfo) => {
  test.setTimeout(60_000);
  const project = testInfo.project.name;
  const mobile = project === "mobile";
  await page.setViewportSize(mobile ? { width: 390, height: 844 } : { width: 1440, height: 900 });
  await page.goto("/", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Welcome to Treep Partner" })).toBeVisible({ timeout: 30_000 });
  await capture(page, project, "login");
});

test("captures applicant and restricted partner states", async ({ page }, testInfo) => {
  test.setTimeout(180_000);
  const project = testInfo.project.name;
  const mobile = project === "mobile";
  await page.setViewportSize(mobile ? { width: 390, height: 844 } : { width: 1440, height: 900 });

  for (const [port, name, heading] of [
    ["4181", "onboarding-account", "Complete your account"],
    ["4176", "verification", "Verify your Partner details"],
    ["4177", "assigned-driver-dashboard", "Trips"],
    ["4178", "suspended-account", "Account suspended"],
    ["4179", "revoked-account", "Account revoked"],
    ["4180", "independent-driver-dashboard", "Overview"],
  ]) {
    await page.goto(`http://127.0.0.1:${port}`, { waitUntil: "domcontentloaded" });
    await expect(page.locator("h1, h2").filter({ hasText: heading }).first()).toBeVisible({ timeout: 30_000 });
    await capture(page, project, name);
  }
});
