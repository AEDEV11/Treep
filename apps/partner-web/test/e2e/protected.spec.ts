import { test, expect } from "@playwright/test";
import AxeBuilder from "@axe-core/playwright";
import path from "node:path";

const fixtureScreen = (testInfo: { project: { name: string } }, name: string) =>
  path.resolve(process.cwd().endsWith("/apps/partner-web")
    ? "../../docs/screenshots/partner-web"
    : "docs/screenshots/partner-web", testInfo.project.name, "fixtures", name);

const supportedWidths = [320, 390, 430, 768, 1024, 1440, 1920];
const ownerViews = [
  { title: "Overview", mobile: "Home", desktop: "Overview" },
  { title: "Trips", mobile: "Trips", desktop: "Trips" },
  { title: "Vehicles", mobile: "Fleet", desktop: "Vehicles" },
  { title: "Drivers", mobile: "Drivers", desktop: "Drivers" },
  { title: "Assignments", mobile: "Assignments", desktop: "Assignments" },
  { title: "Routes and fares", mobile: "Routes and fares", desktop: "Routes and fares" },
  { title: "Bookings", mobile: "Bookings", desktop: "Bookings" },
  { title: "Manifest", mobile: "Manifest", desktop: "Manifest" },
  { title: "Profile & settings", mobile: "Profile & settings", desktop: "Profile & settings" },
];

async function openView(page: import("@playwright/test").Page, width: number, view: typeof ownerViews[number]) {
  const isMobile = width <= 900;
  const item = isMobile ? view.mobile : view.desktop;
  if (isMobile && !["Home", "Trips", "Bookings", "Fleet"].includes(item)) {
    await page.getByRole("button", { name: "More", exact: true }).click();
  }
  if (view.title === "Profile & settings" && !isMobile) {
    await page.getByRole("link", { name: item, exact: true }).click();
    return;
  }
  await page.getByRole("link", { name: item, exact: true }).first().click();
}

async function expectNoPageOverflow(page: import("@playwright/test").Page, context: string) {
  const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
  expect(overflow, `horizontal page overflow ${context}`).toBeLessThanOrEqual(1);
}

