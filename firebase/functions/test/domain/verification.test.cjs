const test = require("node:test");
const assert = require("node:assert/strict");
const {
  assertVerificationTransition,
  canTransitionVerification,
  isVerificationStatus,
} = require("../../lib/domain/verification.js");

test("verification state machine allows only documented transitions", () => {
  assert.equal(canTransitionVerification("DRAFT", "SUBMITTED"), true);
  assert.equal(canTransitionVerification("SUBMITTED", "UNDER_REVIEW"), true);
  assert.equal(canTransitionVerification("UNDER_REVIEW", "APPROVED"), true);
  assert.equal(canTransitionVerification("UNDER_REVIEW", "ADDITIONAL_INFORMATION_REQUIRED"), true);
  assert.equal(canTransitionVerification("ADDITIONAL_INFORMATION_REQUIRED", "DRAFT"), true);
  assert.equal(canTransitionVerification("REJECTED", "DRAFT"), true);
  assert.equal(canTransitionVerification("APPROVED", "SUBMITTED"), false);
  assert.equal(canTransitionVerification("SUSPENDED", "APPROVED"), false);
});

test("verification transition validation returns a structured state conflict", () => {
  assert.throws(
    () => assertVerificationTransition("APPROVED", "DRAFT"),
    (error) => error.code === "failed-precondition",
  );
  assert.equal(isVerificationStatus("ADDITIONAL_INFORMATION_REQUIRED"), true);
  assert.equal(isVerificationStatus("PUBLISHED"), false);
});
