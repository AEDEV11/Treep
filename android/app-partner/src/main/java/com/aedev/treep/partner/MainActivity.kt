package com.aedev.treep.partner

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aedev.treep.core.designsystem.TreepAvatar
import com.aedev.treep.core.designsystem.TreepBottomNavigation
import com.aedev.treep.core.designsystem.TreepButton
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepInlineBanner
import com.aedev.treep.core.designsystem.TreepListItem
import com.aedev.treep.core.designsystem.TreepNavDestination
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSectionHeader
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepStatusBadge
import com.aedev.treep.core.designsystem.TreepStatusTone
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.firebase.FirebaseClientResources
import com.aedev.treep.core.identity.R as IdentityR
import com.aedev.treep.core.identity.model.AccountStatus
import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.model.NotificationPreferences
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.model.UserProfile
import com.aedev.treep.core.identity.session.IdentityViewModel
import com.aedev.treep.core.identity.ui.AccountSettingsScreen
import com.aedev.treep.core.identity.ui.AccountTypeSelection
import com.aedev.treep.core.identity.ui.AssignedDriverInvitationScreen
import com.aedev.treep.core.identity.ui.IdentityErrorScreen
import com.aedev.treep.core.identity.ui.IdentityLoadingScreen
import com.aedev.treep.core.identity.ui.IdentitySignInScreen
import com.aedev.treep.core.identity.ui.IdentitySuspendedScreen
import com.aedev.treep.core.identity.ui.IdentityWelcomeScreen
import com.aedev.treep.core.identity.ui.InviteAssignedDriverScreen
import com.aedev.treep.core.identity.ui.PartnerOnboardingScreen
import com.aedev.treep.core.identity.ui.PhoneAuthenticationScreen
import com.aedev.treep.core.identity.ui.PolicyConsentScreen
import com.aedev.treep.core.identity.ui.ProfileCompletionScreen
import com.aedev.treep.core.identity.ui.VerificationStatusScreen
import com.aedev.treep.core.identity.ui.identityErrorMessage
import com.aedev.treep.core.identity.ui.identityUserMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.UUID

private object PartnerRoutes {
    const val ENTRY = "partner-entry"
    const val SIGN_IN = "partner-sign-in"
    const val PHONE = "partner-phone"
    const val ACCOUNT_TYPE = "partner-account-type"
    const val ONBOARDING = "partner-onboarding"
    const val INVITATION = "partner-invitation"
    const val INVITE = "partner-invite"
    const val SETTINGS = "partner-settings"
    const val VEHICLES = "partner-vehicles"
    const val DRIVERS = "partner-drivers"
    const val ASSIGNMENTS = "partner-assignments"
    const val ROUTES = "partner-routes"
    const val TRIPS = "partner-trips"
    const val MANUAL_BOOKINGS = "partner-manual-bookings"
    const val MANIFEST = "partner-manifest"
}

private object PartnerTabs {
    const val DASHBOARD = "dashboard"
    const val PROFILE = "profile"
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TreepTheme { PartnerNavigation() } }
    }
}

