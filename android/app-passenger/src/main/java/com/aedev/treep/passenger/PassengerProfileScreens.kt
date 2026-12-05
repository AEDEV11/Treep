package com.aedev.treep.passenger

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepAvatar
import com.aedev.treep.core.designsystem.TreepButton
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepEmptyState
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepListItem
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSectionHeader
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepStatusBadge
import com.aedev.treep.core.designsystem.TreepStatusTone
import com.aedev.treep.core.designsystem.TreepTextAction
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.identity.R as IdentityR
import com.aedev.treep.core.identity.model.UserProfile

@Composable
internal fun PassengerProfileTab(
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
internal fun PrivateAccessGuard(onSignIn: () -> Unit, onBack: () -> Unit) {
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
