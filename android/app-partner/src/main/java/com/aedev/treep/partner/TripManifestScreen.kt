package com.aedev.treep.partner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private data class ManifestPassenger(
    val id: String,
    val name: String,
    val seats: Long,
    val pickup: String?,
    val dropoff: String?,
    val cancelled: Boolean,
)
private data class Manifest(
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
    var busy by remember(operatorId, tripId) { mutableStateOf(true) }
    var error by remember(operatorId, tripId) { mutableStateOf(false) }

    suspend fun load(after: String? = null) {
        busy = true
        error = false
        try {
            val result = viewModel.call("getOperatorTripManifest", mapOf("operatorId" to operatorId, "tripId" to tripId, "after" to after))
            val trip = result["trip"] as Map<*, *>
            val passengers = (result["passengers"] as List<*>).map {
                val row = it as Map<*, *>
                ManifestPassenger(
                    row["id"] as String, row["passengerName"] as String, (row["seats"] as Number).toLong(),
                    row["pickup"] as? String, row["dropoff"] as? String, row["status"] == "CANCELLED",
                )
            }
            manifest = Manifest(
                trip["name"] as String, trip["driverName"] as String, trip["plate"] as String,
                (trip["departureAt"] as Number).toLong(), (trip["bookedSeats"] as Number).toLong(),
                (trip["availableSeats"] as Number).toLong(),
                if (after == null) passengers else (manifest?.passengers.orEmpty() + passengers).distinctBy { it.id },
                result["next"] as? String,
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            manifest = null
            error = true
        } finally {
            busy = false
        }
    }

    LaunchedEffect(operatorId, tripId) { load() }
    TreepScaffold(topBar = { TreepTopAppBar(title = stringResource(R.string.manifest_title)) }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = TreepSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                TreepOutlinedButton(text = stringResource(R.string.vehicle_back), onClick = onBack)
                TreepOutlinedButton(text = stringResource(R.string.vehicle_refresh), enabled = !busy, onClick = { scope.launch { load() } })
            }
            if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (error) item { Text(stringResource(R.string.manifest_error), color = MaterialTheme.colorScheme.error) }
            manifest?.let { data ->
                item {
                    TreepCard {
                        Text(data.name, style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.trip_departure_summary, displayTripTime(data.departure)))
                        Text("${data.driver} · ${data.plate}")
                        Text(stringResource(R.string.manifest_capacity, data.booked, data.available))
                    }
                }
                if (data.passengers.isEmpty() && data.next == null) item { Text(stringResource(R.string.manifest_empty)) }
                items(data.passengers, key = { it.id }) { passenger ->
                    TreepCard {
                        Text(passenger.name, style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.vehicle_seats, passenger.seats))
                        passenger.pickup?.let { Text(stringResource(R.string.manifest_pickup, it)) }
                        passenger.dropoff?.let { Text(stringResource(R.string.manifest_dropoff, it)) }
                        Text(stringResource(if (passenger.cancelled) R.string.manual_cancelled else R.string.manual_confirmed))
                    }
                }
                data.next?.let { cursor ->
                    item { TreepOutlinedButton(text = stringResource(R.string.vehicle_next), enabled = !busy, onClick = { scope.launch { load(cursor) } }) }
                }
            }
        }
    }
}
