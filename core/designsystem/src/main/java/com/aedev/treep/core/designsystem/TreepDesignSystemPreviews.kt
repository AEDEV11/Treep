package com.aedev.treep.core.designsystem

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(name = "Treep Components - Light", showBackground = true, widthDp = 390)
@Preview(
    name = "Treep Components - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    widthDp = 390,
)
@Composable
private fun TreepDesignSystemCatalogPreview() {
    TreepTheme {
        TreepScaffold(
            topBar = {
                TreepTopAppBar(
                    showBrandLockup = true,
                    roleBadge = "Partner",
                )
            },
            bottomBar = {
                TreepBottomNavigation(
                    destinations = listOf(
                        TreepNavDestination("home", "Home", TreepIcons.Home),
                        TreepNavDestination("bookings", "Bookings", TreepIcons.Ticket),
                        TreepNavDestination("alerts", "Alerts", TreepIcons.Bell),
                        TreepNavDestination("profile", "Profile", TreepIcons.User),
                    ),
                    selectedId = "home",
                    onSelect = {},
                )
            },
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TreepSectionHeader(
                    eyebrow = "Van journeys across the Philippines",
                    title = "Your next trip, made simple.",
                    subtitle = "Preview of shared Treep Android components.",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TreepStatusBadge(label = "Approved", tone = TreepStatusTone.Success)
                    TreepStatusBadge(label = "Under review", tone = TreepStatusTone.Info)
                    TreepStatusBadge(label = "Planned", tone = TreepStatusTone.Gold)
                }
                TreepGoogleButton(text = "Continue with Google", onClick = {})
                TreepButton(text = "Send code", onClick = {}, trailingIcon = TreepIcons.ArrowForward)
                TreepPhoneNumberField(
                    value = "09171234567",
                    onValueChange = {},
                    label = "Mobile number",
                    supportingText = "Philippine mobile numbers only",
                )
                TreepDocumentUploadCard(
                    categoryTitle = "Driver's license",
                    actionLabel = "Choose image or PDF",
                    statusLabel = "Required",
                    uploaded = false,
                    onSelectFile = {},
                )
            }
        }
    }
}
