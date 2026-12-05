package com.aedev.treep.core.identity.auth

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.aedev.treep.core.identity.domain.repository.GoogleIdentityProvider
import com.aedev.treep.core.identity.model.IdentityError
import com.aedev.treep.core.identity.model.IdentityErrorCode
import com.aedev.treep.core.identity.model.SignedInUser
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleCredentialManager @Inject constructor(
    @ApplicationContext context: Context,
    private val authRepository: IdentityAuthRepository,
) : GoogleIdentityProvider {
    private val credentialManager = CredentialManager.create(context)

    override suspend fun authenticate(activity: Activity, webClientId: String): SignedInUser {
        return authRepository.signInWithGoogleIdToken(googleIdToken(activity, webClientId))
    }

    override suspend fun reauthenticate(activity: Activity, webClientId: String): SignedInUser {
        return authRepository.reauthenticateWithGoogleIdToken(googleIdToken(activity, webClientId))
    }

    private suspend fun googleIdToken(activity: Activity, webClientId: String): String {
        if (webClientId.isBlank()) {
            throw IdentityOperationException(
                IdentityError(IdentityErrorCode.CONFIGURATION, "Google sign-in is not configured for this build.", false),
            )
        }
        try {
            val option = GetGoogleIdOption.Builder()
                .setServerClientId(webClientId)
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential as? CustomCredential
            if (credential?.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                throw IdentityOperationException(
                    IdentityError(IdentityErrorCode.MISSING_CREDENTIAL, "Choose a Google account to continue.", true),
                )
            }
            val google = GoogleIdTokenCredential.createFrom(credential.data)
            return google.idToken
        } catch (error: GetCredentialException) {
            val mapped = IdentityErrorMapper.map(error)
            throw IdentityOperationException(mapped, error)
        }
    }

    override suspend fun clearCredentialState() {
        try {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (_: GetCredentialException) {
            // Firebase sign-out remains authoritative even if a provider cannot clear its hint.
        }
    }
}
