import { spawnSync } from "node:child_process";
import path from "node:path";
import { fileURLToPath } from "node:url";

// Keep the CLI's raw diagnostic output out of logs. In particular,
// `firebase login:list --json` includes cached OAuth credentials.
const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "../..");
const firebaseBin = path.join(root, "node_modules/firebase-tools/lib/bin/firebase.js");
const result = spawnSync(process.execPath, [firebaseBin, "login:list"], {
  cwd: root,
  encoding: "utf8",
  timeout: 30_000,
});

if (result.error || result.status !== 0) {
  console.error("Firebase CLI identity check failed. Run `firebase login` locally and retry.");
  process.exitCode = 1;
} else {
  const accounts = [...`${result.stdout}\n${result.stderr}`.matchAll(/Logged in as ([^\s]+)/g)]
    .map((match) => match[1]);
  if (accounts.length === 0) {
    console.error("Firebase CLI has no authorized account. Run `firebase login` locally.");
    process.exitCode = 1;
  } else {
    for (const account of new Set(accounts)) console.log(`Firebase CLI cached account: ${account}`);
  }
}
