package com.aedev.treep.partner

import androidx.compose.foundation.layout.fillMaxWidth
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
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private data class OperationsSummary(
    val vehicles: Long, val drivers: Long, val routes: Long, val scheduled: Long,
    val published: Long, val bookings: Long, val available: Long, val hasTurnaround: Boolean,
)

@Composable
internal fun PartnerOperationsSummary(operatorId: String, viewModel: IdentityViewModel) {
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
            summary = null
            error = true
        } finally {
            loading = false
        }
    }
    LaunchedEffect(operatorId) { load() }
    TreepCard {
        Text(stringResource(R.string.ops_summary), style = MaterialTheme.typography.titleMedium)
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (error) Text(stringResource(R.string.ops_error), color = MaterialTheme.colorScheme.error)
        summary?.let { data ->
            Text(stringResource(R.string.ops_vehicles, data.vehicles))
            Text(stringResource(R.string.ops_drivers, data.drivers))
            Text(stringResource(R.string.ops_scheduled, data.scheduled))
            Text(stringResource(R.string.ops_published, data.published))
            Text(stringResource(R.string.ops_bookings, data.bookings))
            Text(stringResource(R.string.ops_available, data.available))
            if (data.vehicles == 0L) Text(stringResource(R.string.ops_no_vehicles))
            if (data.drivers == 0L) Text(stringResource(R.string.ops_no_drivers))
            if (data.routes == 0L) Text(stringResource(R.string.ops_no_routes))
            if (!data.hasTurnaround) Text(stringResource(R.string.ops_no_turnaround))
        }
        TreepOutlinedButton(text = stringResource(R.string.vehicle_refresh), enabled = !loading, onClick = { scope.launch { load() } })
    }
}
