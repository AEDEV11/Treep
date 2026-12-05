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
import java.util.UUID

private data class ManualFare(val from: Int, val to: Int, val pickup: String, val dropoff: String, val cents: Long)
private data class ManualBooking(
    val id: String = UUID.randomUUID().toString(),
    val revision: Long = 0,
    val name: String = "",
    val contact: String = "",
    val pickup: String = "",
    val dropoff: String = "",
    val from: Int? = null,
    val to: Int? = null,
    val seats: String = "1",
    val totalFare: Long = 0,
    val cancelled: Boolean = false,
)
private data class ManualBookingPage(
    val name: String, val available: Long, val capacity: Long, val editable: Boolean,
    val fares: List<ManualFare>, val bookings: List<ManualBooking>, val next: String?,
)

@Composable
internal fun ManualBookingScreen(operatorId: String, tripId: String, viewModel: IdentityViewModel, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var page by remember(tripId) { mutableStateOf<ManualBookingPage?>(null) }
    var draft by remember(tripId) { mutableStateOf<ManualBooking?>(null) }
    var cancelling by remember(tripId) { mutableStateOf<ManualBooking?>(null) }
    var busy by remember(tripId) { mutableStateOf(false) }
    var error by remember(tripId) { mutableStateOf(false) }
    var saved by remember(tripId) { mutableStateOf(false) }
    val context = mapOf("operatorId" to operatorId, "tripId" to tripId)

    suspend fun load(after: String? = null) {
        val result = viewModel.call("listOperatorManualBookings", context + ("after" to after))
        val trip = result["trip"] as Map<*, *>
        val stops = (trip["stops"] as List<*>).map { (it as Map<*, *>)["label"] as String }
        val fares = (trip["fares"] as List<*>).map {
            val fare = it as Map<*, *>
            val from = (fare["from"] as Number).toInt()
            val to = (fare["to"] as Number).toInt()
            ManualFare(from, to, stops[from], stops[to], (fare["centavos"] as Number).toLong())
        }
        val bookings = (result["bookings"] as List<*>).map {
            val row = it as Map<*, *>
            ManualBooking(
                row["id"] as String, (row["revision"] as Number).toLong(), row["passengerName"] as String,
                row["contact"] as String, row["pickup"] as String, row["dropoff"] as String,
                (row["from"] as Number).toInt(), (row["to"] as Number).toInt(),
                (row["seats"] as Number).toLong().toString(), (row["totalFareCentavos"] as Number).toLong(),
                row["status"] == "CANCELLED",
            )
        }
        page = ManualBookingPage(
            name = trip["name"] as String, available = (trip["availableSeats"] as Number).toLong(),
            capacity = (trip["capacity"] as Number).toLong(),
            editable = trip["status"] in setOf("PUBLISHED", "BOOKING_CLOSED") &&
                (trip["departureAt"] as Number).toLong() > System.currentTimeMillis(),
            fares = fares, bookings = if (after == null) bookings else (page?.bookings.orEmpty() + bookings).distinctBy { it.id },
            next = result["next"] as? String,
        )
    }

    fun request(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = false
        saved = false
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

    LaunchedEffect(operatorId, tripId) { request { load() } }
    cancelling?.let { booking ->
        AlertDialog(
            onDismissRequest = { cancelling = null },
            title = { Text(stringResource(R.string.manual_cancel_booking)) },
            text = { Text(stringResource(R.string.manual_cancel_confirm, booking.name)) },
            confirmButton = {
                TreepButton(text = stringResource(R.string.manual_cancel_booking), enabled = !busy, onClick = {
                    cancelling = null
                    request {
                        viewModel.call("cancelOperatorManualBooking", context + mapOf(
                            "bookingId" to booking.id, "expectedRevision" to booking.revision,
                        ))
                        saved = true
                        load()
                    }
                })
            },
            dismissButton = { TreepOutlinedButton(text = stringResource(R.string.vehicle_back), onClick = { cancelling = null }) },
        )
    }

    TreepScaffold(topBar = { TreepTopAppBar(title = stringResource(R.string.manual_title)) }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = TreepSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                TreepOutlinedButton(text = stringResource(R.string.vehicle_back), onClick = onBack)
                TreepOutlinedButton(text = stringResource(R.string.vehicle_refresh), enabled = !busy, onClick = { request { load() } })
            }
            if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (error) item { Text(stringResource(R.string.manual_error), color = MaterialTheme.colorScheme.error) }
            if (saved) item { Text(stringResource(R.string.manual_saved)) }
            val loaded = page
            if (loaded != null) {
                item {
                    Text(loaded.name, style = MaterialTheme.typography.titleMedium)
                    if (loaded.editable) Text(stringResource(R.string.manual_availability, loaded.available, loaded.capacity))
                }
                val form = draft
                if (form == null) {
                    if (loaded.editable) item {
                        TreepButton(text = stringResource(R.string.manual_add), enabled = !busy && loaded.available > 0, onClick = { draft = ManualBooking() })
                    }
                    if (loaded.bookings.isEmpty()) item { Text(stringResource(R.string.manual_empty)) }
                    items(loaded.bookings, key = { it.id }) { booking ->
                        TreepCard {
                            Text(booking.name, style = MaterialTheme.typography.titleMedium)
                            Text(booking.pickup)
                            Text(booking.dropoff)
                            Text(stringResource(R.string.manual_seats, booking.seats))
                            Text(stringResource(R.string.manual_fare, BigDecimal.valueOf(booking.totalFare, 2).toPlainString()))
                            Text(stringResource(if (booking.cancelled) R.string.manual_cancelled else R.string.manual_confirmed))
                            if (loaded.editable && !booking.cancelled) {
                                TreepOutlinedButton(text = stringResource(R.string.manual_edit), enabled = !busy, onClick = { draft = booking })
                                TreepOutlinedButton(text = stringResource(R.string.manual_cancel_booking), enabled = !busy, onClick = { cancelling = booking })
                            }
                        }
                    }
                    loaded.next?.let { cursor ->
                        item { TreepOutlinedButton(text = stringResource(R.string.vehicle_next), enabled = !busy, onClick = { request { load(cursor) } }) }
                    }
                } else {
                    item {
                        TreepTextField(form.name, { draft = form.copy(name = it.take(100)) }, stringResource(R.string.manual_name), enabled = !busy)
                        TreepTextField(form.contact, { draft = form.copy(contact = it.take(32)) }, stringResource(R.string.manual_contact),
                            enabled = !busy, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                        TreepTextField(form.pickup, { draft = form.copy(pickup = it.take(200)) }, stringResource(R.string.manual_pickup), enabled = !busy)
                        TreepTextField(form.dropoff, { draft = form.copy(dropoff = it.take(200)) }, stringResource(R.string.manual_dropoff), enabled = !busy)
                        TreepTextField(form.seats, { draft = form.copy(seats = it.filter(Char::isDigit).take(9)) },
                            stringResource(R.string.vehicle_capacity), enabled = !busy,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        Text(stringResource(R.string.manual_choose_fare))
                    }
                    items(loaded.fares, key = { "${it.from}-${it.to}" }) { fare ->
                        FilterChip(
                            selected = form.from == fare.from && form.to == fare.to, enabled = !busy && form.revision == 0L,
                            onClick = { draft = form.copy(from = fare.from, to = fare.to) },
                            label = { Text(stringResource(R.string.manual_fare_pair, fare.pickup, fare.dropoff,
                                BigDecimal.valueOf(fare.cents, 2).toPlainString())) },
                        )
                    }
                    item {
                        val seats = form.seats.toLongOrNull()
                        TreepButton(text = stringResource(R.string.manual_save), enabled = !busy && loaded.editable &&
                            form.name.isNotBlank() && form.pickup.isNotBlank() && form.dropoff.isNotBlank() &&
                            form.from != null && form.to != null && seats != null && seats > 0, onClick = {
                            request {
                                viewModel.call("saveOperatorManualBooking", context + mapOf(
                                    "bookingId" to form.id, "expectedRevision" to form.revision, "passengerName" to form.name,
                                    "contact" to form.contact, "pickup" to form.pickup, "dropoff" to form.dropoff,
                                    "from" to form.from, "to" to form.to, "seats" to seats,
                                ))
                                draft = null
                                saved = true
                                load()
                            }
                        })
                        TreepOutlinedButton(text = stringResource(R.string.vehicle_cancel), enabled = !busy, onClick = { draft = null })
                    }
                }
            }
        }
    }
}
