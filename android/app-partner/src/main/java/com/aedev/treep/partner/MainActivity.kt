package com.aedev.treep.partner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.model.PartnerType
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
import com.aedev.treep.core.identity.R as IdentityR
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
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
    val scope = rememberCoroutineScope()
    var linkPhone by remember { mutableStateOf(false) }
    var request by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var partnerLoadError by remember { mutableStateOf<String?>(null) }
    var partnerLoading by remember { mutableStateOf(false) }
    var hasActiveOperatorMembership by remember { mutableStateOf(false) }
    var membershipRole by remember { mutableStateOf<String?>(null) }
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
            val approvedMembership = memberships.firstOrNull { it["operatorStatus"] == "ACTIVE" && it["verificationStatus"] == "APPROVED" }
            if (generation == partnerLoadGeneration) {
                request = nextRequest
                uploadedDocuments = nextDocuments
                hasActiveOperatorMembership = approvedMembership != null
                membershipRole = approvedMembership?.get("role") as? String
            }
        } catch (failure: Throwable) {
            if (failure is CancellationException) throw failure
            if (generation == partnerLoadGeneration) {
                partnerLoadError = failure.message?.takeIf { it.length < 180 } ?: "Partner account details are unavailable. Retry."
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
                    photoError = failure.message?.takeIf { it.length < 180 } ?: "Profile photo upload failed. Try again."
                    photoProgress = -1
                }
            }
        }
    }

    LaunchedEffect(session.status) {
        if (session.status != IdentityStatus.INITIALIZING && session.status != IdentityStatus.AUTHENTICATED &&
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

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { contentPadding ->
        NavHost(navController, PartnerRoutes.ENTRY, modifier = Modifier.padding(contentPadding)) {
            composable(PartnerRoutes.ENTRY) {
                when (session.status) {
                    IdentityStatus.INITIALIZING, IdentityStatus.AUTHENTICATED -> IdentityLoadingScreen()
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
                            )
                        } else if (policies != null) {
                            PolicyConsentScreen(policies, viewModel) { viewModel.refresh() }
                        } else {
                            IdentityErrorScreen(
                                message = session.error?.message ?: stringResource(IdentityR.string.identity_configuration_error),
                                onRetry = viewModel::refresh,
                                onSignOut = viewModel::signOut,
                            )
                        }
                    }
                    IdentityStatus.PROFILE_COMPLETE -> {
                        if (session.user?.phoneNumber == null) {
                            PhoneAuthenticationScreen(
                                authActions = viewModel,
                                linkToCurrentUser = true,
                                onComplete = { viewModel.refresh() },
                                onBack = viewModel::signOut,
                            )
                        } else {
                            PartnerHome(onSettings = { navController.navigate(PartnerRoutes.SETTINGS) }, approved = false, onInvite = null)
                        }
                    }
                    IdentityStatus.VERIFICATION_REQUIRED,
                    IdentityStatus.VERIFICATION_PENDING,
                    IdentityStatus.VERIFICATION_APPROVED,
                    IdentityStatus.VERIFICATION_REJECTED -> {
                        when {
                            session.user?.phoneNumber == null -> PhoneAuthenticationScreen(
                                authActions = viewModel,
                                linkToCurrentUser = true,
                                onComplete = { viewModel.refresh() },
                                onBack = viewModel::signOut,
                            )
                            partnerLoading -> IdentityLoadingScreen()
                            partnerLoadError != null -> IdentityErrorScreen(partnerLoadError!!, onRetry = { scope.launch { refreshPartnerData() } }, onSignOut = viewModel::signOut)
                            hasActiveOperatorMembership && request == null -> PartnerHome(
                                onSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                                approved = true,
                                onInvite = if (membershipRole == "OPERATOR_OWNER") ({ navController.navigate(PartnerRoutes.INVITE) }) else null,
                            )
                            session.status == IdentityStatus.VERIFICATION_REQUIRED && request == null -> AccountTypeSelection(
                                onIndependentDriver = { createDraft(PartnerType.INDEPENDENT_DRIVER, viewModel, scope, onCreated = { scope.launch { refreshPartnerData(); navController.navigate(PartnerRoutes.ONBOARDING) } }, onError = { partnerLoadError = it }) },
                                onFleetOperator = { createDraft(PartnerType.FLEET_OPERATOR, viewModel, scope, onCreated = { scope.launch { refreshPartnerData(); navController.navigate(PartnerRoutes.ONBOARDING) } }, onError = { partnerLoadError = it }) },
                                onAssignedDriver = { navController.navigate(PartnerRoutes.INVITATION) },
                            )
                            session.status == IdentityStatus.VERIFICATION_REQUIRED && request?.get("status") == "DRAFT" -> PartnerOnboardingRoute(viewModel, request, uploadedDocuments, session, onSubmitted = { viewModel.refresh(); navController.navigate(PartnerRoutes.ENTRY) })
                            session.status == IdentityStatus.VERIFICATION_APPROVED -> PartnerHome(
                                onSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                                approved = true,
                                onInvite = if (membershipRole == "OPERATOR_OWNER") ({ navController.navigate(PartnerRoutes.INVITE) }) else null,
                            )
                            session.status == IdentityStatus.VERIFICATION_REJECTED -> VerificationStatusScreen(
                                session,
                                onStartApplication = { navController.navigate(PartnerRoutes.ACCOUNT_TYPE) },
                                onEditApplication = { navController.navigate(PartnerRoutes.ONBOARDING) },
                                onOpenSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                            )
                            else -> VerificationStatusScreen(
                                session,
                                onStartApplication = { navController.navigate(PartnerRoutes.ACCOUNT_TYPE) },
                                onEditApplication = { navController.navigate(PartnerRoutes.ONBOARDING) },
                                onOpenSettings = { navController.navigate(PartnerRoutes.SETTINGS) },
                            )
                        }
                    }
                    IdentityStatus.ACCOUNT_SUSPENDED -> IdentitySuspendedScreen(viewModel::signOut)
                    IdentityStatus.RECOVERABLE_ERROR -> IdentityErrorScreen(
                        message = session.error?.message ?: stringResource(IdentityR.string.identity_error_title),
                        onRetry = viewModel::refresh,
                        onSignOut = viewModel::signOut,
                    )
                }
            }
            composable(PartnerRoutes.SIGN_IN) {
                IdentitySignInScreen(
                    viewModel = viewModel,
                    webClientId = BuildConfig.FIREBASE_WEB_CLIENT_ID,
                    onPhone = { linkPhone = false; navController.navigate(PartnerRoutes.PHONE) },
                    onComplete = { viewModel.refresh() },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(PartnerRoutes.PHONE) {
                PhoneAuthenticationScreen(
                    authActions = viewModel,
                    linkToCurrentUser = linkPhone,
                    onComplete = { linkPhone = false; viewModel.refresh(); navController.navigate(PartnerRoutes.ENTRY) { launchSingleTop = true } },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(PartnerRoutes.ACCOUNT_TYPE) {
                AccountTypeSelection(
                    onIndependentDriver = { createDraft(PartnerType.INDEPENDENT_DRIVER, viewModel, scope, onCreated = { scope.launch { refreshPartnerData(); navController.navigate(PartnerRoutes.ONBOARDING) } }, onError = { partnerLoadError = it }) },
                    onFleetOperator = { createDraft(PartnerType.FLEET_OPERATOR, viewModel, scope, onCreated = { scope.launch { refreshPartnerData(); navController.navigate(PartnerRoutes.ONBOARDING) } }, onError = { partnerLoadError = it }) },
                    onAssignedDriver = { navController.navigate(PartnerRoutes.INVITATION) },
                )
            }
            composable(PartnerRoutes.ONBOARDING) {
                PartnerOnboardingRoute(viewModel, request, uploadedDocuments, session, onSubmitted = { viewModel.refresh(); navController.navigate(PartnerRoutes.ENTRY) { launchSingleTop = true } })
            }
            composable(PartnerRoutes.INVITATION) {
                AssignedDriverInvitationScreen(viewModel) { viewModel.refresh(); scope.launch { refreshPartnerData() }; navController.navigate(PartnerRoutes.ENTRY) { launchSingleTop = true } }
            }
            composable(PartnerRoutes.INVITE) {
                val operatorId = request?.get("operatorId") as? String
                if (operatorId == null) IdentityErrorScreen("Operator details are unavailable.", onRetry = { scope.launch { refreshPartnerData() } })
                else InviteAssignedDriverScreen(viewModel, operatorId) { navController.popBackStack() }
            }
            composable(PartnerRoutes.SETTINGS) {
                if (session.profile == null) IdentityErrorScreen(stringResource(IdentityR.string.identity_sign_in_required), onRetry = viewModel::refresh)
                else AccountSettingsScreen(
                    session = session,
                    viewModel = viewModel,
                    onChangePhoto = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    onLinkPhone = { linkPhone = true; navController.navigate(PartnerRoutes.PHONE) },
                    onBack = { navController.popBackStack() },
                    webClientId = BuildConfig.FIREBASE_WEB_CLIENT_ID,
                    photoProgress = photoProgress.takeIf { it >= 0 },
                    photoError = photoError,
                )
            }
        }
    }
}

@Composable
private fun PartnerOnboardingRoute(
    viewModel: IdentityViewModel,
    request: Map<String, Any?>?,
    uploadedDocuments: List<Map<String, Any?>>,
    session: com.aedev.treep.core.identity.model.IdentitySession,
    onSubmitted: () -> Unit,
) {
    if (request == null) {
        IdentityLoadingScreen()
        return
    }
    @Suppress("UNCHECKED_CAST")
    val data = request["onboardingData"] as? Map<String, Any?> ?: emptyMap()
    @Suppress("UNCHECKED_CAST")
    val required = request["requiredDocuments"] as? List<String> ?: emptyList()
    val revision = (request["revision"] as? Number)?.toInt() ?: 1
    val startResubmission = request["status"] in setOf("ADDITIONAL_INFORMATION_REQUIRED", "REJECTED", "EXPIRED")
    val docs = if (startResubmission) emptyList() else uploadedDocuments
        .filter { (it["revision"] as? Number)?.toInt() == revision && it["status"] == "QUARANTINED" }
        .mapNotNull { it["category"] as? String }.distinct()
    PartnerOnboardingScreen(
        viewModel = viewModel,
        requestId = request["requestId"] as? String ?: return,
        partnerType = runCatching { PartnerType.valueOf(request["partnerType"] as? String ?: "") }.getOrDefault(PartnerType.INDEPENDENT_DRIVER),
        userPhoneNumber = session.user?.phoneNumber.orEmpty(),
        initialData = data,
        requiredDocuments = required,
        uploadedCategoriesForRevision = docs,
        startResubmission = startResubmission,
        onSubmitted = onSubmitted,
    )
}

private fun createDraft(
    type: PartnerType,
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
            onError(failure.message?.takeIf { it.length < 180 } ?: "Could not start partner onboarding. Try again.")
        }
    }
}

@Composable
private fun PartnerHome(onSettings: () -> Unit, approved: Boolean, onInvite: (() -> Unit)?) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Image(
            painter = painterResource(com.aedev.treep.core.designsystem.R.drawable.treep_logo),
            contentDescription = stringResource(IdentityR.string.identity_brand_logo_description),
            modifier = Modifier.size(132.dp),
        )
        Text(stringResource(IdentityR.string.identity_partner_home), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(if (approved) IdentityR.string.identity_verification_approved else IdentityR.string.identity_verification_required), modifier = Modifier.padding(vertical = 16.dp))
        onInvite?.let { Button(onClick = it, modifier = Modifier.fillMaxWidth()) { Text(stringResource(IdentityR.string.identity_invite_assigned_driver)) } }
        OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) { Text(stringResource(IdentityR.string.identity_settings)) }
        Text(stringResource(IdentityR.string.identity_partner_approved_later_phase), modifier = Modifier.padding(top = 12.dp))
    }
}
