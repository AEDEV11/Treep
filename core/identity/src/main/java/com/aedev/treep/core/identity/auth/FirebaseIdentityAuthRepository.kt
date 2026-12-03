package com.aedev.treep.core.identity.auth

import android.app.Activity
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.scopes.ViewModelScoped
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirebaseIdentityAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
) : IdentityAuthRepository {
    private val resendTokens = ConcurrentHashMap<String, PhoneAuthProvider.ForceResendingToken>()

    override fun observeSignedInUser(): Flow<com.aedev.treep.core.identity.model.SignedInUser?> = callbackFlow {
        val listener = FirebaseAuth.IdTokenListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.toTreepUser())
        }
        auth.addIdTokenListener(listener)
        awaitClose { auth.removeIdTokenListener(listener) }
    }.distinctUntilChanged()

    override suspend fun signInWithGoogleIdToken(idToken: String): com.aedev.treep.core.identity.model.SignedInUser =
        safeAuth {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).awaitValue()
            result.user?.toTreepUser() ?: auth.currentUser?.toTreepUser()
            ?: error("Firebase returned no user after Google authentication.")
        }

    override suspend fun reauthenticateWithGoogleIdToken(idToken: String): com.aedev.treep.core.identity.model.SignedInUser =
        safeAuth {
            val currentUser = auth.currentUser ?: error("Sign in before reauthenticating.")
            currentUser.reauthenticate(GoogleAuthProvider.getCredential(idToken, null)).awaitValue()
            currentUser.toTreepUser()
        }

    override suspend fun requestPhoneCode(
        activity: Activity,
        e164PhoneNumber: String,
        resendVerificationId: String?,
        linkToCurrentUser: Boolean,
        reauthenticate: Boolean,
    ): PhoneVerificationStart = safeAuth {
        val forceResendToken = resendVerificationId?.let { resendTokens[it] }
        if (resendVerificationId != null && forceResendToken == null) {
            throw IdentityOperationException(
                IdentityErrorMapper.map(IllegalStateException("Verification session expired.")),
            )
        }

        suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation {
                resendVerificationId?.let(resendTokens::remove)
            }
            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    if (continuation.isCancelled) return
                    val currentUser = auth.currentUser
                    val action = phoneCredentialAction(
                        hasCurrentUser = currentUser != null,
                        linkToCurrentUser = linkToCurrentUser,
                        reauthenticate = reauthenticate,
                    )
                    if (action == PhoneCredentialAction.CURRENT_USER_REQUIRED) {
                        if (continuation.isActive) {
                            continuation.resumeWithException(
                                IllegalStateException("The signed-in account is no longer available."),
                            )
                        }
                        return
                    }
                    val task = when (action) {
                        PhoneCredentialAction.SIGN_IN -> auth.signInWithCredential(credential)
                        PhoneCredentialAction.LINK -> checkNotNull(currentUser).linkWithCredential(credential)
                        PhoneCredentialAction.REAUTHENTICATE -> checkNotNull(currentUser).reauthenticate(credential)
                        PhoneCredentialAction.CURRENT_USER_REQUIRED -> error("Signed-in account is required.")
                    }
                    task.addOnCompleteListener { completed ->
                        if (completed.isSuccessful) {
                            resendVerificationId?.let(resendTokens::remove)
                            if (continuation.isActive) continuation.resume(PhoneVerificationStart.AutomaticallyVerified)
                        } else if (continuation.isActive) {
                            continuation.resumeWithException(completed.exception ?: IllegalStateException("Phone verification failed."))
                        }
                    }
                }

                override fun onVerificationFailed(error: com.google.firebase.FirebaseException) {
                    if (continuation.isActive) continuation.resumeWithException(error)
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken,
                ) {
                    if (!continuation.isActive) return
                    resendTokens[verificationId] = token
                    continuation.resume(PhoneVerificationStart.CodeSent(verificationId))
                }
            }

            val optionsBuilder = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(e164PhoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)
            if (forceResendToken != null) optionsBuilder.setForceResendingToken(forceResendToken)
            PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
        }
    }

    override suspend fun verifyPhoneCode(
        verificationId: String,
        smsCode: String,
        linkToCurrentUser: Boolean,
        reauthenticate: Boolean,
    ): com.aedev.treep.core.identity.model.SignedInUser = safeAuth {
        val credential = PhoneAuthProvider.getCredential(verificationId, smsCode)
        val currentUser = auth.currentUser
        val action = phoneCredentialAction(
            hasCurrentUser = currentUser != null,
            linkToCurrentUser = linkToCurrentUser,
            reauthenticate = reauthenticate,
        )
        if (action == PhoneCredentialAction.CURRENT_USER_REQUIRED) {
            error("The signed-in account is no longer available.")
        }
        val result = when (action) {
            PhoneCredentialAction.SIGN_IN -> auth.signInWithCredential(credential).awaitValue()
            PhoneCredentialAction.LINK -> checkNotNull(currentUser).linkWithCredential(credential).awaitValue()
            PhoneCredentialAction.REAUTHENTICATE -> {
                val user = checkNotNull(currentUser)
                user.reauthenticate(credential).awaitValue()
                resendTokens.remove(verificationId)
                return@safeAuth user.toTreepUser()
            }
            PhoneCredentialAction.CURRENT_USER_REQUIRED -> error("Signed-in account is required.")
        }
        resendTokens.remove(verificationId)
        result.user?.toTreepUser() ?: auth.currentUser?.toTreepUser()
        ?: error("Firebase returned no user after phone authentication.")
    }

    override suspend fun signOut() {
        auth.signOut()
        resendTokens.clear()
    }

    private suspend fun <T> safeAuth(block: suspend () -> T): T = try {
        block()
    } catch (error: Throwable) {
        if (error is CancellationException) throw error
        if (error is IdentityOperationException) throw error
        val mapped = IdentityErrorMapper.map(error)
        if (error is FirebaseAuthUserCollisionException || error is FirebaseAuthInvalidCredentialsException) {
            throw IdentityOperationException(mapped, error)
        }
        throw IdentityOperationException(mapped, error)
    }
}

internal fun mapSignedInUser(
    uid: String,
    displayName: String?,
    email: String?,
    phoneNumber: String?,
    emailVerified: Boolean,
    photoUrl: String?,
) = com.aedev.treep.core.identity.model.SignedInUser(
    uid = uid,
    displayName = displayName?.trim()?.takeIf { it.isNotEmpty() },
    email = email?.trim()?.takeIf { it.isNotEmpty() },
    phoneNumber = phoneNumber?.trim()?.takeIf { it.isNotEmpty() },
    emailVerified = emailVerified,
    phoneVerified = !phoneNumber.isNullOrBlank(),
    photoUrl = photoUrl?.takeIf { it.isNotBlank() },
)

private fun FirebaseUser.toTreepUser() = mapSignedInUser(
    uid = uid,
    displayName = displayName,
    email = email,
    phoneNumber = phoneNumber,
    emailVerified = isEmailVerified,
    photoUrl = photoUrl?.toString(),
)

private suspend fun <T> Task<T>.awaitValue(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { completed ->
        if (!continuation.isActive) return@addOnCompleteListener
        if (completed.isSuccessful) {
            continuation.resume(completed.result)
        } else {
            continuation.resumeWithException(completed.exception ?: IllegalStateException("Firebase operation failed."))
        }
    }
}
