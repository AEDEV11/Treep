package com.aedev.treep.core.identity.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.identity.R
import com.aedev.treep.core.designsystem.R as DesignSystemR
import com.aedev.treep.core.identity.auth.IdentityOperationException
import com.aedev.treep.core.identity.auth.PhoneVerificationStart
import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.model.IdentityErrorCode
import com.aedev.treep.core.identity.model.NotificationPreferences
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.model.PolicyDocuments
import com.aedev.treep.core.identity.model.PhilippinePhoneNumber
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun IdentityLoadingScreen(message: String = stringResource(R.string.identity_loading)) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(message)
    }
}

@Composable
fun IdentityErrorScreen(message: String, onRetry: () -> Unit, onSignOut: (() -> Unit)? = null) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.identity_error_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        Text(message, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text(stringResource(R.string.identity_retry)) }
        if (onSignOut != null) TextButton(onClick = onSignOut) { Text(stringResource(R.string.identity_sign_out)) }
    }
}

@Composable
fun IdentitySuspendedScreen(onSignOut: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.identity_suspended_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.identity_suspended_body))
        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = onSignOut) { Text(stringResource(R.string.identity_sign_out)) }
    }
}

@Composable
fun IdentityWelcomeScreen(
    isPartner: Boolean,
    onBrowsePublic: () -> Unit,
    onSignIn: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(DesignSystemR.drawable.treep_logo),
            contentDescription = stringResource(R.string.identity_brand_logo_description),
            modifier = Modifier.size(128.dp).padding(bottom = 16.dp),
        )
        Text(stringResource(R.string.identity_welcome_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        Text(stringResource(if (isPartner) R.string.identity_welcome_partner else R.string.identity_welcome_passenger))
        Spacer(Modifier.height(20.dp))
        Button(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.identity_sign_in))
        }
        if (!isPartner) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onBrowsePublic, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.identity_browse_public))
            }
        }
    }
}

@Composable
fun IdentitySignInScreen(
    viewModel: IdentityViewModel,
    webClientId: String,
    onPhone: () -> Unit,
    onComplete: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.identity_sign_in), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(20.dp))
        Button(
            enabled = !loading,
            onClick = {
                scope.launch {
                    loading = true
                    error = null
                    try {
                        viewModel.signInWithGoogle(activity ?: error("Sign-in is unavailable in this screen."), webClientId)
                        onComplete()
                    } catch (exception: Throwable) {
                        error = userMessage(exception)
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (loading) CircularProgressIndicator()
            else Text(stringResource(R.string.identity_google_sign_in))
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(enabled = !loading, onClick = onPhone, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.identity_phone_sign_in))
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp)) }
        TextButton(onClick = onBack) { Text(stringResource(R.string.identity_back)) }
    }
}

