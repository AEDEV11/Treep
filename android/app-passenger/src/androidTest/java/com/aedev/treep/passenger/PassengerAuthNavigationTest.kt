package com.aedev.treep.passenger

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aedev.treep.core.identity.R as IdentityR
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PassengerAuthNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun missingProductionConfigurationShowsRecoverableErrorInsteadOfEmulatorFallback() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val configuredDevelopment = context.packageName.endsWith(".dev")
        val expectedText = context.getString(
            if (configuredDevelopment) IdentityR.string.identity_welcome_title else IdentityR.string.identity_error_configuration,
        )
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText(expectedText, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        if (configuredDevelopment) {
            composeRule.onNodeWithText(expectedText).assertIsDisplayed()
        } else {
            composeRule.onNodeWithText(context.getString(IdentityR.string.identity_retry)).assertIsDisplayed()
        }
    }
}
