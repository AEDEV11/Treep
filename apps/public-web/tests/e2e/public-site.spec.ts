import { expect, test } from "@playwright/test";
import AxeBuilder from "@axe-core/playwright";
import { mkdir } from "node:fs/promises";
import { fileURLToPath } from "node:url";

const routes = [
  { path: "/", heading: "Your destination.Your journey.Your Treep.", title: "Treep — Your next trip, made simple" },
  { path: "/privacy-policy", heading: "Privacy Policy", title: "Privacy Policy — Treep Development Draft" },
  { path: "/terms-of-service", heading: "Terms of Service", title: "Terms of Service — Treep Development Draft" },
  { path: "/account-deletion", heading: "Account Deletion", title: "Account Deletion — Treep Development Draft" },
];

test.describe("public routes", () => {
  for (const route of routes) {
    test(`${route.path} renders directly and after refresh`, async ({ page }, testInfo) => {
      await page.goto(route.path);
      await expect(page.getByRole("main")).toBeVisible();
      await expect(page).toHaveTitle(route.title);
      if (route.path === "/") {
        await expect(page.getByRole("heading", { level: 1 })).toContainText("Your destination.");
        await expect(page.getByRole("heading", { level: 1 })).toContainText("Your journey.");
      } else {
        await expect(page.getByRole("heading", { level: 1, name: route.heading })).toBeVisible();
        await expect(page.getByText("DEVELOPMENT DRAFT · NOT APPROVED")).toBeVisible();
        const missingSections = await page.locator(".legal-toc a[href^='#']").evaluateAll((links) => links
          .map((link) => decodeURIComponent(new URL((link as HTMLAnchorElement).href).hash.slice(1)))
          .filter((id) => !document.getElementById(id)));
        expect(missingSections).toEqual([]);
      }
      await page.reload();
      await expect(page).toHaveTitle(route.title);
      await expect(page.locator("#main-content")).toBeVisible();
      const description = await page.locator('meta[name="description"]').getAttribute("content");
      expect(description?.length, `missing route description for ${route.path}`).toBeGreaterThan(40);
      await expect(page.locator('meta[property="og:title"]')).toHaveAttribute("content", route.title);
      await expect(page.locator('meta[property="og:description"]')).toHaveAttribute("content", description!);
      await expect(page.locator('meta[property="og:url"]')).toHaveAttribute("content", `https://treep-c0e36.web.app${route.path}`);
      if (new URL(testInfo.project.use.baseURL as string).port !== "5174") {
        await expect(page.locator("#root")).toHaveAttribute("data-prerendered", "true");
      }
      await expect(page.locator('meta[name="robots"]')).toHaveAttribute("content", "noindex, nofollow");
      await expect(page.locator('link[rel="canonical"]')).toHaveAttribute("href", `https://treep-c0e36.web.app${route.path}`);
    });

    test(`${route.path} has no automated accessibility violations`, async ({ page }) => {
      test.setTimeout(90_000);
      await page.goto(route.path);
      const results = await new AxeBuilder({ page })
        .withTags(["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"])
        .analyze();
      expect(results.violations, JSON.stringify(results.violations, null, 2)).toEqual([]);
      expect(await page.locator("body").innerText()).not.toMatch(/\p{Emoji_Presentation}/u);
    });
  }
});

test("built Hosting pages use lightweight enhancements without Firebase or React downloads", async ({ page }, testInfo) => {
  test.skip(new URL(testInfo.project.use.baseURL as string).port === "5174", "Only applies to prerendered Firebase Hosting output.");
  for (const route of routes) {
    await page.goto(route.path);
    const loadedModules = await page.evaluate(() => performance.getEntriesByType("resource").map((entry) => entry.name));
    expect(loadedModules.some((url) => /firebase|react-|App-[\w-]+\.js|client-[\w-]+\.js/i.test(url))).toBeFalsy();
  }
});

