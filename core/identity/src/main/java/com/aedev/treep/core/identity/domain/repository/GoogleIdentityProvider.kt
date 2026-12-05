package com.aedev.treep.core.identity.domain.repository

import android.app.Activity
import com.aedev.treep.core.identity.model.SignedInUser

interface GoogleIdentityProvider {
    suspend fun authenticate(activity: Activity, webClientId: String): SignedInUser
    suspend fun reauthenticate(activity: Activity, webClientId: String): SignedInUser
    suspend fun clearCredentialState()
}