test("approved owner can navigate protected operations", async ({ page }, testInfo) => {
  test.setTimeout(180_000);
  const width = testInfo.project.name === "mobile" ? 390 : 1440;
  await page.setViewportSize({ width, height: width <= 900 ? 844 : 900 });
  await page.goto("http://127.0.0.1:4175", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Overview" })).toBeVisible({ timeout: 15_000 });

  for (const view of ownerViews) {
    await openView(page, width, view);
    if (view.title === "Profile & settings") {
      await expect(page.getByRole("heading", { level: 1, name: view.title }).first()).toBeVisible();
    } else {
      await expect(page.getByRole("heading", { level: 1, name: view.title }).first()).toBeVisible();
    }

    if (view.title === "Bookings" || view.title === "Manifest") {
      await page.getByLabel("Choose trip").selectOption("fixture-trip");
      await expect(page.getByRole("heading", {
        level: 2,
        name: view.title === "Bookings" ? "Manual bookings" : "Passenger manifest",
      })).toBeVisible();
    }

    await expectNoPageOverflow(page, `${view.title} at ${width}px`);
    const scan = await new AxeBuilder({ page })
      .withTags(["wcag2a", "wcag2aa", "wcag21aa", "wcag22aa"])
      .analyze();
    expect(scan.violations, `${view.title} accessibility violations`).toEqual([]);
  }

  await page.goto("http://127.0.0.1:4175", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Overview" })).toBeVisible({ timeout: 15_000 });
  await page.screenshot({ path: fixtureScreen(testInfo, "approved-dashboard.png"), fullPage: true });
});

test("owner operations fit every supported viewport width", async ({ page }) => {
  test.setTimeout(180_000);
  for (const width of supportedWidths) {
    await page.setViewportSize({ width, height: width <= 900 ? 844 : 900 });
    await page.goto("http://127.0.0.1:4175", { waitUntil: "domcontentloaded" });
    await expect(page.getByRole("heading", { name: "Overview" })).toBeVisible({ timeout: 15_000 });
    await expectNoPageOverflow(page, `Overview at ${width}px`);

    for (const view of ownerViews.slice(1)) {
      await openView(page, width, view);
      if (view.title === "Profile & settings") {
        await expect(page.getByRole("heading", { level: 1, name: view.title }).first()).toBeVisible();
      } else {
        await expect(page.getByRole("heading", { level: 1, name: view.title }).first()).toBeVisible();
      }
      if (view.title === "Bookings" || view.title === "Manifest") {
        await page.getByLabel("Choose trip").selectOption("fixture-trip");
        await expect(page.getByRole("heading", {
          level: 2,
          name: view.title === "Bookings" ? "Manual bookings" : "Passenger manifest",
        })).toBeVisible();
      }
      await expectNoPageOverflow(page, `${view.title} at ${width}px`);
    }
  }
});

test("trip wizard validates and reviews a draft before saving", async ({ page }) => {
  await page.goto("http://127.0.0.1:4175", { waitUntil: "domcontentloaded" });
  await page.getByRole("link", { name: "Trips", exact: true }).click();
  await page.getByLabel("1. Route").selectOption("fixture-route");
  await page.getByLabel("2. Driver and vehicle").selectOption("fixture-assignment");
  await page.getByRole("button", { name: /Continue to schedule/ }).click();

  await page.getByLabel("Departure date and time").fill("2030-07-01T08:00");
  await page.getByLabel("Arrival date and time").fill("2030-07-01T10:00");
  await page.getByLabel("Booking cutoff").fill("2030-07-01T07:00");
  await page.getByLabel("Passenger capacity").fill("0");
  await page.getByRole("button", { name: /Review trip/ }).click();
  await expect(page.getByRole("alert")).toHaveText("Passenger capacity must be a whole number greater than zero.");
  await expect(page.getByLabel("Passenger capacity")).toBeFocused();

  await page.getByLabel("Passenger capacity").fill("12");
  await page.getByRole("button", { name: /Review trip/ }).click();
  await expect(page.getByRole("heading", { name: "Review your trip draft" })).toBeVisible();
  await expect(page.locator(".trip-review-list").getByText("Naga - Legazpi", { exact: true })).toBeVisible();
  await page.getByRole("button", { name: "Save trip draft" }).click();
  await expect(page.getByRole("status").filter({ hasText: "Saved successfully." })).toBeVisible();
  await expect(page.getByRole("button", { name: /^Publish/ })).toBeDisabled();
});

test("applicant verification and assigned-driver restrictions are visible", async ({ page }, testInfo) => {
  test.setTimeout(180_000);
  await page.goto("http://127.0.0.1:4181", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Complete your account" })).toBeVisible({ timeout: 30_000 });
  const onboardingScan = await new AxeBuilder({ page })
    .withTags(["wcag2a", "wcag2aa", "wcag21aa", "wcag22aa"])
    .analyze();
  expect(onboardingScan.violations, "onboarding accessibility violations").toEqual([]);

  await page.goto("http://127.0.0.1:4176", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Verify your Partner details" })).toBeVisible({ timeout: 30_000 });
  const verificationScan = await new AxeBuilder({ page })
    .withTags(["wcag2a", "wcag2aa", "wcag21aa", "wcag22aa"])
    .analyze();
  expect(verificationScan.violations, "verification accessibility violations").toEqual([]);
  await page.screenshot({ path: fixtureScreen(testInfo, "applicant-verification.png"), fullPage: true });

  await page.goto("http://127.0.0.1:4177", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { level: 1, name: "Trips" })).toBeVisible({ timeout: 30_000 });
  const driverScan = await new AxeBuilder({ page })
    .withTags(["wcag2a", "wcag2aa", "wcag21aa", "wcag22aa"])
    .analyze();
  expect(driverScan.violations, "assigned-driver accessibility violations").toEqual([]);
  await expect(page.getByRole("link", { name: "Vehicles", exact: true })).toHaveCount(0);
  await expect(page.getByRole("link", { name: "Drivers", exact: true })).toHaveCount(0);
  await expect(page.getByRole("link", { name: "Bookings", exact: true })).toHaveCount(0);
  await expect(page.getByRole("button", { name: "More", exact: true })).toHaveCount(0);
  await expect(page.getByRole("button", { name: "Create a trip", exact: true })).toHaveCount(0);
  await expect(page.getByText("Available seats", { exact: true })).toHaveCount(0);
  await expect(page.getByRole("alert")).toHaveCount(0);
  await page.screenshot({ path: fixtureScreen(testInfo, "assigned-driver-dashboard.png"), fullPage: true });

  await page.goto("http://127.0.0.1:4177/#vehicles", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { level: 1, name: "Trips" })).toBeVisible({ timeout: 30_000 });
  await expect(page).toHaveURL(/#trips$/);
  await expect(page.getByRole("link", { name: "Vehicles", exact: true })).toHaveCount(0);

  await page.goto("http://127.0.0.1:4180", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { level: 1, name: "Overview" })).toBeVisible({ timeout: 30_000 });
  const independentScan = await new AxeBuilder({ page })
    .withTags(["wcag2a", "wcag2aa", "wcag21aa", "wcag22aa"])
    .analyze();
  expect(independentScan.violations, "independent-driver accessibility violations").toEqual([]);
});

test("suspended and revoked accounts cannot enter operations", async ({ page }, testInfo) => {
  await page.goto("http://127.0.0.1:4178", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Account suspended" })).toBeVisible();
  const suspendedScan = await new AxeBuilder({ page })
    .withTags(["wcag2a", "wcag2aa", "wcag21aa", "wcag22aa"])
    .analyze();
  expect(suspendedScan.violations, "suspended-account accessibility violations").toEqual([]);
  await page.screenshot({ path: fixtureScreen(testInfo, "suspended-account.png"), fullPage: true });

  await page.goto("http://127.0.0.1:4179", { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { name: "Account revoked" })).toBeVisible();
  const scan = await new AxeBuilder({ page }).withTags(["wcag2a", "wcag2aa", "wcag21aa", "wcag22aa"]).analyze();
  expect(scan.violations).toEqual([]);
  await page.screenshot({ path: fixtureScreen(testInfo, "revoked-account.png"), fullPage: true });
});