test("home navigation, sections, FAQ, and internal links work", async ({ page }) => {
  await page.goto("/");
  await page.getByRole("link", { name: "See how Treep works" }).click();
  await expect(page).toHaveURL(/#how-it-works$/);
  await expect(page.locator("#how-it-works")).toBeInViewport();

  const first = page.getByRole("button", { name: "What is Treep?" });
  const second = page.getByRole("button", { name: "How will Treep work?" });
  await expect(first).toHaveAttribute("aria-expanded", "true");
  await second.click();
  await expect(second).toHaveAttribute("aria-expanded", "true");
  await expect(page.locator("#faq-answer-2")).toBeVisible();
  await expect(first).toHaveAttribute("aria-expanded", "false");

  const broken = await page.locator('a[href^="#"]').evaluateAll((anchors) => anchors
    .map((anchor) => anchor.getAttribute("href")?.slice(1) ?? "")
    .filter((id) => id && !document.getElementById(id)));
  expect(broken).toEqual([]);

});

test("mobile menu is accessible and Escape restores focus", async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 844 });
  await page.goto("/");
  const trigger = page.getByRole("button", { name: "Open navigation menu" });
  await trigger.click();
  const menu = page.getByRole("dialog", { name: "Navigation menu" });
  await expect(menu).toBeVisible();
  await expect(menu.getByRole("button", { name: "Close navigation menu" })).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(page.getByRole("dialog", { name: "Navigation menu" })).toBeHidden();
  await expect(page.getByRole("button", { name: "Open navigation menu" })).toBeFocused();
});

test("mobile legal table of contents opens and follows a section anchor", async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 844 });
  await page.goto("/privacy-policy");
  await page.getByRole("button", { name: "On this page" }).click();
  await expect(page.getByRole("navigation", { name: "Legal section navigation" })).toBeVisible();
  await page.locator("#legal-toc-list a").first().click();
  await expect(page).toHaveURL(/#privacy-introduction$/);
  await expect(page.locator("#privacy-introduction")).toBeInViewport();
});

test("representative viewport widths have no horizontal overflow", async ({ page }) => {
  test.setTimeout(60_000);
  for (const route of routes) {
    await page.goto(route.path);
    await expect(page.getByRole("main")).toBeVisible();
    for (const width of [320, 360, 390, 768, 1024, 1440, 1920]) {
      await page.setViewportSize({ width, height: 900 });
      const dimensions = await page.evaluate(() => ({
        viewport: document.documentElement.clientWidth,
        content: document.documentElement.scrollWidth,
      }));
      expect(dimensions.content, `horizontal overflow on ${route.path} at ${width}px: ${JSON.stringify(dimensions)}`)
        .toBeLessThanOrEqual(dimensions.viewport + 1);
    }
  }
});

test("reduced motion keeps content visible and removes movement", async ({ page }) => {
  await page.emulateMedia({ reducedMotion: "reduce" });
  await page.goto("/");
  await expect(page.getByRole("heading", { name: "A simpler trip, from start to arrival." })).toBeVisible();
  const duration = await page.locator(".reveal").first().evaluate((node) => getComputedStyle(node).transitionDuration);
  expect(duration.split(",").every((value) => Number.parseFloat(value) <= 0.001)).toBeTruthy();
});

test("legal routes expose their links in the footer and unknown routes show not found", async ({ page }) => {
  await page.goto("/terms-of-service");
  await expect(page.getByRole("contentinfo").getByRole("link", { name: /Privacy Policy/ })).toHaveAttribute("href", "/privacy-policy");
  await expect(page.getByRole("contentinfo").getByRole("link", { name: /Terms of Service/ })).toHaveAttribute("href", "/terms-of-service");
  await expect(page.getByRole("contentinfo").getByRole("link", { name: /Account Deletion/ })).toHaveAttribute("href", "/account-deletion");
  await page.goto("/unavailable-page");
  await expect(page.getByRole("heading", { name: /We couldn’t find/ })).toBeVisible();
});

test("legal pages print without navigation chrome and keep policy text visible", async ({ page }) => {
  await page.goto("/account-deletion");
  await page.emulateMedia({ media: "print" });
  await expect(page.getByRole("main")).toBeVisible();
  await expect(page.locator(".site-header")).toBeHidden();
  await expect(page.locator(".legal-toc")).toBeHidden();
  await expect(page.locator(".legal-document")).toBeVisible();
  await expect(page.locator(".site-footer")).toBeHidden();
});

