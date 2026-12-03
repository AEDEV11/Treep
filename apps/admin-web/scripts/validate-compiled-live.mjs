import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import { readFile, readdir } from "node:fs/promises";
import { setTimeout as delay } from "node:timers/promises";
import { fileURLToPath } from "node:url";
import path from "node:path";
import { chromium, firefox, webkit } from "@playwright/test";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "../../../");
const adminDir = path.join(repoRoot, "apps/admin-web");
const origin = "http://127.0.0.1:4178";
const dist = path.join(adminDir, "dist");

async function assertLiveArtifact() {
  const index = await readFile(path.join(dist, "index.html"), "utf8");
  const assets = await readdir(path.join(dist, "assets"));
  const scripts = assets.filter((name) => name.endsWith(".js"));
  assert.ok(scripts.length, "compiled Admin JavaScript is missing");
  const javascript = (await Promise.all(scripts.map((name) => readFile(path.join(dist, "assets", name), "utf8")))).join("\n");
  assert.match(index, /assets\/index-[^" ]+\.js/, "compiled entry is missing");
  assert.match(javascript, /treep-c0e36/, "live project ID is missing from the compiled artifact");
  assert.match(javascript, /useEmulators\s*:\s*(?:false|!1)/, "compiled artifact must disable emulator connections");
}

async function waitForServer(server) {
  for (let attempt = 0; attempt < 60; attempt += 1) {
    if (server.exitCode !== null) throw new Error(`Admin preview exited with code ${server.exitCode}`);
    try {
      if ((await fetch(origin, { signal: AbortSignal.timeout(1000) })).ok) return;
    } catch {
      await delay(500);
    }
  }
  throw new Error("Compiled Admin preview did not start");
}

async function checkBrowser(label, engine) {
  let browser;
  try {
    browser = await engine.launch({ headless: true });
  } catch (error) {
    if (label !== "chromium" && /Executable doesn't exist|browserType\.launch:.*executable/i.test(String(error))) {
      console.log(`SKIP ${label}: browser executable unavailable`);
      return;
    }
    throw error;
  }
  try {
    for (const viewport of [{ width: 1440, height: 900 }, { width: 390, height: 844 }]) {
      const page = await browser.newPage({ viewport });
      const errors = [];
      const assetFailures = [];
      let loadedAssets = 0;
      page.on("pageerror", (error) => errors.push(error.message));
      page.on("console", (message) => {
        if (message.type() === "error") errors.push(message.text());
      });
      page.on("requestfailed", (request) => {
        if (request.url().startsWith(`${origin}/assets/`)) assetFailures.push(request.url());
      });
      page.on("response", (response) => {
        if (!response.url().startsWith(`${origin}/assets/`)) return;
        if (response.status() >= 400) assetFailures.push(`${response.status()} ${response.url()}`);
        else loadedAssets += 1;
      });
      const response = await page.goto(origin, { waitUntil: "domcontentloaded" });
      assert.equal(response?.status(), 200);
      await page.getByRole("heading", { name: "Sign in to Treep" }).waitFor();
      assert.ok(await page.locator("#root").evaluate((element) => element.children.length > 0), "Admin root is blank");
      assert.ok(loadedAssets > 0, "no compiled assets loaded");
      const width = await page.evaluate(() => document.documentElement.scrollWidth);
      assert.ok(width <= viewport.width + 1, `${label} has horizontal overflow at ${viewport.width}px`);
      await page.reload({ waitUntil: "domcontentloaded" });
      await page.getByRole("heading", { name: "Sign in to Treep" }).waitFor();
      assert.deepEqual(assetFailures, [], `${label} asset failures`);
      assert.deepEqual(errors, [], `${label} browser errors`);
      console.log(`PASS compiled live ${label} ${viewport.width}×${viewport.height}: render, reload, assets, no exceptions`);
      await page.close();
    }
  } finally {
    await browser.close();
  }
}

async function run() {
  await assertLiveArtifact();
  const viteBin = path.join(repoRoot, "node_modules/vite/bin/vite.js");
  const preview = spawn(process.execPath, [viteBin, "preview", "--host", "127.0.0.1", "--port", "4178", "--strictPort"], {
    cwd: adminDir,
    stdio: "inherit",
  });
  try {
    await waitForServer(preview);
    for (const [label, engine] of [["chromium", chromium], ["firefox", firefox], ["webkit", webkit]]) {
      await checkBrowser(label, engine);
    }
  } finally {
    preview.kill("SIGTERM");
  }
}

run().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
