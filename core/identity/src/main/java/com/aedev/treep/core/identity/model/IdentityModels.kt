package com.aedev.treep.core.identity.model

enum class AccountStatus { ACTIVE, SUSPENDED, DELETION_REQUESTED }

enum class PartnerType { INDEPENDENT_DRIVER, FLEET_OPERATOR, ASSIGNED_DRIVER }

enum class UserCapability { PASSENGER, PARTNER_ONBOARDING }

enum class OperatorMembershipRole { OPERATOR_OWNER, INDEPENDENT_DRIVER, ASSIGNED_DRIVER }

enum class PlatformRole { SUPER_ADMIN, VERIFICATION_STAFF, SUPPORT_STAFF }

enum class PlatformPermission {
    REVIEW_VERIFICATION,
    APPROVE_VERIFICATION,
    REJECT_VERIFICATION,
    REQUEST_INFORMATION,
    SUSPEND_OPERATOR,
    MANAGE_PLATFORM_ROLES,
    VIEW_SUPPORT_REQUESTS,
}

fun PlatformRole.permissions(): Set<PlatformPermission> = when (this) {
    PlatformRole.SUPER_ADMIN -> PlatformPermission.entries.toSet()
    PlatformRole.VERIFICATION_STAFF -> setOf(
        PlatformPermission.REVIEW_VERIFICATION,
        PlatformPermission.APPROVE_VERIFICATION,
        PlatformPermission.REJECT_VERIFICATION,
        PlatformPermission.REQUEST_INFORMATION,
    )
    PlatformRole.SUPPORT_STAFF -> setOf(PlatformPermission.VIEW_SUPPORT_REQUESTS)
}

enum class VerificationStatus {
    DRAFT,
    SUBMITTED,
    UNDER_REVIEW,
    ADDITIONAL_INFORMATION_REQUIRED,
    APPROVED,
    REJECTED,
    SUSPENDED,
    EXPIRED,
}

enum class IdentityStatus {
    INITIALIZING,
    UNAUTHENTICATED,
    AUTHENTICATED,
    PROFILE_INCOMPLETE,
    PROFILE_COMPLETE,
    VERIFICATION_REQUIRED,
    VERIFICATION_PENDING,
    VERIFICATION_APPROVED,
    VERIFICATION_REJECTED,
    ACCOUNT_SUSPENDED,
    RECOVERABLE_ERROR,
}

data class NotificationPreferences(
    val bookingUpdates: Boolean = true,
    val partnerUpdates: Boolean = true,
    val productNews: Boolean = false,
)

data class UserProfile(
    val uid: String,
    val displayName: String,
    val email: String?,
    val phoneNumber: String?,
    val emailVerified: Boolean,
    val phoneVerified: Boolean,
    val photoPath: String?,
    val accountStatus: AccountStatus,
    val preferredLanguage: String,
    val profileCompleted: Boolean,
    val acceptedTermsVersion: String?,
    val acceptedPrivacyVersion: String?,
    val platformRole: PlatformRole?,
    val platformRoleVersion: Long,
    val notificationPreferences: NotificationPreferences,
    /** Firestore event time represented as epoch milliseconds without a Firebase SDK type. */
    val createdAt: Long?,
    val updatedAt: Long?,
    val lastLoginAt: Long?,
) {
    companion object {
        fun previewSample(
            uid: String = "preview-uid",
            displayName: String = "Juan Dela Cruz",
            email: String? = "juan@example.ph",
            phoneNumber: String? = "+639171234567",
            preferredLanguage: String = "en",
        ): UserProfile = UserProfile(
            uid = uid,
            displayName = displayName,
            email = email,
            phoneNumber = phoneNumber,
            emailVerified = email != null,
            phoneVerified = !phoneNumber.isNullOrBlank(),
            photoPath = null,
            accountStatus = AccountStatus.ACTIVE,
            preferredLanguage = preferredLanguage,
            profileCompleted = true,
            acceptedTermsVersion = "v1",
            acceptedPrivacyVersion = "v1",
            platformRole = null,
            platformRoleVersion = 0,
            notificationPreferences = NotificationPreferences(),
            createdAt = null,
            updatedAt = null,
            lastLoginAt = null,
        )
    }
}

data class VerificationSummary(
    val requestId: String,
    val status: VerificationStatus,
    val partnerType: PartnerType,
    val decisionReason: String? = null,
    val additionalInformation: String? = null,
    val updatedAt: Long? = null,
)

data class PolicyDocuments(
    val termsVersion: String,
    val privacyVersion: String,
    val termsTitle: String,
    val termsText: String,
    val privacyTitle: String,
    val privacyText: String,
)

data class SignedInUser(
    val uid: String,
    val displayName: String?,
    val email: String?,
    val phoneNumber: String?,
    val emailVerified: Boolean,
    val phoneVerified: Boolean,
    val photoUrl: String?,
)

data class IdentitySession(
    val status: IdentityStatus,
    val user: SignedInUser? = null,
    val profile: UserProfile? = null,
    val latestVerification: VerificationSummary? = null,
    val policies: PolicyDocuments? = null,
    val error: IdentityError? = null,
)

enum class IdentityErrorCode {
    USER_CANCELLED,
    MISSING_CREDENTIAL,
    INVALID_PHONE,
    INVALID_OTP,
    VERIFICATION_EXPIRED,
    ACCOUNT_LINKING_CONFLICT,
    RATE_LIMITED,
    NETWORK,
    PERMISSION_DENIED,
    AUTHENTICATION_OR_APP_CHECK,
    APP_CHECK,
    BACKEND,
    POLICY_CONFIGURATION,
    PROFILE_INCOMPLETE,
    RECENT_LOGIN_REQUIRED,
    CONFIGURATION,
    UNKNOWN,
}

enum class IdentityStartupOperation(val callableName: String) {
    PROFILE_INITIALIZATION("ensureUserProfile"),
    POLICY_DOCUMENTS("getPolicyDocuments"),
}

data class IdentityError(
    val code: IdentityErrorCode,
    val message: String,
    val retryable: Boolean,
    val startupOperation: IdentityStartupOperation? = null,
)
