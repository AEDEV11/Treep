package com.aedev.treep.partner

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.identity.auth.GoogleCredentialManager
import com.aedev.treep.core.identity.auth.IdentityErrorMapper
import com.aedev.treep.core.identity.auth.UnavailableIdentityAuthRepository
import com.aedev.treep.core.identity.data.IdentityProfileRepository
import com.aedev.treep.core.identity.domain.IdentityUseCases
import com.aedev.treep.core.identity.R as IdentityR
import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.model.NotificationPreferences
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.model.PolicyDocuments
import com.aedev.treep.core.identity.model.SignedInUser
import com.aedev.treep.core.identity.model.UserProfile
import com.aedev.treep.core.identity.model.VerificationStatus
import com.aedev.treep.core.identity.model.VerificationSummary
import com.aedev.treep.core.identity.session.IdentityAppMode
import com.aedev.treep.core.identity.session.IdentitySessionManager
import com.aedev.treep.core.identity.session.IdentityViewModel
import com.aedev.treep.core.identity.ui.AccountTypeSelection
import com.aedev.treep.core.identity.ui.AssignedDriverInvitationScreen
import com.aedev.treep.core.identity.ui.IdentityErrorScreen
import com.aedev.treep.core.identity.ui.IdentityLoadingScreen
import com.aedev.treep.core.identity.ui.IdentitySignInScreen
import com.aedev.treep.core.identity.ui.IdentityWelcomeScreen
import com.aedev.treep.core.identity.ui.PartnerOnboardingScreen
import com.aedev.treep.core.identity.ui.VerificationStatusScreen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class PartnerRedesignUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun partnerApplicationTypeParserRejectsUnsupportedVerificationTypes() {
        assertEquals(PartnerType.INDEPENDENT_DRIVER, parsePartnerApplicationType("INDEPENDENT_DRIVER"))
        assertEquals(PartnerType.FLEET_OPERATOR, parsePartnerApplicationType("FLEET_OPERATOR"))
        assertNull(parsePartnerApplicationType("ASSIGNED_DRIVER"))
        assertNull(parsePartnerApplicationType("FUTURE_PARTNER_TYPE"))
        assertNull(parsePartnerApplicationType(null))
    }

    @Test
    fun fareInputUsesExactCentavosAndRejectsExtraPrecision() {
        assertEquals(15000L, parseFarePesos("150"))
        assertEquals(15025L, parseFarePesos("150.25"))
        assertNull(parseFarePesos("150.251"))
        assertNull(parseFarePesos("-1"))
    }

    @Test
    fun tripTimeConvertsPhilippineCrossMidnightScheduleToUtc() {
        val departure = parseTripTime("2026-12-10 23:30")
        val arrival = parseTripTime("2026-12-11 01:30")
        assertEquals(2 * 60 * 60 * 1000L, arrival!! - departure!!)
        assertEquals("2026-12-11 01:30", displayTripTime(arrival))
        assertNull(parseTripTime("2026-02-30 01:30"))
    }

    @Test
    fun partnerFormScrollsToFocusedFieldAndKeepsContinueVisibleWithIme() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewModel = createNoOpCallableViewModel(context)
        val currentScreen = mutableStateOf<@Composable () -> Unit>({})

        composeRule.setContent {
            currentScreen.value.invoke()
        }
        composeRule.runOnIdle {
            currentScreen.value = {
                TreepTheme(darkTheme = false) {
                    PartnerOnboardingScreen(
                        viewModel = viewModel,
                        requestId = "synthetic-ime-request",
                        partnerType = PartnerType.INDEPENDENT_DRIVER,
                        userPhoneNumber = "+639181234567",
                        initialData = mapOf(
                            "legalName" to "Maria Santos",
                            "email" to "maria.santos@operator.test",
                            "addressLine" to "42 Provincial Highway",
                            "barangay" to "San Isidro",
                            "cityOrMunicipality" to "Calamba",
                            "province" to "Laguna",
                        ),
                        requiredDocuments = emptyList(),
                        uploadedCategoriesForRevision = emptyList(),
                        startResubmission = false,
                        onSubmitted = {},
                        onBack = {},
                    )
                }
            }
        }

        // The populated TextField semantics expose the entered value rather than its floating label.
        // In this independent-driver step, Province is the sixth editable field.
        val provinceField = composeRule.onAllNodes(hasSetTextAction())[5]
        provinceField.performScrollTo().performClick()
        composeRule.waitForIdle()

        provinceField.assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(IdentityR.string.identity_continue))
            .assertIsDisplayed()

        val screenshot = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        val output = File(context.externalCacheDir, "screenshots/accessibility").apply { mkdirs() }
        FileOutputStream(File(output, "partner-form-ime-large-text.png")).use { stream ->
            screenshot.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
    }

    @Test
    fun partnerWorkspaceEnforcesOperatorOwnerInvitationPrivilegeAndRendersDarkMode() {
        val samplePartner = UserProfile.previewSample(
            displayName = "Ramon Magsaysay",
            email = "ramon@operator.test",
            phoneNumber = "+639181234567",
        )

        composeRule.setContent {
            TreepTheme(darkTheme = true) {
                PartnerWorkspaceShell(
                    profile = samplePartner,
                    approved = false,
                    membershipRole = "INDEPENDENT_DRIVER",
                    onSettings = {},
                    onInvite = null,
                )
            }
        }

        composeRule.onNodeWithText("Verification required").assertIsDisplayed()
        composeRule.onAllNodesWithText("Manage").assertCountEquals(0)
        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onAllNodesWithText("Invite an assigned driver").assertCountEquals(0)
    }

    @Test
    fun partnerApprovedOwnerSeesInvitationActionAndRoutes() {
        val sampleOwner = UserProfile.previewSample(
            displayName = "Gabriela Silang",
            email = "gabriela@fleet.test",
            phoneNumber = "+639181234568",
        )

        composeRule.setContent {
            TreepTheme(darkTheme = false) {
                PartnerWorkspaceShell(
                    profile = sampleOwner,
                    approved = true,
                    membershipRole = "OPERATOR_OWNER",
                    onSettings = {},
                    onInvite = {},
                    tripsContent = { _ -> },
                    onRoutes = {},
                    onAssignments = {},
                    onDrivers = {},
                    onVehicles = {},
                )
            }
        }

        composeRule.onNodeWithText("Approved").assertIsDisplayed()
        composeRule.onNodeWithText("Quick actions").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Routes and fares").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Driver–vehicle assignments").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Drivers").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Vehicles").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Manage").performClick()
        composeRule.onNodeWithText("Manage operations").assertIsDisplayed()
        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onNodeWithText("Invite an assigned driver").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun approvedIndependentDriverSeesOwnOperationalSetupWithoutFleetInvitation() {
        val profile = UserProfile.previewSample(displayName = "Synthetic Independent")
        composeRule.setContent {
            TreepTheme {
                PartnerWorkspaceShell(
                    profile = profile,
                    approved = true,
                    membershipRole = "INDEPENDENT_DRIVER",
                    onSettings = {},
                    onInvite = null,
                    tripsContent = { _ -> },
                    onRoutes = {},
                    onAssignments = {},
                    onDrivers = {},
                    onVehicles = {},
                )
            }
        }

        composeRule.onNodeWithText("Manage").performClick()
        composeRule.onNodeWithText("Manage operations").assertIsDisplayed()
        composeRule.onNodeWithText("Routes and fares").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Driver–vehicle assignments").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Vehicles").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onAllNodesWithText("Invite an assigned driver").assertCountEquals(0)
    }

    @Test
    fun assignedDriverGetsTripAndReadOnlyAssignmentNavigationOnly() {
        val profile = UserProfile.previewSample(displayName = "Synthetic Assigned Driver")
        composeRule.setContent {
            TreepTheme {
                PartnerWorkspaceShell(
                    profile = profile,
                    approved = true,
                    membershipRole = "ASSIGNED_DRIVER",
                    onSettings = {},
                    onInvite = null,
                    tripsContent = { _ -> },
                    onAssignments = {},
                )
            }
        }

        composeRule.onNodeWithText("Manage").performClick()
        composeRule.onNodeWithText("Driver–vehicle assignments").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Routes and fares").assertCountEquals(0)
        composeRule.onAllNodesWithText("Drivers").assertCountEquals(0)
        composeRule.onAllNodesWithText("Vehicles").assertCountEquals(0)
        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onAllNodesWithText("Invite an assigned driver").assertCountEquals(0)
    }

    @Test
    fun tripDraftCanOpenSetupScreensAndRefreshResourcesAfterReturning() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var routeReady = false
        var assignmentReady = false
        val route = mapOf<String, Any?>(
            "id" to "synthetic-route",
            "name" to "Test Sablayan–Santa Cruz–Mamburao",
            "revision" to 1L,
            "status" to "ACTIVE",
            "stops" to listOf(
                mapOf("label" to "Sablayan"),
                mapOf("label" to "Santa Cruz"),
                mapOf("label" to "Mamburao"),
            ),
            "fares" to listOf(
                mapOf("from" to 0, "to" to 1, "centavos" to 15000),
                mapOf("from" to 1, "to" to 2, "centavos" to 10000),
                mapOf("from" to 0, "to" to 2, "centavos" to 25000),
            ),
        )
        val assignment = mapOf<String, Any?>(
            "id" to "synthetic-assignment",
            "driverName" to "Synthetic Independent Driver",
            "plate" to "TSTVEH001",
            "status" to "ACTIVE",
            "revision" to 1L,
        )
        val viewModel = createNoOpCallableViewModel(context) { name, _ ->
            when (name) {
                "listOperatorTrips" -> mapOf("trips" to emptyList<Any>(), "next" to null)
                "listOperatorRoutes" -> mapOf("routes" to if (routeReady) listOf(route) else emptyList<Any>(), "next" to null)
                "listOperatorDriverAssignments" -> mapOf("assignments" to if (assignmentReady) listOf(assignment) else emptyList<Any>(), "next" to null)
                else -> emptyMap()
            }
        }

        composeRule.setContent {
            TreepTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "trips") {
                    composable("trips") {
                        TripManagementScreen(
                            operatorId = "synthetic-operator",
                            viewModel = viewModel,
                            canManage = true,
                            onManifest = {},
                            onBookings = {},
                            onManageRoutes = { navController.navigate("setup-routes") },
                            onManageAssignments = { navController.navigate("setup-assignments") },
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable("setup-routes") {
                        Button(onClick = {
                            routeReady = true
                            navController.popBackStack()
                        }) { Text("Save local test route") }
                    }
                    composable("setup-assignments") {
                        Button(onClick = {
                            assignmentReady = true
                            navController.popBackStack()
                        }) { Text("Save local test assignment") }
                    }
                }
            }
        }

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("No scheduled trips yet.").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Create trip draft").performClick()
        composeRule.onNodeWithText("Set up routes").performScrollTo().performClick()
        composeRule.onNodeWithText("Save local test route").performClick()
        composeRule.onNodeWithText("Refresh route and assignment options").performScrollTo().performClick()
        composeRule.onNodeWithText("Select route").performScrollTo().performClick()
        composeRule.onNodeWithText("Set up driver–vehicle assignments").performScrollTo().performClick()
        composeRule.onNodeWithText("Save local test assignment").performClick()
        composeRule.onNodeWithText("Refresh route and assignment options").performScrollTo().performClick()
        composeRule.onNodeWithText("Select assignment").performScrollTo().performClick()
        composeRule.onNodeWithText("Continue").performScrollTo().assertIsEnabled()
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText("Schedule and capacity").assertIsDisplayed()
    }

    @Test
    fun onboardingShowsInlineErrorsForMissingRequiredFields() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        composeRule.setContent {
            TreepTheme {
                PartnerOnboardingScreen(
                    viewModel = createNoOpCallableViewModel(context),
                    requestId = "synthetic-request-required-fields",
                    partnerType = PartnerType.INDEPENDENT_DRIVER,
                    userPhoneNumber = "+639181234567",
                    initialData = emptyMap(),
                    requiredDocuments = listOf("DRIVERS_LICENSE"),
                    uploadedCategoriesForRevision = emptyList(),
                    startResubmission = false,
                    onSubmitted = {},
                )
            }
        }

        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText(
            IdentityR.string.identity_complete_required_fields.let(context::getString),
        ).assertIsDisplayed()
        composeRule.onAllNodesWithText(
            IdentityR.string.identity_required_field.let(context::getString),
        ).assertCountEquals(5)
    }

    @Test
    fun onboardingRejectsMalformedPhilippinePhoneEvenWithCountryCodePrefix() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        composeRule.setContent {
            TreepTheme {
                PartnerOnboardingScreen(
                    viewModel = createNoOpCallableViewModel(context),
                    requestId = "synthetic-request-invalid-phone",
                    partnerType = PartnerType.INDEPENDENT_DRIVER,
                    userPhoneNumber = "+630123456789",
                    initialData = mapOf(
                        "legalName" to "Maria Santos",
                        "addressLine" to "42 Provincial Highway",
                        "barangay" to "San Isidro",
                        "cityOrMunicipality" to "Calamba",
                        "province" to "Laguna",
                    ),
                    requiredDocuments = listOf("DRIVERS_LICENSE"),
                    uploadedCategoriesForRevision = emptyList(),
                    startResubmission = false,
                    onSubmitted = {},
                )
            }
        }

        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText(
            context.getString(IdentityR.string.identity_verify_phone_before_onboarding),
        ).assertIsDisplayed()
    }

    @Test
    fun onboardingShowsConfiguredChecklistVersion() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        composeRule.setContent {
            TreepTheme {
                PartnerOnboardingScreen(
                    viewModel = createNoOpCallableViewModel(context),
                    requestId = "synthetic-request-version",
                    partnerType = PartnerType.INDEPENDENT_DRIVER,
                    userPhoneNumber = "+639181234567",
                    initialData = mapOf(
                        "legalName" to "Maria Santos",
                        "addressLine" to "42 Provincial Highway",
                        "barangay" to "San Isidro",
                        "cityOrMunicipality" to "Calamba",
                        "province" to "Laguna",
                    ),
                    requiredDocuments = listOf("DRIVERS_LICENSE"),
                    requirementsVersion = "synthetic-checklist-v1",
                    uploadedCategoriesForRevision = emptyList(),
                    startResubmission = false,
                    onSubmitted = {},
                )
            }
        }

        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText(
            context.getString(IdentityR.string.identity_requirements_version, "synthetic-checklist-v1"),
        ).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun onboardingExplainsWhenNoDocumentRequirementsAreConfigured() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        composeRule.setContent {
            TreepTheme {
                PartnerOnboardingScreen(
                    viewModel = createNoOpCallableViewModel(context),
                    requestId = "synthetic-request-empty-requirements",
                    partnerType = PartnerType.INDEPENDENT_DRIVER,
                    userPhoneNumber = "+639181234567",
                    initialData = mapOf(
                        "legalName" to "Maria Santos",
                        "addressLine" to "42 Provincial Highway",
                        "barangay" to "San Isidro",
                        "cityOrMunicipality" to "Calamba",
                        "province" to "Laguna",
                    ),
                    requiredDocuments = emptyList(),
                    uploadedCategoriesForRevision = emptyList(),
                    startResubmission = false,
                    onSubmitted = {},
                )
            }
        }

        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText(IdentityR.string.identity_documents_not_configured.let(context::getString)).assertIsDisplayed()
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText(IdentityR.string.identity_upload_required_documents.let(context::getString)).assertIsDisplayed()
        composeRule.onNodeWithText("Continue").assertIsDisplayed()
    }

    @Test
    fun capturePartnerRedesignScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("captureScreenshots") == "true")
        val context = ApplicationProvider.getApplicationContext<Context>()
        val scenarioDark = InstrumentationRegistry.getArguments().getString("captureTheme") == "dark"
        val outDir = File(context.externalCacheDir, "screenshots/partner").apply { mkdirs() }
        val viewModel = createNoOpCallableViewModel(context)
        val partnerProfile = UserProfile.previewSample(
            displayName = "Maria Santos",
            email = "maria.santos@operator.test",
            phoneNumber = "+639181234567",
        )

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

        saveScreen("01-loading-light") { IdentityLoadingScreen(isPartner = true) }
        saveScreen("02-welcome-light") { IdentityWelcomeScreen(isPartner = true, onBrowsePublic = {}, onSignIn = {}) }
        saveScreen("03-welcome-dark", darkTheme = true) { IdentityWelcomeScreen(isPartner = true, onBrowsePublic = {}, onSignIn = {}) }
        saveScreen("04-authentication-light") {
            IdentitySignInScreen(viewModel = viewModel, webClientId = "synthetic", onPhone = {}, onComplete = {}, onBack = {}, isPartner = true)
        }
        saveScreen("05-role-selection-light") {
            AccountTypeSelection(onIndependentDriver = {}, onFleetOperator = {}, onAssignedDriver = {}, onOpenSettings = {})
        }

        composeRule.runOnIdle {
            currentScreen.value = {
                TreepTheme(darkTheme = false) {
                    PartnerOnboardingScreen(
                        viewModel = viewModel,
                        requestId = "synthetic-request-01",
                        partnerType = PartnerType.INDEPENDENT_DRIVER,
                        userPhoneNumber = "+639181234567",
                        initialData = mapOf(
                            "legalName" to "Maria Santos",
                            "email" to "maria.santos@operator.test",
                            "addressLine" to "42 Provincial Highway",
                            "barangay" to "San Isidro",
                            "cityOrMunicipality" to "Calamba",
                            "province" to "Laguna",
                        ),
                        requiredDocuments = listOf("DRIVERS_LICENSE", "AUTHORITY_TO_OPERATE", "VEHICLE_REGISTRATION"),
                        uploadedCategoriesForRevision = listOf("DRIVERS_LICENSE", "AUTHORITY_TO_OPERATE", "VEHICLE_REGISTRATION"),
                        startResubmission = false,
                        onSubmitted = {},
                        onBack = {},
                    )
                }
            }
        }
        writePng("06-onboarding-personal-light")

        composeRule.onNodeWithText(context.getString(IdentityR.string.identity_continue)).performClick()
        writePng("07-document-upload-light")

        composeRule.onNodeWithText(context.getString(IdentityR.string.identity_continue)).performClick()
        writePng("08-submission-review-light")

        saveScreen("09-verification-status-needs-info-light") {
            VerificationStatusScreen(
                session = IdentitySession(
                    status = IdentityStatus.VERIFICATION_REJECTED,
                    latestVerification = VerificationSummary(
                        requestId = "synthetic-request-01",
                        status = VerificationStatus.ADDITIONAL_INFORMATION_REQUIRED,
                        partnerType = PartnerType.INDEPENDENT_DRIVER,
                        additionalInformation = "Please upload a clearer copy of your synthetic test authority document.",
                    ),
                ),
                onStartApplication = {},
                onEditApplication = {},
                onOpenSettings = {},
            )
        }
        saveScreen("10-verification-status-pending-dark", darkTheme = true) {
            VerificationStatusScreen(
                session = IdentitySession(
                    status = IdentityStatus.VERIFICATION_PENDING,
                    latestVerification = VerificationSummary(
                        requestId = "synthetic-request-02",
                        status = VerificationStatus.UNDER_REVIEW,
                        partnerType = PartnerType.FLEET_OPERATOR,
                    ),
                ),
                onStartApplication = {},
                onEditApplication = {},
                onOpenSettings = {},
            )
        }
        saveScreen("11-dashboard-approved-light") {
            PartnerWorkspaceShell(
                profile = partnerProfile,
                approved = true,
                membershipRole = "OPERATOR_OWNER",
                onSettings = {},
                onInvite = {},
            )
        }
        saveScreen("12-dashboard-approved-dark", darkTheme = true) {
            PartnerWorkspaceShell(
                profile = partnerProfile,
                approved = true,
                membershipRole = "OPERATOR_OWNER",
                onSettings = {},
                onInvite = {},
            )
        }

        composeRule.runOnIdle {
            currentScreen.value = {
                TreepTheme(darkTheme = false) {
                    PartnerWorkspaceShell(
                        profile = partnerProfile,
                        approved = true,
                        membershipRole = "OPERATOR_OWNER",
                        onSettings = {},
                        onInvite = {},
                    )
                }
            }
        }
        composeRule.onNodeWithText("Profile").performClick()
        writePng("13-profile-light")

        saveScreen("14-assigned-driver-invitation-light") {
            AssignedDriverInvitationScreen(viewModel = viewModel, onBack = {}, onAccepted = {})
        }
        saveScreen("15-error-state-light") {
            IdentityErrorScreen(
                message = "Partner account details are temporarily unavailable. Please retry.",
                onRetry = {},
                onSignOut = {},
                isPartner = true,
            )
        }
    }

    private fun createNoOpCallableViewModel(
        context: Context,
        respondToCallable: suspend (String, Map<String, Any?>) -> Map<String, Any?> = { _, _ -> emptyMap() },
    ): IdentityViewModel {
        val authRepo = UnavailableIdentityAuthRepository()
        val profileRepo = object : IdentityProfileRepository {
            override suspend fun ensureProfile(user: SignedInUser) = Unit
            override suspend fun getPolicyDocuments() = PolicyDocuments("v1", "v1", "Terms", "", "Privacy", "")
            override fun observeProfile(uid: String): Flow<UserProfile?> = flowOf(null)
            override fun observeLatestVerification(uid: String): Flow<VerificationSummary?> = flowOf(null)
            override suspend fun updateProfile(displayName: String, preferredLanguage: String) = Unit
            override suspend fun acceptPolicies(termsVersion: String, privacyVersion: String) = Unit
            override suspend fun updateNotificationPreferences(preferences: NotificationPreferences) = Unit
            override suspend fun requestAccountDeletion() = Unit
            override suspend fun uploadProfilePhoto(uri: android.net.Uri, onProgress: (Int) -> Unit) = Unit
            override suspend fun uploadVerificationDocument(uri: android.net.Uri, requestId: String, category: String, onProgress: (Int) -> Unit) = Unit
            override suspend fun invoke(functionName: String, payload: Map<String, Any?>): Map<String, Any?> =
                respondToCallable(functionName, payload)
        }
        val sessionManager = IdentitySessionManager(false, IdentityErrorMapper, authRepo, profileRepo, IdentityAppMode.PARTNER)
        val useCases = IdentityUseCases(authRepo, GoogleCredentialManager(context, authRepo), profileRepo)
        return IdentityViewModel(sessionManager, useCases)
    }
}
