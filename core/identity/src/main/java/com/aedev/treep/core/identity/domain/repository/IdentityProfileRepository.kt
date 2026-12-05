package com.aedev.treep.core.identity.domain.repository

import android.net.Uri
import com.aedev.treep.core.identity.model.NotificationPreferences
import com.aedev.treep.core.identity.model.PolicyDocuments
import com.aedev.treep.core.identity.model.SignedInUser
import com.aedev.treep.core.identity.model.UserProfile
import com.aedev.treep.core.identity.model.VerificationSummary
import kotlinx.coroutines.flow.Flow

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
