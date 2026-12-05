package com.aedev.treep.core.firebase

import android.content.Context
import com.aedev.treep.core.common.TreepEnvironment
import com.google.firebase.FirebaseApp

data class FirebaseEnvironment(
    val environment: TreepEnvironment,
    val projectId: String,
    val apiKey: String,
    val applicationId: String,
    val storageBucket: String,
    val useEmulators: Boolean,
    val emulatorHost: String = "10.0.2.2",
) {
    val isConfigured: Boolean
        get() = projectMatchesEnvironment &&
            projectId.isNotBlank() &&
            apiKey.isNotBlank() &&
            applicationId.isNotBlank() &&
            storageBucket.isNotBlank()

    private val projectMatchesEnvironment: Boolean
        get() = when (environment) {
            TreepEnvironment.DEVELOPMENT -> projectId == if (useEmulators) "demo-treep" else "treep-c0e36"
            else -> projectId != "treep-c0e36" && !projectId.startsWith("demo-")
        }

    companion object {
        fun fromDefaultApp(context: Context, environment: TreepEnvironment): FirebaseEnvironment {
            val app = FirebaseApp.getApps(context).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
            val options = app?.options
            if (environment == TreepEnvironment.DEVELOPMENT && options != null) {
                require(options.projectId == "treep-c0e36") {
                    "Development Firebase configuration must target treep-c0e36."
                }
            }
            return FirebaseEnvironment(
                environment = environment,
                projectId = options?.projectId.orEmpty(),
                apiKey = options?.apiKey.orEmpty(),
                applicationId = options?.applicationId.orEmpty(),
                storageBucket = options?.storageBucket.orEmpty(),
                useEmulators = false,
            )
        }
    }

    init {
        require(!useEmulators || environment == TreepEnvironment.DEVELOPMENT) {
            "Firebase emulators may only be enabled for the development environment."
        }
        require(!useEmulators || projectId.startsWith("demo-")) {
            "Firebase emulators require a demo-* project ID to prevent cloud access."
        }
        require(!useEmulators || emulatorHost.isNotBlank()) {
            "An emulator host is required when Firebase emulators are enabled."
        }
    }
}
