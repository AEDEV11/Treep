package com.aedev.treep.passenger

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
import com.aedev.treep.core.designsystem.TreepBottomNavigation
import com.aedev.treep.core.designsystem.TreepButton
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepEmptyState
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepInlineBanner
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
import com.aedev.treep.core.identity.R as IdentityR
import com.aedev.treep.core.identity.model.UserProfile

private object PassengerTabs {
    const val HOME = "home"
    const val BOOKINGS = "bookings"
    const val ALERTS = "alerts"
    const val PROFILE = "profile"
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
