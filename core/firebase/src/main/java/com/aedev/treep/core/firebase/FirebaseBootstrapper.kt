package com.aedev.treep.core.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

class FirebaseBootstrapper(private val environment: FirebaseEnvironment) {
    fun initialize(context: Context) {
        if (!environment.isConfigured) {
            Log.i(TAG, "Firebase is not configured for this build variant; initialization skipped.")
            return
        }

        val app = FirebaseApp.getApps(context).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
            ?: error("Google Services did not initialize the default Firebase app.")
        FirebaseAppCheck.getInstance(app)
            .installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
    }

    private companion object {
        const val TAG = "TreepFirebase"
    }
}
