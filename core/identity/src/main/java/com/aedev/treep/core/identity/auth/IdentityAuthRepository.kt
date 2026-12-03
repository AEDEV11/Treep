package com.aedev.treep.core.identity.auth

import android.app.Activity
import com.aedev.treep.core.identity.model.IdentityError
import com.aedev.treep.core.identity.model.SignedInUser
import kotlinx.coroutines.flow.Flow

sealed interface PhoneVerificationStart {
    data class CodeSent(val verificationId: String) : PhoneVerificationStart
    data object AutomaticallyVerified : PhoneVerificationStart
}

interface IdentityAuthRepository {
    fun observeSignedInUser(): Flow<SignedInUser?>
    suspend fun signInWithGoogleIdToken(idToken: String): SignedInUser
    suspend fun reauthenticateWithGoogleIdToken(idToken: String): SignedInUser
    suspend fun requestPhoneCode(
        activity: Activity,
        e164PhoneNumber: String,
        resendVerificationId: String? = null,
        linkToCurrentUser: Boolean = false,
        reauthenticate: Boolean = false,
    ): PhoneVerificationStart
    suspend fun verifyPhoneCode(
        verificationId: String,
        smsCode: String,
        linkToCurrentUser: Boolean,
        reauthenticate: Boolean = false,
    ): SignedInUser
    suspend fun signOut()
}

class IdentityOperationException(val identityError: IdentityError, cause: Throwable? = null) :
    Exception(identityError.message, cause)
