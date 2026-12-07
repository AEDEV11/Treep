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

export function callableErrorMessage(error: unknown, fallback: string): string {
  if (!(typeof error === "object" && error !== null && "code" in error)) return fallback;
  const code = String((error as { code?: unknown }).code ?? "");
  const messages: Record<string, string> = {
    "unauthenticated": "Sign in again to continue.",
    "permission-denied": "This action is not allowed for your current Partner role.",
    "invalid-argument": "Check the form details and try again.",
    "failed-precondition": "Complete the required setup step before continuing.",
    "not-found": "The requested record is no longer available.",
    "already-exists": "This record already exists.",
    "resource-exhausted": "The request limit was reached. Please wait and try again.",
    "aborted": "This record changed. Refresh and try again.",
  };
  return messages[code.replace("functions/", "")] ?? fallback;
}
