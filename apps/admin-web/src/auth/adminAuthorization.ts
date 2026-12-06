import type { PlatformRole } from "../types";

const verificationReviewRoles = new Set<PlatformRole>(["SUPER_ADMIN", "VERIFICATION_STAFF"]);

export function platformRoleFromClaim(value: unknown): PlatformRole | null {
  return value === "SUPER_ADMIN" || value === "VERIFICATION_STAFF" || value === "SUPPORT_STAFF" ? value : null;
}

export function hasVerificationReviewAccess(role: PlatformRole | null): boolean {
  return role !== null && verificationReviewRoles.has(role);
}

export function noAdminAccessMessage(email?: string | null): string {
  const identity = email ? ` as ${email}` : "";
  return `Google sign-in succeeded${identity}, but this account has not been granted Treep Admin access.`;
}

export function messageFor(error: unknown): string {
  const code = typeof error === "object" && error !== null && "code" in error && typeof error.code === "string"
    ? error.code
    : "";
  const message = typeof error === "object" && error !== null && "message" in error && typeof error.message === "string"
    ? error.message.replace(/^Firebase: /, "")
    : "";

  if (code === "auth/unauthorized-domain") return "Google sign-in is not authorized for this website domain. Contact a Treep administrator.";
  if (code === "auth/popup-blocked") return "Your browser blocked the Google sign-in window. Allow pop-ups for this site and try again.";
  if (code === "auth/popup-closed-by-user") return "Google sign-in was cancelled. Try again when you are ready.";
  if (code === "auth/user-disabled") return "This Google account is disabled for Treep. Contact a Treep administrator.";
  if (code === "auth/user-token-expired" || code === "auth/invalid-user-token" || code === "functions/unauthenticated" || code === "auth/id-token-expired") {
    return "Your Admin session expired or changed. Sign in again to refresh your access.";
  }
  if (code === "auth/network-request-failed" || code === "functions/unavailable" || code === "unavailable") {
    return "A network issue interrupted the request. Check your connection and try again.";
  }
  if (code === "auth/too-many-requests") return "Sign-in is temporarily rate limited. Wait a moment and try again.";
  if (/app.?check/i.test(code) || /app.?check/i.test(message)) {
    return "Firebase App Check could not verify this request. Retry from an authorized Admin domain or contact a Treep administrator.";
  }
  if (code === "storage/unauthorized") {
    return "Your Admin account cannot access this private document. Ask a Treep administrator to verify Storage access.";
  }
  if (code === "storage/object-not-found") {
    return "The private document file is unavailable. Ask a Treep administrator to check the stored document.";
  }
  if (code === "storage/retry-limit-exceeded" || code === "storage/network-request-failed" || code === "storage/server-file-wrong-size") {
    return "The private document could not be downloaded. Check your connection and retry.";
  }
  if (code === "storage/canceled") return "The private document download was cancelled. Retry if you still need to view it.";
  if (code.startsWith("storage/")) {
    return "The private document could not be opened. Ask a Treep administrator to review its Storage status.";
  }
  if (code === "functions/permission-denied" || code === "permission-denied") {
    return "The server denied this operation because the current account or role is not authorized.";
  }
  if (code === "functions/invalid-argument") return "Some filter or review information is invalid. Check the fields and try again.";
  if (code === "functions/internal" || code === "functions/unknown" || code === "functions/deadline-exceeded") {
    return "The Treep Admin service could not complete this request. Try again shortly.";
  }
  if (/Google sign-in succeeded/i.test(message) || /current role does not include/i.test(message)) return message;
  if (code.startsWith("auth/")) return "Google sign-in could not be completed. Check your account and try again.";
  if (message && !code && message.length <= 220) return message;
  return "The request could not be completed. Try again or sign in again.";
}
