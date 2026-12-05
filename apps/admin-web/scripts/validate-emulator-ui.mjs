import assert from "node:assert/strict";
import { randomBytes } from "node:crypto";
import { createRequire } from "node:module";
import { spawn, execFileSync } from "node:child_process";
import { mkdir } from "node:fs/promises";
import { setTimeout as delay } from "node:timers/promises";
import { fileURLToPath } from "node:url";
import path from "node:path";
import { initializeApp, deleteApp } from "firebase/app";
import { connectAuthEmulator, createUserWithEmailAndPassword, getAuth } from "firebase/auth";
import { connectFunctionsEmulator, getFunctions } from "firebase/functions";
import { connectStorageEmulator, getStorage, ref, uploadBytes } from "firebase/storage";
import { AxeBuilder } from "@axe-core/playwright";
import { chromium } from "@playwright/test";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "../../../");
const adminDir = path.join(repoRoot, "apps/admin-web");
const compiled = process.argv.includes("--compiled");
const origin = "http://127.0.0.1:5174";
const projectId = "demo-treep";
const screenshotDir = path.join(repoRoot, "docs/screenshots/super-admin-emulator-validation");
const runId = `${Date.now()}-${randomBytes(4).toString("hex")}`;
const suffix = runId.replaceAll("-", "");
const email = `treep-admin-${suffix}@example.test`;
const password = `Local-Only-${randomBytes(12).toString("hex")}!`;
const applicantEmail = `synthetic-applicant-${suffix}@example.test`;
const applicantPassword = `Local-Only-${randomBytes(12).toString("hex")}!`;
const firebaseConfig = {
  apiKey: "demo-api-key",
  appId: "1:000000000000:web:0000000000000000",
  projectId,
  storageBucket: "demo-treep.appspot.com",
};
const viewportSizes = [
  { width: 1920, height: 1080 },
  { width: 1440, height: 900 },
  { width: 1280, height: 800 },
  { width: 1024, height: 768 },
  { width: 768, height: 1024 },
  { width: 390, height: 844 },
];

const require = createRequire(new URL("../../../firebase/functions/package.json", import.meta.url));
const { initializeApp: initializeAdminApp, getApps: getAdminApps } = require("firebase-admin/app");
const { getAuth: getAdminAuth } = require("firebase-admin/auth");
const { FieldValue, Timestamp, getFirestore: getAdminFirestore } = require("firebase-admin/firestore");

function emulatorOnlyEnvironment() {
  if (process.env.GCLOUD_PROJECT && process.env.GCLOUD_PROJECT !== projectId) {
    throw new Error(`Refusing to run against ${process.env.GCLOUD_PROJECT}; this test only supports ${projectId}.`);
  }
  const endpointPorts = {
    FIREBASE_AUTH_EMULATOR_HOST: "9099",
    FIRESTORE_EMULATOR_HOST: "8080",
    FUNCTIONS_EMULATOR_HOST: "5001",
    STORAGE_EMULATOR_HOST: "9199",
  };
  const invalidEndpoints = Object.entries(endpointPorts).flatMap(([name, port]) => {
    const host = process.env[name];
    if (!host) return [];
    try {
      const endpoint = new URL(host.includes("://") ? host : `http://${host}`);
      const local = ["localhost", "127.0.0.1", "[::1]"].includes(endpoint.hostname);
      return !local || endpoint.protocol !== "http:" || endpoint.port !== port || endpoint.pathname !== "/"
        ? [`${name}=${host}`]
        : [];
    } catch {
      return [`${name}=${host}`];
    }
  });
  if (invalidEndpoints.length) {
    throw new Error(`Refusing non-loopback Firebase endpoints in the Admin UI test: ${invalidEndpoints.join(", ")}`);
  }
  process.env.GCLOUD_PROJECT = projectId;
  process.env.FIREBASE_AUTH_EMULATOR_HOST = "127.0.0.1:9099";
  process.env.FIRESTORE_EMULATOR_HOST = "127.0.0.1:8080";
  process.env.STORAGE_EMULATOR_HOST = "127.0.0.1:9199";
}

async function requireEmulators() {
  for (const port of [9099, 8080, 5001, 9199]) {
    try {
      await fetch(`http://127.0.0.1:${port}/`, { signal: AbortSignal.timeout(1500) });
    } catch {
      throw new Error(`Firebase Emulator port ${port} is not responding; use npm run test:admin:ui.`);
    }
  }
}

async function createClientAccount(label) {
  const app = initializeApp(firebaseConfig, `admin-ui-${label}-${runId}`);
  const auth = getAuth(app);
  connectAuthEmulator(auth, "http://127.0.0.1:9099", { disableWarnings: true });
  const account = await createUserWithEmailAndPassword(
    auth,
    label === "admin" ? email : applicantEmail,
    label === "admin" ? password : applicantPassword,
  );
  return { app, auth, uid: account.user.uid };
}

