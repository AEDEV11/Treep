package com.aedev.treep.partner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepAvatar
import com.aedev.treep.core.designsystem.TreepBorders
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepEmptyState
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepInlineBanner
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepRadii
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepStatusBadge
import com.aedev.treep.core.designsystem.TreepStatusTone
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal data class ManifestPassenger(
    val id: String,
    val name: String,
    val seats: Long,
    val pickup: String?,
    val dropoff: String?,
    val cancelled: Boolean,
)
internal data class Manifest(
    val name: String,
    val driver: String,
    val plate: String,
    val departure: Long,
    val booked: Long,
    val available: Long,
    val passengers: List<ManifestPassenger>,
    val next: String?,
)

@Composable
internal fun TripManifestScreen(operatorId: String, tripId: String, viewModel: IdentityViewModel, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var manifest by remember(operatorId, tripId) { mutableStateOf<Manifest?>(null) }
    var loading by remember(operatorId, tripId) { mutableStateOf(true) }
    var loadingMore by remember(operatorId, tripId) { mutableStateOf(false) }
    var error by remember(operatorId, tripId) { mutableStateOf(false) }

    suspend fun load(after: String? = null) {
        if (after == null) loading = true else loadingMore = true
        error = false
        try {
            val result = viewModel.call("getOperatorTripManifest", mapOf("operatorId" to operatorId, "tripId" to tripId, "after" to after))
            val trip = result["trip"] as Map<*, *>
            val passengers = (result["passengers"] as List<*>).map {
                val row = it as Map<*, *>
                ManifestPassenger(
                    row["id"] as String,
                    row["passengerName"] as String,
                    (row["seats"] as Number).toLong(),
                    row["pickup"] as? String,
                    row["dropoff"] as? String,
                    row["status"] == "CANCELLED",
                )
            }
            manifest = Manifest(
                trip["name"] as String,
                trip["driverName"] as String,
                trip["plate"] as String,
                (trip["departureAt"] as Number).toLong(),
                (trip["bookedSeats"] as Number).toLong(),
                (trip["availableSeats"] as Number).toLong(),
                if (after == null) passengers else (manifest?.passengers.orEmpty() + passengers).distinctBy { it.id },
                result["next"] as? String,
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            error = true
        } finally {
            loading = false
            loadingMore = false
        }
    }

    LaunchedEffect(operatorId, tripId) { load() }
    TripManifestContent(
        manifest = manifest,
        loading = loading,
        loadingMore = loadingMore,
        error = error,
        onBack = onBack,
        onRefresh = { scope.launch { load() } },
        onLoadMore = { cursor -> scope.launch { load(cursor) } },
    )
}

@Composable
internal fun TripManifestContent(
    manifest: Manifest?,
    loading: Boolean,
    error: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: (String) -> Unit,
    loadingMore: Boolean = false,
) {
    val extended = TreepExtendedTheme.colors
    val isBusy = loading || loadingMore
    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                title = stringResource(R.string.manifest_title),
                onBack = onBack,
                backContentDescription = stringResource(R.string.vehicle_back),
                actions = {
                    IconButton(onClick = onRefresh, enabled = !isBusy) {
                        Icon(
                            imageVector = TreepIcons.Refresh,
                            contentDescription = stringResource(R.string.vehicle_refresh),
                            tint = extended.ink,
                        )
                    }
                },
            )
        },
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (error) {
                item {
                    TreepInlineBanner(
                        message = stringResource(R.string.manifest_error),
                        tone = TreepStatusTone.Danger,
                    )
                }
            }
            if (loading) {
                item { PartnerManifestSkeleton() }
            } else {
                manifest?.let { data ->
                    item {
                        TreepCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(data.name, style = MaterialTheme.typography.titleMedium, color = extended.ink)
                                PartnerMetaRow(
                                    icon = TreepIcons.Clock,
                                    text = stringResource(R.string.trip_departure_summary, displayTripTime(data.departure)),
                                    emphasized = true,
                                    iconTint = extended.brandBlue,
                                )
                                PartnerMetaRow(
                                    icon = TreepIcons.Car,
                                    text = "${data.driver} · ${data.plate}",
                                )
                                TreepDivider()
                                TreepStatusBadge(
                                    label = stringResource(R.string.manifest_capacity, data.booked, data.available),
                                    tone = TreepStatusTone.Info,
                                )
                            }
                        }
                    }
                    if (data.passengers.isEmpty() && data.next == null && !error) {
                        item {
                            TreepEmptyState(
                                title = stringResource(R.string.manifest_empty),
                                description = stringResource(R.string.manifest_capacity, data.booked, data.available),
                                icon = TreepIcons.Users,
                            )
                        }
                    }
                    items(data.passengers, key = { it.id }) { passenger ->
                        TreepCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    TreepAvatar(displayName = passenger.name, size = 38.dp)
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = passenger.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extended.ink,
                                        )
                                        Text(
                                            text = stringResource(R.string.vehicle_seats, passenger.seats),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extended.muted,
                                        )
                                    }
                                    TreepStatusBadge(
                                        label = stringResource(if (passenger.cancelled) R.string.manual_cancelled else R.string.manual_confirmed),
                                        tone = if (passenger.cancelled) TreepStatusTone.Danger else TreepStatusTone.Success,
                                    )
                                }
                                if (passenger.pickup != null || passenger.dropoff != null) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(TreepRadii.input))
                                            .background(extended.subtleSurface)
                                            .border(TreepBorders.thin, extended.border, RoundedCornerShape(TreepRadii.input))
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        passenger.pickup?.let {
                                            PartnerMetaRow(
                                                icon = TreepIcons.MapPin,
                                                text = stringResource(R.string.manifest_pickup, it),
                                                iconTint = extended.brandBlue,
                                            )
                                        }
                                        passenger.dropoff?.let {
                                            PartnerMetaRow(
                                                icon = TreepIcons.ArrowForward,
                                                text = stringResource(R.string.manifest_dropoff, it),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (loadingMore) {
                        item { PartnerListSkeleton(itemCount = 2, showLeadingIcon = true) }
                    } else {
                        data.next?.let { cursor ->
                            item {
                                TreepOutlinedButton(
                                    text = stringResource(R.string.vehicle_next),
                                    enabled = !isBusy,
                                    onClick = { onLoadMore(cursor) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
