package com.aedev.treep.passenger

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
import androidx.compose.foundation.layout.size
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
import com.aedev.treep.core.designsystem.TreepEmptyState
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
import com.aedev.treep.core.designsystem.TreepTextAction
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.firebase.FirebaseClientResources
import com.aedev.treep.core.identity.R as IdentityR
import com.aedev.treep.core.identity.model.AccountStatus
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.model.NotificationPreferences
import com.aedev.treep.core.identity.model.UserProfile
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
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private object PassengerRoutes {
    const val ENTRY = "passenger-entry"
    const val SIGN_IN = "passenger-sign-in"
    const val PHONE = "passenger-phone"
    const val PUBLIC = "passenger-public"
    const val SETTINGS = "passenger-settings"
}

private object PassengerTabs {
    const val HOME = "home"
    const val BOOKINGS = "bookings"
    const val ALERTS = "alerts"
    const val PROFILE = "profile"
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TreepTheme { PassengerNavigation() } }
    }
}

@Composable
private fun PassengerNavigation(viewModel: IdentityViewModel = hiltViewModel()) {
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
        val preserveGuestBrowse = session.status == IdentityStatus.UNAUTHENTICATED && currentRoute == PassengerRoutes.PUBLIC
        if (session.status in setOf(
                IdentityStatus.UNAUTHENTICATED,
                IdentityStatus.PROFILE_INCOMPLETE,
                IdentityStatus.PROFILE_COMPLETE,
                IdentityStatus.ACCOUNT_SUSPENDED,
                IdentityStatus.RECOVERABLE_ERROR,
            ) && currentRoute != PassengerRoutes.ENTRY && !preserveGuestBrowse
        ) {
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

@Composable
internal fun PassengerWorkspaceShell(
    profile: UserProfile?,
    isGuest: Boolean,
    onSettings: () -> Unit,
    onLinkPhone: () -> Unit,
    onSignIn: () -> Unit,
    onBack: (() -> Unit)?,
) {
    var selectedTab by rememberSaveable { mutableStateOf(PassengerTabs.HOME) }
    val destinations = listOf(
        TreepNavDestination(PassengerTabs.HOME, stringResource(IdentityR.string.nav_home), TreepIcons.Home),
        TreepNavDestination(PassengerTabs.BOOKINGS, stringResource(IdentityR.string.nav_bookings), TreepIcons.Ticket),
        TreepNavDestination(PassengerTabs.ALERTS, stringResource(IdentityR.string.nav_alerts), TreepIcons.Bell),
        TreepNavDestination(PassengerTabs.PROFILE, stringResource(IdentityR.string.nav_profile), TreepIcons.User),
    )

    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                showBrandLockup = true,
                brandLogoDescription = stringResource(IdentityR.string.identity_brand_logo_description),
                onBack = onBack,
                backContentDescription = stringResource(IdentityR.string.identity_back),
                actions = {
                    if (isGuest) {
                        TreepTextAction(
                            text = stringResource(IdentityR.string.identity_sign_in),
                            onClick = onSignIn,
                        )
                    } else {
                        TreepStatusBadge(
                            label = stringResource(IdentityR.string.identity_status_in_development),
                            tone = TreepStatusTone.Gold,
                            icon = TreepIcons.Clock,
                        )
                    }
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
            PassengerTabs.HOME -> PassengerHomeTab(
                profile = profile,
                isGuest = isGuest,
                onSettings = onSettings,
                onSignIn = onSignIn,
                onBack = onBack,
            )
            PassengerTabs.BOOKINGS -> PassengerBookingsTab(
                isGuest = isGuest,
                onSignIn = onSignIn,
            )
            PassengerTabs.ALERTS -> PassengerAlertsTab(
                isGuest = isGuest,
                onSettings = onSettings,
                onSignIn = onSignIn,
            )
            PassengerTabs.PROFILE -> PassengerProfileTab(
                profile = profile,
                isGuest = isGuest,
                onSettings = onSettings,
                onLinkPhone = onLinkPhone,
                onSignIn = onSignIn,
            )
        }
    }
}

@Composable
private fun PassengerHomeTab(
    profile: UserProfile?,
    isGuest: Boolean,
    onSettings: () -> Unit,
    onSignIn: () -> Unit,
    onBack: (() -> Unit)?,
) {
    val extended = TreepExtendedTheme.colors
    val firstName = profile?.displayName?.trim()?.substringBefore(" ")?.takeIf { it.isNotEmpty() }
    val greeting = if (!isGuest && firstName != null) {
        stringResource(IdentityR.string.passenger_greeting_named, firstName)
    } else {
        stringResource(IdentityR.string.passenger_greeting_guest)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        TreepSectionHeader(
            eyebrow = stringResource(IdentityR.string.identity_eyebrow_passenger),
            title = greeting,
            subtitle = stringResource(IdentityR.string.passenger_home_headline),
        )

        if (isGuest) {
            TreepInlineBanner(
                message = stringResource(IdentityR.string.passenger_home_guest_banner),
                tone = TreepStatusTone.Info,
                icon = TreepIcons.Compass,
            )
        }

        TreepCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(IdentityR.string.passenger_discovery_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = extended.ink,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                TreepStatusBadge(
                    label = stringResource(IdentityR.string.identity_status_planned),
                    tone = TreepStatusTone.Gold,
                    icon = TreepIcons.Clock,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(IdentityR.string.passenger_discovery_card_body),
                style = MaterialTheme.typography.bodyMedium,
                color = extended.muted,
            )

            Spacer(Modifier.height(16.dp))
            if (isGuest) {
                TreepButton(
                    text = stringResource(IdentityR.string.identity_sign_in),
                    onClick = onSignIn,
                    trailingIcon = TreepIcons.ArrowForward,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                TreepOutlinedButton(
                    text = stringResource(IdentityR.string.identity_settings),
                    leadingIcon = TreepIcons.Settings,
                    onClick = onSettings,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (onBack != null) {
            TreepTextAction(
                text = stringResource(IdentityR.string.identity_back),
                leadingIcon = TreepIcons.ArrowBack,
                onClick = onBack,
            )
        }
    }
}

@Composable
private fun PassengerBookingsTab(
    isGuest: Boolean,
    onSignIn: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TreepSectionHeader(
            eyebrow = stringResource(IdentityR.string.identity_eyebrow_passenger),
            title = stringResource(IdentityR.string.nav_bookings),
        )
        TreepEmptyState(
            title = stringResource(IdentityR.string.passenger_bookings_empty_title),
            description = stringResource(IdentityR.string.passenger_bookings_empty_body),
            icon = TreepIcons.Ticket,
            badgeLabel = stringResource(IdentityR.string.identity_status_planned),
            actionText = if (isGuest) stringResource(IdentityR.string.identity_sign_in) else null,
            onAction = if (isGuest) onSignIn else null,
        )
    }
}

@Composable
private fun PassengerAlertsTab(
    isGuest: Boolean,
    onSettings: () -> Unit,
    onSignIn: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TreepSectionHeader(
            eyebrow = stringResource(IdentityR.string.identity_eyebrow_passenger),
            title = stringResource(IdentityR.string.nav_alerts),
        )
        TreepEmptyState(
            title = stringResource(IdentityR.string.passenger_alerts_empty_title),
            description = stringResource(IdentityR.string.passenger_alerts_empty_body),
            icon = TreepIcons.Bell,
            badgeLabel = stringResource(IdentityR.string.identity_status_planned),
            actionText = if (isGuest) {
                stringResource(IdentityR.string.identity_sign_in)
            } else {
                stringResource(IdentityR.string.identity_notifications)
            },
            onAction = if (isGuest) onSignIn else onSettings,
        )
    }
}

@Composable
private fun PassengerProfileTab(
    profile: UserProfile?,
    isGuest: Boolean,
    onSettings: () -> Unit,
    onLinkPhone: () -> Unit,
    onSignIn: () -> Unit,
) {
    val extended = TreepExtendedTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TreepSectionHeader(
            eyebrow = stringResource(IdentityR.string.identity_eyebrow_settings),
            title = stringResource(IdentityR.string.identity_passenger_home),
        )

        if (isGuest || profile == null) {
            TreepEmptyState(
                title = stringResource(IdentityR.string.identity_account_profile),
                description = stringResource(IdentityR.string.identity_private_sign_in),
                icon = TreepIcons.Lock,
                actionText = stringResource(IdentityR.string.identity_sign_in),
                onAction = onSignIn,
            )
        } else {
            TreepCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    TreepAvatar(displayName = profile.displayName, size = 56.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = extended.ink,
                        )
                        Spacer(Modifier.height(4.dp))
                        TreepStatusBadge(
                            label = stringResource(IdentityR.string.identity_role_passenger),
                            tone = TreepStatusTone.Info,
                            icon = TreepIcons.User,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                TreepDivider()
                Spacer(Modifier.height(6.dp))

                profile.email?.let { email ->
                    TreepListItem(
                        title = email,
                        subtitle = stringResource(IdentityR.string.identity_invite_email),
                        leadingIcon = TreepIcons.Mail,
                        iconTone = TreepStatusTone.Info,
                        trailing = {
                            if (profile.emailVerified) {
                                TreepStatusBadge(
                                    label = stringResource(IdentityR.string.identity_status_verified),
                                    tone = TreepStatusTone.Success,
                                )
                            }
                        },
                    )
                }

                val phone = profile.phoneNumber?.takeIf { it.isNotBlank() }
                if (phone != null) {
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
                } else {
                    TreepListItem(
                        title = stringResource(IdentityR.string.identity_phone_label),
                        subtitle = stringResource(IdentityR.string.identity_status_not_linked),
                        leadingIcon = TreepIcons.Phone,
                        iconTone = TreepStatusTone.Neutral,
                        trailing = {
                            TreepTextAction(
                                text = stringResource(IdentityR.string.identity_link_phone),
                                onClick = onLinkPhone,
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
}

@Composable
private fun PrivateAccessGuard(onSignIn: () -> Unit, onBack: () -> Unit) {
    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                showBrandLockup = true,
                brandLogoDescription = stringResource(IdentityR.string.identity_brand_logo_description),
                onBack = onBack,
                backContentDescription = stringResource(IdentityR.string.identity_back),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
            verticalArrangement = Arrangement.Center,
        ) {
            TreepEmptyState(
                title = stringResource(IdentityR.string.identity_account_profile),
                description = stringResource(IdentityR.string.identity_private_sign_in),
                icon = TreepIcons.Lock,
                actionText = stringResource(IdentityR.string.identity_sign_in),
                onAction = onSignIn,
            )
            Spacer(Modifier.height(12.dp))
            TreepOutlinedButton(
                text = stringResource(IdentityR.string.identity_back),
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(name = "Passenger Home - Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "Passenger Home - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
)
@Composable
private fun PassengerWorkspacePreview() {
    TreepTheme {
        PassengerWorkspaceShell(
            profile = UserProfile.previewSample(),
            isGuest = false,
            onSettings = {},
            onLinkPhone = {},
            onSignIn = {},
            onBack = null,
        )
    }
}
