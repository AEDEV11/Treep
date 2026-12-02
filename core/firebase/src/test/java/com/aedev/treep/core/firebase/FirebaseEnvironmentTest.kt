package com.aedev.treep.core.firebase

import com.aedev.treep.core.common.TreepEnvironment
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirebaseEnvironmentTest {
    @Test
    fun `complete demo development config is ready for emulators`() {
        val environment = FirebaseEnvironment(
            environment = TreepEnvironment.DEVELOPMENT,
            projectId = "demo-treep",
            apiKey = "demo-api-key",
            applicationId = "1:000000000000:android:0000000000000000",
            storageBucket = "demo-treep.appspot.com",
            useEmulators = true,
        )

        assertTrue(environment.isConfigured)
    }

    @Test
    fun `incomplete staging config stays uninitialized`() {
        val environment = FirebaseEnvironment(
            environment = TreepEnvironment.STAGING,
            projectId = "",
            apiKey = "",
            applicationId = "",
            storageBucket = "",
            useEmulators = false,
        )

        assertFalse(environment.isConfigured)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `emulators reject real Firebase project IDs`() {
        FirebaseEnvironment(
            environment = TreepEnvironment.DEVELOPMENT,
            projectId = "treep-dev",
            apiKey = "demo-api-key",
            applicationId = "1:000000000000:android:0000000000000000",
            storageBucket = "treep-dev.appspot.com",
            useEmulators = true,
        )
    }
}
