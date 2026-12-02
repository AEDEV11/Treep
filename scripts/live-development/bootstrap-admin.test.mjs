import assert from "node:assert/strict";
import test from "node:test";
import { buildAdminProfileSeed, normalizeEmail } from "./admin-profile.mjs";

test("trusted Admin bootstrap creates only a private active canonical profile seed", () => {
  const serverTimestamp = { sentinel: "server timestamp" };
  const profile = buildAdminProfileSeed({
    uid: "authorized-uid",
    displayName: "Treep Admin",
    email: "admin@example.test",
    emailVerified: true,
    phoneNumber: null,
    providerData: [{ providerId: "google.com" }],
  }, serverTimestamp);

  assert.deepEqual(profile, {
    uid: "authorized-uid",
    displayName: "Treep Admin",
    email: "admin@example.test",
    emailVerified: true,
    phoneNumber: null,
    phoneVerified: false,
    providerIds: ["google.com"],
    accountStatus: "ACTIVE",
    preferredLanguage: "en",
    profileCompleted: false,
    createdAt: serverTimestamp,
    updatedAt: serverTimestamp,
  });
  assert.equal("acceptedTermsVersion" in profile, false);
  assert.equal("acceptedPrivacyVersion" in profile, false);
  assert.equal("platformRole" in profile, false);
});

test("bootstrap email matching normalizes case and surrounding whitespace", () => {
  assert.equal(normalizeEmail("  ADMIN@example.test "), "admin@example.test");
});
