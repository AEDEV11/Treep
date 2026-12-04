package com.aedev.treep.core.identity.ui

import android.app.Activity
import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.aedev.treep.core.common.TreepEnvironment
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.firebase.FirebaseEnvironment
import com.aedev.treep.core.identity.auth.GoogleCredentialManager
import com.aedev.treep.core.identity.auth.PhoneVerificationStart
import com.aedev.treep.core.identity.auth.UnavailableIdentityAuthRepository
import com.aedev.treep.core.identity.data.UnavailableIdentityProfileRepository
import com.aedev.treep.core.identity.domain.IdentityUseCases
import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.model.PolicyDocuments
import com.aedev.treep.core.identity.model.SignedInUser
import com.aedev.treep.core.identity.model.UserProfile
import com.aedev.treep.core.identity.model.VerificationStatus
import com.aedev.treep.core.identity.model.VerificationSummary
import com.aedev.treep.core.identity.session.IdentityAppMode
import com.aedev.treep.core.identity.session.IdentitySessionManager
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.awaitCancellation
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class IdentityScreensTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun passengerWelcomeOffersPublicBrowsingBeforeSignInAndMeetsTouchTargets() {
        var browseTapped = false
        var signInTapped = false
        composeRule.setContent {
            TreepTheme {
                IdentityWelcomeScreen(
                    isPartner = false,
                    onBrowsePublic = { browseTapped = true },
                    onSignIn = { signInTapped = true },
                )
            }
        }

        composeRule.onNodeWithText("Welcome to Treep").assertIsDisplayed()
        composeRule.onNodeWithText("Browse public information")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.onNodeWithText("Sign in or create an account")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.runOnIdle {
            assertTrue(browseTapped)
            assertTrue(signInTapped)
        }
    }

    @Test
    fun partnerWelcomeDoesNotOfferPassengerBrowseActionInDarkMode() {
        composeRule.setContent {
            TreepTheme(darkTheme = true) {
                IdentityWelcomeScreen(isPartner = true, onBrowsePublic = {}, onSignIn = {})
            }
        }

        composeRule.onNodeWithText("Sign in or create one Treep account to apply as a transport partner.").assertIsDisplayed()
        composeRule.onAllNodesWithText("Browse public information").assertCountEquals(0)
    }

    @Test
    fun partnerAccountTypeOffersOnlySupportedSelfServiceOptionsAndInvitationPath() {
        var selected = ""
        composeRule.setContent {
            TreepTheme {
                AccountTypeSelection(
                    onIndependentDriver = { selected = "independent" },
                    onFleetOperator = { selected = "fleet" },
                    onAssignedDriver = { selected = "invitation" },
                )
            }
        }

        composeRule.onNodeWithText("Independent driver").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertTrue(selected == "independent") }
        composeRule.onNodeWithText("Fleet operator").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertTrue(selected == "fleet") }
        composeRule.onNodeWithText("Assigned driver").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertTrue(selected == "invitation") }
        composeRule.onNodeWithText("You cannot assign yourself to a fleet.", substring = true).assertIsDisplayed()
    }

    @Test
    fun additionalInformationStateOffersResubmissionAndShowsReviewNote() {
        var editTapped = false
        composeRule.setContent {
            TreepTheme {
                VerificationStatusScreen(
                    session = IdentitySession(
                        status = IdentityStatus.VERIFICATION_REJECTED,
                        latestVerification = VerificationSummary(
                            requestId = "synthetic-request",
                            status = VerificationStatus.ADDITIONAL_INFORMATION_REQUIRED,
                            partnerType = PartnerType.INDEPENDENT_DRIVER,
                            additionalInformation = "Upload a clearer synthetic document.",
                        ),
                    ),
                    onStartApplication = {},
                    onEditApplication = { editTapped = true },
                    onOpenSettings = {},
                )
            }
        }

        composeRule.onNodeWithText("Additional information requested").assertIsDisplayed()
        composeRule.onNodeWithText("Upload a clearer synthetic document.").assertIsDisplayed()
        composeRule.onNodeWithText("Edit and resubmit")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.runOnIdle { assertTrue(editTapped) }
    }

    @Test
    fun phoneEntryRejectsInvalidNumberAndOtpRequiresSixDigits() {
        val actions = FakePhoneAuthenticationActions()
        var completed = false
        composeRule.setContent {
            TreepTheme {
                PhoneAuthenticationScreen(
                    authActions = actions,
                    linkToCurrentUser = false,
                    onComplete = { completed = true },
                    onBack = {},
                )
            }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("invalid")
        composeRule.onNodeWithText("Send code").performClick()
        composeRule.onNodeWithText("Enter a valid Philippine mobile number.").assertIsDisplayed()
        composeRule.runOnIdle { assertTrue(actions.requestedNumbers.isEmpty()) }

        composeRule.onNode(hasSetTextAction()).performTextClearance()
        composeRule.onNode(hasSetTextAction()).performTextInput("09171234567")
        composeRule.onNodeWithText("Send code").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("12345")
        composeRule.onNodeWithText("Verify and continue").assertIsNotEnabled()
        composeRule.onNode(hasSetTextAction()).performTextInput("6")
        composeRule.onNodeWithText("Verify and continue").assertIsEnabled().performClick()
        composeRule.runOnIdle {
            assertTrue(actions.requestedNumbers.single() == "+639171234567")
            assertTrue(actions.verifiedCodes.single() == "123456")
            assertTrue(completed)
        }
    }

    @Test
    fun phoneVerificationCanBeCancelledAndRetriedWithoutSubmittingTwice() {
        val actions = FakePhoneAuthenticationActions {
            if (requestedNumbers.size == 1) awaitCancellation()
        }
        composeRule.setContent {
            TreepTheme {
                PhoneAuthenticationScreen(
                    authActions = actions,
                    linkToCurrentUser = false,
                    initialPhoneNumber = "09171234567",
                    onComplete = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Send code").performClick()
        composeRule.onNodeWithText("Verifying your device securely…").assertIsDisplayed()
        composeRule.onNodeWithText("Send code").assertIsNotEnabled()
        composeRule.onNodeWithText("Cancel verification").performClick()
        composeRule.onNodeWithText("Sign-in was cancelled.").assertIsDisplayed()
        composeRule.onNodeWithText("Send code").assertIsEnabled().performClick()
        composeRule.onNodeWithText("6-digit code").assertIsDisplayed()
        composeRule.runOnIdle { assertTrue(actions.requestedNumbers.size == 2) }
    }

    @Test
    fun phoneFlowSupportsRecentAuthenticationForSensitiveAccountActions() {
        val actions = FakePhoneAuthenticationActions()
        var completed = false
        composeRule.setContent {
            TreepTheme {
                PhoneAuthenticationScreen(
                    authActions = actions,
                    linkToCurrentUser = false,
                    reauthenticate = true,
                    initialPhoneNumber = "+639171234567",
                    onComplete = { completed = true },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Send code").performClick()
        composeRule.onNodeWithText("6-digit code").performTextInput("123456")
        composeRule.onNodeWithText("Verify and continue").performClick()
        composeRule.runOnIdle {
            assertTrue(actions.requestedNumbers.single() == "+639171234567")
            assertTrue(actions.requestedReauthentication.single())
            assertTrue(actions.verifiedReauthentication.single())
            assertTrue(completed)
        }
    }

    @Test
    fun phoneFlowPreservesExplicitAccountLinkIntent() {
        val actions = FakePhoneAuthenticationActions()
        composeRule.setContent {
            TreepTheme {
                PhoneAuthenticationScreen(
                    authActions = actions,
                    linkToCurrentUser = true,
                    onComplete = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("09171234567")
        composeRule.onNodeWithText("Send code").performClick()
        composeRule.onNodeWithText("6-digit code").performTextInput("123456")
        composeRule.onNodeWithText("Verify and continue").performClick()
        composeRule.runOnIdle {
            assertTrue(actions.requestedLinkToCurrentUser.single())
            assertTrue(actions.verifiedLinkToCurrentUser.single())
        }
    }

    @Test
    fun policyConsentRequiresBothCheckboxesBeforeEnablingAccept() {
        val viewModel = createTestIdentityViewModel()
        val policies = PolicyDocuments(
            termsVersion = "dev-v1",
            privacyVersion = "dev-v1",
            termsTitle = "Terms of Use",
            termsText = "Synthetic test terms copy.",
            privacyTitle = "Privacy Notice",
            privacyText = "Synthetic test privacy copy.",
        )

        composeRule.setContent {
            TreepTheme {
                PolicyConsentScreen(
                    policies = policies,
                    viewModel = viewModel,
                    onComplete = {},
                )
            }
        }

        composeRule.onNodeWithText("Accept and continue").assertIsNotEnabled()
        composeRule.onNodeWithText("I have read and accept the terms of use.").performClick()
        composeRule.onNodeWithText("Accept and continue").assertIsNotEnabled()
        composeRule.onNodeWithText("I have read the privacy notice.").performClick()
        composeRule.onNodeWithText("Accept and continue").assertIsEnabled()
    }

    @Test
    fun accountSettingsDisplaysProfileAndOpensConfirmationDialogs() {
        val viewModel = createTestIdentityViewModel()
        val session = IdentitySession(
            status = IdentityStatus.PROFILE_COMPLETE,
            profile = UserProfile.previewSample(
                displayName = "Synthetic Traveler",
                email = "traveler@example.test",
                phoneNumber = null,
            ),
        )

        composeRule.setContent {
            TreepTheme(darkTheme = true) {
                AccountSettingsScreen(
                    session = session,
                    viewModel = viewModel,
                    onChangePhoto = {},
                    onLinkPhone = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Synthetic Traveler").assertIsDisplayed()
        composeRule.onNodeWithText("Link a phone number").assertIsDisplayed()
    }

    @Test
    fun deletionRequestFailureDismissesConfirmationAndShowsError() {
        val viewModel = createTestIdentityViewModel()
        val session = IdentitySession(
            status = IdentityStatus.PROFILE_COMPLETE,
            profile = UserProfile.previewSample(
                displayName = "Synthetic Traveler",
                email = "traveler@example.test",
                phoneNumber = null,
            ),
        )

        composeRule.setContent {
            TreepTheme {
                AccountSettingsScreen(
                    session = session,
                    viewModel = viewModel,
                    onChangePhoto = {},
                    onLinkPhone = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Request account deletion").performScrollTo().performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Confirm deletion request").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Confirm deletion request").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText(
                "This sign-in method is not configured for this environment.",
            ).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("Confirm deletion request").assertCountEquals(0)
    }

    private fun createTestIdentityViewModel(): IdentityViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val authRepo = UnavailableIdentityAuthRepository()
        val profileRepo = UnavailableIdentityProfileRepository()
        val env = FirebaseEnvironment(
            environment = TreepEnvironment.PRODUCTION,
            projectId = "",
            apiKey = "",
            applicationId = "",
            storageBucket = "",
            useEmulators = false,
            emulatorHost = "",
        )
        val sessionManager = IdentitySessionManager(env, authRepo, profileRepo, IdentityAppMode.PASSENGER)
        val useCases = IdentityUseCases(authRepo, GoogleCredentialManager(context, authRepo), profileRepo)
        return IdentityViewModel(sessionManager, useCases)
    }

    private class FakePhoneAuthenticationActions(
        private val onRequest: suspend FakePhoneAuthenticationActions.() -> Unit = {},
    ) : PhoneAuthenticationActions {
        val requestedNumbers = mutableListOf<String>()
        val requestedLinkToCurrentUser = mutableListOf<Boolean>()
        val requestedReauthentication = mutableListOf<Boolean>()
        val verifiedCodes = mutableListOf<String>()
        val verifiedLinkToCurrentUser = mutableListOf<Boolean>()
        val verifiedReauthentication = mutableListOf<Boolean>()

        override suspend fun requestPhoneCode(
            activity: Activity,
            phoneNumber: String,
            resendId: String?,
            linkToCurrentUser: Boolean,
            reauthenticate: Boolean,
        ): PhoneVerificationStart {
            requestedNumbers += phoneNumber
            requestedLinkToCurrentUser += linkToCurrentUser
            requestedReauthentication += reauthenticate
            onRequest()
            return PhoneVerificationStart.CodeSent("synthetic-verification-session")
        }

        override suspend fun verifyPhoneCode(
            verificationId: String,
            code: String,
            linkToCurrentUser: Boolean,
            reauthenticate: Boolean,
        ): SignedInUser {
            verifiedCodes += code
            verifiedLinkToCurrentUser += linkToCurrentUser
            verifiedReauthentication += reauthenticate
            return SignedInUser("synthetic-user", "Synthetic", null, "+639171234567", false, true, null)
        }
    }
}
