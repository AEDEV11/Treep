package com.aedev.treep.core.identity.session

import com.aedev.treep.core.identity.model.AccountStatus
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.model.NotificationPreferences
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.model.PolicyDocuments
import com.aedev.treep.core.identity.model.SignedInUser
import com.aedev.treep.core.identity.model.UserProfile
import com.aedev.treep.core.identity.model.VerificationStatus
import com.aedev.treep.core.identity.model.VerificationSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class IdentitySessionResolverTest {
    private val user = SignedInUser(
        uid = "synthetic-user",
        displayName = "Synthetic User",
        email = "synthetic@example.test",
        phoneNumber = null,
        emailVerified = false,
        phoneVerified = false,
        photoUrl = null,
    )
    private val policies = PolicyDocuments("terms-1", "privacy-1", "Terms", "", "Privacy", "")

    @Test
    fun `missing or incomplete profile requires completion`() {
        assertEquals(
            IdentityStatus.PROFILE_INCOMPLETE,
            resolveIdentitySession(user, null, null, policies, IdentityAppMode.PASSENGER).status,
        )
        assertEquals(
            IdentityStatus.PROFILE_INCOMPLETE,
            resolveIdentitySession(user, profile(profileCompleted = false), null, policies, IdentityAppMode.PASSENGER).status,
        )
    }

    @Test
    fun `stale consent requires renewed acceptance`() {
        assertEquals(
            IdentityStatus.PROFILE_INCOMPLETE,
            resolveIdentitySession(
                user,
                profile(acceptedTermsVersion = "terms-old"),
                null,
                policies,
                IdentityAppMode.PASSENGER,
            ).status,
        )
    }

    @Test
    fun `passenger account is complete without partner verification`() {
        assertEquals(
            IdentityStatus.PROFILE_COMPLETE,
            resolveIdentitySession(user, profile(), null, policies, IdentityAppMode.PASSENGER).status,
        )
    }

    @Test
    fun `partner verification states map to explicit access states`() {
        val expected = mapOf(
            VerificationStatus.DRAFT to IdentityStatus.VERIFICATION_REQUIRED,
            VerificationStatus.SUBMITTED to IdentityStatus.VERIFICATION_PENDING,
            VerificationStatus.UNDER_REVIEW to IdentityStatus.VERIFICATION_PENDING,
            VerificationStatus.ADDITIONAL_INFORMATION_REQUIRED to IdentityStatus.VERIFICATION_REJECTED,
            VerificationStatus.APPROVED to IdentityStatus.VERIFICATION_APPROVED,
            VerificationStatus.REJECTED to IdentityStatus.VERIFICATION_REJECTED,
            VerificationStatus.SUSPENDED to IdentityStatus.ACCOUNT_SUSPENDED,
            VerificationStatus.EXPIRED to IdentityStatus.VERIFICATION_REQUIRED,
        )

        expected.forEach { (verificationStatus, identityStatus) ->
            val verification = VerificationSummary(
                requestId = "synthetic-request",
                status = verificationStatus,
                partnerType = PartnerType.INDEPENDENT_DRIVER,
            )
            assertEquals(
                "${verificationStatus.name} should map to ${identityStatus.name}",
                identityStatus,
                resolveIdentitySession(user, profile(), verification, policies, IdentityAppMode.PARTNER).status,
            )
        }
    }

    @Test
    fun `suspended user profile blocks both app modes`() {
        val suspended = profile(accountStatus = AccountStatus.SUSPENDED)
        assertEquals(
            IdentityStatus.ACCOUNT_SUSPENDED,
            resolveIdentitySession(user, suspended, null, policies, IdentityAppMode.PASSENGER).status,
        )
        assertEquals(
            IdentityStatus.ACCOUNT_SUSPENDED,
            resolveIdentitySession(user, suspended, null, policies, IdentityAppMode.PARTNER).status,
        )
    }

    @Test
    fun `blank auth phone number normalizes to null and unverified`() {
        val mapped = com.aedev.treep.core.identity.auth.mapSignedInUser(
            uid = "synthetic-uid",
            displayName = "  Test User  ",
            email = "test@example.com",
            phoneNumber = "   ",
            emailVerified = true,
            photoUrl = "",
        )
        assertEquals("Test User", mapped.displayName)
        assertEquals(null, mapped.phoneNumber)
        assertEquals(false, mapped.phoneVerified)
        assertEquals(null, mapped.photoUrl)
    }

    private fun profile(
        profileCompleted: Boolean = true,
        accountStatus: AccountStatus = AccountStatus.ACTIVE,
        acceptedTermsVersion: String = policies.termsVersion,
        acceptedPrivacyVersion: String = policies.privacyVersion,
    ) = UserProfile(
        uid = user.uid,
        displayName = "Synthetic User",
        email = user.email,
        phoneNumber = user.phoneNumber,
        emailVerified = user.emailVerified,
        phoneVerified = user.phoneVerified,
        photoPath = null,
        accountStatus = accountStatus,
        preferredLanguage = "en",
        profileCompleted = profileCompleted,
        acceptedTermsVersion = acceptedTermsVersion,
        acceptedPrivacyVersion = acceptedPrivacyVersion,
        platformRole = null,
        platformRoleVersion = 0,
        notificationPreferences = NotificationPreferences(),
        createdAt = null,
        updatedAt = null,
        lastLoginAt = null,
    )
}
