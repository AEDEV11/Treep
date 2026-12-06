package com.aedev.treep.partner

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepAvatar
import com.aedev.treep.core.designsystem.TreepBottomNavigation
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepInlineBanner
import com.aedev.treep.core.designsystem.TreepListItem
import com.aedev.treep.core.designsystem.TreepNavDestination
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSectionHeader
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepStatusBadge
import com.aedev.treep.core.designsystem.TreepStatusTone
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.identity.R as IdentityR
import com.aedev.treep.core.identity.model.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal object PartnerTabs {
    const val DASHBOARD = "dashboard"
    const val TRIPS = "trips"
    const val MANAGE = "manage"
    const val PROFILE = "profile"
}

@Composable
internal fun PartnerWorkspaceShell(
    profile: UserProfile?,
    approved: Boolean,
    membershipRole: String?,
    onSettings: () -> Unit,
    onInvite: (() -> Unit)?,
    onLanguageChange: suspend (String) -> Unit = {},
    operationsSummary: (@Composable () -> Unit)? = null,
    tripsContent: (@Composable (() -> Unit) -> Unit)? = null,
    onRoutes: (() -> Unit)? = null,
    onAssignments: (() -> Unit)? = null,
    onDrivers: (() -> Unit)? = null,
    onVehicles: (() -> Unit)? = null,
    initialTab: String = PartnerTabs.DASHBOARD,
) {
    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }
    val tabStateHolder = rememberSaveableStateHolder()
    BackHandler(enabled = selectedTab != PartnerTabs.DASHBOARD) {
        selectedTab = PartnerTabs.DASHBOARD
    }
    val destinations = listOfNotNull(
        TreepNavDestination(PartnerTabs.DASHBOARD, stringResource(IdentityR.string.nav_dashboard), TreepIcons.Home),
        tripsContent?.let { TreepNavDestination(PartnerTabs.TRIPS, stringResource(R.string.trips_title), TreepIcons.Ticket) },
        if (listOf(onRoutes, onAssignments, onDrivers, onVehicles).any { it != null }) {
            TreepNavDestination(PartnerTabs.MANAGE, stringResource(R.string.partner_manage_tab), TreepIcons.Briefcase)
        } else null,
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
                onSelect = { tab ->
                    selectedTab = tab
                },
            )
        },
    ) {
        tabStateHolder.SaveableStateProvider(selectedTab) {
            when (selectedTab) {
                PartnerTabs.DASHBOARD -> PartnerDashboardTab(
                    operationsSummary = operationsSummary,
                    onTrips = if (tripsContent != null) ({ selectedTab = PartnerTabs.TRIPS }) else null,
                    onRoutes = onRoutes,
                    onAssignments = onAssignments,
                    onDrivers = onDrivers,
                    onVehicles = onVehicles,
                )
                PartnerTabs.TRIPS -> tripsContent?.invoke({ selectedTab = PartnerTabs.DASHBOARD })
                PartnerTabs.MANAGE -> PartnerManageTab(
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
                    onInvite = onInvite,
                    onLanguageChange = onLanguageChange,
                )
            }
        }
    }
}

@Composable
private fun PartnerDashboardTab(
    operationsSummary: (@Composable () -> Unit)?,
    onTrips: (() -> Unit)?,
    onRoutes: (() -> Unit)?,
    onAssignments: (() -> Unit)?,
    onDrivers: (() -> Unit)?,
    onVehicles: (() -> Unit)?,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TreepSectionHeader(
            eyebrow = stringResource(IdentityR.string.identity_eyebrow_operations),
            title = stringResource(IdentityR.string.nav_dashboard),
        )
        operationsSummary?.invoke()
        val quickActions = listOfNotNull(
            onTrips?.let { Triple(R.string.trips_title, TreepIcons.Ticket, it) },
            onVehicles?.let { Triple(R.string.vehicles_title, TreepIcons.Car, it) },
            onDrivers?.let { Triple(R.string.drivers_title, TreepIcons.Users, it) },
            onAssignments?.let { Triple(R.string.assignments_title, TreepIcons.Briefcase, it) },
            onRoutes?.let { Triple(R.string.routes_title, TreepIcons.MapPin, it) },
        )
        if (quickActions.isNotEmpty()) {
            TreepCard {
                Text(
                    text = stringResource(R.string.partner_quick_actions),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(6.dp))
                quickActions.forEachIndexed { index, (titleRes, icon, action) ->
                    if (index > 0) TreepDivider()
                    TreepListItem(
                        title = stringResource(titleRes),
                        leadingIcon = icon,
                        onClick = action,
                    )
                }
            }
        }
    }
}

