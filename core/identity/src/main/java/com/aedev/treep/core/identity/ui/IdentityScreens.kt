package com.aedev.treep.core.identity.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.SystemClock
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.R as DesignSystemR
import com.aedev.treep.core.designsystem.TreepAvatar
import com.aedev.treep.core.designsystem.TreepBorders
import com.aedev.treep.core.designsystem.TreepBottomSheet
import com.aedev.treep.core.designsystem.TreepButton
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepDialog
import com.aedev.treep.core.designsystem.TreepDimensions
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepErrorState
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepGoogleButton
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepInlineBanner
import com.aedev.treep.core.designsystem.TreepListItem
import com.aedev.treep.core.designsystem.TreepLoadingIndicator
import com.aedev.treep.core.designsystem.TreepOtpField
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepPhoneNumberField
import com.aedev.treep.core.designsystem.TreepProgressIndicator
import com.aedev.treep.core.designsystem.TreepRadii
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSectionHeader
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepStatusBadge
import com.aedev.treep.core.designsystem.TreepStatusTone
import com.aedev.treep.core.designsystem.TreepTextAction
import com.aedev.treep.core.designsystem.TreepTextField
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.designsystem.TreepUploadProgressBar
import com.aedev.treep.core.designsystem.TreepVerificationStatusCard
import com.aedev.treep.core.designsystem.withTabularNumerals
import com.aedev.treep.core.identity.R
import com.aedev.treep.core.identity.auth.IdentityOperationException
import com.aedev.treep.core.identity.domain.repository.PhoneVerificationStart
import com.aedev.treep.core.identity.model.IdentityError
import com.aedev.treep.core.identity.model.IdentityErrorCode
import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.model.NotificationPreferences
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.model.PhilippinePhoneNumber
import com.aedev.treep.core.identity.model.PolicyDocuments
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun IdentityLoadingScreen(
    message: String = stringResource(R.string.identity_loading),
    isPartner: Boolean = false,
) {
    TreepLoadingIndicator(
        message = message,
        logoDescription = stringResource(R.string.identity_brand_logo_description),
        roleBadge = if (isPartner) stringResource(R.string.identity_role_partner) else null,
    )
}

@Composable
fun IdentityErrorScreen(
    message: String,
    onRetry: () -> Unit,
    onSignOut: (() -> Unit)? = null,
    isPartner: Boolean = false,
) {
    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                showBrandLockup = true,
                brandLogoDescription = stringResource(R.string.identity_brand_logo_description),
                roleBadge = if (isPartner) stringResource(R.string.identity_role_partner) else null,
            )
        },
    ) {
        TreepErrorState(
            title = stringResource(R.string.identity_error_title),
            message = message,
            primaryActionText = stringResource(R.string.identity_retry),
            onPrimaryAction = onRetry,
            secondaryActionText = onSignOut?.let { stringResource(R.string.identity_sign_out) },
            onSecondaryAction = onSignOut,
        )
    }
}

@Composable
fun IdentitySuspendedScreen(
    onSignOut: () -> Unit,
    isPartner: Boolean = false,
) {
    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                showBrandLockup = true,
                brandLogoDescription = stringResource(R.string.identity_brand_logo_description),
                roleBadge = if (isPartner) stringResource(R.string.identity_role_partner) else null,
            )
        },
    ) {
        TreepErrorState(
            title = stringResource(R.string.identity_suspended_title),
            message = stringResource(R.string.identity_suspended_body),
            secondaryActionText = stringResource(R.string.identity_sign_out),
            onSecondaryAction = onSignOut,
            icon = TreepIcons.ShieldAlert,
        )
    }
}

