package com.aedev.treep.partner

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aedev.treep.core.firebase.FirebaseClientResources
import com.aedev.treep.core.identity.R as IdentityR
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.session.IdentityViewModel
import com.aedev.treep.core.identity.ui.AccountSettingsScreen
import com.aedev.treep.core.identity.ui.AccountTypeSelection
import com.aedev.treep.core.identity.ui.AssignedDriverInvitationScreen
import com.aedev.treep.core.identity.ui.IdentityErrorScreen
import com.aedev.treep.core.identity.ui.IdentitySignInScreen
import com.aedev.treep.core.identity.ui.IdentitySuspendedScreen
import com.aedev.treep.core.identity.ui.IdentityWelcomeScreen
import com.aedev.treep.core.identity.ui.InviteAssignedDriverScreen
import com.aedev.treep.core.identity.ui.PhoneAuthenticationScreen
import com.aedev.treep.core.identity.ui.PolicyConsentScreen
import com.aedev.treep.core.identity.ui.ProfileCompletionScreen
import com.aedev.treep.core.identity.ui.VerificationStatusScreen
import com.aedev.treep.core.identity.ui.identityErrorMessage
import com.aedev.treep.core.identity.ui.identityUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal object PartnerRoutes {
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
    const val MANUAL_BOOKINGS = "partner-manual-bookings"
    const val MANIFEST = "partner-manifest"
}

private val PARTNER_VERIFICATION_STATUSES = setOf(
    IdentityStatus.VERIFICATION_REQUIRED,
    IdentityStatus.VERIFICATION_PENDING,
    IdentityStatus.VERIFICATION_APPROVED,
    IdentityStatus.VERIFICATION_REJECTED,
)

