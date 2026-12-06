import { spawnSync } from "node:child_process";
import { readFileSync } from "node:fs";

const project = "treep-c0e36";
const packageName = "com.aedev.treep.dev";
const signingSha1 = "585b6483fcedceacb41512a16ac6ae88fd4da62e";
const configPath = new URL("../../android/app-passenger/src/dev/google-services.json", import.meta.url);
const env = { ...process.env, CLOUDSDK_CORE_LOG_HTTP: "false", CLOUDSDK_CORE_VERBOSITY: "error" };
delete env.FIREBASE_TOKEN;

function gcloud(args, description) {
  const result = spawnSync("gcloud", [...args, "--quiet"], {
    env,
    encoding: "utf8",
    stdio: ["ignore", "pipe", "pipe"],
    timeout: 30_000,
  });
  if (result.status !== 0 || !result.stdout?.trim()) throw new Error(description);
  return result.stdout.trim();
}

async function get(path, params, token, step) {
  const url = new URL(path, "https://apikeys.googleapis.com");
  url.search = new URLSearchParams(params).toString();
  const response = await fetch(url, {
    headers: { Authorization: `Bearer ${token}` },
    redirect: "error",
    signal: AbortSignal.timeout(15_000),
  }).catch(() => {
    throw new Error(`${step}: Google Cloud API request unavailable.`);
  });
  if (!response.ok) {
    await response.body?.cancel();
    throw new Error(`${step}: HTTP ${response.status}.`);
  }
  return response.json().catch(() => {
    throw new Error(`${step}: invalid metadata response.`);
  });
}

try {
  let config;
  try {
    config = JSON.parse(readFileSync(configPath, "utf8"));
  } catch {
    throw new Error("Cannot read the local Passenger Firebase configuration.");
  }
  if (config.project_info?.project_id !== project) throw new Error("Unexpected Firebase project in local config.");
  const clients = config.client?.filter(
    (client) => client.client_info?.android_client_info?.package_name === packageName,
  );
  const key = clients?.length === 1 ? clients[0].api_key?.[0]?.current_key : null;
  if (typeof key !== "string" || !key.trim()) throw new Error("Passenger dev key is missing from local config.");

  const number = gcloud(
    ["projects", "describe", project, "--format=value(projectNumber)"],
    "Could not verify access to treep-c0e36 using the active gcloud account.",
  );
  if (!/^\d+$/.test(number)) throw new Error("Unexpected project number.");
  const token = gcloud(
    ["auth", "print-access-token", "--project", project],
    "Could not obtain an access token for the active gcloud account.",
  );
  const match = await get("/v2/keys:lookupKey", { keyString: key }, token, "Passenger key lookup");
  if (typeof match.name !== "string" ||
      !new RegExp(`^projects/${number}/locations/global/keys/[a-zA-Z0-9_-]+$`).test(match.name)) {
    throw new Error("Passenger key does not map to a key in treep-c0e36.");
  }
  const metadata = await get(
    `/v2/${match.name}`,
    { fields: "name,restrictions" },
    token,
    "Passenger key metadata",
  );
  const restrictions = metadata.restrictions ?? {};
  const android = restrictions.androidKeyRestrictions;
  const entries = android?.allowedApplications ?? [];
  const targets = restrictions.apiTargets ?? [];
  function apiAccess(service) {
    if (targets.length === 0) return "no-api-allowlist";
    const target = targets.find((entry) => entry.service === service);
    if (!target) return "absent-from-allowlist";
    return target.methods?.length ? "method-restricted" : "allowed";
  }

  console.log(JSON.stringify({
    project,
    packageName,
    keyResourceId: match.name.split("/").at(-1),
    applicationRestriction: android ? "Android" :
      restrictions.browserKeyRestrictions ? "website" :
      restrictions.iosKeyRestrictions ? "iOS" :
      restrictions.serverKeyRestrictions ? "server" : "none",
    androidEntryCount: entries.length,
    passengerPackageListed: entries.some((entry) => entry.packageName === packageName),
    passengerSigningPairListed: entries.some((entry) =>
      entry.packageName === packageName &&
      entry.sha1Fingerprint?.replaceAll(":", "").toLowerCase() === signingSha1
    ),
    identityToolkit: apiAccess("identitytoolkit.googleapis.com"),
    secureToken: apiAccess("securetoken.googleapis.com"),
  }, null, 2));
} catch (error) {
  const message = error instanceof Error ? error.message : "";
  // Only print messages produced by this diagnostic. Never print CLI or HTTP response contents.
  const safe = /^(Cannot read|Unexpected Firebase project|Passenger dev key is missing|Could not verify access|Unexpected project number|Could not obtain an access token|Passenger key does not map|Passenger key (lookup|metadata): (HTTP \d{3}|Google Cloud API request unavailable|invalid metadata response))/.test(message);
  console.error(safe ? message : "Passenger key diagnostic failed.");
  process.exitCode = 1;
}