async function createSyntheticFixture() {
  const adminApp = getAdminApps().find((app) => app.name === `admin-ui-bootstrap-${runId}`)
    ?? initializeAdminApp({ projectId, storageBucket: "demo-treep.appspot.com" }, `admin-ui-bootstrap-${runId}`);
  const adminAuth = getAdminAuth(adminApp);
  const db = getAdminFirestore(adminApp);
  const adminAccount = await createClientAccount("admin");
  await adminAuth.updateUser(adminAccount.uid, { displayName: "Local Emulator Super Admin", emailVerified: true });
  execFileSync(process.execPath, [
    path.join(repoRoot, "scripts/emulator/bootstrap.mjs"),
    "admin",
    adminAccount.uid,
    "SUPER_ADMIN",
  ], {
    cwd: repoRoot,
    env: {
      ...process.env,
      GCLOUD_PROJECT: projectId,
      FIREBASE_AUTH_EMULATOR_HOST: "127.0.0.1:9099",
      FIRESTORE_EMULATOR_HOST: "127.0.0.1:8080",
    },
    stdio: "pipe",
  });

  const applicantAccount = await createClientAccount("applicant");
  await adminAuth.updateUser(applicantAccount.uid, { displayName: "Synthetic Test Applicant", emailVerified: true });
  await db.collection("users").doc(applicantAccount.uid).set({
    uid: applicantAccount.uid,
    accountStatus: "ACTIVE",
    displayName: "Synthetic Test Applicant",
    email: applicantEmail,
    emailVerified: true,
    phoneNumber: null,
    phoneVerified: false,
    platformRole: null,
    platformRoleVersion: 0,
    createdAt: FieldValue.serverTimestamp(),
    updatedAt: FieldValue.serverTimestamp(),
  });

  const storage = getStorage(applicantAccount.app);
  connectStorageEmulator(storage, "127.0.0.1", 9199);
  const fileId = `synthetic-file-${suffix}`;
  const documentId = `synthetic-document-${suffix}`;
  const requestIdForFile = `synthetic-request-000`;
  const operatorIdForFile = `synthetic-operator-000`;
  const now = Date.now();
  const documentPath = `verification/${applicantAccount.uid}/${requestIdForFile}/${documentId}/${fileId}`;

  const records = [
    { status: "DRAFT", partnerType: "INDEPENDENT_DRIVER", assigned: false, hasDocument: true },
    { status: "UNDER_REVIEW", partnerType: "FLEET_OPERATOR", assigned: true, history: true },
    { status: "UNDER_REVIEW", partnerType: "INDEPENDENT_DRIVER", assigned: true, history: true },
    { status: "UNDER_REVIEW", partnerType: "INDEPENDENT_DRIVER", assigned: true, history: true },
    { status: "UNDER_REVIEW", partnerType: "FLEET_OPERATOR", assigned: true, history: true },
    { status: "UNDER_REVIEW", partnerType: "FLEET_OPERATOR", assigned: true, history: true },
    { status: "ADDITIONAL_INFORMATION_REQUIRED", partnerType: "INDEPENDENT_DRIVER", assigned: true, history: true },
    { status: "APPROVED", partnerType: "INDEPENDENT_DRIVER", assigned: true, history: true },
    { status: "REJECTED", partnerType: "FLEET_OPERATOR", assigned: true, history: true },
    { status: "SUSPENDED", partnerType: "FLEET_OPERATOR", assigned: true, history: true },
    { status: "DRAFT", partnerType: "INDEPENDENT_DRIVER", assigned: false },
    { status: "EXPIRED", partnerType: "FLEET_OPERATOR", assigned: true, history: true },
    ...Array.from({ length: 15 }, () => ({ status: "SUBMITTED", partnerType: "INDEPENDENT_DRIVER", assigned: false })),
  ];

  const batch = db.batch();
  records.forEach((record, index) => {
    const requestId = `synthetic-request-${String(index).padStart(3, "0")}`;
    const operatorId = `synthetic-operator-${String(index).padStart(3, "0")}`;
    const applicantName = `Synthetic Applicant ${String(index).padStart(2, "0")}`;
    const submittedAt = Timestamp.fromMillis(now - index * 60_000);
    const requiredDocument = record.partnerType === "FLEET_OPERATOR" ? "BUSINESS_REGISTRATION" : "DRIVERS_LICENSE";
    const requestRef = db.collection("verificationRequests").doc(requestId);
    batch.set(requestRef, {
      requestId,
      applicantUid: applicantAccount.uid,
      applicantName,
      applicantNameSearch: applicantName.toLocaleLowerCase("en"),
      applicantEmail,
      applicantPhone: null,
      operatorId,
      partnerType: record.partnerType,
      status: record.status,
      revision: 1,
      requirementsVersion: "synthetic-checklist-v1",
      requiredDocuments: [requiredDocument],
      onboardingData: {
        legalName: applicantName,
        businessName: record.partnerType === "FLEET_OPERATOR" ? "Synthetic Test Transport" : null,
        addressLine: "123 Synthetic Test Road",
        cityOrMunicipality: "Quezon City",
        province: "Metro Manila",
      },
      assignedReviewerUid: record.assigned ? adminAccount.uid : null,
      decisionReason: ["APPROVED", "REJECTED", "SUSPENDED"].includes(record.status) ? "Synthetic fixture history note." : null,
      additionalInformation: record.status === "ADDITIONAL_INFORMATION_REQUIRED" ? "Synthetic fixture information request." : null,
      submittedAt,
      updatedAt: submittedAt,
      documentCount: record.hasDocument ? 1 : 0,
    });
    batch.set(db.collection("operators").doc(operatorId), {
      operatorId,
      ownerUid: applicantAccount.uid,
      partnerType: record.partnerType,
      status: record.status === "APPROVED" ? "ACTIVE" : record.status,
      verificationStatus: record.status,
      createdAt: submittedAt,
      updatedAt: submittedAt,
    });
    if (record.history) {
      batch.set(db.collection("verificationEvents").doc(`synthetic-event-${String(index).padStart(3, "0")}`), {
        requestId,
        applicantUid: applicantAccount.uid,
        actorUid: adminAccount.uid,
        action: "REVIEW_STARTED",
        fromStatus: "SUBMITTED",
        toStatus: record.status,
        reason: "Synthetic local review history.",
        revision: 1,
        createdAt: Timestamp.fromMillis(now - index * 60_000 + 5_000),
      });
    }
  });
  await batch.commit();
  const opsId = "aaa-phase3-browser-operator";
  const ops = db.collection("operators").doc(opsId);
  await Promise.all([
    ops.set({ displayName: "Synthetic Operations Fleet", partnerType: "FLEET_OPERATOR", status: "ACTIVE", verificationStatus: "APPROVED" }),
    ops.collection("vehicles").doc("TST890").set({ plate: "TST890", label: "Synthetic Operations Van", status: "ACTIVE" }),
    ops.collection("routes").doc("test-ops-route").set({
      name: "Synthetic Operations Route", status: "ACTIVE", origin: { label: "Origin" }, destination: { label: "Destination" },
    }),
    ops.collection("trips").doc("test-ops-trip").set({
      routeName: "Synthetic Operations Route", plate: "TST890", status: "PUBLISHED", departureAt: now + 3600000,
      passengerName: "Private oversight fixture",
    }),
    db.doc(`operatorMembers/${opsId}_synthetic-ops-driver`).set({
      operatorId: opsId, uid: "synthetic-ops-driver", role: "ASSIGNED_DRIVER", status: "ACTIVE",
    }),
    db.doc("users/synthetic-ops-driver").set({ displayName: "Synthetic Operations Driver", accountStatus: "ACTIVE" }),
    db.doc("auditLogs/synthetic-ops-publish").set({
      operatorId: opsId, action: "TRIP_PUBLISHED", targetId: "test-ops-trip", actorRole: "OPERATOR_OWNER",
      eventAt: Timestamp.fromMillis(now),
    }),
  ]);

  await uploadBytes(ref(storage, documentPath), new TextEncoder().encode(
    "%PDF-1.4\n% synthetic emulator-only Treep Admin UI fixture\n1 0 obj\n<< /Type /Catalog >>\nendobj\n%%EOF\n",
  ), { contentType: "application/pdf" });
  await db.collection("verificationRequests").doc(requestIdForFile).update({ status: "SUBMITTED" });
  await db.collection("operators").doc(operatorIdForFile).update({ status: "SUBMITTED", verificationStatus: "SUBMITTED" });
  await db.collection("verificationDocuments").doc(documentId).set({
    documentId,
    requestId: requestIdForFile,
    applicantUid: applicantAccount.uid,
    operatorId: operatorIdForFile,
    category: "DRIVERS_LICENSE",
    status: "RECEIVED",
    contentType: "application/pdf",
    sizeBytes: 108,
    storagePath: documentPath,
    revision: 1,
    malwareScanStatus: "NOT_SCANNED",
    createdAt: Timestamp.fromMillis(now),
  });

  await Promise.all([deleteApp(adminAccount.app), deleteApp(applicantAccount.app)]);
  return { adminUid: adminAccount.uid };
}