@Composable
private fun PartnerNavigation(viewModel: IdentityViewModel = hiltViewModel()) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var linkPhone by remember { mutableStateOf(false) }
    var request by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var partnerLoadError by remember { mutableStateOf<String?>(null) }
    var partnerLoading by remember { mutableStateOf(false) }
    var hasActiveOperatorMembership by remember { mutableStateOf(false) }
    var membershipRole by remember { mutableStateOf<String?>(null) }
    var vehicleOperatorId by remember(session.user?.uid) { mutableStateOf<String?>(null) }
    var membershipOperatorId by remember(session.user?.uid) { mutableStateOf<String?>(null) }
    var uploadedDocuments by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var partnerLoadGeneration by remember { mutableIntStateOf(0) }
    var photoProgress by remember { mutableIntStateOf(-1) }
    var photoError by remember { mutableStateOf<String?>(null) }

    suspend fun refreshPartnerData() {
        val generation = ++partnerLoadGeneration
        partnerLoading = true
        partnerLoadError = null
        try {
            val state = viewModel.call("getMyVerificationRequest")
            @Suppress("UNCHECKED_CAST")
            val nextRequest = state["request"] as? Map<String, Any?>
            @Suppress("UNCHECKED_CAST")
            val nextDocuments = state["documents"] as? List<Map<String, Any?>> ?: emptyList()
            val result = viewModel.call("getMyOperatorMemberships")
            @Suppress("UNCHECKED_CAST")
            val memberships = result["memberships"] as? List<Map<String, Any?>> ?: emptyList()
            val approvedMembership = memberships.firstOrNull {
                it["operatorStatus"] == "ACTIVE" && it["verificationStatus"] == "APPROVED"
            }
            if (generation == partnerLoadGeneration) {
                request = nextRequest
                uploadedDocuments = nextDocuments
                hasActiveOperatorMembership = approvedMembership != null
                membershipRole = approvedMembership?.get("role") as? String
                membershipOperatorId = approvedMembership?.get("operatorId") as? String
                vehicleOperatorId = memberships.firstOrNull {
                    it["operatorStatus"] == "ACTIVE" && it["verificationStatus"] == "APPROVED" &&
                        it["role"] in setOf("OPERATOR_OWNER", "INDEPENDENT_DRIVER")
                }?.get("operatorId") as? String
            }
        } catch (failure: Throwable) {
            if (failure is CancellationException) throw failure
            if (generation == partnerLoadGeneration) {
                partnerLoadError = identityUserMessage(
                    context,
                    failure,
                    IdentityR.string.identity_error_partner_details,
                )
            }
        } finally {
            if (generation == partnerLoadGeneration) partnerLoading = false
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                photoError = null
                photoProgress = 0
                try {
                    viewModel.uploadProfilePhoto(uri) { photoProgress = it }
                    photoProgress = 100
                } catch (failure: Throwable) {
                    if (failure is CancellationException) throw failure
                    photoError = identityUserMessage(context, failure, IdentityR.string.identity_error_profile_photo)
                    photoProgress = -1
                }
            }
        }
    }

    LaunchedEffect(session.status) {
        if (session.status != IdentityStatus.INITIALIZING &&
            session.status != IdentityStatus.AUTHENTICATED &&
            backStack?.destination?.route != PartnerRoutes.ENTRY
        ) {
            navController.navigate(PartnerRoutes.ENTRY) {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                launchSingleTop = true
            }
        }
        if (session.status in setOf(
                IdentityStatus.VERIFICATION_REQUIRED,
                IdentityStatus.VERIFICATION_PENDING,
                IdentityStatus.VERIFICATION_APPROVED,
                IdentityStatus.VERIFICATION_REJECTED,
            )
        ) {
            refreshPartnerData()
        }
    }

    val operationsSummary: (@Composable () -> Unit)? = vehicleOperatorId?.let { id ->
        { PartnerOperationsSummary(id, viewModel) }
    }

    NavHost(
        navController = navController,
        startDestination = PartnerRoutes.ENTRY,
        modifier = Modifier.fillMaxSize(),
    ) {
        composable("${PartnerRoutes.MANIFEST}/{tripId}") { entry ->
            val id = vehicleOperatorId ?: membershipOperatorId
            val tripId = entry.arguments?.getString("tripId")
            if (id != null && tripId != null && !session.user?.phoneNumber.isNullOrBlank()) {
                TripManifestScreen(id, tripId, viewModel) { navController.popBackStack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable("${PartnerRoutes.MANUAL_BOOKINGS}/{tripId}") { entry ->
            val id = vehicleOperatorId
            val tripId = entry.arguments?.getString("tripId")
            if (id != null && tripId != null && !session.user?.phoneNumber.isNullOrBlank()) {
                ManualBookingScreen(id, tripId, viewModel) { navController.popBackStack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable(PartnerRoutes.TRIPS) {
            val id = vehicleOperatorId ?: membershipOperatorId
            if (id != null && !session.user?.phoneNumber.isNullOrBlank() &&
                session.status in setOf(
                    IdentityStatus.VERIFICATION_REQUIRED,
                    IdentityStatus.VERIFICATION_PENDING,
                    IdentityStatus.VERIFICATION_APPROVED,
                    IdentityStatus.VERIFICATION_REJECTED,
                )
            ) {
                TripManagementScreen(
                    id, viewModel, canManage = vehicleOperatorId == id,
                    onManifest = { tripId -> navController.navigate("${PartnerRoutes.MANIFEST}/$tripId") },
                    onBookings = { tripId ->
                        navController.navigate("${PartnerRoutes.MANUAL_BOOKINGS}/$tripId")
                    },
                ) { navController.popBackStack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable(PartnerRoutes.ROUTES) {
            val id = vehicleOperatorId
            if (id != null && !session.user?.phoneNumber.isNullOrBlank() &&
                session.status in setOf(
                    IdentityStatus.VERIFICATION_REQUIRED,
                    IdentityStatus.VERIFICATION_PENDING,
                    IdentityStatus.VERIFICATION_APPROVED,
                    IdentityStatus.VERIFICATION_REJECTED,
                )
            ) {
                RouteManagementScreen(id, viewModel) { navController.popBackStack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable(PartnerRoutes.ASSIGNMENTS) {
            val id = vehicleOperatorId ?: membershipOperatorId
            if (id != null && !session.user?.phoneNumber.isNullOrBlank() &&
                session.status in setOf(
                    IdentityStatus.VERIFICATION_REQUIRED,
                    IdentityStatus.VERIFICATION_PENDING,
                    IdentityStatus.VERIFICATION_APPROVED,
                    IdentityStatus.VERIFICATION_REJECTED,
                )
            ) {
                DriverAssignmentScreen(id, vehicleOperatorId == id, viewModel) { navController.popBackStack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable(PartnerRoutes.DRIVERS) {
            val operatorId = vehicleOperatorId
            if (operatorId != null && !session.user?.phoneNumber.isNullOrBlank() &&
                session.status in setOf(
                    IdentityStatus.VERIFICATION_REQUIRED,
                    IdentityStatus.VERIFICATION_PENDING,
                    IdentityStatus.VERIFICATION_APPROVED,
                    IdentityStatus.VERIFICATION_REJECTED,
                )
            ) {
                DriverManagementScreen(operatorId, viewModel, onBack = { navController.popBackStack() })
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable(PartnerRoutes.VEHICLES) {
            val operatorId = vehicleOperatorId
            if (operatorId != null && !session.user?.phoneNumber.isNullOrBlank() &&
                session.status in setOf(
                    IdentityStatus.VERIFICATION_REQUIRED,
                    IdentityStatus.VERIFICATION_PENDING,
                    IdentityStatus.VERIFICATION_APPROVED,
                    IdentityStatus.VERIFICATION_REJECTED,
                )
            ) {
                VehicleManagementScreen(operatorId, viewModel, onBack = { navController.popBackStack() })
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable(PartnerRoutes.ENTRY) {
            when (session.status) {
                IdentityStatus.INITIALIZING, IdentityStatus.AUTHENTICATED -> IdentityLoadingScreen(isPartner = true)
                IdentityStatus.UNAUTHENTICATED -> IdentityWelcomeScreen(
                    isPartner = true,
                    onBrowsePublic = {},
                    onSignIn = { navController.navigate(PartnerRoutes.SIGN_IN) },
                )
                IdentityStatus.PROFILE_INCOMPLETE -> {
                    val profile = session.profile
                    val policies = session.policies
                    if (profile == null || profile.displayName.isBlank()) {
                        ProfileCompletionScreen(
                            viewModel = viewModel,
                            initialName = session.user?.displayName.orEmpty(),
                            initialLanguage = profile?.preferredLanguage ?: "en",
                            onComplete = { viewModel.refresh() },
                            isPartner = true,
                        )
                    } else if (policies != null) {
                        PolicyConsentScreen(policies, viewModel, isPartner = true) { viewModel.refresh() }
                    } else {
                        IdentityErrorScreen(
                            message = session.error?.let { identityErrorMessage(it) }
                                ?: stringResource(IdentityR.string.identity_configuration_error),
                            onRetry = viewModel::refresh,
                            onSignOut = viewModel::signOut,
                            isPartner = true,
                        )
                    }
                }
                IdentityStatus.PROFILE_COMPLETE -> {
                    if (session.user?.phoneNumber.isNullOrBlank()) {
                        PhoneAuthenticationScreen(
                            authActions = viewModel,
                            linkToCurrentUser = true,
                            isPartnerGate = true,
                            onComplete = { viewModel.refresh() },
                            onBack = viewModel::signOut,
                        )
                    } else {
                        PartnerWorkspaceShell(
                            profile = session.profile,
                            approved = false,
                            membershipRole = null,
                            onSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                            onInvite = null,
                        )
                    }
                }
                IdentityStatus.VERIFICATION_REQUIRED,
                IdentityStatus.VERIFICATION_PENDING,
                IdentityStatus.VERIFICATION_APPROVED,
                IdentityStatus.VERIFICATION_REJECTED -> {
                    when {
                        session.user?.phoneNumber.isNullOrBlank() -> PhoneAuthenticationScreen(
                            authActions = viewModel,
                            linkToCurrentUser = true,
                            isPartnerGate = true,
                            onComplete = { viewModel.refresh() },
                            onBack = viewModel::signOut,
                        )
                        partnerLoading -> IdentityLoadingScreen(isPartner = true)
                        partnerLoadError != null -> IdentityErrorScreen(
                            message = partnerLoadError!!,
                            onRetry = { scope.launch { refreshPartnerData() } },
                            onSignOut = viewModel::signOut,
                            isPartner = true,
                        )
                        hasActiveOperatorMembership && request == null -> PartnerWorkspaceShell(
                            profile = session.profile,
                            approved = true,
                            membershipRole = membershipRole,
                            onSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                            onInvite = if (membershipRole == "OPERATOR_OWNER") ({ navController.navigate(PartnerRoutes.INVITE) }) else null,
                            operationsSummary = operationsSummary,
                                    onTrips = (vehicleOperatorId ?: membershipOperatorId)?.let { { navController.navigate(PartnerRoutes.TRIPS) } },
                                    onRoutes = vehicleOperatorId?.let { { navController.navigate(PartnerRoutes.ROUTES) } },
                                    onAssignments = (vehicleOperatorId ?: membershipOperatorId)?.let { { navController.navigate(PartnerRoutes.ASSIGNMENTS) } },
                                    onDrivers = vehicleOperatorId?.let { { navController.navigate(PartnerRoutes.DRIVERS) } },
                                    onVehicles = vehicleOperatorId?.let { { navController.navigate(PartnerRoutes.VEHICLES) } },
                        )
                        session.status == IdentityStatus.VERIFICATION_REQUIRED && request == null -> AccountTypeSelection(
                            onIndependentDriver = {
                                createDraft(
                                    type = PartnerType.INDEPENDENT_DRIVER,
                                    context = context,
                                    viewModel = viewModel,
                                    scope = scope,
                                    onCreated = {
                                        scope.launch {
                                            refreshPartnerData()
                                            navController.navigate(PartnerRoutes.ONBOARDING)
                                        }
                                    },
                                    onError = { partnerLoadError = it },
                                )
                            },
                            onFleetOperator = {
                                createDraft(
                                    type = PartnerType.FLEET_OPERATOR,
                                    context = context,
                                    viewModel = viewModel,
                                    scope = scope,
                                    onCreated = {
                                        scope.launch {
                                            refreshPartnerData()
                                            navController.navigate(PartnerRoutes.ONBOARDING)
                                        }
                                    },
                                    onError = { partnerLoadError = it },
                                )
                            },
                            onAssignedDriver = { navController.navigate(PartnerRoutes.INVITATION) },
                            onOpenSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                        )
                        session.status == IdentityStatus.VERIFICATION_REQUIRED && request?.get("status") == "DRAFT" -> PartnerOnboardingRoute(
                            viewModel = viewModel,
                            request = request,
                            uploadedDocuments = uploadedDocuments,
                            session = session,
                            onSubmitted = {
                                viewModel.refresh()
                                navController.navigate(PartnerRoutes.ENTRY) { launchSingleTop = true }
                            },
                            onOpenSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                        )
                        session.status == IdentityStatus.VERIFICATION_APPROVED -> PartnerWorkspaceShell(
                            profile = session.profile,
                            approved = true,
                            membershipRole = membershipRole,
                            onSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                            onInvite = if (membershipRole == "OPERATOR_OWNER") ({ navController.navigate(PartnerRoutes.INVITE) }) else null,
                            operationsSummary = operationsSummary,
                                    onTrips = (vehicleOperatorId ?: membershipOperatorId)?.let { { navController.navigate(PartnerRoutes.TRIPS) } },
                                    onRoutes = vehicleOperatorId?.let { { navController.navigate(PartnerRoutes.ROUTES) } },
                                    onAssignments = (vehicleOperatorId ?: membershipOperatorId)?.let { { navController.navigate(PartnerRoutes.ASSIGNMENTS) } },
                                    onDrivers = vehicleOperatorId?.let { { navController.navigate(PartnerRoutes.DRIVERS) } },
                                    onVehicles = vehicleOperatorId?.let { { navController.navigate(PartnerRoutes.VEHICLES) } },
                        )
                        else -> VerificationStatusScreen(
                            session = session,
                            onStartApplication = { navController.navigate(PartnerRoutes.ACCOUNT_TYPE) },
                            onEditApplication = { navController.navigate(PartnerRoutes.ONBOARDING) },
                            onOpenSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                        )
                    }
                }
                IdentityStatus.ACCOUNT_SUSPENDED -> IdentitySuspendedScreen(viewModel::signOut, isPartner = true)
                IdentityStatus.RECOVERABLE_ERROR -> IdentityErrorScreen(
                    message = identityErrorMessage(session.error),
                    onRetry = viewModel::refresh,
                    onSignOut = viewModel::signOut,
                    isPartner = true,
                )
            }
        }
        composable(PartnerRoutes.SIGN_IN) {
            IdentitySignInScreen(
                viewModel = viewModel,
                webClientId = FirebaseClientResources.webClientId(context, R.string.default_web_client_id),
                onPhone = { linkPhone = false; navController.navigate(PartnerRoutes.PHONE) },
                onComplete = { viewModel.refresh() },
                onBack = { navController.popBackStack() },
                isPartner = true,
            )
        }
        composable(PartnerRoutes.PHONE) {
            PhoneAuthenticationScreen(
                authActions = viewModel,
                linkToCurrentUser = linkPhone,
                isPartnerGate = true,
                onComplete = {
                    linkPhone = false
                    viewModel.refresh()
                    navController.navigate(PartnerRoutes.ENTRY) { launchSingleTop = true }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(PartnerRoutes.ACCOUNT_TYPE) {
            when {
                session.status == IdentityStatus.INITIALIZING || session.status == IdentityStatus.AUTHENTICATED ->
                    IdentityLoadingScreen(isPartner = true)
                session.user?.phoneNumber.isNullOrBlank() -> PhoneAuthenticationScreen(
                    authActions = viewModel,
                    linkToCurrentUser = true,
                    isPartnerGate = true,
                    onComplete = {
                        viewModel.refresh()
                        navController.navigate(PartnerRoutes.ENTRY) { launchSingleTop = true }
                    },
                    onBack = { navController.navigate(PartnerRoutes.ENTRY) { launchSingleTop = true } },
                )
                else -> AccountTypeSelection(
                    onIndependentDriver = {
                        createDraft(
                            type = PartnerType.INDEPENDENT_DRIVER,
                            context = context,
                            viewModel = viewModel,
                            scope = scope,
                            onCreated = {
                                scope.launch {
                                    refreshPartnerData()
                                    navController.navigate(PartnerRoutes.ONBOARDING)
                                }
                            },
                            onError = { partnerLoadError = it },
                        )
                    },
                    onFleetOperator = {
                        createDraft(
                            type = PartnerType.FLEET_OPERATOR,
                            context = context,
                            viewModel = viewModel,
                            scope = scope,
                            onCreated = {
                                scope.launch {
                                    refreshPartnerData()
                                    navController.navigate(PartnerRoutes.ONBOARDING)
                                }
                            },
                            onError = { partnerLoadError = it },
                        )
                    },
                    onAssignedDriver = { navController.navigate(PartnerRoutes.INVITATION) },
                    onOpenSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                )
            }
        }
        composable(PartnerRoutes.ONBOARDING) {
            PartnerOnboardingRoute(
                viewModel = viewModel,
                request = request,
                uploadedDocuments = uploadedDocuments,
                session = session,
                onSubmitted = {
                    viewModel.refresh()
                    navController.navigate(PartnerRoutes.ENTRY) { launchSingleTop = true }
                },
                onOpenSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
            )
        }
        composable(PartnerRoutes.INVITATION) {
            AssignedDriverInvitationScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            ) {
                viewModel.refresh()
                scope.launch { refreshPartnerData() }
                navController.navigate(PartnerRoutes.ENTRY) { launchSingleTop = true }
            }
        }
        composable(PartnerRoutes.INVITE) {
            val operatorId = request?.get("operatorId") as? String
            if (operatorId == null) {
                IdentityErrorScreen(
                    message = stringResource(IdentityR.string.identity_error_operator_details),
                    onRetry = { scope.launch { refreshPartnerData() } },
                    isPartner = true,
                )
            } else {
                InviteAssignedDriverScreen(viewModel, operatorId) { navController.popBackStack() }
            }
        }
        composable(PartnerRoutes.SETTINGS) {
            if (session.profile == null) {
                IdentityErrorScreen(
                    message = stringResource(IdentityR.string.identity_sign_in_required),
                    onRetry = viewModel::refresh,
                    isPartner = true,
                )
            } else {
                AccountSettingsScreen(
                    session = session,
                    viewModel = viewModel,
                    onChangePhoto = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    onLinkPhone = { linkPhone = true; navController.navigate(PartnerRoutes.PHONE) },
                    onBack = { navController.popBackStack() },
                    webClientId = FirebaseClientResources.webClientId(context, R.string.default_web_client_id),
                    photoProgress = photoProgress.takeIf { it >= 0 },
                    photoError = photoError,
                    isPartner = true,
                )
            }
        }
    }
}

internal fun parsePartnerApplicationType(value: String?): PartnerType? =
    PartnerType.entries.firstOrNull { it != PartnerType.ASSIGNED_DRIVER && it.name == value }

@Composable
private fun PartnerOnboardingRoute(
    viewModel: IdentityViewModel,
    request: Map<String, Any?>?,
    uploadedDocuments: List<Map<String, Any?>>,
    session: IdentitySession,
    onSubmitted: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    if (request == null) {
        IdentityLoadingScreen(isPartner = true)
        return
    }
    val requestId = (request["requestId"] as? String)?.takeIf { it.isNotBlank() }
    if (requestId == null) {
        IdentityErrorScreen(
            message = stringResource(IdentityR.string.identity_error_partner_details),
            onRetry = viewModel::refresh,
            onSignOut = viewModel::signOut,
            isPartner = true,
        )
        return
    }
    val partnerType = parsePartnerApplicationType(request["partnerType"] as? String)
    if (partnerType == null) {
        IdentityErrorScreen(
            message = stringResource(IdentityR.string.identity_error_partner_type),
            onRetry = viewModel::refresh,
            onSignOut = viewModel::signOut,
            isPartner = true,
        )
        return
    }
    @Suppress("UNCHECKED_CAST")
    val data = request["onboardingData"] as? Map<String, Any?> ?: emptyMap()
    @Suppress("UNCHECKED_CAST")
    val required = request["requiredDocuments"] as? List<String> ?: emptyList()
    val revision = (request["revision"] as? Number)?.toInt() ?: 1
    val startResubmission = request["status"] in setOf("ADDITIONAL_INFORMATION_REQUIRED", "REJECTED", "EXPIRED")
    val docs = if (startResubmission) {
        emptyList()
    } else {
        uploadedDocuments
            .filter { (it["revision"] as? Number)?.toInt() == revision && it["status"] == "QUARANTINED" }
            .mapNotNull { it["category"] as? String }
            .distinct()
    }
    PartnerOnboardingScreen(
        viewModel = viewModel,
        requestId = requestId,
        partnerType = partnerType,
        userPhoneNumber = session.user?.phoneNumber.orEmpty(),
        initialData = data,
        requiredDocuments = required,
        requirementsVersion = request["requirementsVersion"] as? String,
        uploadedCategoriesForRevision = docs,
        startResubmission = startResubmission,
        onSubmitted = onSubmitted,
        onBack = onOpenSettings,
    )
}

private fun createDraft(
    type: PartnerType,
    context: Context,
    viewModel: IdentityViewModel,
    scope: kotlinx.coroutines.CoroutineScope,
    onCreated: () -> Unit,
    onError: (String) -> Unit,
) {
    scope.launch {
        try {
            viewModel.call(
                "createVerificationDraft",
                mapOf("partnerType" to type.name, "idempotencyKey" to UUID.randomUUID().toString()),
            )
            onCreated()
        } catch (failure: Throwable) {
            if (failure is CancellationException) throw failure
            onError(identityUserMessage(context, failure, IdentityR.string.identity_error_onboarding_start))
        }
    }
}

@Composable
internal fun PartnerWorkspaceShell(
    profile: UserProfile?,
    approved: Boolean,
    membershipRole: String?,
    onSettings: () -> Unit,
    onInvite: (() -> Unit)?,
    operationsSummary: (@Composable () -> Unit)? = null,
    onTrips: (() -> Unit)? = null,
    onRoutes: (() -> Unit)? = null,
    onAssignments: (() -> Unit)? = null,
    onDrivers: (() -> Unit)? = null,
    onVehicles: (() -> Unit)? = null,
) {
    var selectedTab by rememberSaveable { mutableStateOf(PartnerTabs.DASHBOARD) }
    val destinations = listOf(
        TreepNavDestination(PartnerTabs.DASHBOARD, stringResource(IdentityR.string.nav_dashboard), TreepIcons.Briefcase),
        TreepNavDestination(PartnerTabs.PROFILE, stringResource(IdentityR.string.nav_profile), TreepIcons.User),
    )

    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                showBrandLockup = true,
                brandLogoDescription = stringResource(IdentityR.string.identity_brand_logo_description),
                roleBadge = stringResource(IdentityR.string.identity_role_partner),
                actions = {
                    TreepStatusBadge(
                        label = stringResource(
                            if (approved) IdentityR.string.identity_status_approved else IdentityR.string.identity_status_required,
                        ),
                        tone = if (approved) TreepStatusTone.Success else TreepStatusTone.Warning,
                    )
                },
            )
        },
        bottomBar = {
            TreepBottomNavigation(
                destinations = destinations,
                selectedId = selectedTab,
                onSelect = { selectedTab = it },
            )
        },
    ) {
        when (selectedTab) {
            PartnerTabs.DASHBOARD -> PartnerDashboardTab(
                approved = approved,
                membershipRole = membershipRole,
                onInvite = onInvite,
                onSettings = onSettings,
                operationsSummary = operationsSummary,
                onTrips = onTrips,
                onRoutes = onRoutes,
                onAssignments = onAssignments,
                onDrivers = onDrivers,
                onVehicles = onVehicles,
            )
            PartnerTabs.PROFILE -> PartnerProfileTab(
                profile = profile,
                approved = approved,
                membershipRole = membershipRole,
                onSettings = onSettings,
            )
        }
    }
}

@Composable
private fun PartnerDashboardTab(
    approved: Boolean,
    membershipRole: String?,
    onInvite: (() -> Unit)?,
    onSettings: () -> Unit,
    operationsSummary: (@Composable () -> Unit)? = null,
    onTrips: (() -> Unit)? = null,
    onRoutes: (() -> Unit)? = null,
    onAssignments: (() -> Unit)? = null,
    onDrivers: (() -> Unit)? = null,
    onVehicles: (() -> Unit)? = null,
) {
    val extended = TreepExtendedTheme.colors
    val roleLabel = when (membershipRole) {
        "OPERATOR_OWNER" -> stringResource(IdentityR.string.partner_role_owner)
        "INDEPENDENT_DRIVER" -> stringResource(IdentityR.string.partner_role_independent)
        "ASSIGNED_DRIVER" -> stringResource(IdentityR.string.partner_role_assigned)
        else -> stringResource(IdentityR.string.partner_role_applicant)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TreepSectionHeader(
            eyebrow = stringResource(IdentityR.string.identity_eyebrow_operations),
            title = stringResource(IdentityR.string.identity_partner_home),
            subtitle = stringResource(IdentityR.string.partner_dashboard_subtitle),
        )
        operationsSummary?.invoke()

        TreepCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TreepStatusBadge(
                    label = stringResource(
                        if (approved) IdentityR.string.identity_status_approved else IdentityR.string.identity_status_required,
                    ),
                    tone = if (approved) TreepStatusTone.Success else TreepStatusTone.Warning,
                )
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.muted,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(
                    if (approved) IdentityR.string.identity_verification_approved else IdentityR.string.identity_verification_required,
                ),
                style = MaterialTheme.typography.titleLarge,
                color = extended.ink,
            )
            if (onInvite != null) {
                Spacer(Modifier.height(14.dp))
                TreepButton(
                    text = stringResource(IdentityR.string.identity_invite_assigned_driver),
                    leadingIcon = TreepIcons.Users,
                    trailingIcon = TreepIcons.ArrowForward,
                    onClick = onInvite,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(10.dp))
            TreepOutlinedButton(
                text = stringResource(IdentityR.string.identity_settings),
                leadingIcon = TreepIcons.Settings,
                onClick = onSettings,
                modifier = Modifier.fillMaxWidth(),
            )

            if (onTrips != null) {
                Spacer(Modifier.height(12.dp))
                TreepButton(
                    text = stringResource(R.string.trips_title),
                    onClick = onTrips,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (onRoutes != null) {
                Spacer(Modifier.height(12.dp))
                TreepButton(
                    text = stringResource(R.string.routes_title),
                    onClick = onRoutes,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (onAssignments != null) {
                Spacer(Modifier.height(12.dp))
                TreepButton(
                    text = stringResource(R.string.assignments_title),
                    onClick = onAssignments,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (onDrivers != null) {
                Spacer(Modifier.height(12.dp))
                TreepButton(
                    text = stringResource(R.string.drivers_title),
                    leadingIcon = TreepIcons.Users,
                    onClick = onDrivers,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (onVehicles != null) {
                Spacer(Modifier.height(12.dp))
                TreepButton(
                    text = stringResource(R.string.vehicles_title),
                    leadingIcon = TreepIcons.Car,
                    onClick = onVehicles,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

    }
}

@Composable
private fun PartnerProfileTab(
    profile: UserProfile?,
    approved: Boolean,
    membershipRole: String?,
    onSettings: () -> Unit,
) {
    val extended = TreepExtendedTheme.colors
    val roleLabel = when (membershipRole) {
        "OPERATOR_OWNER" -> stringResource(IdentityR.string.partner_role_owner)
        "INDEPENDENT_DRIVER" -> stringResource(IdentityR.string.partner_role_independent)
        "ASSIGNED_DRIVER" -> stringResource(IdentityR.string.partner_role_assigned)
        else -> stringResource(IdentityR.string.partner_role_applicant)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TreepSectionHeader(
            eyebrow = stringResource(IdentityR.string.identity_eyebrow_settings),
            title = stringResource(IdentityR.string.identity_account_profile),
        )

        TreepCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TreepAvatar(
                    displayName = profile?.displayName ?: stringResource(IdentityR.string.identity_role_partner),
                    size = 56.dp,
                    accentGold = true,
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile?.displayName ?: stringResource(IdentityR.string.identity_partner_home),
                        style = MaterialTheme.typography.titleLarge,
                        color = extended.ink,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TreepStatusBadge(
                            label = roleLabel,
                            tone = if (approved) TreepStatusTone.Info else TreepStatusTone.Neutral,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            TreepDivider()
            Spacer(Modifier.height(6.dp))

            profile?.email?.let { email ->
                TreepListItem(
                    title = email,
                    subtitle = stringResource(IdentityR.string.identity_invite_email),
                    leadingIcon = TreepIcons.Mail,
                    iconTone = TreepStatusTone.Info,
                )
            }
            profile?.phoneNumber?.let { phone ->
                TreepListItem(
                    title = phone,
                    subtitle = stringResource(IdentityR.string.identity_phone_label),
                    leadingIcon = TreepIcons.Phone,
                    iconTone = TreepStatusTone.Success,
                    trailing = {
                        TreepStatusBadge(
                            label = stringResource(IdentityR.string.identity_status_verified),
                            tone = TreepStatusTone.Success,
                        )
                    },
                )
            }

            Spacer(Modifier.height(12.dp))
            TreepButton(
                text = stringResource(IdentityR.string.identity_settings),
                leadingIcon = TreepIcons.Settings,
                onClick = onSettings,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(name = "Partner Dashboard - Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "Partner Dashboard - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
)
@Composable
private fun PartnerDashboardPreview() {
    TreepTheme {
        PartnerWorkspaceShell(
            profile = UserProfile.previewSample(
                uid = "preview-partner",
                displayName = "Maria Santos",
                email = "maria@operator.ph",
                phoneNumber = "+639181234567",
            ),
            approved = true,
            membershipRole = "OPERATOR_OWNER",
            onSettings = {},
            onInvite = {},
        )
    }
}