@Composable
fun PhoneAuthenticationScreen(
    authActions: PhoneAuthenticationActions,
    linkToCurrentUser: Boolean,
    reauthenticate: Boolean = false,
    initialPhoneNumber: String = "",
    onComplete: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    var phone by remember(initialPhoneNumber) { mutableStateOf(initialPhoneNumber) }
    var otp by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var resendAt by remember { mutableLongStateOf(0L) }
    var remainingSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(resendAt) {
        while (System.currentTimeMillis() < resendAt) {
            remainingSeconds = ((resendAt - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(1)
            delay(1_000L)
        }
        remainingSeconds = 0
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            stringResource(if (verificationId == null) R.string.identity_phone_title else R.string.identity_otp_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.identity_phone_help))
        Spacer(Modifier.height(16.dp))
        if (verificationId == null) {
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.take(24) },
                label = { Text(stringResource(R.string.identity_phone_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            OutlinedTextField(
                value = otp,
                onValueChange = { otp = it.filter(Char::isDigit).take(6) },
                label = { Text(stringResource(R.string.identity_otp_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (remainingSeconds > 0) {
                Text(stringResource(R.string.identity_resend_wait, remainingSeconds), modifier = Modifier.padding(top = 8.dp))
            } else {
                TextButton(
                    enabled = !loading,
                    onClick = {
                        scope.launch {
                            loading = true
                            error = null
                            try {
                                val result = authActions.requestPhoneCode(
                                    activity ?: error("Phone verification is unavailable in this screen."),
                                    phone,
                                    verificationId,
                                    reauthenticate,
                                )
                                if (result is PhoneVerificationStart.CodeSent) verificationId = result.verificationId
                                if (result is PhoneVerificationStart.AutomaticallyVerified) onComplete()
                                resendAt = System.currentTimeMillis() + 30_000L
                            } catch (exception: Throwable) {
                                error = userMessage(exception)
                            } finally {
                                loading = false
                            }
                        }
                    },
                ) { Text(stringResource(R.string.identity_resend_code)) }
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
        Spacer(Modifier.height(16.dp))
        Button(
            enabled = !loading && (verificationId == null || otp.length == 6),
            onClick = {
                scope.launch {
                    loading = true
                    error = null
                    try {
                        if (verificationId == null) {
                            val normalized = PhilippinePhoneNumber.normalize(phone)
                                ?: error("Enter a valid Philippine mobile number.")
                            when (val result = authActions.requestPhoneCode(
                                activity ?: error("Phone verification is unavailable in this screen."),
                                normalized,
                                reauthenticate = reauthenticate,
                            )) {
                                is PhoneVerificationStart.CodeSent -> {
                                    phone = normalized
                                    verificationId = result.verificationId
                                    resendAt = System.currentTimeMillis() + 30_000L
                                }
                                PhoneVerificationStart.AutomaticallyVerified -> onComplete()
                            }
                        } else {
                            authActions.verifyPhoneCode(verificationId!!, otp, linkToCurrentUser, reauthenticate)
                            onComplete()
                        }
                    } catch (exception: Throwable) {
                        error = userMessage(exception)
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (loading) CircularProgressIndicator()
            else Text(stringResource(if (verificationId == null) R.string.identity_send_code else R.string.identity_verify_code))
        }
        TextButton(onClick = onBack) { Text(stringResource(R.string.identity_back)) }
    }
}

@Composable
fun ProfileCompletionScreen(
    viewModel: IdentityViewModel,
    initialName: String,
    initialLanguage: String,
    onComplete: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var name by remember(initialName) { mutableStateOf(initialName) }
    var language by remember(initialLanguage) { mutableStateOf(if (initialLanguage == "fil") "fil" else "en") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(R.string.identity_profile_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(100) },
            label = { Text(stringResource(R.string.identity_display_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.identity_language), style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = language == "en", onClick = { language = "en" })
            Text(stringResource(R.string.identity_english))
            RadioButton(selected = language == "fil", onClick = { language = "fil" })
            Text(stringResource(R.string.identity_filipino))
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            enabled = !loading && name.trim().isNotEmpty(),
            onClick = {
                scope.launch {
                    loading = true
                    error = null
                    try {
                        viewModel.completeProfile(name.trim(), language)
                        onComplete()
                    } catch (exception: Throwable) {
                        error = userMessage(exception)
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (loading) CircularProgressIndicator() else Text(stringResource(R.string.identity_save_profile))
        }
    }
}

@Composable
fun PolicyConsentScreen(
    policies: PolicyDocuments,
    viewModel: IdentityViewModel,
    onComplete: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var termsAccepted by remember { mutableStateOf(false) }
    var privacyAccepted by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
    ) {
        Text(stringResource(R.string.identity_consent_title), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.identity_consent_draft), color = MaterialTheme.colorScheme.tertiary)
        Spacer(Modifier.height(8.dp))
        Text("${policies.termsTitle} (${policies.termsVersion})", style = MaterialTheme.typography.titleMedium)
        Text(policies.termsText, modifier = Modifier.padding(vertical = 8.dp))
        HorizontalDivider()
        Text("${policies.privacyTitle} (${policies.privacyVersion})", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        Text(policies.privacyText, modifier = Modifier.padding(vertical = 8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Checkbox(checked = termsAccepted, onCheckedChange = { termsAccepted = it })
            Text(stringResource(R.string.identity_consent_terms))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Checkbox(checked = privacyAccepted, onCheckedChange = { privacyAccepted = it })
            Text(stringResource(R.string.identity_consent_privacy))
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            enabled = termsAccepted && privacyAccepted && !loading,
            onClick = {
                scope.launch {
                    loading = true
                    error = null
                    try {
                        viewModel.acceptPolicies(policies.termsVersion, policies.privacyVersion)
                        onComplete()
                    } catch (exception: Throwable) {
                        error = userMessage(exception)
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (loading) CircularProgressIndicator() else Text(stringResource(R.string.identity_consent_accept))
        }
    }
}

@Composable
fun AccountSettingsScreen(
    session: IdentitySession,
    viewModel: IdentityViewModel,
    onChangePhoto: () -> Unit,
    onLinkPhone: () -> Unit,
    onBack: () -> Unit,
    webClientId: String = "",
    photoProgress: Int? = null,
    photoError: String? = null,
) {
    val profile = session.profile ?: return
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    var bookingUpdates by remember(profile.uid) { mutableStateOf(profile.notificationPreferences.bookingUpdates) }
    var partnerUpdates by remember(profile.uid) { mutableStateOf(profile.notificationPreferences.partnerUpdates) }
    var productNews by remember(profile.uid) { mutableStateOf(profile.notificationPreferences.productNews) }
    var message by remember { mutableStateOf<String?>(null) }
    val deletionSuccessMessage = stringResource(R.string.identity_delete_success)
    var error by remember { mutableStateOf<String?>(null) }
    var showSignOut by remember { mutableStateOf(false) }
    var showDeletion by remember { mutableStateOf(false) }
    var reauthenticationRequired by remember { mutableStateOf(false) }
    var reauthenticateByPhone by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    if (reauthenticateByPhone) {
        PhoneAuthenticationScreen(
            authActions = viewModel,
            linkToCurrentUser = false,
            reauthenticate = true,
            initialPhoneNumber = session.user?.phoneNumber ?: profile.phoneNumber.orEmpty(),
            onComplete = {
                reauthenticateByPhone = false
                scope.launch {
                    busy = true
                    error = null
                    try {
                        viewModel.requestAccountDeletion()
                        message = deletionSuccessMessage
                        reauthenticationRequired = false
                        reauthenticateByPhone = false
                    } catch (exception: Throwable) {
                        if (exception is CancellationException) throw exception
                        error = userMessage(exception)
                    } finally {
                        busy = false
                    }
                }
            },
            onBack = { reauthenticateByPhone = false },
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
    ) {
        Text(stringResource(R.string.identity_account_profile), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        Text(profile.displayName, style = MaterialTheme.typography.titleLarge)
        OutlinedButton(onClick = onChangePhoto, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.identity_profile_photo))
        }
        if (photoProgress != null) {
            androidx.compose.material3.LinearProgressIndicator(
                progress = { photoProgress / 100f },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(stringResource(R.string.identity_uploading, photoProgress))
        }
        photoError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        profile.email?.let { Text(it) }
        profile.phoneNumber?.let { Text(it) }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.identity_notifications), style = MaterialTheme.typography.titleMedium)
        PreferenceRow(stringResource(R.string.identity_booking_updates), bookingUpdates) {
            bookingUpdates = it
            savePreferences(scope, viewModel, bookingUpdates, partnerUpdates, productNews, onError = { error = it })
        }
        PreferenceRow(stringResource(R.string.identity_partner_updates), partnerUpdates) {
            partnerUpdates = it
            savePreferences(scope, viewModel, bookingUpdates, partnerUpdates, productNews, onError = { error = it })
        }
        PreferenceRow(stringResource(R.string.identity_product_news), productNews) {
            productNews = it
            savePreferences(scope, viewModel, bookingUpdates, partnerUpdates, productNews, onError = { error = it })
        }
        if (profile.phoneNumber == null) {
            OutlinedButton(onClick = onLinkPhone, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.identity_link_phone)) }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        if (reauthenticationRequired) {
            Card(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.identity_reauth_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.identity_reauth_body))
                    if (webClientId.isNotBlank()) {
                        OutlinedButton(enabled = !busy, onClick = {
                            scope.launch {
                                busy = true
                                error = null
                                try {
                                    viewModel.reauthenticateWithGoogle(
                                        activity ?: error("Google verification is unavailable in this screen."),
                                        webClientId,
                                    )
                                    viewModel.requestAccountDeletion()
                                    message = deletionSuccessMessage
                                    reauthenticationRequired = false
                                } catch (exception: Throwable) {
                                    if (exception is CancellationException) throw exception
                                    error = userMessage(exception)
                                } finally {
                                    busy = false
                                }
                            }
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.identity_reauth_google))
                        }
                    }
                    if (!session.user?.phoneNumber.isNullOrBlank() || !profile.phoneNumber.isNullOrBlank()) {
                        OutlinedButton(enabled = !busy, onClick = { reauthenticateByPhone = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.identity_reauth_phone))
                        }
                    }
                }
            }
        }
        TextButton(onClick = { showDeletion = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.identity_delete_request))
        }
        OutlinedButton(onClick = { showSignOut = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.identity_sign_out))
        }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.identity_back)) }
    }

    if (showSignOut) {
        AlertDialog(
            onDismissRequest = { showSignOut = false },
            title = { Text(stringResource(R.string.identity_sign_out)) },
            text = { Text(stringResource(R.string.identity_sign_out_confirm)) },
            confirmButton = { TextButton(onClick = { showSignOut = false; viewModel.signOut() }) { Text(stringResource(R.string.identity_sign_out)) } },
            dismissButton = { TextButton(onClick = { showSignOut = false }) { Text(stringResource(R.string.identity_cancel)) } },
        )
    }
    if (showDeletion) {
        AlertDialog(
            onDismissRequest = { if (!busy) showDeletion = false },
            title = { Text(stringResource(R.string.identity_delete_request)) },
            text = { Text(stringResource(R.string.identity_delete_description)) },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    scope.launch {
                        busy = true
                        error = null
                        try {
                            viewModel.requestAccountDeletion()
                            message = deletionSuccessMessage
                            showDeletion = false
                        } catch (exception: Throwable) {
                            if (exception is CancellationException) throw exception
                            if (
                                exception is IdentityOperationException &&
                                exception.identityError.code == IdentityErrorCode.RECENT_LOGIN_REQUIRED
                            ) {
                                reauthenticationRequired = true
                                showDeletion = false
                            }
                            error = userMessage(exception)
                        } finally {
                            busy = false
                        }
                    }
                }) { Text(stringResource(R.string.identity_delete_confirm)) }
            },
            dismissButton = { TextButton(enabled = !busy, onClick = { showDeletion = false }) { Text(stringResource(R.string.identity_cancel)) } },
        )
    }
}

@Composable
private fun PreferenceRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

private fun savePreferences(
    scope: kotlinx.coroutines.CoroutineScope,
    viewModel: IdentityViewModel,
    bookingUpdates: Boolean,
    partnerUpdates: Boolean,
    productNews: Boolean,
    onError: (String) -> Unit,
) {
    scope.launch {
        try {
            viewModel.updateNotifications(NotificationPreferences(bookingUpdates, partnerUpdates, productNews))
        } catch (exception: Throwable) {
            onError(userMessage(exception))
        }
    }
}

@Composable
fun AccountTypeSelection(
    onIndependentDriver: () -> Unit,
    onFleetOperator: () -> Unit,
    onAssignedDriver: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(R.string.identity_account_type_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onIndependentDriver, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.identity_independent_driver)) }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onFleetOperator, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.identity_fleet_operator)) }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onAssignedDriver, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.identity_assigned_driver)) }
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.identity_assigned_driver_help))
    }
}

