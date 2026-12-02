package com.aedev.treep.passenger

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
import com.aedev.treep.core.identity.R as IdentityR
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

private object PassengerRoutes {
    const val ENTRY = "passenger-entry"
    const val SIGN_IN = "passenger-sign-in"
    const val PHONE = "passenger-phone"
    const val PUBLIC = "passenger-public"
    const val SETTINGS = "passenger-settings"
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
                    photoError = failure.message?.takeIf { it.length < 180 } ?: "Profile photo upload failed. Try again."
                    photoProgress = -1
                }
            }
        }
    }

    LaunchedEffect(session.status) {
        if (session.status in setOf(
                IdentityStatus.UNAUTHENTICATED,
                IdentityStatus.PROFILE_INCOMPLETE,
                IdentityStatus.PROFILE_COMPLETE,
                IdentityStatus.ACCOUNT_SUSPENDED,
                IdentityStatus.RECOVERABLE_ERROR,
            ) && backStack?.destination?.route != PassengerRoutes.ENTRY
        ) {
            navController.navigate(PassengerRoutes.ENTRY) {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = PassengerRoutes.ENTRY,
            modifier = Modifier.padding(contentPadding),
        ) {
            composable(PassengerRoutes.ENTRY) {
                when (session.status) {
                    IdentityStatus.INITIALIZING, IdentityStatus.AUTHENTICATED -> IdentityLoadingScreen()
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
                    IdentityStatus.PROFILE_COMPLETE -> PassengerHome(
                        onSettings = { navController.navigate(PassengerRoutes.SETTINGS) },
                        onBrowse = { navController.navigate(PassengerRoutes.PUBLIC) },
                    )
                    IdentityStatus.ACCOUNT_SUSPENDED -> IdentitySuspendedScreen(viewModel::signOut)
                    IdentityStatus.RECOVERABLE_ERROR -> IdentityErrorScreen(
                        message = session.error?.message ?: stringResource(IdentityR.string.identity_error_title),
                        onRetry = viewModel::refresh,
                        onSignOut = viewModel::signOut,
                    )
                    else -> IdentityLoadingScreen()
                }
            }
            composable(PassengerRoutes.SIGN_IN) {
                IdentitySignInScreen(
                    viewModel = viewModel,
                    webClientId = BuildConfig.FIREBASE_WEB_CLIENT_ID,
                    onPhone = { linkPhone = false; navController.navigate(PassengerRoutes.PHONE) },
                    onComplete = { viewModel.refresh() },
                    onBack = { navController.popBackStack() },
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
                PassengerPublicPlaceholder(onBack = { navController.popBackStack() }, onSignIn = { navController.navigate(PassengerRoutes.SIGN_IN) })
            }
            composable(PassengerRoutes.SETTINGS) {
                if (session.status != IdentityStatus.PROFILE_COMPLETE || session.profile == null) {
                    PrivateAccessGuard(onSignIn = { navController.navigate(PassengerRoutes.SIGN_IN) }, onBack = { navController.popBackStack() })
                } else {
                    AccountSettingsScreen(
                        session = session,
                        viewModel = viewModel,
                        onChangePhoto = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        onLinkPhone = { linkPhone = true; navController.navigate(PassengerRoutes.PHONE) },
                        onBack = { navController.popBackStack() },
                        webClientId = BuildConfig.FIREBASE_WEB_CLIENT_ID,
                        photoProgress = photoProgress.takeIf { it >= 0 },
                        photoError = photoError,
                    )
                }
            }
        }
    }
}

@Composable
private fun PassengerHome(onSettings: () -> Unit, onBrowse: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Image(
            painter = painterResource(com.aedev.treep.core.designsystem.R.drawable.treep_logo),
            contentDescription = stringResource(IdentityR.string.identity_brand_logo_description),
            modifier = Modifier.size(132.dp),
        )
        Text(stringResource(IdentityR.string.identity_passenger_home), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(IdentityR.string.identity_browse_placeholder), modifier = Modifier.padding(vertical = 16.dp))
        Button(onClick = onBrowse, modifier = Modifier.fillMaxWidth()) { Text(stringResource(IdentityR.string.identity_browse_public)) }
        OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) { Text(stringResource(IdentityR.string.identity_settings)) }
    }
}

@Composable
private fun PassengerPublicPlaceholder(onBack: () -> Unit, onSignIn: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text(stringResource(IdentityR.string.identity_browse_public), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(IdentityR.string.identity_browse_placeholder), modifier = Modifier.padding(vertical = 16.dp))
        Button(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) { Text(stringResource(IdentityR.string.identity_sign_in)) }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(stringResource(IdentityR.string.identity_back)) }
    }
}

@Composable
private fun PrivateAccessGuard(onSignIn: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text(stringResource(IdentityR.string.identity_private_sign_in))
        Button(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) { Text(stringResource(IdentityR.string.identity_sign_in)) }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(stringResource(IdentityR.string.identity_back)) }
    }
}