@Composable
fun IdentityWelcomeScreen(
    isPartner: Boolean,
    onBrowsePublic: () -> Unit,
    onSignIn: () -> Unit,
) {
    val extended = TreepExtendedTheme.colors
    val partnerBadge = if (isPartner) stringResource(R.string.identity_role_partner) else null

    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                showBrandLockup = true,
                brandLogoDescription = stringResource(R.string.identity_brand_logo_description),
                roleBadge = partnerBadge,
                actions = {
                    TreepStatusBadge(
                        label = stringResource(R.string.identity_status_in_development),
                        tone = TreepStatusTone.Gold,
                        icon = TreepIcons.Clock,
                    )
                },
            )
        },
        bottomBar = {
            Surface(
                color = extended.cardSurface,
                shadowElevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                ) {
                    TreepDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = TreepSpacing.screenHorizontal, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TreepButton(
                            text = stringResource(R.string.identity_sign_in),
                            onClick = onSignIn,
                            trailingIcon = TreepIcons.ArrowForward,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (!isPartner) {
                            TreepOutlinedButton(
                                text = stringResource(R.string.identity_browse_public),
                                onClick = onBrowsePublic,
                                leadingIcon = TreepIcons.Compass,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    color = if (extended.isDark) Color.White else extended.cardSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(TreepBorders.thin, extended.border),
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(DesignSystemR.drawable.treep_logo),
                            contentDescription = stringResource(R.string.identity_brand_logo_description),
                            modifier = Modifier.size(42.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(extended.roadGold),
                        )
                        Text(
                            text = stringResource(
                                if (isPartner) R.string.identity_eyebrow_partner else R.string.identity_eyebrow_passenger,
                            ).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.brandBlue,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.identity_welcome_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = extended.ink,
                    )
                }
            }

            Text(
                text = stringResource(if (isPartner) R.string.identity_welcome_partner else R.string.identity_welcome_passenger),
                style = MaterialTheme.typography.bodyLarge,
                color = extended.muted,
            )

            TreepCard {
                if (isPartner) {
                    TreepListItem(
                        title = stringResource(R.string.identity_welcome_highlight_partner_free_title),
                        subtitle = stringResource(R.string.identity_welcome_highlight_partner_free_body),
                        leadingIcon = TreepIcons.Briefcase,
                        iconTone = TreepStatusTone.Gold,
                    )
                    TreepDivider(Modifier.padding(vertical = 4.dp))
                    TreepListItem(
                        title = stringResource(R.string.identity_welcome_highlight_partner_verify_title),
                        subtitle = stringResource(R.string.identity_welcome_highlight_partner_verify_body),
                        leadingIcon = TreepIcons.ShieldCheck,
                        iconTone = TreepStatusTone.Info,
                    )
                } else {
                    TreepListItem(
                        title = stringResource(R.string.identity_welcome_highlight_routes_title),
                        subtitle = stringResource(R.string.identity_welcome_highlight_routes_body),
                        leadingIcon = TreepIcons.MapPin,
                        iconTone = TreepStatusTone.Info,
                        trailing = {
                            TreepStatusBadge(
                                label = stringResource(R.string.identity_status_planned),
                                tone = TreepStatusTone.Gold,
                            )
                        },
                    )
                    TreepDivider(Modifier.padding(vertical = 4.dp))
                    TreepListItem(
                        title = stringResource(R.string.identity_welcome_highlight_fees_title),
                        subtitle = stringResource(R.string.identity_welcome_highlight_fees_body),
                        leadingIcon = TreepIcons.Ticket,
                        iconTone = TreepStatusTone.Gold,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(extended.roadGold),
                )
                Text(
                    text = stringResource(R.string.identity_prelaunch_footer),
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.muted,
                )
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
    isPartner: Boolean = false,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val extended = TreepExtendedTheme.colors
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                showBrandLockup = true,
                brandLogoDescription = stringResource(R.string.identity_brand_logo_description),
                roleBadge = if (isPartner) stringResource(R.string.identity_role_partner) else null,
                onBack = onBack,
                backContentDescription = stringResource(R.string.identity_back),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            TreepSectionHeader(
                eyebrow = stringResource(R.string.identity_eyebrow_auth),
                title = stringResource(R.string.identity_sign_in),
                subtitle = stringResource(
                    if (isPartner) R.string.identity_auth_partner_subtitle else R.string.identity_auth_passenger_subtitle,
                ),
            )

            TreepCard {
                TreepGoogleButton(
                    text = stringResource(R.string.identity_google_sign_in),
                    enabled = !loading,
                    loading = loading,
                    onClick = {
                        scope.launch {
                            loading = true
                            error = null
                            try {
                                viewModel.signInWithGoogle(
                                    activity ?: error("Sign-in is unavailable in this screen."),
                                    webClientId,
                                )
                                onComplete()
                            } catch (exception: Throwable) {
                                error = identityUserMessage(context, exception)
                            } finally {
                                loading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(modifier = Modifier.weight(1f)) { TreepDivider() }
                    Text(
                        text = stringResource(R.string.identity_or_divider),
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.muted,
                    )
                    Box(modifier = Modifier.weight(1f)) { TreepDivider() }
                }

                TreepOutlinedButton(
                    text = stringResource(R.string.identity_phone_sign_in),
                    enabled = !loading,
                    leadingIcon = TreepIcons.Phone,
                    onClick = onPhone,
                    modifier = Modifier.fillMaxWidth(),
                )

                error?.let { err ->
                    Spacer(Modifier.height(14.dp))
                    TreepInlineBanner(
                        message = err,
                        tone = TreepStatusTone.Danger,
                    )
                }
            }

            TreepInlineBanner(
                message = stringResource(R.string.identity_auth_security_note),
                tone = TreepStatusTone.Neutral,
                icon = TreepIcons.Lock,
            )

            TreepTextAction(
                text = stringResource(R.string.identity_back),
                leadingIcon = TreepIcons.ArrowBack,
                onClick = onBack,
            )
        }
    }
}

@Composable
fun PhoneAuthenticationScreen(
    authActions: PhoneAuthenticationActions,
    linkToCurrentUser: Boolean,
    reauthenticate: Boolean = false,
    initialPhoneNumber: String = "",
    isPartnerGate: Boolean = false,
    onComplete: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    var phone by remember(initialPhoneNumber) { mutableStateOf(initialPhoneNumber) }
    var otp by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var resendAt by rememberSaveable { mutableLongStateOf(0L) }
    var remainingSeconds by remember { mutableIntStateOf(0) }
    var requestingCode by remember { mutableStateOf(false) }
    var requestJob by remember { mutableStateOf<Job?>(null) }
    var needsNewCode by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (needsNewCode && verificationId == null && !loading) {
            error = resources.getString(R.string.identity_error_verification_expired)
            needsNewCode = false
        }
    }

    LaunchedEffect(resendAt) {
        while (SystemClock.elapsedRealtime() < resendAt) {
            val milliseconds = (resendAt - SystemClock.elapsedRealtime()).coerceAtLeast(0)
            remainingSeconds = ((milliseconds + 999L) / 1_000L).toInt()
            delay(1_000L.milliseconds)
        }
        remainingSeconds = 0
    }

    fun showPhoneError(failure: Exception, requestingCode: Boolean) {
        val code = (failure as? IdentityOperationException)?.identityError?.code
        if (code == IdentityErrorCode.VERIFICATION_EXPIRED) {
            verificationId = null
            otp = ""
        }
        error = if (requestingCode && code == IdentityErrorCode.UNKNOWN) {
            resources.getString(R.string.identity_error_phone_verification)
        } else {
            identityUserMessage(context, failure, R.string.identity_error_phone_verification)
        }
    }

    fun requestCode(resendId: String? = null) {
        if (loading || SystemClock.elapsedRealtime() < resendAt) return
        val normalized = PhilippinePhoneNumber.normalize(phone)
        if (normalized == null) {
            error = resources.getString(R.string.identity_error_invalid_phone)
            return
        }
        loading = true
        requestingCode = true
        needsNewCode = true
        error = null
        requestJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                when (
                    val result = authActions.requestPhoneCode(
                        activity ?: error("Phone verification requires an Activity."),
                        normalized,
                        resendId,
                        linkToCurrentUser,
                        reauthenticate,
                    )
                ) {
                    is PhoneVerificationStart.CodeSent -> {
                        phone = normalized
                        otp = ""
                        verificationId = result.verificationId
                        remainingSeconds = 30
                        resendAt = SystemClock.elapsedRealtime() + 30_000L
                    }
                    PhoneVerificationStart.AutomaticallyVerified -> onComplete()
                }
            } catch (exception: Exception) {
                showPhoneError(exception, requestingCode = true)
            } finally {
                if (currentCoroutineContext().isActive) needsNewCode = verificationId != null
                requestingCode = false
                loading = false
            }
        }
    }

    fun submitPrimaryAction() {
        if (loading) return
        val id = verificationId
        if (id == null) {
            requestCode()
            return
        }
        if (otp.length != 6) return
        loading = true
        error = null
        scope.launch {
            try {
                authActions.verifyPhoneCode(id, otp, linkToCurrentUser, reauthenticate)
                onComplete()
            } catch (exception: Exception) {
                showPhoneError(exception, requestingCode = false)
                needsNewCode = verificationId != null
            } finally {
                loading = false
            }
        }
    }

    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                showBrandLockup = true,
                brandLogoDescription = stringResource(R.string.identity_brand_logo_description),
                roleBadge = if (isPartnerGate) stringResource(R.string.identity_role_partner) else null,
                onBack = onBack,
                backContentDescription = stringResource(R.string.identity_back),
            )
        },
        bottomBar = {
            Surface(color = TreepExtendedTheme.colors.cardSurface, shadowElevation = 0.dp) {
                Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                    TreepDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = TreepSpacing.screenHorizontal, vertical = 12.dp),
                    ) {
                        TreepButton(
                            text = stringResource(
                                if (verificationId == null) R.string.identity_send_code else R.string.identity_verify_code,
                            ),
                            enabled = !loading && if (verificationId == null) remainingSeconds == 0 else otp.length == 6,
                            loading = loading,
                            trailingIcon = TreepIcons.ArrowForward,
                            onClick = { submitPrimaryAction() },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TreepSectionHeader(
                eyebrow = stringResource(
                    if (verificationId == null) R.string.identity_eyebrow_phone else R.string.identity_eyebrow_otp,
                ),
                title = stringResource(
                    if (verificationId == null) R.string.identity_phone_title else R.string.identity_otp_title,
                ),
                subtitle = if (verificationId == null) {
                    stringResource(R.string.identity_phone_help)
                } else {
                    stringResource(R.string.identity_otp_sent_to, phone)
                },
            )

            if (isPartnerGate && verificationId == null) {
                TreepInlineBanner(
                    message = stringResource(R.string.identity_phone_partner_required_note),
                    tone = TreepStatusTone.Info,
                    icon = TreepIcons.ShieldCheck,
                )
            }

            if (verificationId == null && remainingSeconds > 0) {
                Text(pluralStringResource(R.plurals.identity_resend_wait, remainingSeconds, remainingSeconds))
            }

            if (requestingCode) {
                TreepInlineBanner(
                    message = stringResource(R.string.identity_verifying_device),
                    tone = TreepStatusTone.Info,
                    icon = TreepIcons.ShieldCheck,
                )
                TreepTextAction(
                    text = stringResource(R.string.identity_cancel_device_verification),
                    onClick = {
                        requestJob?.cancel()
                        needsNewCode = verificationId != null
                        error = resources.getString(R.string.identity_error_user_cancelled)
                    },
                )
            }

            TreepCard {
                if (verificationId == null) {
                    TreepPhoneNumberField(
                        value = phone,
                        onValueChange = {
                            phone = it.take(24)
                            if (error != null) error = null
                        },
                        label = stringResource(R.string.identity_phone_label),
                        supportingText = stringResource(R.string.identity_phone_format_hint),
                        errorMessage = error,
                        enabled = !loading,
                        onImeAction = { submitPrimaryAction() },
                    )
                } else {
                    TreepOtpField(
                        value = otp,
                        onValueChange = {
                            otp = it.filter(Char::isDigit).take(6)
                            if (error != null) error = null
                        },
                        label = stringResource(R.string.identity_otp_label),
                        errorMessage = error,
                        enabled = !loading,
                        onImeAction = {
                            if (otp.length == 6) submitPrimaryAction()
                        },
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (remainingSeconds > 0) {
                            Text(
                                text = pluralStringResource(R.plurals.identity_resend_wait, remainingSeconds, remainingSeconds),
                                style = MaterialTheme.typography.bodySmall.withTabularNumerals(),
                                color = TreepExtendedTheme.colors.muted,
                            )
                        } else {
                            TreepTextAction(
                                text = stringResource(R.string.identity_resend_code),
                                enabled = !loading,
                                leadingIcon = TreepIcons.Refresh,
                                onClick = { requestCode(verificationId) },
                            )
                        }
                        TreepTextAction(
                            text = stringResource(R.string.identity_change_phone_number),
                            enabled = !loading,
                            onClick = {
                                verificationId = null
                                otp = ""
                                needsNewCode = false
                                error = null
                            },
                        )
                    }
                }
            }

            TreepTextAction(
                text = stringResource(R.string.identity_back),
                leadingIcon = TreepIcons.ArrowBack,
                onClick = onBack,
            )
        }
    }
}

