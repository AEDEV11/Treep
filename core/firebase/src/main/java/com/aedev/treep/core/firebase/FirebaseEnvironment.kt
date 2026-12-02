package com.aedev.treep.core.firebase

import com.aedev.treep.core.common.TreepEnvironment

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
