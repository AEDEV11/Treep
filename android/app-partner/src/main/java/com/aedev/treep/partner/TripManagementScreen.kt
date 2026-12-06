package com.aedev.treep.partner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepButton
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepTextField
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale
import java.util.UUID

private val manila = ZoneId.of("Asia/Manila")
private val tripTimeFormat = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm", Locale.ROOT)
    .withResolverStyle(ResolverStyle.STRICT)

private fun parseTripTime(value: String): Long? = try {
    LocalDateTime.parse(value.trim(), tripTimeFormat).atZone(manila).toInstant().toEpochMilli()
} catch (_: DateTimeParseException) {
    null
}

internal fun displayTripTime(value: Long) = tripTimeFormat.format(Instant.ofEpochMilli(value).atZone(manila))

private data class TripRow(
    val id: String, val routeId: String, val routeName: String, val routeRevision: Long,
    val assignmentId: String, val driver: String, val plate: String,
    val departure: Long, val arrival: Long, val cutoff: Long,
    val capacity: Long, val status: String, val revision: Long,
)
private data class TripDraft(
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

private data class TripOption(val id: String, val label: String, val revision: Long = 0, val fareLabels: List<String> = emptyList())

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
) {
    val scope = rememberCoroutineScope()
    var trips by remember(operatorId) { mutableStateOf<List<TripRow>?>(null) }
    var routes by remember(operatorId) { mutableStateOf(emptyList<TripOption>()) }
    var assignments by remember(operatorId) { mutableStateOf(emptyList<TripOption>()) }
    var nextTrip by remember(operatorId) { mutableStateOf<String?>(null) }
    var nextRoute by remember(operatorId) { mutableStateOf<String?>(null) }
    var nextAssignment by remember(operatorId) { mutableStateOf<String?>(null) }
    var draft by rememberSaveable(operatorId, stateSaver = tripDraftSaver) { mutableStateOf<TripDraft?>(null) }
    var cancelling by remember(operatorId) { mutableStateOf<TripRow?>(null) }
    var reason by remember(operatorId) { mutableStateOf("") }
    var busy by remember(operatorId) { mutableStateOf(true) }
    var error by remember(operatorId) { mutableStateOf(false) }
    var saved by remember(operatorId) { mutableStateOf(false) }

    suspend fun loadTrips(after: String? = null) {
        val result = viewModel.call("listOperatorTrips", mapOf("operatorId" to operatorId, "after" to after))
        val rows = (result["trips"] as List<*>).map {
            val row = it as Map<*, *>
            TripRow(
                row["id"] as String, row["routeId"] as String, row["routeName"] as String,
                (row["routeRevision"] as Number).toLong(), row["assignmentId"] as String,
                row["driverName"] as String, row["plate"] as String, (row["departureAt"] as Number).toLong(),
                (row["arrivalAt"] as Number).toLong(), (row["cutoffAt"] as Number).toLong(),
                (row["capacity"] as Number).toLong(), row["status"] as String, (row["revision"] as Number).toLong(),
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
                "$pickup → $dropoff · PHP ${fare["centavos"].let { cents ->
                    BigDecimal.valueOf((cents as Number).toLong(), 2).toPlainString()
                }}"
            }
            TripOption(row["id"] as String, row["name"] as String, (row["revision"] as Number).toLong(), fares)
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

    fun runRequest(action: suspend () -> Unit) {
        if (busy) return
        busy = true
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
                busy = false
            }
        }
    }

    fun openDraft(value: TripDraft) {
        draft = value
        runRequest {
            loadRoutes()
            loadAssignments()
        }
    }

    LaunchedEffect(operatorId) {
        busy = false
        runRequest { loadTrips() }
    }
    cancelling?.let { trip ->
        AlertDialog(
            onDismissRequest = { cancelling = null },
            title = { Text(stringResource(R.string.trip_cancel)) },
            text = {
                TreepTextField(reason, { reason = it.take(500) }, stringResource(R.string.trip_cancel_reason), enabled = !busy)
            },
            confirmButton = {
                TreepButton(text = stringResource(R.string.trip_cancel), enabled = !busy && reason.isNotBlank(), onClick = {
                    cancelling = null
                    runRequest {
                        viewModel.call("cancelOperatorTrip", mapOf(
                            "operatorId" to operatorId, "tripId" to trip.id, "expectedRevision" to trip.revision, "reason" to reason,
                        ))
                        saved = true
                        loadTrips()
                    }
                })
            },
            dismissButton = {
                TreepOutlinedButton(text = stringResource(R.string.vehicle_back), onClick = { cancelling = null })
            },
        )
    }
    TreepScaffold(topBar = { TreepTopAppBar(title = stringResource(R.string.trips_title)) }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = TreepSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { TreepOutlinedButton(text = stringResource(R.string.vehicle_back), onClick = onBack) }
            if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (saved) item { Text(stringResource(R.string.trip_saved)) }
            if (error) item { Text(stringResource(R.string.trip_error), color = MaterialTheme.colorScheme.error) }
            val form = draft
            if (form == null) {
                item {
                    if (canManage) TreepButton(text = stringResource(R.string.trip_create), enabled = !busy, onClick = { openDraft(TripDraft()) })
                    TreepOutlinedButton(text = stringResource(R.string.vehicle_refresh), enabled = !busy,
                        onClick = { runRequest { loadTrips() } })
                }
                if (trips?.isEmpty() == true) item { Text(stringResource(R.string.trips_empty)) }
                items(trips.orEmpty(), key = { it.id }) { trip ->
                    TreepCard {
                        Text(trip.routeName, style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.trip_departure_summary, displayTripTime(trip.departure)))
                        Text("${trip.driver} · ${trip.plate}")
                        Text(stringResource(R.string.vehicle_seats, trip.capacity))
                        Text(stringResource(when (trip.status) {
                            "DRAFT" -> R.string.trip_draft
                            "PUBLISHED" -> R.string.trip_published
                            "BOOKING_CLOSED" -> R.string.trip_booking_closed
                            else -> R.string.trip_cancelled
                        }))
                        if (canManage && trip.status == "DRAFT") {
                            TreepOutlinedButton(text = stringResource(R.string.trip_edit), enabled = !busy, onClick = {
                                openDraft(TripDraft(
                                    trip.id, trip.revision, trip.routeId, trip.routeRevision, trip.assignmentId,
                                    displayTripTime(trip.departure), displayTripTime(trip.arrival), displayTripTime(trip.cutoff),
                                    trip.capacity.toString(),
                                ))
                            })
                            TreepButton(text = stringResource(R.string.trip_publish), enabled = !busy, onClick = {
                                runRequest {
                                    viewModel.call("publishOperatorTrip", mapOf(
                                        "operatorId" to operatorId, "tripId" to trip.id, "expectedRevision" to trip.revision,
                                    ))
                                    saved = true
                                    loadTrips()
                                }
                            })
                        }
                        if (trip.status != "DRAFT") {
                            TreepOutlinedButton(text = stringResource(R.string.manifest_title), enabled = !busy, onClick = { onManifest(trip.id) })
                        }
                        if (canManage && trip.status in setOf("PUBLISHED", "BOOKING_CLOSED", "CANCELLED")) {
                            TreepOutlinedButton(text = stringResource(R.string.manual_title), enabled = !busy, onClick = { onBookings(trip.id) })
                        }
                        if (canManage && trip.status in setOf("DRAFT", "PUBLISHED", "BOOKING_CLOSED")) {
                            TreepOutlinedButton(text = stringResource(R.string.trip_cancel), enabled = !busy, onClick = {
                                reason = ""
                                cancelling = trip
                            })
                        }
                    }
                }
                nextTrip?.let { cursor ->
                    item { TreepOutlinedButton(text = stringResource(R.string.vehicle_next), enabled = !busy,
                        onClick = { runRequest { loadTrips(cursor) } }) }
                }
            } else {
                item { Text(stringResource(R.string.trip_choose_route)) }
                items(routes, key = { "route-${it.id}" }) { route ->
                    FilterChip(
                        selected = form.routeId == route.id && form.routeRevision == route.revision, enabled = !busy,
                        onClick = { draft = form.copy(routeId = route.id, routeRevision = route.revision) },
                        label = { Text(route.label) },
                    )
                    if (form.routeId == route.id && form.routeRevision == route.revision) route.fareLabels.forEach { Text(it) }
                }
                nextRoute?.let { cursor ->
                    item { TreepOutlinedButton(text = stringResource(R.string.trip_more_routes), enabled = !busy,
                        onClick = { runRequest { loadRoutes(cursor) } }) }
                }
                item { Text(stringResource(R.string.trip_choose_assignment)) }
                items(assignments, key = { "assignment-${it.id}" }) { assignment ->
                    FilterChip(
                        selected = form.assignmentId == assignment.id, enabled = !busy,
                        onClick = { draft = form.copy(assignmentId = assignment.id) }, label = { Text(assignment.label) },
                    )
                }
                nextAssignment?.let { cursor ->
                    item { TreepOutlinedButton(text = stringResource(R.string.trip_more_assignments), enabled = !busy,
                        onClick = { runRequest { loadAssignments(cursor) } }) }
                }
                item {
                    val missingRoutes = routes.isEmpty() && nextRoute == null
                    val missingAssignments = assignments.isEmpty() && nextAssignment == null
                    if (!busy && !error && (missingRoutes || missingAssignments)) {
                        Text(stringResource(R.string.trip_no_resources))
                        if (canManage && missingRoutes) {
                            onManageRoutes?.let { action ->
                                TreepOutlinedButton(
                                    text = stringResource(R.string.trip_setup_routes),
                                    enabled = !busy,
                                    onClick = action,
                                )
                            }
                        }
                        if (canManage && missingAssignments) {
                            onManageAssignments?.let { action ->
                                TreepOutlinedButton(
                                    text = stringResource(R.string.trip_setup_assignments),
                                    enabled = !busy,
                                    onClick = action,
                                )
                            }
                        }
                        TreepOutlinedButton(
                            text = stringResource(R.string.trip_refresh_resources),
                            enabled = !busy,
                            onClick = { runRequest { loadRoutes(); loadAssignments() } },
                        )
                    }
                    if (error) TreepOutlinedButton(text = stringResource(R.string.vehicle_refresh), enabled = !busy,
                        onClick = { runRequest { loadRoutes(); loadAssignments() } })
                    Text(stringResource(R.string.trip_time_format))
                    TreepTextField(form.departure, { draft = form.copy(departure = it.take(16)) },
                        stringResource(R.string.trip_departure), enabled = !busy)
                    TreepTextField(form.arrival, { draft = form.copy(arrival = it.take(16)) },
                        stringResource(R.string.trip_arrival), enabled = !busy)
                    TreepTextField(form.cutoff, { draft = form.copy(cutoff = it.take(16)) },
                        stringResource(R.string.trip_cutoff), enabled = !busy)
                    TreepTextField(form.capacity, { draft = form.copy(capacity = it.filter(Char::isDigit).take(9)) },
                        stringResource(R.string.vehicle_capacity), enabled = !busy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    val departure = parseTripTime(form.departure)
                    val arrival = parseTripTime(form.arrival)
                    val cutoff = parseTripTime(form.cutoff)
                    val capacity = form.capacity.toLongOrNull()
                    TreepButton(text = stringResource(R.string.trip_save), enabled = !busy &&
                        routes.any { it.id == form.routeId && it.revision == form.routeRevision } &&
                        assignments.any { it.id == form.assignmentId } && departure != null && arrival != null &&
                        cutoff != null && arrival > departure && cutoff <= departure && capacity != null && capacity > 0,
                        onClick = {
                            runRequest {
                                viewModel.call("saveOperatorTripDraft", mapOf(
                                    "operatorId" to operatorId, "tripId" to form.id, "expectedRevision" to form.revision,
                                    "routeId" to form.routeId, "routeRevision" to form.routeRevision,
                                    "assignmentId" to form.assignmentId, "departureAt" to departure, "arrivalAt" to arrival,
                                    "cutoffAt" to cutoff, "capacity" to capacity,
                                ))
                                draft = null
                                saved = true
                                loadTrips()
                            }
                        })
                    TreepOutlinedButton(text = stringResource(R.string.vehicle_cancel), enabled = !busy, onClick = { draft = null })
                }
            }
        }
    }
}