@Composable
fun VerificationStatusScreen(
    session: IdentitySession,
    onStartApplication: () -> Unit,
    onEditApplication: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val status = session.latestVerification?.status
    val message = when (status?.name) {
        "SUBMITTED", "UNDER_REVIEW" -> stringResource(R.string.identity_verification_pending)
        "APPROVED" -> stringResource(R.string.identity_verification_approved)
        "REJECTED" -> stringResource(R.string.identity_verification_rejected)
        "ADDITIONAL_INFORMATION_REQUIRED" -> stringResource(R.string.identity_additional_information)
        else -> stringResource(R.string.identity_verification_required)
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(R.string.identity_onboarding_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        Text(message, style = MaterialTheme.typography.titleMedium)
        session.latestVerification?.decisionReason?.let {
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.identity_rejection_reason), style = MaterialTheme.typography.titleSmall)
            Text(it)
        }
        session.latestVerification?.additionalInformation?.let {
            Spacer(Modifier.height(8.dp))
            if (status?.name != "ADDITIONAL_INFORMATION_REQUIRED") {
                Text(stringResource(R.string.identity_additional_information), style = MaterialTheme.typography.titleSmall)
            }
            Text(it)
        }
        Spacer(Modifier.height(20.dp))
        when (status?.name) {
            "APPROVED" -> Text(stringResource(R.string.identity_partner_approved_later_phase))
            "SUBMITTED", "UNDER_REVIEW", "SUSPENDED" -> Unit
            "DRAFT" -> Button(onClick = onEditApplication, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.identity_continue)) }
            "REJECTED", "EXPIRED", "ADDITIONAL_INFORMATION_REQUIRED" -> Button(onClick = onEditApplication, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.identity_start_resubmission)) }
            else -> Button(onClick = onStartApplication, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.identity_continue)) }
        }
        TextButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.identity_settings)) }
    }
}

@Composable
fun AccountDeletionSuccess(message: String = stringResource(R.string.identity_delete_success)) {
    Card(Modifier.fillMaxWidth().padding(8.dp)) { Text(message, Modifier.padding(16.dp)) }
}

private fun userMessage(error: Throwable): String {
    if (error is CancellationException) throw error
    return when (error) {
        is IdentityOperationException -> error.identityError.message
        else -> error.message?.takeIf { it.length < 180 } ?: "Please check your connection and try again."
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