@Composable
internal fun PartnerNavigation(viewModel: IdentityViewModel = hiltViewModel()) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUid = session.user?.uid
    var linkPhone by remember(currentUid) { mutableStateOf(false) }
    val partnerAccessViewModel: PartnerAccessViewModel = hiltViewModel()
    val partnerState by partnerAccessViewModel.state.collectAsStateWithLifecycle()
    val isCurrentOwner = currentUid != null && partnerState.ownerUid == currentUid
    val access = partnerState.access?.takeIf { isCurrentOwner }
    val request = access?.application
    val uploadedDocuments = access?.uploadedDocuments.orEmpty()
    val awaitingOwnerLoad = currentUid != null &&
        session.status in PARTNER_VERIFICATION_STATUSES &&
        !isCurrentOwner
    val partnerLoading = awaitingOwnerLoad || (isCurrentOwner && partnerState.isLoading)
    val partnerLoadError = partnerState.failure?.takeIf { isCurrentOwner }?.let { failure ->
        val fallback = when (failure.kind) {
            PartnerAccessFailureKind.LOAD -> IdentityR.string.identity_error_partner_details
            PartnerAccessFailureKind.CREATE_DRAFT -> IdentityR.string.identity_error_onboarding_start
        }
        identityUserMessage(context, failure.cause, fallback)
    }
    val approvedMembership = access?.approvedMembership
    val hasActiveOperatorMembership = approvedMembership != null
    val membershipRole = approvedMembership?.role
    val vehicleOperatorId = access?.vehicleOperatorId
    val membershipOperatorId = access?.membershipOperatorId
    var photoProgress by remember(currentUid) { mutableIntStateOf(-1) }
    var photoError by remember(currentUid) { mutableStateOf<String?>(null) }

    fun startVerificationDraft(type: PartnerType) {
        val uid = currentUid ?: return
        scope.launch {
            if (partnerAccessViewModel.createDraft(uid, type)) {
                partnerAccessViewModel.refresh(uid)
                navController.navigate(PartnerRoutes.ONBOARDING)
            }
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

    LaunchedEffect(session.status, currentUid) {
        if (session.status != IdentityStatus.INITIALIZING &&
            session.status != IdentityStatus.AUTHENTICATED &&
            backStack?.destination?.route != PartnerRoutes.ENTRY
        ) {
            navController.navigate(PartnerRoutes.ENTRY) {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                launchSingleTop = true
            }
        }
        if (currentUid == null ||
            session.status == IdentityStatus.UNAUTHENTICATED ||
            session.status == IdentityStatus.ACCOUNT_SUSPENDED
        ) {
            partnerAccessViewModel.clear()
        } else if (session.status in PARTNER_VERIFICATION_STATUSES) {
            partnerAccessViewModel.refresh(currentUid)
        }
    }

    val operationsSummary: (@Composable () -> Unit)? = vehicleOperatorId?.let { id ->
        {
            PartnerOperationsSummary(
                operatorId = id,
                viewModel = viewModel,
                onVehicles = { navController.navigate(PartnerRoutes.VEHICLES) },
                onDrivers = { navController.navigate(PartnerRoutes.DRIVERS) },
                onRoutes = { navController.navigate(PartnerRoutes.ROUTES) },
            )
        }
    }

    val tripContent: (@Composable (() -> Unit) -> Unit)? = (vehicleOperatorId ?: membershipOperatorId)?.let { operatorId ->
        { onTripBack ->
            TripManagementScreen(
                operatorId = operatorId,
                viewModel = viewModel,
                canManage = vehicleOperatorId == operatorId,
                onManifest = { tripId -> navController.navigate("${PartnerRoutes.MANIFEST}/$tripId") },
                onBookings = { tripId -> navController.navigate("${PartnerRoutes.MANUAL_BOOKINGS}/$tripId") },
                onManageRoutes = vehicleOperatorId?.let { { navController.navigate(PartnerRoutes.ROUTES) } },
                onManageAssignments = vehicleOperatorId?.let { { navController.navigate(PartnerRoutes.ASSIGNMENTS) } },
                onBack = onTripBack,
                embedded = true,
            )
        }
    }

    NavHost(
        navController = navController,
        startDestination = PartnerRoutes.ENTRY,
        modifier = Modifier.fillMaxSize(),
    ) {
        partnerOperationalDestinations(
            session = session,
            identityViewModel = viewModel,
            vehicleOperatorId = vehicleOperatorId,
            membershipOperatorId = membershipOperatorId,
            onBack = { navController.popBackStack() },
        )
        composable(PartnerRoutes.ENTRY) {
            when (session.status) {
                IdentityStatus.INITIALIZING, IdentityStatus.AUTHENTICATED -> PartnerLoadingScreen()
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
                            onLanguageChange = { language -> session.profile?.let { viewModel.completeProfile(it.displayName, language) } },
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
                        partnerLoading -> PartnerLoadingScreen()
                        partnerLoadError != null -> IdentityErrorScreen(
                            message = partnerLoadError,
                            onRetry = { currentUid?.let { uid -> scope.launch { partnerAccessViewModel.refresh(uid) } } },
                            onSignOut = viewModel::signOut,
                            isPartner = true,
                        )
                        hasActiveOperatorMembership && request == null -> PartnerWorkspaceShell(
                            profile = session.profile,
                            approved = true,
                            membershipRole = membershipRole,
                            onSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                            onLanguageChange = { language -> session.profile?.let { viewModel.completeProfile(it.displayName, language) } },
                            onInvite = if (membershipRole == "OPERATOR_OWNER") ({ navController.navigate(PartnerRoutes.INVITE) }) else null,
                            operationsSummary = operationsSummary,
                                    tripsContent = tripContent,
                                    onRoutes = vehicleOperatorId?.let { { navController.navigate(PartnerRoutes.ROUTES) } },
                                    onAssignments = (vehicleOperatorId ?: membershipOperatorId)?.let { { navController.navigate(PartnerRoutes.ASSIGNMENTS) } },
                                    onDrivers = vehicleOperatorId?.let { { navController.navigate(PartnerRoutes.DRIVERS) } },
                                    onVehicles = vehicleOperatorId?.let { { navController.navigate(PartnerRoutes.VEHICLES) } },
                        )
                        session.status == IdentityStatus.VERIFICATION_REQUIRED && request == null -> AccountTypeSelection(
                            onIndependentDriver = {
                                startVerificationDraft(PartnerType.INDEPENDENT_DRIVER)
                            },
                            onFleetOperator = {
                                startVerificationDraft(PartnerType.FLEET_OPERATOR)
                            },
                            onAssignedDriver = { navController.navigate(PartnerRoutes.INVITATION) },
                            onOpenSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                        )
                        session.status == IdentityStatus.VERIFICATION_REQUIRED && request?.status == "DRAFT" -> PartnerOnboardingRoute(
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
                            onLanguageChange = { language -> session.profile?.let { viewModel.completeProfile(it.displayName, language) } },
                            onInvite = if (membershipRole == "OPERATOR_OWNER") ({ navController.navigate(PartnerRoutes.INVITE) }) else null,
                            operationsSummary = operationsSummary,
                                    tripsContent = tripContent,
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
                    PartnerLoadingScreen()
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
                        startVerificationDraft(PartnerType.INDEPENDENT_DRIVER)
                    },
                    onFleetOperator = {
                        startVerificationDraft(PartnerType.FLEET_OPERATOR)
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
                currentUid?.let { uid -> scope.launch { partnerAccessViewModel.refresh(uid) } }
                navController.navigate(PartnerRoutes.ENTRY) { launchSingleTop = true }
            }
        }
        composable(PartnerRoutes.INVITE) {
            val operatorId = request?.operatorId
            if (operatorId == null) {
                IdentityErrorScreen(
                    message = stringResource(IdentityR.string.identity_error_operator_details),
                    onRetry = { currentUid?.let { uid -> scope.launch { partnerAccessViewModel.refresh(uid) } } },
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
