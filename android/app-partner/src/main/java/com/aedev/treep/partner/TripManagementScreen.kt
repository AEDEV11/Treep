package com.aedev.treep.partner

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepBorders
import com.aedev.treep.core.designsystem.TreepButton
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepDimensions
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepEmptyState
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepInlineBanner
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepProgressIndicator
import com.aedev.treep.core.designsystem.TreepRadii
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSectionHeader
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepStatusBadge
import com.aedev.treep.core.designsystem.TreepStatusTone
import com.aedev.treep.core.designsystem.TreepTextAction
import com.aedev.treep.core.designsystem.TreepTextField
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.designsystem.withTabularNumerals
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale
import java.util.UUID

private val manila = ZoneId.of("Asia/Manila")
private val tripTimeFormat = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm", Locale.ROOT)
    .withResolverStyle(ResolverStyle.STRICT)

internal fun parseTripTime(value: String): Long? = try {
    LocalDateTime.parse(value.trim(), tripTimeFormat).atZone(manila).toInstant().toEpochMilli()
} catch (_: DateTimeParseException) {
    null
}

internal fun displayTripTime(value: Long) = tripTimeFormat.format(Instant.ofEpochMilli(value).atZone(manila))

internal data class TripRow(
    val id: String,
    val routeId: String,
    val routeName: String,
    val routeRevision: Long,
    val assignmentId: String,
    val driver: String,
    val plate: String,
    val departure: Long,
    val arrival: Long,
    val cutoff: Long,
    val capacity: Long,
    val status: String,
    val revision: Long,
)

internal data class TripDraft(
    val id: String = UUID.randomUUID().toString(),
    val revision: Long = 0,
    val routeId: String? = null,
    val routeRevision: Long? = null,
    val assignmentId: String? = null,
    val departure: String = "",
    val arrival: String = "",
    val cutoff: String = "",
    val capacity: String = "",
)

private val tripDraftSaver = mapSaver<TripDraft?>(
    save = { draft ->
        draft?.let {
            mapOf(
                "id" to it.id,
                "revision" to it.revision,
                "routeId" to it.routeId,
                "routeRevision" to it.routeRevision,
                "assignmentId" to it.assignmentId,
                "departure" to it.departure,
                "arrival" to it.arrival,
                "cutoff" to it.cutoff,
                "capacity" to it.capacity,
            )
        } ?: emptyMap()
    },
    restore = { saved ->
        if (saved.isEmpty()) null else TripDraft(
            id = saved["id"] as? String ?: UUID.randomUUID().toString(),
            revision = saved["revision"] as? Long ?: 0,
            routeId = saved["routeId"] as? String,
            routeRevision = saved["routeRevision"] as? Long,
            assignmentId = saved["assignmentId"] as? String,
            departure = saved["departure"] as? String ?: "",
            arrival = saved["arrival"] as? String ?: "",
            cutoff = saved["cutoff"] as? String ?: "",
            capacity = saved["capacity"] as? String ?: "",
        )
    },
)

internal data class TripOption(
    val id: String,
    val label: String,
    val revision: Long = 0,
    val fareLabels: List<String> = emptyList(),
    val stops: List<String> = emptyList(),
)

