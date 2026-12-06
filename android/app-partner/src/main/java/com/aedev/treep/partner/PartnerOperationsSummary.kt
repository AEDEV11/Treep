package com.aedev.treep.partner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepBorders
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepInlineBanner
import com.aedev.treep.core.designsystem.TreepListItem
import com.aedev.treep.core.designsystem.TreepStatusTone
import com.aedev.treep.core.designsystem.TreepTextAction
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.designsystem.withTabularNumerals
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal data class OperationsSummary(
    val vehicles: Long,
    val drivers: Long,
    val routes: Long,
    val scheduled: Long,
    val published: Long,
    val bookings: Long,
    val available: Long,
    val hasTurnaround: Boolean,
)

@Composable
internal fun PartnerOperationsSummary(
    operatorId: String,
    viewModel: IdentityViewModel,
    onVehicles: (() -> Unit)? = null,
    onDrivers: (() -> Unit)? = null,
    onRoutes: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    var summary by remember(operatorId) { mutableStateOf<OperationsSummary?>(null) }
    var loading by remember(operatorId) { mutableStateOf(true) }
    var error by remember(operatorId) { mutableStateOf(false) }

    suspend fun load() {
        loading = true
        error = false
        try {
            val row = viewModel.call("getOperatorOperationsDashboard", mapOf("operatorId" to operatorId))
            fun count(name: String) = (row[name] as Number).toLong()
            summary = OperationsSummary(
                count("registeredVehicles"), count("activeDrivers"), count("activeRoutes"), count("scheduledTrips"),
                count("publishedTrips"), count("passengerBookings"), count("availableSeats"), row["hasTurnaround"] == true,
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            error = true
        } finally {
            loading = false
        }
    }

    LaunchedEffect(operatorId) { load() }

    PartnerOperationsSummaryContent(
        summary = summary,
        loading = loading,
        error = error,
        onRefresh = { scope.launch { load() } },
        onVehicles = onVehicles,
        onDrivers = onDrivers,
        onRoutes = onRoutes,
    )
}

@Composable
internal fun PartnerOperationsSummaryContent(
    summary: OperationsSummary?,
    loading: Boolean,
    error: Boolean,
    onRefresh: () -> Unit,
    onVehicles: (() -> Unit)? = null,
    onDrivers: (() -> Unit)? = null,
    onRoutes: (() -> Unit)? = null,
) {
    val extended = TreepExtendedTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.ops_upcoming_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = extended.ink,
                )
                Text(
                    text = stringResource(R.string.ops_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.muted,
                )
            }
            IconButton(onClick = onRefresh, enabled = !loading) {
                Icon(
                    imageVector = TreepIcons.Refresh,
                    contentDescription = stringResource(R.string.ops_retry),
                    tint = extended.ink,
                )
            }
        }
        if (loading && summary == null) {
            PartnerKpiGridSkeleton()
        }
        if (error) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TreepInlineBanner(
                    message = stringResource(if (summary == null) R.string.ops_error else R.string.ops_stale),
                    tone = if (summary == null) TreepStatusTone.Danger else TreepStatusTone.Warning,
                )
                TreepTextAction(
                    text = stringResource(R.string.ops_retry),
                    leadingIcon = TreepIcons.Refresh,
                    enabled = !loading,
                    onClick = onRefresh,
                )
            }
        }
        summary?.let { data ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(data.scheduled, R.string.ops_scheduled_label, TreepIcons.Clock, Modifier.weight(1f).fillMaxHeight())
                    MetricCard(data.published, R.string.ops_published_label, TreepIcons.Ticket, Modifier.weight(1f).fillMaxHeight())
                }
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(data.vehicles, R.string.ops_vehicles_label, TreepIcons.Car, Modifier.weight(1f).fillMaxHeight())
                    MetricCard(data.drivers, R.string.ops_drivers_label, TreepIcons.Users, Modifier.weight(1f).fillMaxHeight())
                }
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(data.bookings, R.string.ops_bookings_label, TreepIcons.User, Modifier.weight(1f).fillMaxHeight())
                    MetricCard(data.available, R.string.ops_available_label, TreepIcons.Briefcase, Modifier.weight(1f).fillMaxHeight())
                }
            }
            val readiness = listOfNotNull(
                Triple(data.vehicles == 0L, R.string.ops_no_vehicles, onVehicles).takeIf { it.first && it.third != null },
                Triple(data.drivers == 0L, R.string.ops_no_drivers, onDrivers).takeIf { it.first && it.third != null },
                Triple(data.routes == 0L, R.string.ops_no_routes, onRoutes).takeIf { it.first && it.third != null },
            )
            if (readiness.isNotEmpty() || !data.hasTurnaround) {
                TreepCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.ops_setup_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = extended.ink,
                        )
                        readiness.forEachIndexed { index, (_, label, action) ->
                            if (index > 0) TreepDivider()
                            TreepListItem(
                                title = stringResource(label),
                                leadingIcon = TreepIcons.AlertCircle,
                                iconTone = TreepStatusTone.Warning,
                                onClick = action,
                            )
                        }
                        if (!data.hasTurnaround) {
                            if (readiness.isNotEmpty()) Spacer(Modifier.height(4.dp))
                            TreepInlineBanner(
                                message = stringResource(R.string.ops_no_turnaround),
                                tone = TreepStatusTone.Warning,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(value: Long, label: Int, icon: ImageVector, modifier: Modifier = Modifier) {
    val colors = TreepExtendedTheme.colors
    TreepCard(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.blueTone.container)
                    .border(TreepBorders.thin, colors.blueTone.border, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.blueTone.content,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineMedium.withTabularNumerals(),
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(label),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(name = "Populated KPI", showBackground = true, widthDp = 360)
@Composable
private fun PartnerKpiFixturePreview() {
    TreepTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            PartnerOperationsSummaryContent(
                summary = OperationsSummary(
                    vehicles = 42,
                    drivers = 87,
                    routes = 12,
                    scheduled = 128,
                    published = 10024,
                    bookings = 10024,
                    available = 231,
                    hasTurnaround = true,
                ),
                loading = false,
                error = false,
                onRefresh = {},
            )
        }
    }
}
