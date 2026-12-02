package com.aedev.treep.core.identity.data

import android.net.Uri
import com.aedev.treep.core.identity.auth.configurationError
import com.aedev.treep.core.identity.model.NotificationPreferences
import com.aedev.treep.core.identity.model.PolicyDocuments
import com.aedev.treep.core.identity.model.SignedInUser
import com.aedev.treep.core.identity.model.UserProfile
import com.aedev.treep.core.identity.model.VerificationSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class UnavailableIdentityProfileRepository : IdentityProfileRepository {
    override suspend fun ensureProfile(user: SignedInUser): Unit = unavailable()
    override suspend fun getPolicyDocuments(): PolicyDocuments = unavailable()
    override fun observeProfile(uid: String): Flow<UserProfile?> = flowOf(null)
    override fun observeLatestVerification(uid: String): Flow<VerificationSummary?> = flowOf(null)
    override suspend fun updateProfile(displayName: String, preferredLanguage: String): Unit = unavailable()
    override suspend fun acceptPolicies(termsVersion: String, privacyVersion: String): Unit = unavailable()
    override suspend fun updateNotificationPreferences(preferences: NotificationPreferences): Unit = unavailable()
    override suspend fun requestAccountDeletion(): Unit = unavailable()
    override suspend fun uploadProfilePhoto(uri: Uri, onProgress: (Int) -> Unit): Unit = unavailable()
    override suspend fun uploadVerificationDocument(uri: Uri, requestId: String, category: String, onProgress: (Int) -> Unit): Unit = unavailable()
    override suspend fun invoke(functionName: String, payload: Map<String, Any?>): Map<String, Any?> = unavailable()

    private fun unavailable(): Nothing = throw configurationError()
}
