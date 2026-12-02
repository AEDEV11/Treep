export function buildAdminProfileSeed(user, serverTimestamp) {
  return {
    uid: user.uid,
    displayName: user.displayName?.trim() ?? "",
    email: user.email ?? null,
    emailVerified: user.emailVerified === true,
    phoneNumber: user.phoneNumber ?? null,
    phoneVerified: Boolean(user.phoneNumber),
    providerIds: user.providerData.map((provider) => provider.providerId),
    accountStatus: "ACTIVE",
    preferredLanguage: "en",
    profileCompleted: false,
    createdAt: serverTimestamp,
    updatedAt: serverTimestamp,
  };
}

export function normalizeEmail(email) {
  return typeof email === "string" ? email.trim().toLowerCase() : "";
}
