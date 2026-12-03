import assert from "node:assert/strict";
import test from "node:test";
import { extractSafeCliAccounts } from "./firebase-cli-identity.mjs";

test("extractSafeCliAccounts strips ANSI styles and OSC hyperlinks from multi-account output", () => {
  const oscLinkedAccount =
    "\u001b]8;;https://example.com\u001b\\- linked@example.net\u001b]8;;\u001b\\";
  const sampleOutput = [
    "\u001b[32m✔\u001b[39m Logged in as \u001b[1mowner@example.com\u001b[22m",
    "",
    "Other available accounts",
    "- reviewer@example.com",
    "* ops@example.org",
    "- reviewer@example.com",
    oscLinkedAccount,
  ].join("\n");

  assert.deepEqual(extractSafeCliAccounts(sampleOutput), [
    "owner@example.com",
    "reviewer@example.com",
    "ops@example.org",
    "linked@example.net",
  ]);
});

test("extractSafeCliAccounts never emits OAuth tokens, refresh tokens, or JSON fields", () => {
  const syntheticAccess = ["ya29", "synthetic_placeholder_not_a_secret"].join(".");
  const syntheticRefresh = ["1//0g", "synthetic_placeholder_not_a_secret"].join("");
  const syntheticJwt = ["eyJ0ZXN0", "eyJzdWIi", "c2ln"].join(".");
  const accidentalSensitiveOutput = JSON.stringify({
    status: "success",
    result: [
      {
        user: { email: "owner@example.com" },
        tokens: {
          access_token: syntheticAccess,
          refresh_token: syntheticRefresh,
          id_token: syntheticJwt,
        },
      },
    ],
  });

  const extracted = extractSafeCliAccounts(accidentalSensitiveOutput);
  assert.deepEqual(extracted, []);
});