async function waitForServer(server) {
  for (let attempt = 0; attempt < 60; attempt += 1) {
    if (server.exitCode !== null) throw new Error(`Admin Vite server exited with code ${server.exitCode}.`);
    try {
      const response = await fetch(origin, { signal: AbortSignal.timeout(1000) });
      if (response.ok) return;
    } catch {
      await delay(500);
    }
  }
  throw new Error("Admin Vite emulator preview did not start on port 5174.");
}

async function assertAxe(page, label) {
  const result = await new AxeBuilder({ page })
    .withTags(["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"])
    .analyze();
  if (result.violations.length) {
    const details = result.violations.map((violation) => ({
      id: violation.id,
      impact: violation.impact,
      description: violation.description,
      nodes: violation.nodes.map((node) => ({ target: node.target, summary: node.failureSummary })),
    }));
    throw new Error(`${label} accessibility violations:\n${JSON.stringify(details, null, 2)}`);
  }
  console.log(`PASS axe ${label}: 0 WCAG 2.2 AA violations`);
}

async function assertNoHorizontalOverflow(page, label, viewport) {
  await page.evaluate(async () => {
    await document.fonts.ready;
    await new Promise((resolve) => requestAnimationFrame(() => requestAnimationFrame(resolve)));
  });
  const metrics = await page.evaluate(() => ({
    viewport: window.innerWidth,
    scrollX: window.scrollX,
    document: document.documentElement.scrollWidth,
    body: document.body.scrollWidth,
    font: getComputedStyle(document.querySelector("h1") ?? document.body).fontFamily,
    overflowNodes: Array.from(document.body.querySelectorAll("*"))
      .filter((element) => {
        const style = getComputedStyle(element);
        return style.display !== "none" && style.visibility !== "hidden" && element.getBoundingClientRect().right > window.innerWidth + 1;
      })
      .map((element) => ({
        tag: element.tagName,
        className: element.className?.baseVal ?? element.className,
        text: element.textContent?.trim().slice(0, 48),
        right: Math.round(element.getBoundingClientRect().right),
        width: Math.round(element.getBoundingClientRect().width),
        parent: element.parentElement ? {
          tag: element.parentElement.tagName,
          className: element.parentElement.className?.baseVal ?? element.parentElement.className,
          right: Math.round(element.parentElement.getBoundingClientRect().right),
          width: Math.round(element.parentElement.getBoundingClientRect().width),
        } : null,
      }))
      .sort((left, right) => right.right - left.right)
      .slice(0, 12),
    clipped: Array.from(document.querySelectorAll(".page-intro, .content-card, .dashboard-grid, .verification-drawer, .review-dialog"))
      .filter((element) => {
        if (getComputedStyle(element).display === "none") return false;
        const rect = element.getBoundingClientRect();
        return rect.left < -1 || rect.right > window.innerWidth + 1;
      })
      .map((element) => element.className),
  }));
  assert.ok(metrics.document <= viewport.width + 1, `${label} document overflows ${viewport.width}px: ${JSON.stringify(metrics)}`);
  assert.ok(metrics.body <= viewport.width + 1, `${label} body overflows ${viewport.width}px: ${JSON.stringify(metrics)}`);
  assert.deepEqual(metrics.clipped, [], `${label} has clipped content at ${viewport.width}px: ${JSON.stringify(metrics.clipped)}`);
  assert.match(metrics.font, /Plus Jakarta Sans/, `${label} should use the shared Treep font`);
  console.log(`PASS responsive ${label} ${viewport.width}×${viewport.height}`);
}

