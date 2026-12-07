export function centavosToPesos(centavos: number): number {
  if (!Number.isSafeInteger(centavos) || centavos < 0) throw new RangeError("Centavos must be a non-negative safe integer.");
  return centavos / 100;
}

export function hasApprovedMembership(
  memberships: Array<{ status: string; verificationStatus: string }>,
): boolean {
  return memberships.some((membership) =>
    membership.status === "ACTIVE" && membership.verificationStatus === "APPROVED");
}

export function normalizePhilippineMobile(value: string): string {
  const digits = value.trim().replace(/[ ()-]/g, "");
  if (digits.startsWith("+")) return digits;
  if (digits.startsWith("63")) return `+${digits}`;
  return `+63${digits.replace(/^0/, "")}`;
}