@Composable
internal fun TripManagementScreen(
    operatorId: String,
    viewModel: IdentityViewModel,
    canManage: Boolean,
    onManifest: (String) -> Unit,
    onBookings: (String) -> Unit,
    onManageRoutes: (() -> Unit)? = null,
    onManageAssignments: (() -> Unit)? = null,
    onBack: () -> Unit,
    embedded: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    var trips by remember(operatorId) { mutableStateOf<List<TripRow>?>(null) }
    var routes by remember(operatorId) { mutableStateOf(emptyList<TripOption>()) }
    var assignments by remember(operatorId) { mutableStateOf(emptyList<TripOption>()) }
    var nextTrip by remember(operatorId) { mutableStateOf<String?>(null) }
    var nextRoute by remember(operatorId) { mutableStateOf<String?>(null) }
    var nextAssignment by remember(operatorId) { mutableStateOf<String?>(null) }
    var draft by rememberSaveable(operatorId, stateSaver = tripDraftSaver) { mutableStateOf<TripDraft?>(null) }
    var step by rememberSaveable(operatorId) { mutableStateOf(0) }
    var routeQuery by rememberSaveable(operatorId) { mutableStateOf("") }
    var confirmDiscard by remember { mutableStateOf(false) }
    var cancelling by remember(operatorId) { mutableStateOf<TripRow?>(null) }
    var reason by remember(operatorId) { mutableStateOf("") }
    var loading by remember(operatorId) { mutableStateOf(true) }
    var loadingMore by remember(operatorId) { mutableStateOf(false) }
    var mutation by remember(operatorId) { mutableStateOf<PartnerMutationState?>(null) }
    var error by remember(operatorId) { mutableStateOf(false) }
    var saved by remember(operatorId) { mutableStateOf(false) }

    suspend fun loadTrips(after: String? = null) {
        val result = viewModel.call("listOperatorTrips", mapOf("operatorId" to operatorId, "after" to after))
        val rows = (result["trips"] as List<*>).map {
            val row = it as Map<*, *>
            TripRow(
                row["id"] as String,
                row["routeId"] as String,
                row["routeName"] as String,
                (row["routeRevision"] as Number).toLong(),
                row["assignmentId"] as String,
                row["driverName"] as String,
                row["plate"] as String,
                (row["departureAt"] as Number).toLong(),
                (row["arrivalAt"] as Number).toLong(),
                (row["cutoffAt"] as Number).toLong(),
                (row["capacity"] as Number).toLong(),
                row["status"] as String,
                (row["revision"] as Number).toLong(),
            )
        }
        trips = if (after == null) rows else (trips.orEmpty() + rows).distinctBy { it.id }
        nextTrip = result["next"] as? String
    }

    suspend fun loadRoutes(after: String? = null) {
        val result = viewModel.call("listOperatorRoutes", mapOf("operatorId" to operatorId, "after" to after))
        val rows = (result["routes"] as List<*>).mapNotNull {
            val row = it as Map<*, *>
            if (row["status"] != "ACTIVE") return@mapNotNull null
            val stops = (row["stops"] as List<*>).map { stop -> (stop as Map<*, *>)["label"] as String }
            val fares = (row["fares"] as List<*>).map { value ->
                val fare = value as Map<*, *>
                val pickup = stops[(fare["from"] as Number).toInt()]
                val dropoff = stops[(fare["to"] as Number).toInt()]
                "$pickup → $dropoff · PHP ${
                    fare["centavos"].let { cents ->
                        BigDecimal.valueOf((cents as Number).toLong(), 2).toPlainString()
                    }
                }"
            }
            TripOption(row["id"] as String, row["name"] as String, (row["revision"] as Number).toLong(), fares, stops)
        }
        routes = if (after == null) rows else (routes + rows).distinctBy { it.id }
        nextRoute = result["next"] as? String
    }

    suspend fun loadAssignments(after: String? = null) {
        val result = viewModel.call("listOperatorDriverAssignments", mapOf("operatorId" to operatorId, "after" to after))
        val rows = (result["assignments"] as List<*>).mapNotNull {
            val row = it as Map<*, *>
            if (row["status"] != "ACTIVE") return@mapNotNull null
            val label = "${row["driverName"]} · ${row["plate"]}"
            TripOption(row["id"] as String, label)
        }
        assignments = if (after == null) rows else (assignments + rows).distinctBy { it.id }
        nextAssignment = result["next"] as? String
    }

    fun runLoad(append: Boolean = false, action: suspend () -> Unit) {
        if (loading || loadingMore || mutation != null) return
        if (append) loadingMore = true else loading = true
        saved = false
        error = false
        scope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = true
            } finally {
                loading = false
                loadingMore = false
            }
        }
    }

    fun runMutation(state: PartnerMutationState, action: suspend () -> Unit) {
        if (loading || loadingMore || mutation != null) return
        mutation = state
        saved = false
        error = false
        scope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = true
            } finally {
                mutation = null
            }
        }
    }

    fun openDraft(value: TripDraft) {
        draft = value
        step = 0
        routeQuery = ""
        runLoad {
            loadRoutes()
            loadAssignments()
        }
    }

    LaunchedEffect(operatorId) {
        loading = false
        runLoad {
            loadTrips()
            if (draft != null) {
                loadRoutes()
                loadAssignments()
            }
        }
    }
    BackHandler(enabled = draft != null && mutation == null) {
        if (step > 0) step-- else confirmDiscard = true
    }

    TripManagementContent(
        trips = trips,
        routes = routes,
        assignments = assignments,
        nextTrip = nextTrip,
        nextRoute = nextRoute,
        nextAssignment = nextAssignment,
        draft = draft,
        step = step,
        routeQuery = routeQuery,
        confirmDiscard = confirmDiscard,
        cancelling = cancelling,
        cancelReason = reason,
        loading = loading,
        loadingMore = loadingMore,
        mutation = mutation,
        error = error,
        saved = saved,
        canManage = canManage,
        embedded = embedded,
        onBack = {
            if (mutation != null) return@TripManagementContent
            if (draft == null) onBack() else if (step > 0) step-- else confirmDiscard = true
        },
        onRefreshTrips = { runLoad { loadTrips() } },
        onLoadMoreTrips = { cursor -> runLoad(append = true) { loadTrips(cursor) } },
        onOpenDraft = ::openDraft,
        onDraftChange = { draft = it },
        onStepChange = { step = it },
        onRouteQueryChange = { routeQuery = it },
        onDismissDiscard = { confirmDiscard = false },
        onConfirmDiscard = { draft = null; confirmDiscard = false },
        onRequestCancel = { trip -> reason = ""; cancelling = trip },
        onDismissCancel = { cancelling = null },
        onCancelReasonChange = { reason = it.take(500) },
        onConfirmCancel = { trip ->
            cancelling = null
            runMutation(PartnerMutationState(R.string.partner_cancelling, PartnerMutationTone.Danger)) {
                viewModel.call(
                    "cancelOperatorTrip",
                    mapOf(
                        "operatorId" to operatorId,
                        "tripId" to trip.id,
                        "expectedRevision" to trip.revision,
                        "reason" to reason,
                    ),
                )
                saved = true
                loadTrips()
            }
        },
        onPublishTrip = { trip ->
            runMutation(PartnerMutationState(R.string.partner_publishing)) {
                viewModel.call(
                    "publishOperatorTrip",
                    mapOf(
                        "operatorId" to operatorId,
                        "tripId" to trip.id,
                        "expectedRevision" to trip.revision,
                    ),
                )
                saved = true
                loadTrips()
            }
        },
        onSaveDraft = { form, departure, arrival, cutoff, capacity ->
            val state = PartnerMutationState(if (form.revision == 0L) R.string.partner_saving else R.string.partner_updating)
            runMutation(state) {
                viewModel.call(
                    "saveOperatorTripDraft",
                    mapOf(
                        "operatorId" to operatorId,
                        "tripId" to form.id,
                        "expectedRevision" to form.revision,
                        "routeId" to form.routeId,
                        "routeRevision" to form.routeRevision,
                        "assignmentId" to form.assignmentId,
                        "departureAt" to departure,
                        "arrivalAt" to arrival,
                        "cutoffAt" to cutoff,
                        "capacity" to capacity,
                    ),
                )
                draft = null
                saved = true
                try { loadTrips() } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { error = true }
            }
        },
        onRefreshResources = { runLoad { loadRoutes(); loadAssignments() } },
        onLoadMoreRoutes = { cursor -> runLoad(append = true) { loadRoutes(cursor) } },
        onLoadMoreAssignments = { cursor -> runLoad(append = true) { loadAssignments(cursor) } },
        onManifest = onManifest,
        onBookings = onBookings,
        onManageRoutes = onManageRoutes,
        onManageAssignments = onManageAssignments,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TripManagementContent(
    trips: List<TripRow>?,
    routes: List<TripOption>,
    assignments: List<TripOption>,
    nextTrip: String?,
    nextRoute: String?,
    nextAssignment: String?,
    draft: TripDraft?,
    step: Int,
    routeQuery: String,
    confirmDiscard: Boolean,
    cancelling: TripRow?,
    cancelReason: String,
    loading: Boolean,
    error: Boolean,
    saved: Boolean,
    canManage: Boolean,
    embedded: Boolean,
    onBack: () -> Unit,
    onRefreshTrips: () -> Unit,
    onLoadMoreTrips: (String) -> Unit,
    onOpenDraft: (TripDraft) -> Unit,
    onDraftChange: (TripDraft) -> Unit,
    onStepChange: (Int) -> Unit,
    onRouteQueryChange: (String) -> Unit,
    onDismissDiscard: () -> Unit,
    onConfirmDiscard: () -> Unit,
    onRequestCancel: (TripRow) -> Unit,
    onDismissCancel: () -> Unit,
    onCancelReasonChange: (String) -> Unit,
    onConfirmCancel: (TripRow) -> Unit,
    onPublishTrip: (TripRow) -> Unit,
    onSaveDraft: (TripDraft, Long, Long, Long, Long) -> Unit,
    onRefreshResources: () -> Unit,
    onLoadMoreRoutes: (String) -> Unit,
    onLoadMoreAssignments: (String) -> Unit,
    onManifest: (String) -> Unit,
    onBookings: (String) -> Unit,
    onManageRoutes: (() -> Unit)?,
    onManageAssignments: (() -> Unit)?,
    loadingMore: Boolean = false,
    mutation: PartnerMutationState? = null,
) {
    val extended = TreepExtendedTheme.colors
    val isBusy = loading || loadingMore || mutation != null
    if (confirmDiscard) {
        PartnerMinimalDialog(
            title = stringResource(R.string.trip_discard_title),
            description = stringResource(R.string.trip_discard_message),
            icon = TreepIcons.AlertCircle,
            destructive = true,
            confirmText = stringResource(R.string.trip_discard),
            onConfirm = onConfirmDiscard,
            dismissText = stringResource(R.string.vehicle_back),
            onDismiss = onDismissDiscard,
            onDismissRequest = onDismissDiscard,
        )
    }
    cancelling?.let { trip ->
        PartnerMinimalDialog(
            title = stringResource(R.string.trip_cancel),
            description = trip.routeName,
            icon = TreepIcons.AlertCircle,
            destructive = true,
            confirmText = stringResource(R.string.trip_cancel),
            confirmEnabled = !isBusy && cancelReason.isNotBlank(),
            onConfirm = { onConfirmCancel(trip) },
            dismissText = stringResource(R.string.vehicle_back),
            onDismiss = onDismissCancel,
            onDismissRequest = onDismissCancel,
        ) {
            TreepTextField(
                value = cancelReason,
                onValueChange = onCancelReasonChange,
                label = stringResource(R.string.trip_cancel_reason),
                enabled = !isBusy,
                singleLine = false,
                maxLines = 3,
            )
        }
    }

    val body: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxSize()) {
            if (embedded && draft != null) {
                Surface(color = extended.cardSurface) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(TreepDimensions.minTouchTarget),
                            ) {
                                Icon(
                                    imageVector = TreepIcons.ArrowBack,
                                    contentDescription = stringResource(R.string.vehicle_back),
                                    tint = extended.ink,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(if (draft.revision == 0L) R.string.trip_create else R.string.trip_edit),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = extended.ink,
                                )
                                Text(
                                    text = stringResource(R.string.trip_step, step + 1),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.muted,
                                )
                            }
                        }
                        TreepDivider()
                    }
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (saved) {
                    item {
                        TreepInlineBanner(
                            message = stringResource(R.string.trip_saved),
                            tone = TreepStatusTone.Success,
                        )
                    }
                }
                if (error) {
                    item {
                        TreepInlineBanner(
                            message = stringResource(if (saved) R.string.partner_saved_refresh_failed else R.string.trip_error),
                            tone = TreepStatusTone.Danger,
                        )
                    }
                }
                if (draft == null) {
                    val hasTrips = trips?.isNotEmpty() == true
                    if (embedded) {
                        item {
                            if (canManage && hasTrips && !loading) {
                                PartnerListActionHeader(
                                    title = stringResource(R.string.trips_title),
                                    countLabel = stringResource(R.string.partner_items_count, trips.size),
                                    actionText = stringResource(R.string.trip_create),
                                    actionIcon = TreepIcons.Ticket,
                                    actionEnabled = !isBusy,
                                    onAction = { onOpenDraft(TripDraft()) },
                                    trailing = {
                                        IconButton(onClick = onRefreshTrips, enabled = !isBusy) {
                                            Icon(
                                                imageVector = TreepIcons.Refresh,
                                                contentDescription = stringResource(R.string.vehicle_refresh),
                                                tint = extended.ink,
                                            )
                                        }
                                    },
                                )
                            } else {
                                TreepSectionHeader(
                                    title = stringResource(R.string.trips_title),
                                    trailing = {
                                        IconButton(onClick = onRefreshTrips, enabled = !isBusy) {
                                            Icon(
                                                imageVector = TreepIcons.Refresh,
                                                contentDescription = stringResource(R.string.vehicle_refresh),
                                                tint = extended.ink,
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                    if (loading) {
                        item {
                            PartnerListSkeleton(
                                itemCount = 4,
                                showLeadingIcon = false,
                                showPrimaryAction = !embedded && canManage,
                            )
                        }
                    } else {
                        if (!embedded && canManage && hasTrips) {
                            item {
                                PartnerListActionHeader(
                                    countLabel = stringResource(R.string.partner_items_count, trips.size),
                                    actionText = stringResource(R.string.trip_create),
                                    actionIcon = TreepIcons.Ticket,
                                    actionEnabled = !isBusy,
                                    onAction = { onOpenDraft(TripDraft()) },
                                )
                            }
                        }
                        if (trips?.isEmpty() == true && !error) {
                            item {
                                TreepEmptyState(
                                    title = stringResource(R.string.trips_empty),
                                    description = stringResource(R.string.trip_no_resources),
                                    icon = TreepIcons.Ticket,
                                    actionText = if (canManage) stringResource(R.string.trip_create) else null,
                                    onAction = if (canManage) ({ onOpenDraft(TripDraft()) }) else null,
                                )
                            }
                        }
                        items(trips.orEmpty(), key = { it.id }) { trip ->
                            TreepCard {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            text = trip.routeName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extended.ink,
                                            modifier = Modifier.weight(1f),
                                        )
                                        TreepStatusBadge(
                                            label = stringResource(
                                                when (trip.status) {
                                                    "DRAFT" -> R.string.trip_draft
                                                    "PUBLISHED" -> R.string.trip_published
                                                    "BOOKING_CLOSED" -> R.string.trip_booking_closed
                                                    else -> R.string.trip_cancelled
                                                },
                                            ),
                                            tone = when (trip.status) {
                                                "PUBLISHED" -> TreepStatusTone.Success
                                                "DRAFT" -> TreepStatusTone.Warning
                                                "BOOKING_CLOSED" -> TreepStatusTone.Info
                                                else -> TreepStatusTone.Danger
                                            },
                                        )
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(TreepRadii.input))
                                            .background(extended.subtleSurface)
                                            .border(TreepBorders.thin, extended.border, RoundedCornerShape(TreepRadii.input))
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        PartnerMetaRow(
                                            icon = TreepIcons.Clock,
                                            text = stringResource(R.string.trip_departure_summary, displayTripTime(trip.departure)),
                                            emphasized = true,
                                            iconTint = extended.brandBlue,
                                        )
                                        PartnerMetaRow(
                                            icon = TreepIcons.ArrowForward,
                                            text = stringResource(R.string.trip_arrival_summary, displayTripTime(trip.arrival)),
                                        )
                                    }
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        itemVerticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        PartnerMetaRow(
                                            icon = TreepIcons.Car,
                                            text = "${trip.driver} · ${trip.plate}",
                                            emphasized = true,
                                        )
                                        PartnerSubtleTag(
                                            text = stringResource(R.string.vehicle_seats, trip.capacity),
                                            leadingIcon = TreepIcons.Users,
                                        )
                                    }
                                    val canPublish = canManage && trip.status == "DRAFT"
                                    val hasSecondaryActions = canManage || trip.status != "DRAFT"
                                    if (canPublish || hasSecondaryActions) {
                                        TreepDivider()
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            itemVerticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            if (canPublish) {
                                                PartnerCompactButton(
                                                    text = stringResource(R.string.trip_publish),
                                                    enabled = !isBusy,
                                                    onClick = { onPublishTrip(trip) },
                                                    tone = PartnerCompactButtonTone.Primary,
                                                )
                                            }
                                            if (canManage && trip.status == "DRAFT") {
                                                TreepTextAction(
                                                    text = stringResource(R.string.trip_edit),
                                                    enabled = !isBusy,
                                                    onClick = {
                                                        onOpenDraft(
                                                            TripDraft(
                                                                trip.id,
                                                                trip.revision,
                                                                trip.routeId,
                                                                trip.routeRevision,
                                                                trip.assignmentId,
                                                                displayTripTime(trip.departure),
                                                                displayTripTime(trip.arrival),
                                                                displayTripTime(trip.cutoff),
                                                                trip.capacity.toString(),
                                                            ),
                                                        )
                                                    },
                                                )
                                            }
                                            if (trip.status != "DRAFT") {
                                                TreepTextAction(
                                                    text = stringResource(R.string.manifest_title),
                                                    enabled = !isBusy,
                                                    onClick = { onManifest(trip.id) },
                                                )
                                            }
                                            if (canManage && trip.status in setOf("PUBLISHED", "BOOKING_CLOSED", "CANCELLED")) {
                                                TreepTextAction(
                                                    text = stringResource(R.string.manual_title),
                                                    enabled = !isBusy,
                                                    onClick = { onBookings(trip.id) },
                                                )
                                            }
                                            if (canManage && trip.status in setOf("DRAFT", "PUBLISHED", "BOOKING_CLOSED")) {
                                                TreepTextAction(
                                                    text = stringResource(R.string.trip_cancel),
                                                    enabled = !isBusy,
                                                    destructive = true,
                                                    onClick = { onRequestCancel(trip) },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (loadingMore) {
                            item { PartnerListSkeleton(itemCount = 2, showLeadingIcon = false) }
                        } else {
                            nextTrip?.let { cursor ->
                                item {
                                    TreepOutlinedButton(
                                        text = stringResource(R.string.vehicle_next),
                                        enabled = !isBusy,
                                        onClick = { onLoadMoreTrips(cursor) },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val selectedRoute = routes.firstOrNull { it.id == draft.routeId && it.revision == draft.routeRevision }
                    val selectedAssignment = assignments.firstOrNull { it.id == draft.assignmentId }
                    val departure = parseTripTime(draft.departure)
                    val arrival = parseTripTime(draft.arrival)
                    val cutoff = parseTripTime(draft.cutoff)
                    val capacity = draft.capacity.toLongOrNull()
                    val scheduleValid = departure != null && arrival != null && cutoff != null &&
                        arrival > departure && cutoff <= departure && capacity != null && capacity > 0

                    item {
                        val stepTitle = stringResource(
                            when (step) {
                                0 -> R.string.trip_step_route
                                1 -> R.string.trip_step_schedule
                                else -> R.string.trip_step_review
                            },
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            TreepProgressIndicator(
                                currentStep = step + 1,
                                totalSteps = 3,
                                stepLabel = stringResource(R.string.trip_step, step + 1),
                            )
                            Text(
                                text = stepTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = extended.ink,
                            )
                        }
                    }
                    when (step) {
                        0 -> {
                            if (loading) {
                                item { PartnerListSkeleton(itemCount = 3, showLeadingIcon = false) }
                            } else {
                                item {
                                    TreepTextField(
                                        value = routeQuery,
                                        onValueChange = onRouteQueryChange,
                                        label = stringResource(R.string.trip_search_routes),
                                        leadingIcon = TreepIcons.MapPin,
                                        enabled = !isBusy,
                                    )
                                }
                                items(
                                    routes.filter {
                                        it.label.contains(routeQuery, ignoreCase = true) ||
                                            it.stops.any { stop -> stop.contains(routeQuery, ignoreCase = true) }
                                    },
                                    key = { "route-${it.id}" },
                                ) { route ->
                                    val isSelected = draft.routeId == route.id
                                    TreepCard(
                                        onClick = if (!isBusy) ({ onDraftChange(draft.copy(routeId = route.id, routeRevision = route.revision)) }) else null,
                                        borderColor = if (isSelected) extended.brandBlue else extended.border,
                                        containerColor = if (isSelected) extended.blueTone.container.copy(alpha = 0.35f) else extended.cardSurface,
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    text = route.label,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = extended.ink,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                if (isSelected) {
                                                    TreepStatusBadge(
                                                        label = stringResource(R.string.trip_selected),
                                                        tone = TreepStatusTone.Info,
                                                        icon = TreepIcons.Check,
                                                    )
                                                }
                                            }
                                            PartnerMetaRow(
                                                icon = TreepIcons.MapPin,
                                                text = route.stops.joinToString(" → "),
                                            )
                                            if (isSelected && route.fareLabels.isNotEmpty()) {
                                                TreepDivider()
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    route.fareLabels.forEach {
                                                        Text(
                                                            text = it,
                                                            style = MaterialTheme.typography.bodySmall.withTabularNumerals(),
                                                            color = extended.ink,
                                                        )
                                                    }
                                                }
                                            }
                                            if (!isSelected) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.End,
                                                ) {
                                                    TreepTextAction(
                                                        text = stringResource(R.string.trip_select_route),
                                                        enabled = !isBusy,
                                                        onClick = { onDraftChange(draft.copy(routeId = route.id, routeRevision = route.revision)) },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                nextRoute?.let { cursor ->
                                    item {
                                        TreepOutlinedButton(
                                            text = stringResource(R.string.trip_more_routes),
                                            enabled = !isBusy,
                                            onClick = { onLoadMoreRoutes(cursor) },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                                item {
                                    Text(
                                        text = stringResource(R.string.trip_choose_assignment),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = extended.muted,
                                        modifier = Modifier.padding(top = 6.dp),
                                    )
                                }
                                items(assignments, key = { "assignment-${it.id}" }) { assignment ->
                                    val isSelected = draft.assignmentId == assignment.id
                                    TreepCard(
                                        onClick = if (!isBusy) ({ onDraftChange(draft.copy(assignmentId = assignment.id)) }) else null,
                                        borderColor = if (isSelected) extended.brandBlue else extended.border,
                                        containerColor = if (isSelected) extended.blueTone.container.copy(alpha = 0.35f) else extended.cardSurface,
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Icon(
                                                imageVector = TreepIcons.Car,
                                                contentDescription = null,
                                                tint = if (isSelected) extended.brandBlue else extended.muted,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Text(
                                                text = assignment.label,
                                                style = MaterialTheme.typography.bodyLarge.withTabularNumerals(),
                                                color = extended.ink,
                                                modifier = Modifier.weight(1f),
                                            )
                                            if (isSelected) {
                                                TreepStatusBadge(
                                                    label = stringResource(R.string.trip_selected),
                                                    tone = TreepStatusTone.Info,
                                                    icon = TreepIcons.Check,
                                                )
                                            } else {
                                                TreepTextAction(
                                                    text = stringResource(R.string.trip_select_assignment),
                                                    enabled = !isBusy,
                                                    onClick = { onDraftChange(draft.copy(assignmentId = assignment.id)) },
                                                )
                                            }
                                        }
                                    }
                                }
                                nextAssignment?.let { cursor ->
                                    item {
                                        TreepOutlinedButton(
                                            text = stringResource(R.string.trip_more_assignments),
                                            enabled = !isBusy,
                                            onClick = { onLoadMoreAssignments(cursor) },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                                if (loadingMore) {
                                    item { PartnerListSkeleton(itemCount = 2, showLeadingIcon = false) }
                                }
                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        if (!isBusy && !error && (routes.isEmpty() || assignments.isEmpty())) {
                                            TreepInlineBanner(
                                                message = stringResource(R.string.trip_no_resources),
                                                tone = TreepStatusTone.Warning,
                                            )
                                            if (routes.isEmpty()) onManageRoutes?.let { action ->
                                                TreepOutlinedButton(
                                                    text = stringResource(R.string.trip_setup_routes),
                                                    onClick = action,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                            if (assignments.isEmpty()) onManageAssignments?.let { action ->
                                                TreepOutlinedButton(
                                                    text = stringResource(R.string.trip_setup_assignments),
                                                    onClick = action,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                        }
                                        if (error || routes.isEmpty() || assignments.isEmpty()) {
                                            TreepOutlinedButton(
                                                text = stringResource(R.string.trip_refresh_resources),
                                                enabled = !isBusy,
                                                leadingIcon = TreepIcons.Refresh,
                                                onClick = onRefreshResources,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                        if (selectedRoute == null || selectedAssignment == null) {
                                            Text(
                                                text = stringResource(R.string.trip_select_prerequisites),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = extended.muted,
                                            )
                                        }
                                        TreepButton(
                                            text = stringResource(R.string.trip_continue),
                                            enabled = !isBusy && selectedRoute != null && selectedAssignment != null,
                                            onClick = { onStepChange(1) },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                        1 -> item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = stringResource(R.string.trip_philippine_time),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extended.muted,
                                )
                                TreepCard {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        TripDateTimeField(draft.departure, stringResource(R.string.trip_departure), !isBusy) {
                                            onDraftChange(draft.copy(departure = it))
                                        }
                                        TripDateTimeField(draft.arrival, stringResource(R.string.trip_arrival), !isBusy) {
                                            onDraftChange(draft.copy(arrival = it))
                                        }
                                        TripDateTimeField(draft.cutoff, stringResource(R.string.trip_cutoff), !isBusy) {
                                            onDraftChange(draft.copy(cutoff = it))
                                        }
                                        TreepDivider()
                                        TreepTextField(
                                            value = draft.capacity,
                                            onValueChange = { onDraftChange(draft.copy(capacity = it.filter(Char::isDigit).take(9))) },
                                            label = stringResource(R.string.vehicle_capacity),
                                            leadingIcon = TreepIcons.Users,
                                            enabled = !isBusy,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        )
                                    }
                                }
                                if (!scheduleValid) {
                                    TreepInlineBanner(
                                        message = stringResource(R.string.trip_schedule_guidance),
                                        tone = TreepStatusTone.Warning,
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    TreepOutlinedButton(
                                        text = stringResource(R.string.vehicle_back),
                                        enabled = !isBusy,
                                        onClick = { onStepChange(0) },
                                        modifier = Modifier.weight(1f),
                                    )
                                    TreepButton(
                                        text = stringResource(R.string.trip_continue),
                                        enabled = !isBusy && scheduleValid,
                                        onClick = { onStepChange(2) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                        else -> item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                TreepCard {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = selectedRoute?.label.orEmpty(),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = extended.ink,
                                            )
                                            PartnerMetaRow(
                                                icon = TreepIcons.MapPin,
                                                text = selectedRoute?.stops?.joinToString(" → ").orEmpty(),
                                            )
                                        }
                                        if (!selectedRoute?.fareLabels.isNullOrEmpty()) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                selectedRoute.fareLabels.forEach {
                                                    Text(
                                                        text = it,
                                                        style = MaterialTheme.typography.bodySmall.withTabularNumerals(),
                                                        color = extended.muted,
                                                    )
                                                }
                                            }
                                        }
                                        TreepDivider()
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            PartnerMetaRow(
                                                icon = TreepIcons.Car,
                                                text = selectedAssignment?.label.orEmpty(),
                                                emphasized = true,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            PartnerSubtleTag(
                                                text = stringResource(R.string.vehicle_seats, capacity ?: 0),
                                                leadingIcon = TreepIcons.Users,
                                            )
                                        }
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(TreepRadii.input))
                                                .background(extended.subtleSurface)
                                                .border(TreepBorders.thin, extended.border, RoundedCornerShape(TreepRadii.input))
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            PartnerMetaRow(
                                                icon = TreepIcons.Clock,
                                                text = stringResource(R.string.trip_departure_summary, draft.departure),
                                                emphasized = true,
                                                iconTint = extended.brandBlue,
                                            )
                                            PartnerMetaRow(
                                                icon = TreepIcons.ArrowForward,
                                                text = stringResource(R.string.trip_arrival_summary, draft.arrival),
                                            )
                                            PartnerMetaRow(
                                                icon = TreepIcons.AlertCircle,
                                                text = stringResource(R.string.trip_cutoff_summary, draft.cutoff),
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    TreepOutlinedButton(
                                        text = stringResource(R.string.vehicle_back),
                                        enabled = !isBusy,
                                        onClick = { onStepChange(1) },
                                        modifier = Modifier.weight(1f),
                                    )
                                    TreepButton(
                                        text = stringResource(R.string.trip_save),
                                        enabled = !isBusy && selectedRoute != null && selectedAssignment != null && scheduleValid,
                                        onClick = {
                                            if (departure != null && arrival != null && cutoff != null && capacity != null) {
                                                onSaveDraft(draft, departure, arrival, cutoff, capacity)
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (embedded) {
            body()
        } else {
            TreepScaffold(
                topBar = {
                    TreepTopAppBar(
                        title = stringResource(R.string.trips_title),
                        onBack = onBack,
                        backContentDescription = stringResource(R.string.vehicle_back),
                        actions = {
                            if (draft == null) {
                                IconButton(onClick = onRefreshTrips, enabled = !isBusy) {
                                    Icon(
                                        imageVector = TreepIcons.Refresh,
                                        contentDescription = stringResource(R.string.vehicle_refresh),
                                        tint = extended.ink,
                                    )
                                }
                            }
                        },
                    )
                },
            ) {
                body()
            }
        }
        PartnerMutationLoadingOverlay(mutation = mutation)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TripDateTimeField(
    value: String,
    label: String,
    enabled: Boolean,
    initialPickingDate: Boolean = false,
    initialPickingTime: Boolean = false,
    onValueChange: (String) -> Unit,
) {
    var pickingDate by remember { mutableStateOf(initialPickingDate) }
    var pickingTime by remember { mutableStateOf(initialPickingTime) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    val current = value.takeIf { it.isNotBlank() }?.let {
        runCatching { LocalDateTime.parse(it, tripTimeFormat) }.getOrNull()
    }
    val dateState = rememberDatePickerState(
        initialSelectedDateMillis = current?.toLocalDate()?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
    )
    val timeState = rememberTimePickerState(
        initialHour = current?.hour ?: 12,
        initialMinute = current?.minute ?: 0,
        is24Hour = true,
    )
    PartnerDateTimePickerRow(
        label = label,
        value = value,
        enabled = enabled,
        onClick = { pickingDate = true },
    )
    if (pickingDate) {
        PartnerDatePickerModal(
            label = label,
            state = dateState,
            confirmText = stringResource(R.string.trip_choose_time),
            dismissText = stringResource(R.string.vehicle_cancel),
            onDismiss = { pickingDate = false },
            onConfirm = {
                dateState.selectedDateMillis?.let {
                    selectedDate = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    pickingTime = true
                }
                pickingDate = false
            },
        )
    }
    if (pickingTime) {
        PartnerTimePickerModal(
            label = label,
            state = timeState,
            confirmText = stringResource(R.string.trip_set_time),
            dismissText = stringResource(R.string.vehicle_cancel),
            onDismiss = { pickingTime = false },
            onConfirm = {
                selectedDate?.let { date ->
                    onValueChange(tripTimeFormat.format(date.atTime(timeState.hour, timeState.minute)))
                }
                pickingTime = false
            },
        )
    }
}
