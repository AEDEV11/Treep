package com.aedev.treep.passenger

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
import com.aedev.treep.core.identity.session.IdentityViewModel
import com.aedev.treep.core.identity.ui.AccountSettingsScreen
import com.aedev.treep.core.identity.ui.IdentityErrorScreen
import com.aedev.treep.core.identity.ui.IdentityLoadingScreen
import com.aedev.treep.core.identity.ui.IdentitySignInScreen
import com.aedev.treep.core.identity.ui.IdentitySuspendedScreen
import com.aedev.treep.core.identity.ui.IdentityWelcomeScreen
import com.aedev.treep.core.identity.ui.PhoneAuthenticationScreen
import com.aedev.treep.core.identity.ui.PolicyConsentScreen
import com.aedev.treep.core.identity.ui.ProfileCompletionScreen
import com.aedev.treep.core.identity.ui.identityErrorMessage
import com.aedev.treep.core.identity.ui.identityUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal object PassengerRoutes {
    const val ENTRY = "passenger-entry"
    const val SIGN_IN = "passenger-sign-in"
    const val PHONE = "passenger-phone"
    const val PUBLIC = "passenger-public"
    const val SETTINGS = "passenger-settings"
}

internal fun shouldRedirectToPassengerEntry(status: IdentityStatus, currentRoute: String?): Boolean {
    val preserveGuestBrowse = status == IdentityStatus.UNAUTHENTICATED && currentRoute == PassengerRoutes.PUBLIC
    return status in setOf(
        IdentityStatus.UNAUTHENTICATED,
        IdentityStatus.PROFILE_INCOMPLETE,
        IdentityStatus.PROFILE_COMPLETE,
        IdentityStatus.ACCOUNT_SUSPENDED,
        IdentityStatus.RECOVERABLE_ERROR,
    ) && currentRoute != PassengerRoutes.ENTRY && !preserveGuestBrowse
}

@Composable
internal fun PassengerNavigation(viewModel: IdentityViewModel = hiltViewModel()) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val context = LocalContext.current
    var linkPhone by remember { mutableStateOf(false) }
    var photoProgress by remember { mutableIntStateOf(-1) }
    var photoError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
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
        val currentRoute = backStack?.destination?.route
        if (shouldRedirectToPassengerEntry(session.status, currentRoute)) {
            navController.navigate(PassengerRoutes.ENTRY) {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = PassengerRoutes.ENTRY,
        modifier = Modifier.fillMaxSize(),
    ) {
        composable(PassengerRoutes.ENTRY) {
            when (session.status) {
                IdentityStatus.INITIALIZING, IdentityStatus.AUTHENTICATED -> IdentityLoadingScreen(isPartner = false)
                IdentityStatus.UNAUTHENTICATED -> IdentityWelcomeScreen(
                    isPartner = false,
                    onBrowsePublic = { navController.navigate(PassengerRoutes.PUBLIC) },
                    onSignIn = { navController.navigate(PassengerRoutes.SIGN_IN) },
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
                            isPartner = false,
                        )
                    } else if (policies != null) {
                        PolicyConsentScreen(policies, viewModel, isPartner = false) { viewModel.refresh() }
                    } else {
                        IdentityErrorScreen(
                            message = session.error?.let { identityErrorMessage(it) }
                                ?: stringResource(IdentityR.string.identity_configuration_error),
                            onRetry = viewModel::refresh,
                            onSignOut = viewModel::signOut,
                            isPartner = false,
                        )
                    }
                }
                IdentityStatus.PROFILE_COMPLETE -> PassengerWorkspaceShell(
                    profile = session.profile,
                    isGuest = false,
                    onSettings = { navController.navigate(PassengerRoutes.SETTINGS) },
                    onLinkPhone = { linkPhone = true; navController.navigate(PassengerRoutes.PHONE) },
                    onSignIn = { navController.navigate(PassengerRoutes.SIGN_IN) },
                    onBack = null,
                )
                IdentityStatus.ACCOUNT_SUSPENDED -> IdentitySuspendedScreen(viewModel::signOut, isPartner = false)
                IdentityStatus.RECOVERABLE_ERROR -> IdentityErrorScreen(
                    message = identityErrorMessage(session.error),
                    onRetry = viewModel::refresh,
                    onSignOut = viewModel::signOut,
                    isPartner = false,
                )
                else -> IdentityLoadingScreen(isPartner = false)
            }
        }
        composable(PassengerRoutes.SIGN_IN) {
            IdentitySignInScreen(
                viewModel = viewModel,
                webClientId = FirebaseClientResources.webClientId(context, R.string.default_web_client_id),
                onPhone = { linkPhone = false; navController.navigate(PassengerRoutes.PHONE) },
                onComplete = { viewModel.refresh() },
                onBack = { navController.popBackStack() },
                isPartner = false,
            )
        }
        composable(PassengerRoutes.PHONE) {
            PhoneAuthenticationScreen(
                authActions = viewModel,
                linkToCurrentUser = linkPhone,
                onComplete = {
                    linkPhone = false
                    viewModel.refresh()
                    navController.navigate(PassengerRoutes.ENTRY) {
                        popUpTo(PassengerRoutes.ENTRY) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(PassengerRoutes.PUBLIC) {
            PassengerWorkspaceShell(
                profile = session.profile,
                isGuest = session.status != IdentityStatus.PROFILE_COMPLETE,
                onSettings = { navController.navigate(PassengerRoutes.SETTINGS) },
                onLinkPhone = { linkPhone = true; navController.navigate(PassengerRoutes.PHONE) },
                onSignIn = { navController.navigate(PassengerRoutes.SIGN_IN) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(PassengerRoutes.SETTINGS) {
            if (session.status != IdentityStatus.PROFILE_COMPLETE || session.profile == null) {
                PrivateAccessGuard(
                    onSignIn = { navController.navigate(PassengerRoutes.SIGN_IN) },
                    onBack = { navController.popBackStack() },
                )
            } else {
                AccountSettingsScreen(
                    session = session,
                    viewModel = viewModel,
                    onChangePhoto = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    onLinkPhone = { linkPhone = true; navController.navigate(PassengerRoutes.PHONE) },
                    onBack = { navController.popBackStack() },
                    webClientId = FirebaseClientResources.webClientId(context, R.string.default_web_client_id),
                    photoProgress = photoProgress.takeIf { it >= 0 },
                    photoError = photoError,
                    isPartner = false,
                )
            }
        }
    }
}
