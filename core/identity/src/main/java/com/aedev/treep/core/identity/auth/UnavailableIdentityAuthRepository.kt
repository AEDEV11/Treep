package com.aedev.treep.core.identity.auth

import android.app.Activity
import com.aedev.treep.core.identity.model.IdentityError
import com.aedev.treep.core.identity.model.IdentityErrorCode
import com.aedev.treep.core.identity.model.SignedInUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class UnavailableIdentityAuthRepository : IdentityAuthRepository {
    override fun observeSignedInUser(): Flow<SignedInUser?> = flowOf(null)

    override suspend fun signInWithGoogleIdToken(idToken: String): SignedInUser = unavailable()

    override suspend fun reauthenticateWithGoogleIdToken(idToken: String): SignedInUser = unavailable()

    override suspend fun requestPhoneCode(
        activity: Activity,
        e164PhoneNumber: String,
        resendVerificationId: String?,
        linkToCurrentUser: Boolean,
        reauthenticate: Boolean,
    ): PhoneVerificationStart = unavailable()

    override suspend fun verifyPhoneCode(
        verificationId: String,
        smsCode: String,
        linkToCurrentUser: Boolean,
        reauthenticate: Boolean,
    ): SignedInUser = unavailable()

    override suspend fun signOut() = Unit

    private fun unavailable(): Nothing = throw configurationError()
}

internal fun configurationError(): IdentityOperationException = IdentityOperationException(
    IdentityError(
        code = IdentityErrorCode.CONFIGURATION,
        message = "Identity services are not configured for this environment.",
        retryable = false,
    ),
)
