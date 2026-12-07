import { expect, test } from "@playwright/test";
import { journeyPath } from "../../src/journey/journeyGeometry";
import { journeyProgress } from "../../src/journey/journeyProgress";

test("journey geometry follows measured stops and progress stays bounded", () => {
  const stops = [{ top: 0, height: 800 }, { top: 800, height: 900 }, { top: 1700, height: 700 }];
  const desktop = journeyPath(1440, stops);
  const mobile = journeyPath(390, stops);
  expect(desktop).toMatch(/^M 1267\.2 576\.0/);
  expect(mobile).toMatch(/^M 339\.3 576\.0/);
  expect(desktop.match(/ C /g)).toHaveLength(5);
  expect(desktop).toContain("C 1267.2");
  expect(desktop).toContain("C 172.8");
  expect(journeyProgress(0, 800, 500, 2200)).toBe(0);
  expect(journeyProgress(2400, 800, 500, 2200)).toBe(1);
  expect(journeyProgress(1200, 800, 500, 2200)).toBeGreaterThan(0);
});

test("van follows one road in both scroll directions and survives layout changes", async ({ page }) => {
  await page.goto("/");
  const van = page.locator(".journey-road__van");
  await expect(page.locator(".home-page")).toHaveAttribute("data-journey-ready", "true");
  const atTop = await van.getAttribute("transform");
  await page.evaluate(() => window.scrollTo({ top: document.body.scrollHeight * .55, behavior: "instant" }));
  await expect.poll(() => van.getAttribute("transform")).not.toBe(atTop);
  const midway = await van.getAttribute("transform");
  const alignment = () => page.evaluate(() => {
    const path = document.querySelector<SVGPathElement>(".journey-road__centerline")!;
    const transform = document.querySelector(".journey-road__van")!.getAttribute("transform")!;
    const [, x, y] = transform.match(/translate\(([-\d.]+) ([-\d.]+)\)/)!.map(Number);
    let low = 0;
    let high = path.getTotalLength();
    for (let i = 0; i < 24; i++) {
      const middle = (low + high) / 2;
      if (path.getPointAtLength(middle).y < y) low = middle;
      else high = middle;
    }
    const point = path.getPointAtLength((low + high) / 2);
    return Math.hypot(point.x - x, point.y - y);
  });
  expect(await alignment()).toBeLessThan(1);
  const savedScroll = await page.evaluate(() => window.scrollY);
  await page.reload();
  await expect(page.locator(".home-page")).toHaveAttribute("data-journey-ready", "true");
  await page.evaluate((y) => window.scrollTo({ top: y, behavior: "instant" }), savedScroll);
  await expect.poll(() => van.getAttribute("transform")).toBe(midway);
  await page.evaluate(() => window.scrollTo({ top: 0, behavior: "instant" }));
  await expect.poll(() => van.getAttribute("transform")).toBe(atTop);

  const before = await page.locator(".journey-road__centerline").getAttribute("d");
  await page.getByRole("button", { name: "How will Treep work?" }).click();
  await page.getByRole("button", { name: "How will Treep work?" }).click();
  await expect.poll(() => page.locator(".journey-road__centerline").getAttribute("d")).not.toBe(before);
  await page.setViewportSize({ width: 390, height: 844 });
  await expect.poll(() => page.locator(".journey-road__svg").getAttribute("viewBox")).toMatch(/^0 0 390 /);
  expect(await alignment()).toBeLessThan(1);
});

test("reduced motion and no JavaScript keep a usable homepage", async ({ page, browser }) => {
  await page.emulateMedia({ reducedMotion: "reduce" });
  await page.goto("/");
  await expect(page.locator(".home-page")).toHaveAttribute("data-journey-ready", "true");
  const stationary = await page.locator(".journey-road__van").getAttribute("transform");
  await page.evaluate(() => window.scrollTo({ top: document.body.scrollHeight, behavior: "instant" }));
  await expect(page.locator(".journey-road__van")).toHaveAttribute("transform", stationary!);

  if (new URL(page.url()).port === "5174") return;
  const context = await browser.newContext({ javaScriptEnabled: false, baseURL: new URL(page.url()).origin });
  const staticPage = await context.newPage();
  await staticPage.goto("/");
  await expect(staticPage.getByRole("heading", { level: 1 })).toContainText("Your next trip.");
  await expect(staticPage.locator(".journey-road__svg")).toBeAttached();
  await context.close();
});
