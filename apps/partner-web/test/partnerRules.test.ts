import assert from "node:assert/strict";
import test from "node:test";
import { centavosToPesos, hasApprovedMembership, normalizePhilippineMobile } from "../src/core/domain/partnerRules.ts";

test("centavos convert without floating-point PHP arithmetic", () => {
  assert.equal(centavosToPesos(15025), 150.25);
  assert.throws(() => centavosToPesos(-1), RangeError);
});

test("only active approved memberships grant partner operations", () => {
  assert.equal(hasApprovedMembership([{ status: "ACTIVE", verificationStatus: "APPROVED" }]), true);
  assert.equal(hasApprovedMembership([{ status: "REVOKED", verificationStatus: "APPROVED" }]), false);
  assert.equal(hasApprovedMembership([{ status: "ACTIVE", verificationStatus: "SUBMITTED" }]), false);
});

test("Philippine mobile values normalize to E.164", () => {
  assert.equal(normalizePhilippineMobile("0917 123 4567"), "+639171234567");
  assert.equal(normalizePhilippineMobile("639171234567"), "+639171234567");
  assert.equal(normalizePhilippineMobile("+639171234567"), "+639171234567");
});
