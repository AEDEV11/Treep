package com.aedev.treep.core.identity.data

import android.content.ContentResolver
import android.net.Uri
import com.aedev.treep.core.identity.auth.IdentityOperationException
import com.aedev.treep.core.identity.auth.IdentityErrorMapper
import com.aedev.treep.core.identity.model.AccountStatus
import com.aedev.treep.core.identity.model.IdentityError
import com.aedev.treep.core.identity.model.IdentityErrorCode
import com.aedev.treep.core.identity.model.NotificationPreferences
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.model.PolicyDocuments
import com.aedev.treep.core.identity.model.PlatformRole
import com.aedev.treep.core.identity.model.SignedInUser
import com.aedev.treep.core.identity.model.UserProfile
import com.aedev.treep.core.identity.model.VerificationStatus
import com.aedev.treep.core.identity.model.VerificationSummary
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import kotlinx.coroutines.CancellationException
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

interface IdentityProfileRepository {
    suspend fun ensureProfile(user: SignedInUser)
    suspend fun getPolicyDocuments(): PolicyDocuments
    fun observeProfile(uid: String): Flow<UserProfile?>
    fun observeLatestVerification(uid: String): Flow<VerificationSummary?>
    suspend fun updateProfile(displayName: String, preferredLanguage: String)
    suspend fun acceptPolicies(termsVersion: String, privacyVersion: String)
    suspend fun updateNotificationPreferences(preferences: NotificationPreferences)
    suspend fun requestAccountDeletion()
    suspend fun uploadProfilePhoto(uri: Uri, onProgress: (Int) -> Unit)
    suspend fun uploadVerificationDocument(uri: Uri, requestId: String, category: String, onProgress: (Int) -> Unit)
    suspend fun invoke(functionName: String, payload: Map<String, Any?> = emptyMap()): Map<String, Any?>
}

@Singleton
class FirebaseIdentityProfileRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val functions: FirebaseFunctions,
    private val storage: FirebaseStorage,
    @ApplicationContext private val context: Context,
) : IdentityProfileRepository {
    override suspend fun ensureProfile(user: SignedInUser) {
        invoke("ensureUserProfile")
    }

    override suspend fun getPolicyDocuments(): PolicyDocuments {
        val result = invoke("getPolicyDocuments")
        return PolicyDocuments(
            termsVersion = result["termsVersion"] as? String ?: error("Terms version is missing."),
            privacyVersion = result["privacyVersion"] as? String ?: error("Privacy version is missing."),
            termsTitle = result["termsTitle"] as? String ?: "Terms of use",
            termsText = result["termsText"] as? String ?: "",
            privacyTitle = result["privacyTitle"] as? String ?: "Privacy notice",
            privacyText = result["privacyText"] as? String ?: "",
        )
    }

    override fun observeProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val registration: ListenerRegistration = firestore.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else {
                    trySend(snapshot?.takeIf { it.exists() }?.toUserProfile())
                }
            }
        awaitClose { registration.remove() }
    }.distinctUntilChanged()

    override fun observeLatestVerification(uid: String): Flow<VerificationSummary?> = callbackFlow {
        val registration = firestore.collection("verificationRequests")
            .whereEqualTo("applicantUid", uid)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else {
                    try {
                        val latest = snapshot?.documents?.firstOrNull()?.let { document ->
                            VerificationSummary(
                                requestId = document.id,
                                status = parseVerificationStatus(document.getString("status")),
                                partnerType = parseVerificationPartnerType(document.getString("partnerType")),
                                decisionReason = document.getString("decisionReason"),
                                additionalInformation = document.getString("additionalInformation"),
                                updatedAt = document.getTimestamp("updatedAt"),
                            )
                        }
                        trySend(latest)
                    } catch (failure: Exception) {
                        close(failure)
                    }
                }
            }
        awaitClose { registration.remove() }
    }.distinctUntilChanged()

    override suspend fun updateProfile(displayName: String, preferredLanguage: String) {
        invoke("updateUserProfile", mapOf("displayName" to displayName, "preferredLanguage" to preferredLanguage))
    }

    override suspend fun acceptPolicies(termsVersion: String, privacyVersion: String) {
        invoke("recordUserConsent", mapOf("termsVersion" to termsVersion, "privacyVersion" to privacyVersion))
    }

    override suspend fun updateNotificationPreferences(preferences: NotificationPreferences) {
        invoke(
            "updateNotificationPreferences",
            mapOf(
                "bookingUpdates" to preferences.bookingUpdates,
                "partnerUpdates" to preferences.partnerUpdates,
                "productNews" to preferences.productNews,
            ),
        )
    }

    override suspend fun requestAccountDeletion() {
        invoke("requestAccountDeletion", mapOf("confirmed" to true))
    }

    override suspend fun uploadProfilePhoto(uri: Uri, onProgress: (Int) -> Unit) {
        val contentType = context.contentResolver.getType(uri).orEmpty()
        if (contentType !in setOf("image/jpeg", "image/png")) {
            throw IdentityOperationException(IdentityErrorMapper.map(IllegalArgumentException("Use a JPEG or PNG image.")))
        }
        val fileId = UUID.randomUUID().toString()
        val storagePath = "profilePhotos/${currentUid()}/$fileId"
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IdentityOperationException(IdentityErrorMapper.map(IllegalArgumentException("The selected image could not be opened.")))
        input.use {
            storage.reference.child(storagePath).putStream(it, StorageMetadata.Builder().setContentType(contentType).build())
                .awaitWithProgress(onProgress)
        }
        invoke("setProfilePhotoPath", mapOf("fileId" to fileId))
    }

    override suspend fun uploadVerificationDocument(
        uri: Uri,
        requestId: String,
        category: String,
        onProgress: (Int) -> Unit,
    ) {
        val contentType = context.contentResolver.getType(uri).orEmpty()
        if (contentType !in setOf("image/jpeg", "image/png", "application/pdf")) {
            throw IdentityOperationException(IdentityErrorMapper.map(IllegalArgumentException("Upload a JPEG, PNG, or PDF file.")))
        }
        val documentId = UUID.randomUUID().toString()
        val fileId = UUID.randomUUID().toString()
        val storagePath = "verification/${currentUid()}/$requestId/$documentId/$fileId"
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IdentityOperationException(IdentityErrorMapper.map(IllegalArgumentException("The selected document could not be opened.")))
        input.use {
            storage.reference.child(storagePath).putStream(it, StorageMetadata.Builder().setContentType(contentType).build())
                .awaitWithProgress(onProgress)
        }
        invoke(
            "registerVerificationDocument",
            mapOf("requestId" to requestId, "documentId" to documentId, "fileId" to fileId, "category" to category),
        )
    }

    override suspend fun invoke(functionName: String, payload: Map<String, Any?>): Map<String, Any?> {
        try {
            val result = functions.getHttpsCallable(functionName).call(payload).awaitValue()
            @Suppress("UNCHECKED_CAST")
            return result.data as? Map<String, Any?> ?: emptyMap()
        } catch (error: Throwable) {
            if (error is CancellationException) throw error
            if (error is IdentityOperationException) throw error
            if (error is FirebaseFunctionsException) {
                throw IdentityOperationException(IdentityErrorMapper.map(error), error)
            }
            throw IdentityOperationException(
                IdentityError(IdentityErrorCode.UNKNOWN, "The request could not be completed. Try again.", true),
                error,
            )
        }
    }
}

