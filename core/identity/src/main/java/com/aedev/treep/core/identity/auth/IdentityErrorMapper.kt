package com.aedev.treep.core.identity.auth

import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.aedev.treep.core.identity.domain.IdentityErrorClassifier
import com.aedev.treep.core.identity.model.IdentityError
import com.aedev.treep.core.identity.model.IdentityErrorCode
import com.aedev.treep.core.identity.model.IdentityStartupOperation
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.functions.FirebaseFunctionsException

object IdentityErrorMapper : IdentityErrorClassifier {
    internal fun verificationExpired() = IdentityError(
        IdentityErrorCode.VERIFICATION_EXPIRED,
        "This verification session expired. Request a new code.",
        retryable = false,
    )

    override fun map(error: Throwable): IdentityError {
        val code = when {
            error is GetCredentialCancellationException -> IdentityErrorCode.USER_CANCELLED
            error is NoCredentialException -> IdentityErrorCode.MISSING_CREDENTIAL
            error is FirebaseAuthUserCollisionException -> IdentityErrorCode.ACCOUNT_LINKING_CONFLICT
            error is FirebaseAuthRecentLoginRequiredException -> IdentityErrorCode.RECENT_LOGIN_REQUIRED
            error is FirebaseTooManyRequestsException -> IdentityErrorCode.RATE_LIMITED
            error is FirebaseNetworkException -> IdentityErrorCode.NETWORK
            error is FirebaseAuthException && error.errorCode == "ERROR_WEB_CONTEXT_CANCELED" ->
                IdentityErrorCode.USER_CANCELLED
            error is FirebaseAuthException && error.errorCode in setOf(
                "ERROR_SESSION_EXPIRED",
                "ERROR_INVALID_VERIFICATION_ID",
            ) -> IdentityErrorCode.VERIFICATION_EXPIRED
            error is FirebaseAuthInvalidCredentialsException -> {
                when {
                    error.errorCode == "ERROR_INVALID_PHONE_NUMBER" -> IdentityErrorCode.INVALID_PHONE
                    error.errorCode == "ERROR_INVALID_VERIFICATION_CODE" -> IdentityErrorCode.INVALID_OTP
                    else -> IdentityErrorCode.UNKNOWN
                }
            }
            error is FirebaseFunctionsException -> when (error.code) {
                FirebaseFunctionsException.Code.UNAUTHENTICATED -> IdentityErrorCode.PERMISSION_DENIED
                FirebaseFunctionsException.Code.PERMISSION_DENIED -> IdentityErrorCode.PERMISSION_DENIED
                FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED -> IdentityErrorCode.RATE_LIMITED
                FirebaseFunctionsException.Code.UNAVAILABLE -> IdentityErrorCode.NETWORK
                FirebaseFunctionsException.Code.FAILED_PRECONDITION -> {
                    if (error.message?.contains("RECENT_LOGIN_REQUIRED") == true) IdentityErrorCode.RECENT_LOGIN_REQUIRED
                    else IdentityErrorCode.CONFIGURATION
                }
                else -> IdentityErrorCode.UNKNOWN
            }
            error is IdentityOperationException -> error.identityError.code
            else -> IdentityErrorCode.UNKNOWN
        }
        val retryable = code in setOf(
            IdentityErrorCode.NETWORK,
            IdentityErrorCode.RATE_LIMITED,
            IdentityErrorCode.UNKNOWN,
        )
        val message = when (code) {
            IdentityErrorCode.USER_CANCELLED -> "Sign-in was cancelled."
            IdentityErrorCode.MISSING_CREDENTIAL -> "Choose a Google account to continue."
            IdentityErrorCode.INVALID_PHONE -> "Enter a valid Philippine mobile number."
            IdentityErrorCode.INVALID_OTP -> "That verification code is not valid. Check it and try again."
            IdentityErrorCode.VERIFICATION_EXPIRED -> "This verification session expired. Request a new code."
            IdentityErrorCode.ACCOUNT_LINKING_CONFLICT -> "This sign-in method belongs to another Treep account. Sign in with that method first, then link it from your profile."
            IdentityErrorCode.RATE_LIMITED -> "Too many attempts. Wait a little before trying again."
            IdentityErrorCode.NETWORK -> "A network error interrupted the request. Check your connection and retry."
            IdentityErrorCode.PERMISSION_DENIED -> "This account is not allowed to perform that action."
            IdentityErrorCode.AUTHENTICATION_OR_APP_CHECK -> "Sign-in or app security verification could not be completed."
            IdentityErrorCode.APP_CHECK -> "App security verification could not be completed."
            IdentityErrorCode.BACKEND -> "The service could not complete this request."
            IdentityErrorCode.POLICY_CONFIGURATION -> "Required terms and privacy information are not configured."
            IdentityErrorCode.PROFILE_INCOMPLETE -> "Complete profile setup before loading required information."
            IdentityErrorCode.RECENT_LOGIN_REQUIRED -> "Sign in again before submitting this sensitive request."
            IdentityErrorCode.CONFIGURATION -> "This sign-in method is not configured for this environment."
            IdentityErrorCode.UNKNOWN -> "Sign-in could not be completed. Please try again."
        }
        return IdentityError(code, message, retryable)
    }

    override fun mapStartupFailure(error: Throwable, operation: IdentityStartupOperation): IdentityError {
        val functionsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFunctionsException>()
            .firstOrNull()
        val base = map(error)
        val code = when (functionsError?.code) {
            FirebaseFunctionsException.Code.UNAUTHENTICATED -> {
                if (functionsError.message.orEmpty().contains("appcheck", ignoreCase = true) ||
                    functionsError.message.orEmpty().contains("app check", ignoreCase = true)
                ) IdentityErrorCode.APP_CHECK else IdentityErrorCode.AUTHENTICATION_OR_APP_CHECK
            }
            FirebaseFunctionsException.Code.PERMISSION_DENIED -> IdentityErrorCode.PERMISSION_DENIED
            FirebaseFunctionsException.Code.UNAVAILABLE,
            FirebaseFunctionsException.Code.DEADLINE_EXCEEDED -> IdentityErrorCode.NETWORK
            FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED -> IdentityErrorCode.RATE_LIMITED
            FirebaseFunctionsException.Code.INTERNAL -> IdentityErrorCode.BACKEND
            FirebaseFunctionsException.Code.FAILED_PRECONDITION -> {
                val message = functionsError.message.orEmpty()
                when {
                    base.code == IdentityErrorCode.RECENT_LOGIN_REQUIRED -> base.code
                    operation == IdentityStartupOperation.POLICY_DOCUMENTS &&
                        message.contains("Complete profile initialization first.", ignoreCase = true) ->
                        IdentityErrorCode.PROFILE_INCOMPLETE
                    operation == IdentityStartupOperation.POLICY_DOCUMENTS &&
                        (message.contains("Terms and privacy notices are not configured", ignoreCase = true) ||
                            message.contains("Current legal notices are not approved", ignoreCase = true)) ->
                        IdentityErrorCode.POLICY_CONFIGURATION
                    else -> base.code
                }
            }
            else -> base.code
        }
        return base.copy(code = code, startupOperation = operation)
    }
}
