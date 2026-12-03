import { spawnSync } from "node:child_process";
import path from "node:path";
import { fileURLToPath } from "node:url";

const ANSI_ESCAPE_PATTERN = /\u001B(?:\[[0-?]*[ -/]*[@-~]|\][^\u0007\u001B]*(?:\u0007|\u001B\\)|[PX^_][\s\S]*?\u001B\\|[@-_])/g;
const EMAIL_TOKEN_PATTERN = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

/**
 * Extracts only sanitized account email addresses from `firebase login:list` text output.
 * Never returns raw CLI output, JSON payloads, or OAuth/JWT token substrings.
 */
export function extractSafeCliAccounts(rawOutput) {
  if (typeof rawOutput !== "string" || rawOutput.length === 0) {
    return [];
  }
  const cleaned = rawOutput.replace(ANSI_ESCAPE_PATTERN, "");
  const discovered = new Set();

  for (const line of cleaned.split(/\r?\n/)) {
    const trimmed = line.trim();
    const loggedInMatch = trimmed.match(/Logged in as\s+([^\s,]+)/i);
    if (loggedInMatch && EMAIL_TOKEN_PATTERN.test(loggedInMatch[1])) {
      discovered.add(loggedInMatch[1]);
      continue;
    }
    const listItemMatch = trimmed.match(/^[-*]\s+([^\s,]+)/);
    if (listItemMatch && EMAIL_TOKEN_PATTERN.test(listItemMatch[1])) {
      discovered.add(listItemMatch[1]);
    }
  }

  return [...discovered];
}

export function runCliIdentityCheck() {
  if (process.argv.slice(2).some((arg) => arg.includes("json") || arg.includes("debug"))) {
    console.error("Refusing JSON or debug flags on Firebase identity check to prevent credential exposure.");
    process.exitCode = 1;
    return;
  }

  if (process.env.FIREBASE_TOKEN) {
    console.warn("Notice: FIREBASE_TOKEN environment variable is set (value redacted).");
  }

  const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "../..");
  const firebaseBin = path.join(root, "node_modules/firebase-tools/lib/bin/firebase.js");
  const env = { ...process.env, FORCE_COLOR: "0", NO_COLOR: "1" };
  delete env.FIREBASE_TOKEN;

  const result = spawnSync(process.execPath, [firebaseBin, "login:list"], {
    cwd: root,
    env,
    encoding: "utf8",
    timeout: 30_000,
  });

  if (result.error || result.status !== 0) {
    console.error("Firebase CLI identity check failed. Run `firebase login` locally and retry.");
    process.exitCode = 1;
    return;
  }

  const accounts = extractSafeCliAccounts(`${result.stdout}\n${result.stderr}`);
  if (accounts.length === 0) {
    console.error("Firebase CLI has no authorized account. Run `firebase login` locally.");
    process.exitCode = 1;
    return;
  }

  for (const account of accounts) {
    console.log(`Firebase CLI cached account: ${account}`);
  }
}

const isDirectExecution =
  process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url);

if (isDirectExecution) {
  runCliIdentityCheck();
}