async function screenshot(page, name) {
  if (compiled) return;
  await page.screenshot({ path: path.join(screenshotDir, `${name}.png`), animations: "disabled" });
}

async function run() {
  emulatorOnlyEnvironment();
  await requireEmulators();
  await mkdir(screenshotDir, { recursive: true });

  const fixture = await createSyntheticFixture();
  const viteEnvironment = {
      ...process.env,
      VITE_TREEP_FIREBASE_PROJECT_ID: projectId,
      VITE_TREEP_FIREBASE_API_KEY: "demo-api-key",
      VITE_TREEP_FIREBASE_APPLICATION_ID: "1:000000000000:web:0000000000000000",
      VITE_TREEP_FIREBASE_STORAGE_BUCKET: "demo-treep.appspot.com",
      VITE_TREEP_FIREBASE_USE_EMULATORS: "true",
      VITE_TREEP_FIREBASE_EMULATOR_HOST: "127.0.0.1",
  };
  const viteBin = path.join(repoRoot, "node_modules/vite/bin/vite.js");
  if (compiled) {
    execFileSync(process.execPath, [viteBin, "build", "--mode", "development"], {
      cwd: adminDir,
      env: viteEnvironment,
      stdio: "inherit",
    });
  }
  const vite = spawn(process.execPath, [
    viteBin,
    ...(compiled ? ["preview"] : []),
    "--host",
    "127.0.0.1", "--port", "5174", "--strictPort", "--mode", "development",
  ], {
    cwd: adminDir,
    env: viteEnvironment,
    stdio: "inherit",
  });
  let browser;
  let page;
  const browserErrors = [];
  const expectedBrowserErrors = [];
  const assetFailures = [];
  try {
    await waitForServer(vite);
    browser = await chromium.launch({ headless: true });
    const context = await browser.newContext({ viewport: { width: 1440, height: 900 }, locale: "en-PH", timezoneId: "Asia/Manila" });
    page = await context.newPage();
    page.setDefaultTimeout(30_000);
    page.on("pageerror", (error) => browserErrors.push(error.message));
    page.on("requestfailed", (request) => {
      if (request.url().startsWith(`${origin}/assets/`)) assetFailures.push(request.url());
    });
    page.on("response", (response) => {
      if (response.url().startsWith(`${origin}/assets/`) && response.status() >= 400) assetFailures.push(`${response.status()} ${response.url()}`);
    });
    page.on("console", (message) => {
      if (message.type() !== "error") return;
      if (message.text().includes("500 (Internal Server Error)")) expectedBrowserErrors.push(message.text());
      else browserErrors.push(message.text());
    });

    await page.goto(origin, { waitUntil: "networkidle" });
    assert.equal(await page.title(), "Treep Admin | Verification management");
    await page.getByRole("heading", { name: "Sign in to Treep" }).waitFor();
    await screenshot(page, "login-1440x900");
    await assertAxe(page, "login");

    await page.keyboard.press("Tab");
    const firstTabTarget = await page.evaluate(() => document.activeElement?.getAttribute("aria-label") ?? document.activeElement?.textContent?.trim());
    assert.equal(firstTabTarget, "Treep public website", "login keyboard order should start at the public Treep link");
    await page.keyboard.press("Tab");
    assert.equal(await page.evaluate(() => document.activeElement?.id), "admin-email");
    await page.keyboard.press("Tab");
    assert.equal(await page.evaluate(() => document.activeElement?.id), "admin-password");
    console.log("PASS login keyboard order");

    await page.route("**/getVerificationDashboard", async (route) => {
      try {
        const response = await route.fetch();
        await delay(700);
        if (!page.isClosed()) await route.fulfill({ response });
      } catch (error) {
        if (!page.isClosed()) throw error;
      }
    });
    await page.getByLabel("Work email").fill(email);
    await page.getByLabel("Password").fill(password);
    await page.getByRole("button", { name: "Sign in" }).click();
    await page.getByRole("heading", { name: "Dashboard" }).waitFor();
    await page.locator(".metric-card__skeleton").first().waitFor({ state: "visible" });
    await screenshot(page, "dashboard-loading-1440x900");
    await page.locator(".metric-card__skeleton").first().waitFor({ state: "detached" });
    await page.unroute("**/getVerificationDashboard");

    const expectedCounts = [
      ["Awaiting review: 16", "Submitted and ready for review"],
      ["Under review: 5", "Currently being assessed"],
      ["Needs information: 1", "Waiting on applicant details"],
      ["Approved: 1", "Verification approved"],
      ["Rejected: 1", "Not approved after review"],
      ["Suspended: 1", "Operator access suspended"],
    ];
    for (const [accessibleName, description] of expectedCounts) {
      const card = page.getByRole("article", { name: accessibleName });
      await card.waitFor({ state: "visible" });
      assert.match(await card.innerText(), new RegExp(description));
    }
    await page.getByRole("heading", { name: "Recent applications" }).waitFor();
    await screenshot(page, "dashboard-1440x900");
    await assertAxe(page, "dashboard");

    await page.getByRole("button", { name: "Operations oversight" }).click();
    await page.getByRole("heading", { name: "Operator directory" }).waitFor();
    await page.getByRole("button", { name: "View Synthetic Operations Fleet" }).click();
    await page.getByText("Synthetic Operations Van", { exact: true }).waitFor();
    const operationsSection = page.getByLabel("Operational records");
    await operationsSection.selectOption("drivers");
    await page.getByText("Synthetic Operations Driver", { exact: true }).waitFor();
    await operationsSection.selectOption("routes");
    await page.getByText("Origin → Destination", { exact: true }).waitFor();
    await operationsSection.selectOption("trips");
    await page.getByRole("table", { name: "Trips" }).getByText("Synthetic Operations Route", { exact: true }).waitFor();
    assert.equal(await page.getByText("Private oversight fixture", { exact: true }).count(), 0);
    await operationsSection.selectOption("audit");
    await page.getByText(/trip published/i).waitFor();
    await assertAxe(page, "operations oversight");
    const operationsArtifacts = path.join(repoRoot, "build/reports/firebase");
    await mkdir(operationsArtifacts, { recursive: true });
    await page.screenshot({ path: path.join(operationsArtifacts, "admin-operations-desktop.png"), animations: "disabled" });
    const operationsMobile = { width: 390, height: 844 };
    await page.setViewportSize(operationsMobile);
    await assertNoHorizontalOverflow(page, "operations oversight", operationsMobile);
    const auditRecordLabel = await page.getByRole("cell", { name: /trip published/i })
      .evaluate((cell) => getComputedStyle(cell, "::before").content);
    assert.equal(auditRecordLabel, '"Record"', "mobile audit records should use their column label");
    console.log("PASS mobile audit record label");
    await assertAxe(page, "mobile operations oversight");
    await page.screenshot({ path: path.join(operationsArtifacts, "admin-operations-mobile.png"), animations: "disabled" });
    await page.setViewportSize({ width: 1440, height: 900 });
    await page.getByRole("button", { name: "Dashboard" }).click();
    await page.getByRole("article", { name: "Awaiting review: 16" }).waitFor();
    console.log("PASS operations oversight uses authorized emulator records");

    await page.route("**/getVerificationDashboard", async (route) => {
      try {
        const response = await route.fetch();
        if (!page.isClosed()) await route.fulfill({
          response,
          status: 500,
          body: JSON.stringify({ error: { status: "INTERNAL", message: "Synthetic emulator failure" } }),
        });
      } catch (error) {
        if (!page.isClosed()) throw error;
      }
    });
    await page.getByRole("button", { name: "Refresh verification status" }).click();
    await page.getByText("Status counts couldn’t load").waitFor();
    console.log("PASS dashboard error state and retry control");
    await page.unroute("**/getVerificationDashboard");
    await page.getByRole("button", { name: "Try again" }).click();
    await page.getByRole("article", { name: "Awaiting review: 16" }).waitFor();

    await page.getByRole("button", { name: "Collapse sidebar" }).click();
    assert.equal(await page.locator(".admin-sidebar").evaluate((element) => element.classList.contains("is-collapsed")), true);
    await screenshot(page, "dashboard-sidebar-collapsed-1440x900");
    await page.getByRole("button", { name: "Expand sidebar" }).click();
    console.log("PASS expanded and collapsed sidebar");

    await page.getByRole("button", { name: "Verification requests" }).click();
    await page.getByRole("heading", { name: "Verification applications" }).waitFor();
    await page.locator(".requests-table tbody tr").first().waitFor();
    assert.equal(await page.locator(".requests-table tbody tr").count(), 20, "queue should use backend page size 20");
    await page.getByRole("button", { name: "Next" }).click();
    await page.getByText("Page 2").waitFor();
    await page.getByRole("button", { name: "Previous" }).click();
    await page.getByText("Page 1").waitFor();
    console.log("PASS queue cursor pagination across 27 synthetic records");

    await page.getByLabel("Partner type").selectOption("FLEET_OPERATOR");
    await page.getByRole("button", { name: "Apply filters" }).click();
    await page.locator(".requests-table tbody tr").first().waitFor();
    assert.ok(await page.locator(".requests-table tbody tr").count() > 0);
    for (const text of await page.locator(".requests-table tbody tr").allInnerTexts()) {
      assert.match(text, /Fleet operator/i);
    }
    await page.getByLabel("Partner type").selectOption("ALL");

    const manilaDate = new Date().toLocaleDateString("en-CA", { timeZone: "Asia/Manila" });
    await page.getByLabel("Submitted after").fill(manilaDate);
    await page.getByLabel("Submitted before").fill(manilaDate);
    await page.getByRole("button", { name: "Apply filters" }).click();
    await page.locator(".requests-table tbody tr").first().waitFor();
    console.log("PASS status, partner type, and Manila date-range filters");

    await page.getByLabel("Submitted after").fill("");
    await page.getByLabel("Submitted before").fill("");
    await page.getByLabel("Applicant name").fill("No Such Synthetic Applicant");
    await page.getByRole("button", { name: "Apply filters" }).click();
    await page.getByText("No matching applications").waitFor();
    console.log("PASS filtered empty state");
    await page.getByLabel("Applicant name").fill("");
    await page.getByRole("button", { name: "Apply filters" }).click();
    await page.locator(".requests-table tbody tr").first().waitFor();
    await page.getByRole("heading", { name: "Verification applications" }).waitFor();
    await screenshot(page, "verification-queue-1440x900");
    await assertAxe(page, "verification queue");

    const sizesForResponsive = viewportSizes;
    for (const viewport of sizesForResponsive) {
      await page.setViewportSize(viewport);
      if (viewport.width === 390) await screenshot(page, "verification-queue-responsive-mobile-390x844");
      await assertNoHorizontalOverflow(page, "verification queue", viewport);
    }
    await page.setViewportSize({ width: 1440, height: 900 });

    const submittedRow = page.locator(".requests-table tbody tr").filter({ hasText: "Synthetic Applicant 00" });
    const detailsOpener = submittedRow.getByRole("button", { name: "View details" });
    await detailsOpener.focus();
    await detailsOpener.click();
    await page.getByRole("dialog", { name: "Synthetic Applicant 00" }).waitFor();
    await page.getByText("REVIEW STARTED").waitFor();
    await page.getByRole("button", { name: "Open securely" }).click();
    const pdfLink = page.getByRole("link", { name: "Open PDF in a new tab" });
    await pdfLink.waitFor();
    assert.match(await pdfLink.getAttribute("href") ?? "", /^blob:/, "private PDF should use a local object URL");
    await screenshot(page, "application-details-1440x900");
    await assertAxe(page, "application details drawer");
    for (const viewport of sizesForResponsive) {
      await page.setViewportSize(viewport);
      if (viewport.width === 390) await screenshot(page, "application-details-responsive-mobile-390x844");
      await assertNoHorizontalOverflow(page, "application details", viewport);
      assert.equal(await page.getByRole("dialog", { name: "Synthetic Applicant 00" }).isVisible(), true);
    }
    await page.setViewportSize({ width: 390, height: 844 });
    await screenshot(page, "application-details-mobile-390x844");
    await page.keyboard.press("Escape");
    await page.getByRole("dialog", { name: "Synthetic Applicant 00" }).waitFor({ state: "detached" });
    assert.equal(await submittedRow.getByRole("button", { name: "View details" }).evaluate((button) => document.activeElement === button), true, "drawer should restore focus to its opener");
    await page.setViewportSize({ width: 1440, height: 900 });
    console.log("PASS detail, audit history, authorized private PDF read, Escape, and focus restoration");

    async function openReview(requestIndex) {
      const row = page.locator(".requests-table tbody tr").filter({ hasText: `Synthetic Applicant ${String(requestIndex).padStart(2, "0")}` });
      await row.getByRole("button", { name: "View details" }).click();
      await page.getByRole("dialog", { name: `Synthetic Applicant ${String(requestIndex).padStart(2, "0")}` }).waitFor();
      return page.getByRole("dialog", { name: `Synthetic Applicant ${String(requestIndex).padStart(2, "0")}` });
    }

    const approveRow = page.locator(".requests-table tbody tr").filter({ hasText: "Synthetic Applicant 02" });
    const approveDrawer = await openReview(2);
    await approveDrawer.getByRole("button", { name: "Approve", exact: true }).click();
    await page.getByRole("alert").filter({ hasText: "Enter a review reason" }).waitFor();
    assert.equal(await page.getByRole("dialog", { name: "Approve application?" }).count(), 0, "empty reason must not open confirmation");
    await approveDrawer.locator("#review-reason").fill("Synthetic test approval after review.");
    await approveDrawer.getByRole("button", { name: "Approve", exact: true }).click();
    const approvalConfirmation = page.getByRole("dialog", { name: "Approve application?" });
    await approvalConfirmation.waitFor();
    await assertAxe(page, "approval confirmation");
    await screenshot(page, "review-confirmation-approval-1440x900");
    await approvalConfirmation.getByRole("button", { name: "Confirm approve application" }).click();
    await approveDrawer.getByRole("status").filter({ hasText: "Approve application was recorded." }).waitFor();
    await page.getByText("Approved", { exact: true }).first().waitFor();
    await page.getByRole("button", { name: "Close application details" }).click();
    assert.equal(await approveRow.getByRole("button", { name: "View details" }).evaluate((button) => document.activeElement === button), true, "drawer should restore focus to its original opener after the review refresh");
    console.log("PASS approval confirmation, required reason, callable action, and history refresh");

    const rejectDrawer = await openReview(3);
    await rejectDrawer.locator("#review-reason").fill("Synthetic test rejection after review.");
    await rejectDrawer.getByRole("button", { name: "Reject", exact: true }).click();
    const rejectionConfirmation = page.getByRole("dialog", { name: "Reject application?" });
    await rejectionConfirmation.waitFor();
    await assertAxe(page, "rejection confirmation");
    await rejectionConfirmation.getByRole("button", { name: "Confirm reject application" }).click();
    await rejectDrawer.getByRole("status").filter({ hasText: "Reject application was recorded." }).waitFor();
    await page.getByRole("button", { name: "Close application details" }).click();
    console.log("PASS rejection confirmation and callable action");

    const infoDrawer = await openReview(4);
    await infoDrawer.locator("#review-reason").fill("Synthetic test request: provide a clearer scan.");
    await infoDrawer.getByRole("button", { name: "Request information", exact: true }).click();
    const infoConfirmation = page.getByRole("dialog", { name: "Request information?" });
    await infoConfirmation.waitFor();
    await infoConfirmation.getByText("provide a clearer scan").waitFor();
    await infoConfirmation.getByRole("button", { name: "Confirm request information" }).click();
    await infoDrawer.getByRole("status").filter({ hasText: "Request information was recorded." }).waitFor();
    await page.getByRole("button", { name: "Close application details" }).click();
    console.log("PASS additional information confirmation and callable action");

    const suspendDrawer = await openReview(5);
    await suspendDrawer.locator("#review-reason").fill("Synthetic test suspension reason.");
    await suspendDrawer.getByRole("button", { name: "Suspend operator", exact: true }).click();
    const suspensionConfirmation = page.getByRole("dialog", { name: "Suspend operator?" });
    await suspensionConfirmation.waitFor();
    await suspensionConfirmation.getByRole("button", { name: "Confirm suspend operator" }).click();
    await suspendDrawer.getByRole("status").filter({ hasText: "Suspend operator was recorded." }).waitFor();
    await page.getByRole("button", { name: "Close application details" }).click();
    console.log("PASS super-admin suspension confirmation");

    await page.getByRole("button", { name: "Dashboard" }).click();
    await page.getByRole("heading", { name: "Dashboard" }).waitFor();
    await page.getByRole("article", { name: "Awaiting review: 15" }).waitFor();
    await page.getByRole("article", { name: "Under review: 2" }).waitFor();
    await page.getByRole("article", { name: "Needs information: 2" }).waitFor();
    await page.getByRole("article", { name: "Approved: 2" }).waitFor();
    await page.getByRole("article", { name: "Rejected: 2" }).waitFor();
    await page.getByRole("article", { name: "Suspended: 2" }).waitFor();
    await page.getByRole("button", { name: "Dismiss message" }).click();
    await screenshot(page, "dashboard-after-reviews-1440x900");
    console.log("PASS dashboard metrics reflect backend callables after synthetic decisions");

    for (const viewport of viewportSizes) {
      await page.setViewportSize(viewport);
      await page.evaluate(() => window.scrollTo({ top: 0, behavior: "instant" }));
      if (viewport.width === 390) {
        await assertAxe(page, "mobile dashboard");
        await screenshot(page, "dashboard-mobile-390x844");
      }
      await assertNoHorizontalOverflow(page, "dashboard", viewport);
    }

    await page.setViewportSize({ width: 390, height: 844 });
    await page.getByRole("button", { name: "Open navigation" }).click();
    await page.getByRole("dialog", { name: "Primary navigation" }).waitFor();
    assert.equal(await page.evaluate(() => document.activeElement?.getAttribute("aria-label")), "Close navigation");
    await assertAxe(page, "mobile navigation drawer");
    await screenshot(page, "mobile-navigation-390x844");
    await page.keyboard.press("Escape");
    await page.getByRole("dialog", { name: "Primary navigation" }).waitFor({ state: "detached" });
    assert.equal(await page.getByRole("button", { name: "Open navigation" }).evaluate((button) => document.activeElement === button), true, "mobile navigation should restore focus");
    await screenshot(page, "dashboard-mobile-390x844");
    await page.getByRole("button", { name: "Open navigation" }).click();
    await page.getByRole("button", { name: "Verification requests" }).last().click();
    await page.getByRole("heading", { name: "Verification applications" }).waitFor();
    await screenshot(page, "verification-queue-mobile-390x844");
    await assertAxe(page, "mobile verification queue");
    await assertNoHorizontalOverflow(page, "mobile verification queue", { width: 390, height: 844 });
    console.log("PASS mobile navigation, Escape, and focus restoration");

    await page.setViewportSize({ width: 1440, height: 900 });
    await page.reload({ waitUntil: "networkidle" });
    await page.getByRole("heading", { name: "Dashboard" }).waitFor();
    await page.locator(".account-menu > summary").click();
    await page.getByRole("button", { name: "Sign out securely" }).click();
    await page.getByRole("heading", { name: "Sign in to Treep" }).waitFor();
    await page.getByLabel("Work email").fill(email);
    await page.getByLabel("Password").fill(password);
    await page.getByRole("button", { name: "Sign in" }).click();
    await page.getByRole("heading", { name: "Dashboard" }).waitFor();
    await page.reload({ waitUntil: "networkidle" });
    await page.getByRole("heading", { name: "Dashboard" }).waitFor();
    console.log("PASS logout, fresh sign-in, and persisted-session restoration");

    assert.deepEqual(browserErrors, [], `unexpected browser console/page errors: ${JSON.stringify(browserErrors)}`);
    assert.deepEqual(assetFailures, [], `compiled asset requests failed: ${JSON.stringify(assetFailures)}`);
    assert.equal(expectedBrowserErrors.length, 1, "the synthetic dashboard error state should produce one expected HTTP 500 console entry");
    console.log("PASS no unexpected browser console or page errors");
    if (!compiled) console.log(`SCREENSHOTS ${screenshotDir}`);
    console.log(`ADMIN UID ${fixture.adminUid} (synthetic demo-treep emulator only)`);
  } finally {
    await page?.unrouteAll({ behavior: "ignoreErrors" }).catch(() => {});
    await browser?.close();
    vite.kill("SIGTERM");
    await deleteApp(getAdminApps().find((app) => app.name === `admin-ui-bootstrap-${runId}`)).catch(() => {});
  }
}

run().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
