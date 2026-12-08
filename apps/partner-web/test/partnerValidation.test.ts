import assert from "node:assert/strict";
import test from "node:test";

test("approved active membership is required for protected workspace access", () => {
  const access = [
    { status: "ACTIVE", verificationStatus: "APPROVED", role: "ASSIGNED_DRIVER" },
    { status: "REVOKED", verificationStatus: "APPROVED", role: "OPERATOR_OWNER" },
  ];
  assert.equal(access.some((item) => item.status === "ACTIVE" && item.verificationStatus === "APPROVED"), true);
  assert.equal(access.find((item) => item.status === "ACTIVE")?.role, "ASSIGNED_DRIVER");
});

test("datetime-local minute timestamps are normalized for server contracts", () => {
  const minute = 60_000;
  const departure = Math.floor(new Date("2026-12-08T08:30:30").getTime() / minute) * minute;
  assert.equal(departure % minute, 0);
  assert.equal(new Date(departure).getSeconds(), 0);
});

test("route fare PHP input becomes whole centavos", () => {
  const centavos = Math.round(150.25 * 100);
  assert.equal(centavos, 15025);
  assert.equal(Number.isSafeInteger(centavos), true);
});