private fun FirebaseIdentityProfileRepository.currentUid(): String =
    com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        ?: throw IdentityOperationException(IdentityErrorMapper.map(IllegalStateException("Sign in before uploading a file.")))

private fun com.google.firebase.firestore.DocumentSnapshot.toUserProfile(): UserProfile {
    val notificationMap = get("notificationPreferences") as? Map<*, *> ?: emptyMap<Any, Any>()
    return UserProfile(
        uid = getString("uid") ?: id,
        displayName = getString("displayName").orEmpty(),
        email = getString("email"),
        phoneNumber = getString("phoneNumber"),
        emailVerified = getBoolean("emailVerified") ?: false,
        phoneVerified = getBoolean("phoneVerified") ?: false,
        photoPath = getString("photoPath"),
        accountStatus = enumOr(AccountStatus.SUSPENDED, getString("accountStatus")),
        preferredLanguage = getString("preferredLanguage") ?: "en",
        profileCompleted = getBoolean("profileCompleted") ?: false,
        acceptedTermsVersion = getString("acceptedTermsVersion"),
        acceptedPrivacyVersion = getString("acceptedPrivacyVersion"),
            platformRole = getString("platformRole")?.let { runCatching { PlatformRole.valueOf(it) }.getOrNull() },
        platformRoleVersion = getLong("platformRoleVersion") ?: 0L,
        notificationPreferences = NotificationPreferences(
            bookingUpdates = notificationMap["bookingUpdates"] as? Boolean ?: true,
            partnerUpdates = notificationMap["partnerUpdates"] as? Boolean ?: true,
            productNews = notificationMap["productNews"] as? Boolean ?: false,
        ),
        createdAt = getTimestamp("createdAt"),
        updatedAt = getTimestamp("updatedAt"),
        lastLoginAt = getTimestamp("lastLoginAt"),
    )
}

private inline fun <reified T : Enum<T>> enumOr(fallback: T, value: String?): T =
    value?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback

internal fun parseVerificationStatus(value: String?): VerificationStatus =
    VerificationStatus.entries.firstOrNull { it.name == value }
        ?: throw IllegalStateException("Unsupported verification status.")

internal fun parseVerificationPartnerType(value: String?): PartnerType = when (value) {
    PartnerType.INDEPENDENT_DRIVER.name -> PartnerType.INDEPENDENT_DRIVER
    PartnerType.FLEET_OPERATOR.name -> PartnerType.FLEET_OPERATOR
    else -> throw IllegalStateException("Unsupported verification partner type.")
}

private suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitValue(): T =
    kotlinx.coroutines.suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { completed ->
            if (!continuation.isActive) return@addOnCompleteListener
            if (completed.isSuccessful) continuation.resume(completed.result)
            else continuation.resumeWithException(
                completed.exception ?: IllegalStateException("Firebase callable failed."),
            )
        }
    }

private suspend fun com.google.firebase.storage.UploadTask.awaitWithProgress(onProgress: (Int) -> Unit): com.google.firebase.storage.UploadTask.TaskSnapshot =
    suspendCancellableCoroutine { continuation ->
        val progressListener = com.google.firebase.storage.OnProgressListener<com.google.firebase.storage.UploadTask.TaskSnapshot> { task ->
            val total = task.totalByteCount
            onProgress(if (total > 0) ((task.bytesTransferred * 100) / total).toInt().coerceIn(0, 100) else 0)
        }
        addOnProgressListener(progressListener)
        addOnSuccessListener { snapshot ->
            removeOnProgressListener(progressListener)
            if (continuation.isActive) continuation.resume(snapshot)
        }
        addOnFailureListener { error ->
            removeOnProgressListener(progressListener)
            if (continuation.isActive) continuation.resumeWithException(error)
        }
        continuation.invokeOnCancellation { cancel(); removeOnProgressListener(progressListener) }
    }
