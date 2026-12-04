package com.aedev.treep.passenger

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.aedev.treep.core.common.TreepEnvironment
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.firebase.FirebaseEnvironment
import com.aedev.treep.core.identity.auth.GoogleCredentialManager
import com.aedev.treep.core.identity.auth.PhoneVerificationStart
import com.aedev.treep.core.identity.auth.UnavailableIdentityAuthRepository
import com.aedev.treep.core.identity.data.UnavailableIdentityProfileRepository
import com.aedev.treep.core.identity.domain.IdentityUseCases
import com.aedev.treep.core.identity.R as IdentityR
import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.model.PolicyDocuments
import com.aedev.treep.core.identity.model.SignedInUser
import com.aedev.treep.core.identity.model.UserProfile
import com.aedev.treep.core.identity.session.IdentityAppMode
import com.aedev.treep.core.identity.session.IdentitySessionManager
import com.aedev.treep.core.identity.session.IdentityViewModel
import com.aedev.treep.core.identity.ui.AccountSettingsScreen
import com.aedev.treep.core.identity.ui.IdentityErrorScreen
import com.aedev.treep.core.identity.ui.IdentityLoadingScreen
import com.aedev.treep.core.identity.ui.IdentitySignInScreen
import com.aedev.treep.core.identity.ui.IdentityWelcomeScreen
import com.aedev.treep.core.identity.ui.PhoneAuthenticationActions
import com.aedev.treep.core.identity.ui.PhoneAuthenticationScreen
import com.aedev.treep.core.identity.ui.PolicyConsentScreen
import com.aedev.treep.core.identity.ui.ProfileCompletionScreen
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class PassengerRedesignUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun passengerWorkspaceNavigatesAcrossHomeBookingsAlertsAndProfile() {
        composeRule.setContent {
            TreepTheme(darkTheme = false) {
                PassengerWorkspaceShell(
                    profile = UserProfile.previewSample(
                        displayName = "Maria Clara",
                        email = "maria@example.test",
                        phoneNumber = "+639171234567",
                    ),
                    isGuest = false,
                    onSettings = {},
                    onLinkPhone = {},
                    onSignIn = {},
                    onBack = null,
                )
            }
        }

        composeRule.onNodeWithText("Good day, Maria").assertIsDisplayed()
        composeRule.onNodeWithText("Trip discovery is in development").assertIsDisplayed()
        composeRule.onNodeWithText("Routes, schedules, and seat booking are not available in this preview yet.").assertIsDisplayed()

        composeRule.onNodeWithText("Bookings").performClick()
        composeRule.onNodeWithText("No bookings yet").assertIsDisplayed()

        composeRule.onNodeWithText("Alerts").performClick()
        composeRule.onNodeWithText("No trip alerts yet").assertIsDisplayed()

        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onNodeWithText("Maria Clara").assertIsDisplayed()
    }

    @Test
    fun passengerGuestModePreservesPublicAccessWithoutForcingLogin() {
        composeRule.setContent {
            TreepTheme(darkTheme = true) {
                PassengerWorkspaceShell(
                    profile = null,
                    isGuest = true,
                    onSettings = {},
                    onLinkPhone = {},
                    onSignIn = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Good day, traveler").assertIsDisplayed()
        composeRule.onNodeWithText("You are browsing as a guest.", substring = true).assertIsDisplayed()
    }

    @Test
    fun largeTextControlsExposeFullLabelsAndAccessibleTouchTargets() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val density = context.resources.displayMetrics.density
        val viewModel = createPreviewViewModel(context)
        val googleLabel = context.getString(IdentityR.string.identity_google_sign_in)
        val currentScreen = mutableStateOf<@Composable () -> Unit>({})

        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.5f)) {
                currentScreen.value.invoke()
            }
        }
        composeRule.runOnIdle {
            currentScreen.value = {
                TreepTheme(darkTheme = false) {
                    IdentitySignInScreen(
                        viewModel = viewModel,
                        webClientId = "synthetic",
                        onPhone = {},
                        onComplete = {},
                        onBack = {},
                        isPartner = false,
                    )
                }
            }
        }

        val googleButton = composeRule.onNodeWithText(googleLabel)
        googleButton.assertIsDisplayed().assertHasClickAction()
        assertTouchTargetAtLeast48Dp(googleButton, density)
        val googleText = composeRule.onNodeWithText(googleLabel, useUnmergedTree = true)
        val minimumGoogleLabelHeightDp = if (googleLabel.length >= 24) 34f else 15f
        assertTrue(
            "Google label should remain readable at large text",
            googleText.fetchSemanticsNode().boundsInRoot.height / density >= minimumGoogleLabelHeightDp,
        )

        composeRule.runOnIdle {
            currentScreen.value = {
                TreepTheme(darkTheme = false) {
                    PassengerWorkspaceShell(
                        profile = UserProfile.previewSample(displayName = "Maria Clara"),
                        isGuest = false,
                        onSettings = {},
                        onLinkPhone = {},
                        onSignIn = {},
                        onBack = null,
                    )
                }
            }
        }

        val bookingsLabel = context.getString(IdentityR.string.nav_bookings)
        val bookingsItem = composeRule.onNodeWithText(bookingsLabel)
        bookingsItem.assertIsDisplayed().assertHasClickAction()
        assertTouchTargetAtLeast48Dp(bookingsItem, density)
        val bookingsText = composeRule.onNodeWithText(bookingsLabel, useUnmergedTree = true)
        val minimumBookingsLabelHeightDp = if (bookingsLabel.contains(' ')) 30f else 15f
        assertTrue(
            "Bookings label should remain readable at large text",
            bookingsText.fetchSemanticsNode().boundsInRoot.height / density >= minimumBookingsLabelHeightDp,
        )
    }

    @Test
    fun phoneFormKeepsSendActionReachableWithImeVisible() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val density = context.resources.displayMetrics.density
        val authActions = object : PhoneAuthenticationActions {
            override suspend fun requestPhoneCode(
                activity: Activity,
                phoneNumber: String,
                resendId: String?,
                linkToCurrentUser: Boolean,
                reauthenticate: Boolean,
            ) = PhoneVerificationStart.CodeSent("synthetic-session")

            override suspend fun verifyPhoneCode(
                verificationId: String,
                code: String,
                linkToCurrentUser: Boolean,
                reauthenticate: Boolean,
            ) = SignedInUser("synthetic-uid", "Juan", null, "+639171234567", false, true, null)
        }

        composeRule.setContent {
            TreepTheme(darkTheme = false) {
                PhoneAuthenticationScreen(
                    authActions = authActions,
                    linkToCurrentUser = false,
                    initialPhoneNumber = "",
                    onComplete = {},
                    onBack = {},
                )
            }
        }

        val phoneField = composeRule.onNode(hasSetTextAction())
        phoneField.performClick()
        phoneField.performTextInput("09171234567")
        composeRule.waitForIdle()

        val sendCode = composeRule.onNodeWithText(context.getString(IdentityR.string.identity_send_code))
        sendCode.assertIsDisplayed().assertHasClickAction()
        assertTouchTargetAtLeast48Dp(phoneField, density)
        assertTouchTargetAtLeast48Dp(sendCode, density)

        val screenshot = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        val output = File(context.externalCacheDir, "screenshots/accessibility").apply { mkdirs() }
        FileOutputStream(File(output, "passenger-phone-ime-large-text.png")).use { stream ->
            screenshot.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
    }

    @Test
    fun capturePassengerRedesignScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("captureScreenshots") == "true")
        val context = ApplicationProvider.getApplicationContext<Context>()
        val scenarioDark = InstrumentationRegistry.getArguments().getString("captureTheme") == "dark"
        val outDir = File(context.externalCacheDir, "screenshots/passenger").apply { mkdirs() }
        val viewModel = createPreviewViewModel(context)
        val sampleProfile = UserProfile.previewSample(
            displayName = "Juan Dela Cruz",
            email = "juan.delacruz@example.test",
            phoneNumber = "+639171234567",
        )
        val fakePhoneActions = object : PhoneAuthenticationActions {
            override suspend fun requestPhoneCode(
                activity: Activity,
                phoneNumber: String,
                resendId: String?,
                linkToCurrentUser: Boolean,
                reauthenticate: Boolean,
            ) =
                PhoneVerificationStart.CodeSent("synthetic-session")
            override suspend fun verifyPhoneCode(verificationId: String, code: String, linkToCurrentUser: Boolean, reauthenticate: Boolean) =
                SignedInUser("uid", "Juan", null, "+639171234567", false, true, null)
        }

        val currentScreen = mutableStateOf<@Composable () -> Unit>({})
        composeRule.setContent {
            currentScreen.value.invoke()
        }

        fun writePng(name: String) {
            composeRule.waitForIdle()
            val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
            FileOutputStream(File(outDir, "$name.png")).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
        }

        fun saveScreen(name: String, darkTheme: Boolean = scenarioDark, content: @Composable () -> Unit) {
            composeRule.runOnIdle {
                currentScreen.value = { TreepTheme(darkTheme = darkTheme) { content() } }
            }
            writePng(name)
        }

        saveScreen("01-splash-loading-light") { IdentityLoadingScreen(isPartner = false) }
        saveScreen("02-welcome-light") { IdentityWelcomeScreen(isPartner = false, onBrowsePublic = {}, onSignIn = {}) }
        saveScreen("03-welcome-dark", darkTheme = true) { IdentityWelcomeScreen(isPartner = false, onBrowsePublic = {}, onSignIn = {}) }
        saveScreen("04-authentication-light") {
            IdentitySignInScreen(viewModel = viewModel, webClientId = "synthetic", onPhone = {}, onComplete = {}, onBack = {}, isPartner = false)
        }
        saveScreen("05-phone-input-light") {
            PhoneAuthenticationScreen(
                authActions = fakePhoneActions,
                linkToCurrentUser = false,
                initialPhoneNumber = "0917 123 4567",
                onComplete = {},
                onBack = {},
            )
        }

        composeRule.runOnIdle {
            currentScreen.value = {
                TreepTheme(darkTheme = false) {
                    PhoneAuthenticationScreen(
                        authActions = fakePhoneActions,
                        linkToCurrentUser = false,
                        initialPhoneNumber = "09171234567",
                        onComplete = {},
                        onBack = {},
                    )
                }
            }
        }
        composeRule.onNodeWithText(context.getString(IdentityR.string.identity_send_code)).performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("4829")
        writePng("06-otp-verification-light")

        saveScreen("07-profile-completion-light") {
            ProfileCompletionScreen(viewModel = viewModel, initialName = "Juan Dela Cruz", initialLanguage = "en", onComplete = {})
        }
        saveScreen("08-policy-consent-light") {
            PolicyConsentScreen(
                policies = PolicyDocuments(
                    termsVersion = "DEV_SYNTHETIC_V1",
                    privacyVersion = "DEV_SYNTHETIC_V1",
                    termsTitle = "Passenger Terms of Use",
                    termsText = "Synthetic development terms copy for UI verification.",
                    privacyTitle = "Privacy Notice",
                    privacyText = "Synthetic development privacy notice copy for UI verification.",
                ),
                viewModel = viewModel,
                onComplete = {},
            )
        }
        saveScreen("09-home-signed-in-light") {
            PassengerWorkspaceShell(profile = sampleProfile, isGuest = false, onSettings = {}, onLinkPhone = {}, onSignIn = {}, onBack = null)
        }
        saveScreen("10-home-signed-in-dark", darkTheme = true) {
            PassengerWorkspaceShell(profile = sampleProfile, isGuest = false, onSettings = {}, onLinkPhone = {}, onSignIn = {}, onBack = null)
        }
        saveScreen("11-home-guest-light") {
            PassengerWorkspaceShell(profile = null, isGuest = true, onSettings = {}, onLinkPhone = {}, onSignIn = {}, onBack = {})
        }

        composeRule.runOnIdle {
            currentScreen.value = {
                TreepTheme(darkTheme = false) {
                    PassengerWorkspaceShell(profile = sampleProfile, isGuest = false, onSettings = {}, onLinkPhone = {}, onSignIn = {}, onBack = null)
                }
            }
        }
        composeRule.onNodeWithText(context.getString(IdentityR.string.nav_bookings)).performClick()
        writePng("12-bookings-empty-light")

        composeRule.onNodeWithText(context.getString(IdentityR.string.nav_profile)).performClick()
        writePng("13-profile-light")

        saveScreen("14-settings-light") {
            AccountSettingsScreen(
                session = IdentitySession(status = IdentityStatus.PROFILE_COMPLETE, profile = sampleProfile),
                viewModel = viewModel,
                onChangePhoto = {},
                onLinkPhone = {},
                onBack = {},
            )
        }
        saveScreen("15-error-state-light") {
            IdentityErrorScreen(
                message = "Identity services are not configured for this environment. Contact the project owner.",
                onRetry = {},
                onSignOut = {},
            )
        }
    }

    private fun createPreviewViewModel(context: Context): IdentityViewModel {
        val authRepo = UnavailableIdentityAuthRepository()
        val profileRepo = UnavailableIdentityProfileRepository()
        val env = FirebaseEnvironment(TreepEnvironment.PRODUCTION, "", "", "", "", false, "")
        val sessionManager = IdentitySessionManager(env, authRepo, profileRepo, IdentityAppMode.PASSENGER)
        val useCases = IdentityUseCases(authRepo, GoogleCredentialManager(context, authRepo), profileRepo)
        return IdentityViewModel(sessionManager, useCases)
    }

    private fun assertTouchTargetAtLeast48Dp(node: SemanticsNodeInteraction, density: Float) {
        val bounds = node.fetchSemanticsNode().boundsInRoot
        val minimum = 48f * density
        assertTrue("Touch target width is below 48dp: ${bounds.width / density}dp", bounds.width >= minimum)
        assertTrue("Touch target height is below 48dp: ${bounds.height / density}dp", bounds.height >= minimum)
    }
}
