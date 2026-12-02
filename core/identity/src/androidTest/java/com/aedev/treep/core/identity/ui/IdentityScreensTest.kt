package com.aedev.treep.core.identity.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import android.app.Activity
import com.aedev.treep.core.identity.auth.PhoneVerificationStart
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.model.VerificationStatus
import com.aedev.treep.core.identity.model.VerificationSummary
import com.aedev.treep.core.identity.model.SignedInUser
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class IdentityScreensTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun passengerWelcomeOffersPublicBrowsingBeforeSignIn() {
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
        composeRule.onNodeWithText("Browse public information").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Sign in or create an account").assertIsDisplayed().performClick()
        composeRule.runOnIdle {
            assertTrue(browseTapped)
            assertTrue(signInTapped)
        }
    }

    @Test
    fun partnerWelcomeDoesNotOfferPassengerBrowseAction() {
        composeRule.setContent {
            TreepTheme {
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
        composeRule.onNodeWithText("Edit and resubmit").assertIsDisplayed().performClick()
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

    private class FakePhoneAuthenticationActions : PhoneAuthenticationActions {
        val requestedNumbers = mutableListOf<String>()
        val requestedReauthentication = mutableListOf<Boolean>()
        val verifiedCodes = mutableListOf<String>()
        val verifiedReauthentication = mutableListOf<Boolean>()

        override suspend fun requestPhoneCode(
            activity: Activity,
            phoneNumber: String,
            resendId: String?,
            reauthenticate: Boolean,
        ): PhoneVerificationStart {
            requestedNumbers += phoneNumber
            requestedReauthentication += reauthenticate
            return PhoneVerificationStart.CodeSent("synthetic-verification-session")
        }

        override suspend fun verifyPhoneCode(
            verificationId: String,
            code: String,
            linkToCurrentUser: Boolean,
            reauthenticate: Boolean,
        ): SignedInUser {
            verifiedCodes += code
            verifiedReauthentication += reauthenticate
            return SignedInUser("synthetic-user", "Synthetic", null, "+639171234567", false, true, null)
        }
    }
}
