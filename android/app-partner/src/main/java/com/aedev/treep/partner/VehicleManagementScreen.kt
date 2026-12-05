package com.aedev.treep.partner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import java.util.Locale

private data class Vehicle(
    val plate: String,
    val label: String,
    val seats: Long,
    val revision: Long,
    val active: Boolean,
)

@Composable
internal fun VehicleManagementScreen(operatorId: String, viewModel: IdentityViewModel, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var vehicles by remember(operatorId) { mutableStateOf<List<Vehicle>?>(null) }
    var next by remember(operatorId) { mutableStateOf<String?>(null) }
    var busy by remember(operatorId) { mutableStateOf(true) }
    var failed by remember(operatorId) { mutableStateOf(false) }
    var saved by rememberSaveable(operatorId) { mutableStateOf(false) }
    var editing by rememberSaveable(operatorId) { mutableStateOf(false) }
    var plate by rememberSaveable(operatorId) { mutableStateOf("") }
    var label by rememberSaveable(operatorId) { mutableStateOf("") }
    var capacity by rememberSaveable(operatorId) { mutableStateOf("") }
    var revision by rememberSaveable(operatorId) { mutableLongStateOf(0L) }
    var active by rememberSaveable(operatorId) { mutableStateOf(true) }

    suspend fun load(after: String? = null) {
        val page = viewModel.call("listOperatorVehicles", mapOf("operatorId" to operatorId, "after" to after))
        val decoded = (page["vehicles"] as List<*>).map { value ->
            val item = value as Map<*, *>
            Vehicle(
                plate = item["plate"] as String,
                label = item["label"] as String,
                seats = (item["seatCapacity"] as Number).toLong(),
                revision = (item["revision"] as Number).toLong(),
                active = item["status"] == "ACTIVE",
            )
        }
        vehicles = if (after == null) decoded else (vehicles.orEmpty() + decoded).distinctBy { it.plate }
        next = page["next"] as? String
    }

    suspend fun runRequest(action: suspend () -> Unit) {
        busy = true
        failed = false
        try {
            action()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        } finally {
            busy = false
        }
    }

    fun edit(vehicle: Vehicle?) {
        failed = false
        saved = false
        plate = vehicle?.plate.orEmpty()
        label = vehicle?.label.orEmpty()
        capacity = vehicle?.seats?.toString().orEmpty()
        revision = vehicle?.revision ?: 0
        active = vehicle?.active ?: true
        editing = true
    }

    LaunchedEffect(operatorId) { runRequest { load() } }
    TreepScaffold(
        topBar = { TreepTopAppBar(title = stringResource(R.string.vehicles_title)) },
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = TreepSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                TreepOutlinedButton(text = stringResource(R.string.vehicle_back), onClick = onBack)
            }
            if (failed) {
                item { Text(stringResource(R.string.vehicle_error), color = MaterialTheme.colorScheme.error) }
            }
            if (saved) {
                item { Text(stringResource(R.string.vehicle_saved)) }
            }
            if (busy) {
                item { androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth()) }
            }
            if (editing) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(if (revision == 0L) R.string.vehicle_add else R.string.vehicle_edit))
                        TreepTextField(plate, { plate = it }, stringResource(R.string.vehicle_plate), enabled = !busy, readOnly = revision > 0)
                        TreepTextField(label, { label = it }, stringResource(R.string.vehicle_label), enabled = !busy)
                        TreepTextField(
                            capacity, { capacity = it }, stringResource(R.string.vehicle_capacity),
                            enabled = !busy, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                        if (revision > 0) {
                            androidx.compose.material3.FilterChip(
                                selected = active,
                                onClick = { active = !active },
                                label = { Text(stringResource(if (active) R.string.vehicle_active else R.string.vehicle_inactive)) },
                                enabled = !busy,
                            )
                        }
                        val seats = capacity.toIntOrNull()
                        val validPlate = plate.trim().uppercase(Locale.ROOT).replace(Regex("[ -]"), "")
                            .matches(Regex("[A-Z0-9]{3,16}"))
                        TreepButton(
                            text = stringResource(R.string.vehicle_save),
                            enabled = !busy && plate.trim().length <= 24 && validPlate &&
                                label.trim().length in 1..80 && seats != null && seats > 0,
                            onClick = {
                                scope.launch {
                                    runRequest {
                                        viewModel.call(
                                            "saveOperatorVehicle",
                                            mapOf("operatorId" to operatorId, "plate" to plate, "label" to label,
                                                "seatCapacity" to seats, "expectedRevision" to revision,
                                                "status" to if (active) "ACTIVE" else "INACTIVE"),
                                        )
                                        editing = false
                                        saved = true
                                        vehicles = null
                                        next = null
                                        load()
                                    }
                                }
                            },
                        )
                        TreepOutlinedButton(
                            text = stringResource(R.string.vehicle_cancel),
                            enabled = !busy,
                            onClick = { editing = false; failed = false },
                        )
                    }
                }
            } else {
                item {
                    TreepButton(text = stringResource(R.string.vehicle_add), enabled = !busy && vehicles != null, onClick = { edit(null) })
                }
                item {
                    TreepOutlinedButton(text = stringResource(R.string.vehicle_refresh), enabled = !busy,
                        onClick = { scope.launch { runRequest { vehicles = null; next = null; load() } } })
                }
                if (vehicles?.isEmpty() == true) {
                    item { Text(stringResource(R.string.vehicle_empty)) }
                }
                items(vehicles.orEmpty(), key = { it.plate }) { vehicle ->
                    TreepCard {
                        Text(vehicle.label, style = MaterialTheme.typography.titleMedium)
                        Text(vehicle.plate)
                        Text(stringResource(R.string.vehicle_seats, vehicle.seats))
                        Text(stringResource(if (vehicle.active) R.string.vehicle_active else R.string.vehicle_inactive))
                        TreepOutlinedButton(text = stringResource(R.string.vehicle_edit), enabled = !busy, onClick = { edit(vehicle) })
                    }
                }
                next?.let { cursor ->
                    item {
                        TreepOutlinedButton(text = stringResource(R.string.vehicle_next), enabled = !busy,
                            onClick = { scope.launch { runRequest { load(cursor) } } })
                    }
                }
            }
        }
    }
}