@Composable
fun ProfileCompletionScreen(
    viewModel: IdentityViewModel,
    initialName: String,
    initialLanguage: String,
    onComplete: () -> Unit,
    isPartner: Boolean = false,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extended = TreepExtendedTheme.colors
    var name by remember(initialName) { mutableStateOf(initialName) }
    var language by remember(initialLanguage) { mutableStateOf(if (initialLanguage == "fil") "fil" else "en") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                showBrandLockup = true,
                brandLogoDescription = stringResource(R.string.identity_brand_logo_description),
                roleBadge = if (isPartner) stringResource(R.string.identity_role_partner) else null,
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            TreepProgressIndicator(
                currentStep = 1,
                totalSteps = 2,
                stepLabel = stringResource(R.string.identity_step_count, 1, 2),
                stepTitle = stringResource(R.string.identity_eyebrow_profile),
            )

            TreepSectionHeader(
                eyebrow = stringResource(R.string.identity_eyebrow_profile),
                title = stringResource(R.string.identity_profile_title),
                subtitle = stringResource(R.string.identity_profile_subtitle),
            )

            TreepCard {
                TreepTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(100)
                        if (error != null) error = null
                    },
                    label = stringResource(R.string.identity_display_name),
                    leadingIcon = TreepIcons.User,
                    singleLine = true,
                    enabled = !loading,
                )

                Spacer(Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.identity_language),
                    style = MaterialTheme.typography.titleSmall,
                    color = extended.ink,
                )
                Spacer(Modifier.height(8.dp))
                LanguageOptionRow(
                    title = stringResource(R.string.identity_english),
                    subtitle = stringResource(R.string.identity_language_english_desc),
                    selected = language == "en",
                    onSelect = { language = "en" },
                )
                Spacer(Modifier.height(8.dp))
                LanguageOptionRow(
                    title = stringResource(R.string.identity_filipino),
                    subtitle = stringResource(R.string.identity_language_filipino_desc),
                    selected = language == "fil",
                    onSelect = { language = "fil" },
                )

                error?.let {
                    Spacer(Modifier.height(14.dp))
                    TreepInlineBanner(message = it, tone = TreepStatusTone.Danger)
                }

                Spacer(Modifier.height(18.dp))
                TreepButton(
                    text = stringResource(R.string.identity_save_profile),
                    enabled = !loading && name.trim().isNotEmpty(),
                    loading = loading,
                    trailingIcon = TreepIcons.ArrowForward,
                    onClick = {
                        scope.launch {
                            loading = true
                            error = null
                            try {
                                viewModel.completeProfile(name.trim(), language)
                                onComplete()
                            } catch (exception: Throwable) {
                                error = identityUserMessage(context, exception)
                            } finally {
                                loading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun LanguageOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val extended = TreepExtendedTheme.colors
    val borderColor = if (selected) extended.brandBlue else extended.border
    val bgColor = if (selected) extended.blueTone.container else extended.cardSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = TreepDimensions.minTouchTarget)
            .clip(RoundedCornerShape(TreepRadii.input))
            .background(bgColor)
            .border(
                width = if (selected) TreepBorders.focused else TreepBorders.thin,
                color = borderColor,
                shape = RoundedCornerShape(TreepRadii.input),
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onSelect,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = extended.ink)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = extended.muted)
        }
    }
}