test("account deletion explains actual request limits and links to companion legal drafts", async ({ page }) => {
  await page.goto("/account-deletion");
  const document = page.getByRole("article", { name: "Account Deletion" });
  await expect(document).toContainText("Treep Passenger and Treep Partner");
  await expect(document).toContainText("does not immediately or automatically delete");
  await expect(document).toContainText("There is currently no approved external deletion-request form");
  await expect(document).toContainText("no deletion-review queue");
  await expect(document.getByRole("link", { name: "Privacy Policy draft" }).first()).toHaveAttribute("href", "/privacy-policy");
  await expect(document.getByRole("link", { name: "Terms of Service" })).toHaveAttribute("href", "/terms-of-service");
  await page.goto("/privacy-policy");
  await expect(page.getByRole("article", { name: "Privacy Policy" }).getByRole("link", { name: "Account Deletion draft" })).toHaveAttribute("href", "/account-deletion");
});

test("public pages have valid local route and anchor links", async ({ page }) => {
  test.setTimeout(90_000);
  const routesAndAnchors = new Set(["/", "/privacy-policy", "/terms-of-service", "/account-deletion"]);
  for (const route of routes) {
    await page.goto(route.path);
    const hrefs = await page.locator('a[href^="/"]').evaluateAll((links) => links
      .map((link) => (link as HTMLAnchorElement).getAttribute("href") ?? "")
      .filter((href, index, all) => all.indexOf(href) === index));
    for (const href of hrefs) {
      const [path, anchor] = href.split("#", 2);
      const normalizedPath = path || route.path;
      expect(routesAndAnchors.has(normalizedPath), `unregistered internal route: ${href}`).toBeTruthy();
        const targetUrl = new URL(`${normalizedPath}${anchor ? `#${anchor}` : ""}`, page.url()).toString();
      await page.goto(targetUrl);
      await expect(page.getByRole("main"), `unavailable internal route: ${normalizedPath}`).toBeVisible();
      expect(new URL(page.url()).pathname, `wrong internal route: ${href}`).toBe(normalizedPath);
        if (anchor) {
          expect(await page.evaluate((id) => Boolean(document.getElementById(id)), decodeURIComponent(anchor)), `missing internal anchor: ${href}`).toBeTruthy();
      }
    }
  }
});

test("back-to-top works and browser console stays clean on each public route", async ({ page }) => {
  test.setTimeout(90_000);
  await page.emulateMedia({ reducedMotion: "reduce" });
  const errors: string[] = [];
  page.on("pageerror", (error) => errors.push(error.message));
  page.on("console", (message) => {
    if (message.type() === "error") errors.push(message.text());
  });
  for (const route of routes) {
    await page.goto(route.path);
    await expect(page.getByRole("main")).toBeVisible();
    if (new URL(page.url()).port !== "5174") {
      await expect(page.locator('#root[data-enhanced="true"]')).toBeAttached();
    }
    await page.evaluate(() => window.scrollTo({ top: document.documentElement.scrollHeight, behavior: "instant" }));
    await expect.poll(() => page.evaluate(() => window.scrollY)).toBeGreaterThan(500);
    const backToTop = page.getByRole("button", { name: "Back to top" });
    await expect(backToTop).toBeVisible();
    await backToTop.click();
    await expect.poll(() => page.evaluate(() => window.scrollY)).toBe(0);
  }
  expect(errors).toEqual([]);
});

test("captures desktop and mobile review screenshots", async ({ page }, testInfo) => {
  test.setTimeout(90_000);
  const isFirebasePreview = new URL(testInfo.project.use.baseURL as string).hostname !== "127.0.0.1";
  const screenshots = new URL(isFirebasePreview
    ? "../../../../docs/screenshots/phase-2.2/development-preview/"
    : "../../../../docs/screenshots/phase-2.2/", import.meta.url);
  await mkdir(fileURLToPath(screenshots), { recursive: true });
  for (const route of routes) {
    const slug = route.path === "/" ? "home" : route.path.slice(1);
    await page.setViewportSize({ width: 1440, height: 1000 });
    await page.goto(route.path);
    await page.screenshot({ path: new URL(`${slug}-desktop.png`, screenshots).pathname, animations: "disabled" });
    await page.setViewportSize({ width: 390, height: 844 });
    await page.goto(route.path);
    await page.screenshot({ path: new URL(`${slug}-mobile.png`, screenshots).pathname, animations: "disabled" });
  }
});
