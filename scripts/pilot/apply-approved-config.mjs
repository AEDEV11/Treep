import assert from "node:assert/strict";
import { createRequire } from "node:module";
import { readFile } from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "../..");
const artifactPath = path.join(repoRoot, "config/pilot/occidental-mindoro.json");
const artifact = JSON.parse(await readFile(artifactPath, "utf8"));
const approvedTarget = "treep-c0e36";
const validationProject = "demo-treep";
const loopbackHost = "127.0.0.1:8080";
const require = createRequire(new URL("../../firebase/functions/package.json", import.meta.url));
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const approvedNames = [
  "Abra de Ilog",
  "Calintaan",
  "Looc",
  "Lubang",
  "Magsaysay",
  "Mamburao",
  "Paluan",
  "Rizal",
  "Sablayan",
  "San Jose",
  "Santa Cruz",
];

function parseArguments(args) {
  let mode = "dry-run";
  let project;
  let host;
  let modeSeen = false;
  for (let index = 0; index < args.length; index += 1) {
    const argument = args[index];
    if (argument === "--dry-run" || argument === "--apply") {
      if (modeSeen) throw new Error("Choose only one of --dry-run or --apply.");
      mode = argument === "--apply" ? "apply" : "dry-run";
      modeSeen = true;
    } else if (argument === "--project" || argument === "--host") {
      const value = args[index + 1];
      if (!value || value.startsWith("--")) throw new Error(`${argument} needs a value.`);
      if (argument === "--project") project = value;
      else host = value;
      index += 1;
    } else {
      throw new Error(`Unsupported argument: ${argument}`);
    }
  }
  return { mode, project, host };
}

function normalizedName(value) {
  return value.normalize("NFKD").replace(/\p{M}/gu, "").trim().replace(/\s+/gu, " ").toLocaleLowerCase("en-PH");
}

function validateArtifact() {
  assert.equal(artifact.schemaVersion, 1, "Unsupported pilot configuration schema.");
  assert.equal(artifact.targetProjectId, approvedTarget, "Unexpected configuration target.");
  assert.equal(artifact.validationProjectId, validationProject, "Unexpected validation project.");
  assert.equal(artifact.province, "Occidental Mindoro", "Unexpected locality scope.");
  assert.equal(artifact.serviceLocalities.length, 11, "The approved pilot requires exactly 11 localities.");
  assert.deepEqual(artifact.serviceLocalities.map(locality => locality.name), approvedNames,
    "Localities must match the approved catalog in canonical order.");

  const ids = new Set();
  const names = new Set();
  for (const locality of artifact.serviceLocalities) {
    assert.match(locality.id, /^occidental-mindoro-[a-z0-9]+(?:-[a-z0-9]+)*$/u, "Locality ID is not a stable scoped slug.");
    const idSuffix = locality.name.toLocaleLowerCase("en-PH").replace(/[^a-z0-9]+/gu, "-").replace(/^-|-$/gu, "");
    assert.equal(locality.id, `occidental-mindoro-${idSuffix}`, "Locality ID must be the stable slug of its canonical name.");
    assert.equal(locality.status, "ACTIVE", `${locality.id} must be eligible for active routes.`);
    assert.ok(locality.name.trim(), `${locality.id} needs a canonical name.`);
    const key = normalizedName(locality.name);
    assert.ok(!ids.has(locality.id), `Duplicate locality ID: ${locality.id}`);
    assert.ok(!names.has(key), `Duplicate canonical locality name: ${locality.name}`);
    ids.add(locality.id);
    names.add(key);
  }

  const turnaround = artifact.platformSettings.tripOperations.turnaroundMinutes;
  assert.ok(Number.isSafeInteger(turnaround) && turnaround === 30, "The approved turnaround must be exactly 30 minutes.");
}

function assertEmulatorTarget({ mode, project, host }) {
  if (project !== validationProject) throw new Error(`Refusing project ${project ?? "(unspecified)"}; only ${validationProject} is allowed.`);
  if (host !== loopbackHost) throw new Error(`Refusing host ${host ?? "(unspecified)"}; only ${loopbackHost} is allowed.`);
  if (process.env.FIREBASE_TOKEN !== undefined || process.env.GOOGLE_APPLICATION_CREDENTIALS !== undefined) {
    throw new Error("Refusing credential-bearing Firebase environment variables. Unset them before running this local-only tool.");
  }
  if (process.env.GCLOUD_PROJECT && process.env.GCLOUD_PROJECT !== validationProject) {
    throw new Error(`Refusing GCLOUD_PROJECT outside ${validationProject}.`);
  }
  if (process.env.FIRESTORE_EMULATOR_HOST && process.env.FIRESTORE_EMULATOR_HOST !== loopbackHost) {
    throw new Error(`Refusing FIRESTORE_EMULATOR_HOST outside ${loopbackHost}.`);
  }
  if (mode === "apply" && (!project || !host)) {
    throw new Error("Apply requires explicit --project demo-treep and --host 127.0.0.1:8080.");
  }
}

async function main() {
  const args = parseArguments(process.argv.slice(2));
  const project = args.project ?? validationProject;
  const host = args.host ?? loopbackHost;
  validateArtifact();
  assertEmulatorTarget({ ...args, project, host });
  if (args.mode === "apply" && (!args.project || !args.host)) {
    throw new Error("Apply requires explicit --project demo-treep and --host 127.0.0.1:8080.");
  }

  if (args.mode === "dry-run") {
    console.log(`DRY RUN: 11 active localities and a 30-minute turnaround are ready for ${validationProject} at ${loopbackHost}. No writes made.`);
    return;
  }

  process.env.GCLOUD_PROJECT = validationProject;
  process.env.FIRESTORE_EMULATOR_HOST = loopbackHost;
  const app = initializeApp({ projectId: validationProject }, `pilot-config-${process.pid}`);
  try {
    const db = getFirestore(app);
    for (const locality of artifact.serviceLocalities) {
      await db.collection("serviceLocalities").doc(locality.id).set({
        name: locality.name,
        status: locality.status,
      }, { merge: true });
    }
    await db.collection("platformSettings").doc("tripOperations").set({ turnaroundMinutes: 30 }, { merge: true });

    for (const locality of artifact.serviceLocalities) {
      const saved = await db.collection("serviceLocalities").doc(locality.id).get();
      assert.equal(saved.get("name"), locality.name, `Readback name mismatch for ${locality.id}.`);
      assert.equal(saved.get("status"), "ACTIVE", `Readback eligibility mismatch for ${locality.id}.`);
    }
    const settings = await db.collection("platformSettings").doc("tripOperations").get();
    assert.equal(settings.get("turnaroundMinutes"), 30, "Readback turnaround mismatch.");
    console.log(`VALIDATED: exactly 11 unique active locality records and a 30-minute turnaround in ${validationProject}; live project ${approvedTarget} was not contacted.`);
  } finally {
    await app.delete();
  }
}

await main();