@Composable
fun PolicyConsentScreen(
    policies: PolicyDocuments,
    viewModel: IdentityViewModel,
    isPartner: Boolean = false,
    onComplete: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extended = TreepExtendedTheme.colors
    var termsAccepted by remember { mutableStateOf(false) }
    var privacyAccepted by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                showBrandLockup = true,
                brandLogoDescription = stringResource(R.string.identity_brand_logo_description),
                roleBadge = if (isPartner) stringResource(R.string.identity_role_partner) else null,
            )
        },
        bottomBar = {
            Surface(color = extended.cardSurface, shadowElevation = 0.dp) {
                Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                    TreepDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = TreepSpacing.screenHorizontal, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        error?.let {
                            TreepInlineBanner(message = it, tone = TreepStatusTone.Danger)
                        }
                        TreepButton(
                            text = stringResource(R.string.identity_consent_accept),
                            enabled = termsAccepted && privacyAccepted && !loading,
                            loading = loading,
                            trailingIcon = TreepIcons.Check,
                            onClick = {
                                scope.launch {
                                    loading = true
                                    error = null
                                    try {
                                        viewModel.acceptPolicies(policies.termsVersion, policies.privacyVersion)
                                        onComplete()
                                    } catch (exception: Throwable) {
                                        error = identityUserMessage(context, exception)
                                    } finally {
                                        loading = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TreepProgressIndicator(
                currentStep = 2,
                totalSteps = 2,
                stepLabel = stringResource(R.string.identity_step_count, 2, 2),
                stepTitle = stringResource(R.string.identity_eyebrow_consent),
            )

            TreepSectionHeader(
                eyebrow = stringResource(R.string.identity_eyebrow_consent),
                title = stringResource(R.string.identity_consent_title),
                subtitle = stringResource(R.string.identity_terms_summary),
            )

            TreepInlineBanner(
                message = stringResource(R.string.identity_consent_draft),
                tone = TreepStatusTone.Gold,
                icon = TreepIcons.AlertCircle,
            )

            TreepCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = policies.termsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = extended.ink,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    TreepStatusBadge(label = policies.termsVersion, tone = TreepStatusTone.Neutral, icon = TreepIcons.FileText)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = policies.termsText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extended.muted,
                )
            }

            TreepCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = policies.privacyTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = extended.ink,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    TreepStatusBadge(label = policies.privacyVersion, tone = TreepStatusTone.Neutral, icon = TreepIcons.ShieldCheck)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = policies.privacyText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extended.muted,
                )
            }

            ConsentCheckboxCard(
                label = stringResource(R.string.identity_consent_terms),
                checked = termsAccepted,
                onCheckedChange = { termsAccepted = it },
            )
            ConsentCheckboxCard(
                label = stringResource(R.string.identity_consent_privacy),
                checked = privacyAccepted,
                onCheckedChange = { privacyAccepted = it },
            )
        }
    }
}

