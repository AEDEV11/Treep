import { HttpsError } from "firebase-functions/v2/https";

export type VerificationStatus =
  | "DRAFT"
  | "SUBMITTED"
  | "UNDER_REVIEW"
  | "ADDITIONAL_INFORMATION_REQUIRED"
  | "APPROVED"
  | "REJECTED"
  | "SUSPENDED"
  | "EXPIRED";

const allowedTransitions: Record<VerificationStatus, readonly VerificationStatus[]> = {
  DRAFT: ["SUBMITTED", "EXPIRED"],
  SUBMITTED: ["UNDER_REVIEW", "EXPIRED"],
  UNDER_REVIEW: ["ADDITIONAL_INFORMATION_REQUIRED", "APPROVED", "REJECTED", "SUSPENDED", "EXPIRED"],
  ADDITIONAL_INFORMATION_REQUIRED: ["DRAFT", "SUBMITTED", "EXPIRED"],
  APPROVED: ["SUSPENDED", "EXPIRED"],
  REJECTED: ["DRAFT", "EXPIRED"],
  SUSPENDED: [],
  EXPIRED: ["DRAFT"],
};

export function canTransitionVerification(
  from: VerificationStatus,
  to: VerificationStatus,
): boolean {
  return allowedTransitions[from].includes(to);
}

export function assertVerificationTransition(
  from: VerificationStatus,
  to: VerificationStatus,
): void {
  if (!canTransitionVerification(from, to)) {
    throw new HttpsError("failed-precondition", `Verification cannot transition from ${from} to ${to}.`);
  }
}

export function isVerificationStatus(value: unknown): value is VerificationStatus {
  return typeof value === "string" && value in allowedTransitions;
}
