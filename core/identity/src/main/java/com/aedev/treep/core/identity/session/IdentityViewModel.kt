package com.aedev.treep.core.identity.session

import android.app.Activity
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aedev.treep.core.identity.domain.IdentityUseCases
import com.aedev.treep.core.identity.model.NotificationPreferences
import com.aedev.treep.core.identity.model.SignedInUser
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.ui.PhoneAuthenticationActions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IdentityViewModel @Inject constructor(
    private val sessionManager: IdentitySessionManager,
    private val useCases: IdentityUseCases,
) : ViewModel(), PhoneAuthenticationActions {
    val session = sessionManager.session

    fun refresh() = sessionManager.refresh()

    suspend fun signInWithGoogle(activity: Activity, webClientId: String): SignedInUser =
        useCases.signInWithGoogle(activity, webClientId)

    suspend fun reauthenticateWithGoogle(activity: Activity, webClientId: String): SignedInUser =
        useCases.reauthenticateWithGoogle(activity, webClientId)

    override suspend fun requestPhoneCode(
        activity: Activity,
        phoneNumber: String,
        resendId: String?,
        linkToCurrentUser: Boolean,
        reauthenticate: Boolean,
    ) = useCases.requestPhoneCode(activity, phoneNumber, resendId, linkToCurrentUser, reauthenticate)

    override suspend fun verifyPhoneCode(verificationId: String, code: String, linkToCurrentUser: Boolean, reauthenticate: Boolean) =
        useCases.verifyPhoneCode(verificationId, code, linkToCurrentUser, reauthenticate)

    suspend fun completeProfile(displayName: String, preferredLanguage: String) {
        useCases.updateProfile(displayName, preferredLanguage)
        refresh()
    }

    suspend fun acceptPolicies(termsVersion: String, privacyVersion: String) {
        useCases.acceptPolicies(termsVersion, privacyVersion)
        refresh()
    }

    suspend fun updateNotifications(preferences: NotificationPreferences) =
        useCases.updateNotificationPreferences(preferences)

    suspend fun requestAccountDeletion() = useCases.requestAccountDeletion()

    suspend fun uploadProfilePhoto(uri: Uri, onProgress: (Int) -> Unit) = useCases.uploadProfilePhoto(uri, onProgress)

    suspend fun uploadVerificationDocument(uri: Uri, requestId: String, category: String, onProgress: (Int) -> Unit) =
        useCases.uploadVerificationDocument(uri, requestId, category, onProgress)

    suspend fun call(functionName: String, payload: Map<String, Any?> = emptyMap()): Map<String, Any?> =
        useCases.call(functionName, payload)

    fun signOut() {
        viewModelScope.launch {
            try {
                useCases.signOut()
            } finally {
                refresh()
            }
        }
    }
}