@Composable
internal fun ConsentCheckboxCard(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val extended = TreepExtendedTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = TreepDimensions.minTouchTarget)
            .clip(RoundedCornerShape(TreepRadii.input))
            .background(if (checked) extended.blueTone.container else extended.cardSurface)
            .border(
                width = if (checked) TreepBorders.focused else TreepBorders.thin,
                color = if (checked) extended.brandBlue else extended.border,
                shape = RoundedCornerShape(TreepRadii.input),
            )
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = extended.ink,
            modifier = Modifier.weight(1f),
        )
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
    isPartner: Boolean = false,
) {
    val profile = session.profile ?: return
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val extended = TreepExtendedTheme.colors
    var bookingUpdates by remember(profile.uid) { mutableStateOf(profile.notificationPreferences.bookingUpdates) }
    var partnerUpdates by remember(profile.uid) { mutableStateOf(profile.notificationPreferences.partnerUpdates) }
    var productNews by remember(profile.uid) { mutableStateOf(profile.notificationPreferences.productNews) }
    var message by remember { mutableStateOf<String?>(null) }
    val deletionSuccessMessage = stringResource(R.string.identity_delete_success)
    var error by remember { mutableStateOf<String?>(null) }
    var showSignOut by remember { mutableStateOf(false) }
    var showDeletion by remember { mutableStateOf(false) }
    var showNoticesSheet by remember { mutableStateOf(false) }
    var reauthenticationRequired by remember { mutableStateOf(false) }
    var reauthenticateByPhone by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    if (reauthenticateByPhone) {
        PhoneAuthenticationScreen(
            authActions = viewModel,
            linkToCurrentUser = false,
            reauthenticate = true,
            initialPhoneNumber = session.user?.phoneNumber ?: profile.phoneNumber.orEmpty(),
            isPartnerGate = isPartner,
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
                        error = identityUserMessage(context, exception)
                    } finally {
                        busy = false
                    }
                }
            },
            onBack = { reauthenticateByPhone = false },
        )
        return
    }

    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                title = stringResource(R.string.identity_settings),
                subtitle = stringResource(R.string.identity_eyebrow_settings),
                onBack = onBack,
                backContentDescription = stringResource(R.string.identity_back),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            error?.let {
                TreepInlineBanner(message = it, tone = TreepStatusTone.Danger)
            }
            message?.let {
                TreepInlineBanner(message = it, tone = TreepStatusTone.Success, icon = TreepIcons.CheckCircle)
            }

            // Profile Identity Card
            TreepCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    TreepAvatar(
                        displayName = profile.displayName,
                        size = 56.dp,
                        accentGold = isPartner,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = extended.ink,
                        )
                        Spacer(Modifier.height(4.dp))
                        TreepStatusBadge(
                            label = if (profile.preferredLanguage == "fil") {
                                stringResource(R.string.identity_filipino)
                            } else {
                                stringResource(R.string.identity_english)
                            },
                            tone = TreepStatusTone.Neutral,
                            icon = TreepIcons.Globe,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                TreepOutlinedButton(
                    text = stringResource(R.string.identity_profile_photo),
                    leadingIcon = TreepIcons.Camera,
                    onClick = onChangePhoto,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (photoProgress != null) {
                    Spacer(Modifier.height(10.dp))
                    TreepUploadProgressBar(
                        progressPercent = photoProgress,
                        label = stringResource(R.string.identity_uploading, photoProgress),
                    )
                }
                photoError?.let {
                    Spacer(Modifier.height(10.dp))
                    TreepInlineBanner(message = it, tone = TreepStatusTone.Danger)
                }

                Spacer(Modifier.height(14.dp))
                TreepDivider()
                Spacer(Modifier.height(8.dp))

                profile.email?.let { email ->
                    TreepListItem(
                        title = email,
                        subtitle = stringResource(R.string.identity_invite_email),
                        leadingIcon = TreepIcons.Mail,
                        iconTone = TreepStatusTone.Info,
                        trailing = {
                            if (profile.emailVerified) {
                                TreepStatusBadge(
                                    label = stringResource(R.string.identity_status_verified),
                                    tone = TreepStatusTone.Success,
                                )
                            }
                        },
                    )
                }

                val linkedPhone = profile.phoneNumber?.takeIf { it.isNotBlank() }
                if (linkedPhone != null) {
                    TreepListItem(
                        title = linkedPhone,
                        subtitle = stringResource(R.string.identity_phone_label),
                        leadingIcon = TreepIcons.Phone,
                        iconTone = TreepStatusTone.Success,
                        trailing = {
                            TreepStatusBadge(
                                label = stringResource(R.string.identity_status_verified),
                                tone = TreepStatusTone.Success,
                            )
                        },
                    )
                } else {
                    Spacer(Modifier.height(8.dp))
                    TreepOutlinedButton(
                        text = stringResource(R.string.identity_link_phone),
                        leadingIcon = TreepIcons.Phone,
                        onClick = onLinkPhone,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Notification Preferences Card
            TreepCard {
                Text(
                    text = stringResource(R.string.identity_notifications),
                    style = MaterialTheme.typography.titleMedium,
                    color = extended.ink,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.identity_settings_notifications_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.muted,
                )
                Spacer(Modifier.height(10.dp))
                PreferenceRow(
                    label = stringResource(R.string.identity_booking_updates),
                    description = stringResource(R.string.identity_booking_updates_desc),
                    checked = bookingUpdates,
                ) {
                    bookingUpdates = it
                    savePreferences(scope, context, viewModel, bookingUpdates, partnerUpdates, productNews, onError = { error = it })
                }
                TreepDivider()
                PreferenceRow(
                    label = stringResource(R.string.identity_partner_updates),
                    description = stringResource(R.string.identity_partner_updates_desc),
                    checked = partnerUpdates,
                ) {
                    partnerUpdates = it
                    savePreferences(scope, context, viewModel, bookingUpdates, partnerUpdates, productNews, onError = { error = it })
                }
                TreepDivider()
                PreferenceRow(
                    label = stringResource(R.string.identity_product_news),
                    description = stringResource(R.string.identity_product_news_desc),
                    checked = productNews,
                ) {
                    productNews = it
                    savePreferences(scope, context, viewModel, bookingUpdates, partnerUpdates, productNews, onError = { error = it })
                }
            }

            // Active Policy Notices Card
            TreepCard {
                Text(
                    text = stringResource(R.string.identity_settings_policies_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = extended.ink,
                )
                Spacer(Modifier.height(8.dp))
                TreepListItem(
                    title = stringResource(R.string.identity_settings_view_notices),
                    subtitle = stringResource(
                        R.string.identity_settings_accepted_versions,
                        profile.acceptedTermsVersion ?: "—",
                        profile.acceptedPrivacyVersion ?: "—",
                    ),
                    leadingIcon = TreepIcons.ShieldCheck,
                    iconTone = TreepStatusTone.Info,
                    onClick = if (session.policies != null) ({ showNoticesSheet = true }) else null,
                )
            }

            if (reauthenticationRequired) {
                TreepCard(borderColor = extended.warningTone.border) {
                    Text(
                        text = stringResource(R.string.identity_reauth_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = extended.ink,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.identity_reauth_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.muted,
                    )
                    Spacer(Modifier.height(12.dp))
                    if (webClientId.isNotBlank()) {
                        TreepGoogleButton(
                            text = stringResource(R.string.identity_reauth_google),
                            enabled = !busy,
                            loading = busy,
                            onClick = {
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
                                        error = identityUserMessage(context, exception)
                                    } finally {
                                        busy = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (!session.user?.phoneNumber.isNullOrBlank() || !profile.phoneNumber.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        TreepOutlinedButton(
                            text = stringResource(R.string.identity_reauth_phone),
                            enabled = !busy,
                            leadingIcon = TreepIcons.Phone,
                            onClick = { reauthenticateByPhone = true },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Account Actions Card
            TreepCard {
                Text(
                    text = stringResource(R.string.identity_settings_account_actions),
                    style = MaterialTheme.typography.titleMedium,
                    color = extended.ink,
                )
                Spacer(Modifier.height(12.dp))
                TreepOutlinedButton(
                    text = stringResource(R.string.identity_sign_out),
                    leadingIcon = TreepIcons.LogOut,
                    onClick = { showSignOut = true },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                TreepOutlinedButton(
                    text = stringResource(R.string.identity_delete_request),
                    destructive = true,
                    leadingIcon = TreepIcons.Trash,
                    onClick = { showDeletion = true },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            TreepTextAction(
                text = stringResource(R.string.identity_back),
                leadingIcon = TreepIcons.ArrowBack,
                onClick = onBack,
            )
        }
    }

    if (showSignOut) {
        TreepDialog(
            title = stringResource(R.string.identity_sign_out),
            description = stringResource(R.string.identity_sign_out_confirm),
            confirmText = stringResource(R.string.identity_sign_out),
            onConfirm = {
                showSignOut = false
                viewModel.signOut()
            },
            dismissText = stringResource(R.string.identity_cancel),
            onDismiss = { showSignOut = false },
        )
    }

    if (showDeletion) {
        TreepDialog(
            title = stringResource(R.string.identity_delete_request),
            description = stringResource(R.string.identity_delete_description),
            confirmText = stringResource(R.string.identity_delete_confirm),
            destructive = true,
            busy = busy,
            onConfirm = {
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
                        }
                        error = identityUserMessage(context, exception)
                        showDeletion = false
                    } finally {
                        busy = false
                    }
                }
            },
            dismissText = stringResource(R.string.identity_cancel),
            onDismiss = { showDeletion = false },
        )
    }

    val policies = session.policies
    if (showNoticesSheet && policies != null) {
        TreepBottomSheet(
            title = stringResource(R.string.identity_consent_title),
            subtitle = stringResource(R.string.identity_consent_draft),
            onDismissRequest = { showNoticesSheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "${policies.termsTitle} (${policies.termsVersion})",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = policies.termsText,
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.muted,
                )
                TreepDivider()
                Text(
                    text = "${policies.privacyTitle} (${policies.privacyVersion})",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = policies.privacyText,
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.muted,
                )
            }
        }
    }
}

@Composable
private fun PreferenceRow(
    label: String,
    description: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val extended = TreepExtendedTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = TreepDimensions.minTouchTarget)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onChange,
            )
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.titleSmall, color = extended.ink)
            Spacer(Modifier.height(2.dp))
            Text(text = description, style = MaterialTheme.typography.bodySmall, color = extended.muted)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

private fun savePreferences(
    scope: kotlinx.coroutines.CoroutineScope,
    context: Context,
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
            onError(identityUserMessage(context, exception))
        }
    }
}

@Composable
fun AccountTypeSelection(
    onIndependentDriver: () -> Unit,
    onFleetOperator: () -> Unit,
    onAssignedDriver: () -> Unit,
    onOpenSettings: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
) {
    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                showBrandLockup = true,
                brandLogoDescription = stringResource(R.string.identity_brand_logo_description),
                roleBadge = stringResource(R.string.identity_role_partner),
                actions = {
                    if (onOpenSettings != null) {
                        TreepTextAction(
                            text = stringResource(R.string.identity_settings),
                            onClick = onOpenSettings,
                        )
                    } else if (onSignOut != null) {
                        TreepTextAction(
                            text = stringResource(R.string.identity_sign_out),
                            onClick = onSignOut,
                        )
                    }
                },
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TreepSectionHeader(
                eyebrow = stringResource(R.string.identity_eyebrow_onboarding),
                title = stringResource(R.string.identity_account_type_title),
            )

            PartnerRoleOptionCard(
                title = stringResource(R.string.identity_independent_driver),
                description = stringResource(R.string.identity_independent_driver_desc),
                icon = TreepIcons.Car,
                tone = TreepStatusTone.Info,
                onClick = onIndependentDriver,
            )

            PartnerRoleOptionCard(
                title = stringResource(R.string.identity_fleet_operator),
                description = stringResource(R.string.identity_fleet_operator_desc),
                icon = TreepIcons.Briefcase,
                tone = TreepStatusTone.Gold,
                onClick = onFleetOperator,
            )

            PartnerRoleOptionCard(
                title = stringResource(R.string.identity_assigned_driver),
                description = stringResource(R.string.identity_assigned_driver_desc),
                icon = TreepIcons.Users,
                tone = TreepStatusTone.Neutral,
                onClick = onAssignedDriver,
            )

            TreepInlineBanner(
                message = stringResource(R.string.identity_assigned_driver_help),
                tone = TreepStatusTone.Neutral,
                icon = TreepIcons.Info,
            )
        }
    }
}

@Composable
private fun PartnerRoleOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    tone: TreepStatusTone,
    onClick: () -> Unit,
) {
    val extended = TreepExtendedTheme.colors
    val palette = when (tone) {
        TreepStatusTone.Info -> extended.blueTone
        TreepStatusTone.Gold -> extended.goldTone
        else -> extended.neutralTone
    }

    TreepCard(
        onClick = onClick,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(TreepDimensions.iconContainerMedium)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.container)
                    .border(TreepBorders.thin, palette.border, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.content,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = extended.ink,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.muted,
                )
            }
            Icon(
                imageVector = TreepIcons.ChevronRight,
                contentDescription = null,
                tint = extended.brandBlue,
                modifier = Modifier.size(20.dp),
            )
        }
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
    val [badgeLabel, tone] = when (status?.name) {
        "DRAFT" -> stringResource(R.string.identity_status_draft) to TreepStatusTone.Neutral
        "SUBMITTED" -> stringResource(R.string.identity_status_submitted) to TreepStatusTone.Gold
        "UNDER_REVIEW" -> stringResource(R.string.identity_status_under_review) to TreepStatusTone.Info
        "ADDITIONAL_INFORMATION_REQUIRED" -> stringResource(R.string.identity_status_needs_info) to TreepStatusTone.Warning
        "APPROVED" -> stringResource(R.string.identity_status_approved) to TreepStatusTone.Success
        "REJECTED" -> stringResource(R.string.identity_status_rejected) to TreepStatusTone.Danger
        "SUSPENDED" -> stringResource(R.string.identity_status_suspended) to TreepStatusTone.Danger
        "EXPIRED" -> stringResource(R.string.identity_status_expired) to TreepStatusTone.Neutral
        else -> stringResource(R.string.identity_status_required) to TreepStatusTone.Neutral
    }

    val headline = when (status?.name) {
        "SUBMITTED", "UNDER_REVIEW" -> stringResource(R.string.identity_verification_pending)
        "APPROVED" -> stringResource(R.string.identity_verification_approved)
        "REJECTED" -> stringResource(R.string.identity_verification_rejected)
        "ADDITIONAL_INFORMATION_REQUIRED" -> stringResource(R.string.identity_additional_information)
        else -> stringResource(R.string.identity_verification_required)
    }

    val partnerTypeLabel = when (session.latestVerification?.partnerType) {
        PartnerType.INDEPENDENT_DRIVER -> stringResource(R.string.identity_partner_independent_driver)
        PartnerType.FLEET_OPERATOR -> stringResource(R.string.identity_partner_fleet_operator)
        PartnerType.ASSIGNED_DRIVER -> stringResource(R.string.identity_partner_assigned_driver)
        null -> null
    }

    val primaryAction: Pair<String, () -> Unit>? = when (status?.name) {
        "APPROVED", "SUBMITTED", "UNDER_REVIEW", "SUSPENDED" -> null
        "DRAFT" -> stringResource(R.string.identity_continue) to onEditApplication
        "REJECTED", "EXPIRED", "ADDITIONAL_INFORMATION_REQUIRED" ->
            stringResource(R.string.identity_start_resubmission) to onEditApplication
        else -> stringResource(R.string.identity_continue) to onStartApplication
    }

    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                showBrandLockup = true,
                brandLogoDescription = stringResource(R.string.identity_brand_logo_description),
                roleBadge = stringResource(R.string.identity_role_partner),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TreepSectionHeader(
                eyebrow = stringResource(R.string.identity_eyebrow_status),
                title = stringResource(R.string.identity_onboarding_title),
            )

            TreepVerificationStatusCard(
                statusBadgeLabel = badgeLabel,
                statusTone = tone,
                headline = headline,
                partnerTypeLabel = partnerTypeLabel,
                decisionNoteTitle = session.latestVerification?.decisionReason?.let {
                    stringResource(R.string.identity_rejection_reason)
                },
                decisionNote = session.latestVerification?.decisionReason,
                additionalInfoTitle = if (
                    session.latestVerification?.additionalInformation != null &&
                    status?.name != "ADDITIONAL_INFORMATION_REQUIRED"
                ) {
                    stringResource(R.string.identity_additional_information)
                } else {
                    null
                },
                additionalInfoNote = session.latestVerification?.additionalInformation,
                footerNote = if (status?.name == "APPROVED") {
                    stringResource(R.string.identity_partner_approved_later_phase)
                } else {
                    null
                },
                primaryActionText = primaryAction?.first,
                onPrimaryAction = primaryAction?.second,
            )

            TreepCard {
                TreepListItem(
                    title = stringResource(R.string.identity_verification_next_steps_title),
                    subtitle = stringResource(R.string.identity_verification_next_steps_body),
                    leadingIcon = TreepIcons.ShieldCheck,
                    iconTone = TreepStatusTone.Info,
                )
            }

            TreepOutlinedButton(
                text = stringResource(R.string.identity_settings),
                leadingIcon = TreepIcons.Settings,
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun AccountDeletionSuccess(message: String = stringResource(R.string.identity_delete_success)) {
    TreepInlineBanner(
        message = message,
        tone = TreepStatusTone.Success,
        icon = TreepIcons.CheckCircle,
        modifier = Modifier.padding(8.dp),
    )
}

@Composable
fun identityErrorMessage(error: IdentityError?): String {
    val detail = stringResource(identityErrorStringRes(error?.code ?: IdentityErrorCode.UNKNOWN))
    return when (error?.startupOperation) {
        com.aedev.treep.core.identity.model.IdentityStartupOperation.PROFILE_INITIALIZATION ->
            stringResource(R.string.identity_startup_profile_error, detail)
        com.aedev.treep.core.identity.model.IdentityStartupOperation.POLICY_DOCUMENTS ->
            stringResource(R.string.identity_startup_policy_error, detail)
        null -> detail
    }
}

fun identityUserMessage(
    context: Context,
    failure: Throwable,
    fallbackResource: Int = R.string.identity_error_unknown,
): String {
    if (failure is CancellationException) throw failure
    val code = (failure as? IdentityOperationException)?.identityError?.code
    return context.getString(code?.let(::identityErrorStringRes) ?: fallbackResource)
}

internal fun identityErrorStringRes(code: IdentityErrorCode): Int = when (code) {
    IdentityErrorCode.USER_CANCELLED -> R.string.identity_error_user_cancelled
    IdentityErrorCode.MISSING_CREDENTIAL -> R.string.identity_error_missing_credential
    IdentityErrorCode.INVALID_PHONE -> R.string.identity_error_invalid_phone
    IdentityErrorCode.INVALID_OTP -> R.string.identity_error_invalid_otp
    IdentityErrorCode.VERIFICATION_EXPIRED -> R.string.identity_error_verification_expired
    IdentityErrorCode.ACCOUNT_LINKING_CONFLICT -> R.string.identity_error_account_linking_conflict
    IdentityErrorCode.RATE_LIMITED -> R.string.identity_error_rate_limited
    IdentityErrorCode.NETWORK -> R.string.identity_error_network
    IdentityErrorCode.PERMISSION_DENIED -> R.string.identity_error_permission_denied
    IdentityErrorCode.AUTHENTICATION_OR_APP_CHECK -> R.string.identity_error_auth_or_app_check
    IdentityErrorCode.APP_CHECK -> R.string.identity_error_app_check
    IdentityErrorCode.BACKEND -> R.string.identity_error_backend
    IdentityErrorCode.POLICY_CONFIGURATION -> R.string.identity_error_policy_configuration
    IdentityErrorCode.PROFILE_INCOMPLETE -> R.string.identity_error_profile_incomplete
    IdentityErrorCode.RECENT_LOGIN_REQUIRED -> R.string.identity_error_recent_login
    IdentityErrorCode.CONFIGURATION -> R.string.identity_error_configuration
    IdentityErrorCode.UNKNOWN -> R.string.identity_error_unknown
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Preview(name = "Passenger Welcome - Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "Passenger Welcome - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
)
@Composable
private fun PassengerWelcomePreview() {
    TreepTheme {
        IdentityWelcomeScreen(isPartner = false, onBrowsePublic = {}, onSignIn = {})
    }
}

@Preview(name = "Partner Account Type - Light", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PartnerAccountTypePreview() {
    TreepTheme {
        AccountTypeSelection(onIndependentDriver = {}, onFleetOperator = {}, onAssignedDriver = {})
    }
}