@Composable
internal fun PartnerManageTab(
    onRoutes: (() -> Unit)?,
    onAssignments: (() -> Unit)?,
    onDrivers: (() -> Unit)?,
    onVehicles: (() -> Unit)?,
) {
    val actions = listOfNotNull(
        onVehicles?.let { Triple(R.string.vehicles_title, TreepIcons.Car, it) },
        onDrivers?.let { Triple(R.string.drivers_title, TreepIcons.Users, it) },
        onAssignments?.let { Triple(R.string.assignments_title, TreepIcons.Briefcase, it) },
        onRoutes?.let { Triple(R.string.routes_title, TreepIcons.MapPin, it) },
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TreepSectionHeader(
            eyebrow = stringResource(IdentityR.string.identity_eyebrow_operations),
            title = stringResource(R.string.partner_manage_operations),
        )
        TreepCard {
            actions.forEachIndexed { index, (titleRes, icon, action) ->
                if (index > 0) TreepDivider()
                TreepListItem(
                    title = stringResource(titleRes),
                    leadingIcon = icon,
                    onClick = action,
                )
            }
        }
    }
}

@Composable
internal fun PartnerProfileTab(
    profile: UserProfile?,
    approved: Boolean,
    membershipRole: String?,
    onSettings: () -> Unit,
    onInvite: (() -> Unit)?,
    onLanguageChange: suspend (String) -> Unit,
    initialShowLanguageDialog: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    var showLanguage by rememberSaveable { mutableStateOf(initialShowLanguageDialog) }
    var languageBusy by rememberSaveable { mutableStateOf(false) }
    var languageError by rememberSaveable { mutableStateOf(false) }
    val extended = TreepExtendedTheme.colors
    val currentLanguage = profile?.preferredLanguage ?: "en"
    val roleLabel = when (membershipRole) {
        "OPERATOR_OWNER" -> stringResource(IdentityR.string.partner_role_owner)
        "INDEPENDENT_DRIVER" -> stringResource(IdentityR.string.partner_role_independent)
        "ASSIGNED_DRIVER" -> stringResource(IdentityR.string.partner_role_assigned)
        else -> stringResource(IdentityR.string.partner_role_applicant)
    }

    Box(modifier = Modifier.fillMaxSize()) {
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

                Spacer(Modifier.height(8.dp))
                TreepStatusBadge(
                    label = stringResource(if (approved) IdentityR.string.identity_status_approved else IdentityR.string.identity_status_required),
                    tone = if (approved) TreepStatusTone.Success else TreepStatusTone.Warning,
                )
            }

            Text(
                text = stringResource(R.string.partner_profile_partner_info),
                style = MaterialTheme.typography.labelLarge,
                color = extended.muted,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            TreepCard {
                TreepListItem(
                    title = stringResource(R.string.partner_profile_verification),
                    subtitle = stringResource(if (approved) IdentityR.string.identity_status_approved else IdentityR.string.identity_status_required),
                    leadingIcon = TreepIcons.ShieldCheck,
                    onClick = onSettings,
                )
                if (membershipRole != null) {
                    TreepDivider()
                    TreepListItem(title = stringResource(R.string.partner_profile_membership), subtitle = roleLabel, leadingIcon = TreepIcons.Users)
                }
                onInvite?.let { action ->
                    TreepDivider()
                    TreepListItem(title = stringResource(IdentityR.string.identity_invite_assigned_driver), leadingIcon = TreepIcons.Users, onClick = action)
                }
            }

            Text(
                text = stringResource(R.string.partner_profile_preferences),
                style = MaterialTheme.typography.labelLarge,
                color = extended.muted,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            if (languageError) {
                TreepInlineBanner(
                    message = stringResource(R.string.partner_profile_language_error),
                    tone = TreepStatusTone.Danger,
                )
            }
            TreepCard {
                TreepListItem(
                    title = stringResource(IdentityR.string.identity_language),
                    subtitle = stringResource(if (currentLanguage == "fil") IdentityR.string.identity_filipino else IdentityR.string.identity_english),
                    leadingIcon = TreepIcons.Globe,
                    onClick = { if (!languageBusy) showLanguage = true },
                )
                TreepDivider()
                TreepListItem(title = stringResource(IdentityR.string.identity_notifications), leadingIcon = TreepIcons.Settings, onClick = onSettings)
            }

            Text(
                text = stringResource(R.string.partner_profile_account_info),
                style = MaterialTheme.typography.labelLarge,
                color = extended.muted,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            TreepCard {
                TreepListItem(title = stringResource(IdentityR.string.identity_settings), leadingIcon = TreepIcons.Settings, onClick = onSettings)
                TreepDivider()
                TreepListItem(title = stringResource(IdentityR.string.identity_settings_view_notices), leadingIcon = TreepIcons.ShieldCheck, onClick = onSettings)
                TreepDivider()
                TreepListItem(title = stringResource(IdentityR.string.identity_delete_request), leadingIcon = TreepIcons.Trash, iconTone = TreepStatusTone.Danger, onClick = onSettings)
                TreepDivider()
                TreepListItem(title = stringResource(IdentityR.string.identity_sign_out), leadingIcon = TreepIcons.LogOut, iconTone = TreepStatusTone.Neutral, onClick = onSettings)
            }
        }
        PartnerMutationLoadingOverlay(
            mutation = if (languageBusy) PartnerMutationState(R.string.partner_updating) else null,
        )
    }
    if (showLanguage) {
        PartnerMinimalDialog(
            title = stringResource(IdentityR.string.identity_language),
            icon = TreepIcons.Globe,
            dismissText = stringResource(IdentityR.string.identity_cancel),
            onDismiss = { if (!languageBusy) showLanguage = false },
            onDismissRequest = { if (!languageBusy) showLanguage = false },
        ) {
            LanguageSelectionOptions(
                currentLanguage = currentLanguage,
                enabled = !languageBusy,
                onSelect = { code ->
                    if (currentLanguage == code) {
                        showLanguage = false
                    } else {
                        showLanguage = false
                        scope.launch {
                            languageBusy = true
                            try {
                                languageError = false
                                onLanguageChange(code)
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                languageError = true
                            } finally {
                                languageBusy = false
                            }
                        }
                    }
                },
            )
        }
    }
}

@Composable
internal fun LanguageSelectionOptions(
    currentLanguage: String,
    enabled: Boolean = true,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf("en" to IdentityR.string.identity_english, "fil" to IdentityR.string.identity_filipino).forEach { (code, label) ->
            val isSelected = currentLanguage == code
            TreepListItem(
                title = stringResource(label),
                leadingIcon = TreepIcons.Globe,
                iconTone = if (isSelected) TreepStatusTone.Success else TreepStatusTone.Neutral,
                trailing = if (isSelected) {
                    {
                        TreepStatusBadge(
                            label = stringResource(R.string.trip_selected),
                            tone = TreepStatusTone.Success,
                        )
                    }
                } else {
                    null
                },
                onClick = if (enabled) ({ onSelect(code) }) else null,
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
            tripsContent = { _ -> },
            onRoutes = {},
            onAssignments = {},
            onDrivers = {},
            onVehicles = {},
        )
    }
}

@Preview(name = "Partner Profile", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PartnerProfilePreview() {
    TreepTheme {
        PartnerProfileTab(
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
            onLanguageChange = {},
        )
    }
}