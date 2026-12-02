package com.aedev.treep.core.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.storage.FirebaseStorage

class FirebaseBootstrapper(
    private val environment: FirebaseEnvironment,
    private val useDevelopmentAppCheck: Boolean = false,
) {
    fun initialize(context: Context) {
        if (!environment.isConfigured) {
            Log.i(TAG, "Firebase is not configured for this build variant; initialization skipped.")
            return
        }

        val options = FirebaseOptions.Builder()
            .setApiKey(environment.apiKey)
            .setApplicationId(environment.applicationId)
            .setProjectId(environment.projectId)
            .setStorageBucket(environment.storageBucket)
            .build()

        val app = FirebaseApp.getApps(context)
            .firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
            ?: FirebaseApp.initializeApp(context, options)

        if (!environment.useEmulators) {
            FirebaseAppCheck.getInstance(app)
                .installAppCheckProviderFactory(
                    if (useDevelopmentAppCheck && environment.projectId == "treep-c0e36") {
                        developmentAppCheckFactory()
                    } else {
                        PlayIntegrityAppCheckProviderFactory.getInstance()
                    },
                )
        }

        if (environment.useEmulators) {
            FirebaseAuth.getInstance(app).useEmulator(environment.emulatorHost, AUTH_PORT)
            FirebaseFirestore.getInstance(app).useEmulator(environment.emulatorHost, FIRESTORE_PORT)
            FirebaseFunctions.getInstance(app, FUNCTIONS_REGION)
                .useEmulator(environment.emulatorHost, FUNCTIONS_PORT)
            FirebaseStorage.getInstance(app).useEmulator(environment.emulatorHost, STORAGE_PORT)
            Log.i(TAG, "Firebase development emulators configured.")
        }
    }

    private companion object {
        const val TAG = "TreepFirebase"
        const val AUTH_PORT = 9099
        const val FIRESTORE_PORT = 8080
        const val FUNCTIONS_PORT = 5001
        const val STORAGE_PORT = 9199
        const val FUNCTIONS_REGION = "asia-southeast1"
    }
}
