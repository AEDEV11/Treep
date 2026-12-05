package com.aedev.treep.core.identity.domain

import android.app.Activity
import android.net.Uri
import com.aedev.treep.core.identity.domain.repository.GoogleIdentityProvider
import com.aedev.treep.core.identity.domain.repository.IdentityAuthRepository
import com.aedev.treep.core.identity.domain.repository.IdentityProfileRepository
import com.aedev.treep.core.identity.domain.repository.PhoneVerificationStart
import com.aedev.treep.core.identity.model.NotificationPreferences
import com.aedev.treep.core.identity.model.SignedInUser
import javax.inject.Inject

class IdentityUseCases @Inject constructor(
    private val authRepository: IdentityAuthRepository,
    private val googleIdentityProvider: GoogleIdentityProvider,
    private val profileRepository: IdentityProfileRepository,
) {
    suspend fun signInWithGoogle(activity: Activity, webClientId: String): SignedInUser =
        googleIdentityProvider.authenticate(activity, webClientId)

    suspend fun reauthenticateWithGoogle(activity: Activity, webClientId: String): SignedInUser =
        googleIdentityProvider.reauthenticate(activity, webClientId)

    suspend fun requestPhoneCode(
        activity: Activity,
        e164PhoneNumber: String,
        resendId: String? = null,
        linkToCurrentUser: Boolean = false,
        reauthenticate: Boolean = false,
    ): PhoneVerificationStart = authRepository.requestPhoneCode(
        activity,
        e164PhoneNumber,
        resendId,
        linkToCurrentUser,
        reauthenticate,
    )

    suspend fun verifyPhoneCode(
        verificationId: String,
        smsCode: String,
        linkToCurrentUser: Boolean,
        reauthenticate: Boolean = false,
    ): SignedInUser = authRepository.verifyPhoneCode(verificationId, smsCode, linkToCurrentUser, reauthenticate)

    suspend fun signOut() {
        try {
            googleIdentityProvider.clearCredentialState()
        } finally {
            authRepository.signOut()
        }
    }

    suspend fun updateProfile(displayName: String, preferredLanguage: String) =
        profileRepository.updateProfile(displayName, preferredLanguage)

    suspend fun acceptPolicies(termsVersion: String, privacyVersion: String) =
        profileRepository.acceptPolicies(termsVersion, privacyVersion)

    suspend fun updateNotificationPreferences(preferences: NotificationPreferences) =
        profileRepository.updateNotificationPreferences(preferences)

    suspend fun requestAccountDeletion() = profileRepository.requestAccountDeletion()

    suspend fun uploadProfilePhoto(uri: Uri, onProgress: (Int) -> Unit) =
        profileRepository.uploadProfilePhoto(uri, onProgress)

    suspend fun uploadVerificationDocument(uri: Uri, requestId: String, category: String, onProgress: (Int) -> Unit) =
        profileRepository.uploadVerificationDocument(uri, requestId, category, onProgress)

    suspend fun call(functionName: String, payload: Map<String, Any?> = emptyMap()): Map<String, Any?> =
        profileRepository.invoke(functionName, payload)
}
