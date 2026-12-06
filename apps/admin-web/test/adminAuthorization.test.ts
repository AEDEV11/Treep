import assert from "node:assert/strict";
import test from "node:test";
import { messageFor } from "../src/auth/adminAuthorization.ts";

test("private document access errors are actionable without exposing backend details", () => {
  const message = messageFor({
    code: "storage/unauthorized",
    message: "User lacks permission for private/path/or-sensitive-details",
  });

  assert.match(message, /Admin account cannot access this private document/i);
  assert.doesNotMatch(message, /private\/path|lacks permission/i);
});

test("missing private documents get a distinct safe message", () => {
  assert.match(messageFor({ code: "storage/object-not-found" }), /file is unavailable/i);
});

test("transient private document download failures suggest retrying", () => {
  assert.match(messageFor({ code: "storage/retry-limit-exceeded" }), /connection and retry/i);
  assert.match(messageFor({ code: "storage/network-request-failed" }), /connection and retry/i);
});

test("unknown Storage errors do not fall back to raw SDK messages", () => {
  const message = messageFor({
    code: "storage/internal-error",
    message: "Raw SDK response with private metadata",
  });

  assert.match(message, /review its Storage status/i);
  assert.doesNotMatch(message, /Raw SDK response|private metadata/i);
});
