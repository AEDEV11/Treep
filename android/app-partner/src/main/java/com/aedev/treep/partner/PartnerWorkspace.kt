package com.aedev.treep.partner

import android.content.res.Configuration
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepAvatar
import com.aedev.treep.core.designsystem.TreepBottomNavigation
import com.aedev.treep.core.designsystem.TreepButton
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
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
import com.aedev.treep.core.identity.R as IdentityR
import com.aedev.treep.core.identity.model.UserProfile

private object PartnerTabs {
    const val DASHBOARD = "dashboard"
    const val PROFILE = "profile"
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