package com.aedev.treep.partner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepButton
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.UUID

private data class Assignment(
    val id: String,
    val driver: String,
    val plate: String,
    val revision: Long,
    val active: Boolean,
)
private data class Choice(val id: String, val label: String)
private data class Page<T>(val rows: List<T> = emptyList(), val next: String? = null)

@Composable
internal fun DriverAssignmentScreen(operatorId: String, canManage: Boolean, viewModel: IdentityViewModel, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var assignments by remember(operatorId) { mutableStateOf(Page<Assignment>()) }
    var drivers by remember(operatorId) { mutableStateOf(Page<Choice>()) }
    var vehicles by remember(operatorId) { mutableStateOf(Page<Choice>()) }
    var creating by rememberSaveable(operatorId) { mutableStateOf(false) }
    var driver by rememberSaveable(operatorId) { mutableStateOf<String?>(null) }
    var plate by rememberSaveable(operatorId) { mutableStateOf<String?>(null) }
    var requestId by rememberSaveable(operatorId) { mutableStateOf(UUID.randomUUID().toString()) }
    var ending by remember(operatorId) { mutableStateOf<Assignment?>(null) }
    var busy by remember(operatorId) { mutableStateOf(true) }
    var error by remember(operatorId) { mutableStateOf(false) }
    var saved by remember(operatorId) { mutableStateOf(false) }

    suspend fun <T> load(name: String, key: String, page: Page<T>, append: Boolean, decode: (Map<*, *>) -> T?): Page<T> {
        val result = viewModel.call(name, mapOf("operatorId" to operatorId, "after" to if (append) page.next else null))
        val rows = (result[key] as List<*>).mapNotNull { decode(it as Map<*, *>) }
        return Page(if (append) (page.rows + rows).distinct() else rows, result["next"] as? String)
    }

    suspend fun loadAssignments(append: Boolean = false) {
        assignments = load("listOperatorDriverAssignments", "assignments", assignments, append) {
            Assignment(it["id"] as String, it["driverName"] as String, it["plate"] as String,
                (it["revision"] as Number).toLong(), it["status"] == "ACTIVE")
        }
    }

    suspend fun loadDrivers(append: Boolean = false) {
        drivers = load("listOperatorDrivers", "drivers", drivers, append) {
            if (it["eligible"] == true && it["assigned"] != true) Choice(it["uid"] as String, it["displayName"] as String)
            else null
        }
    }

    suspend fun loadVehicles(append: Boolean = false) {
        vehicles = load("listOperatorVehicles", "vehicles", vehicles, append) {
            if (it["status"] == "ACTIVE" && it["assigned"] != true) {
                Choice(it["plate"] as String, "${it["label"]} · ${it["plate"]}")
            } else null
        }
    }

    suspend fun refresh() {
        if (creating && canManage) {
            loadDrivers()
            loadVehicles()
        } else {
            loadAssignments()
        }
    }

    suspend fun request(action: suspend () -> Unit) {
        busy = true
        error = false
        saved = false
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

    LaunchedEffect(operatorId, canManage) { request { refresh() } }
    ending?.let { assignment ->
        AlertDialog(
            onDismissRequest = { ending = null },
            title = { Text(stringResource(R.string.assignment_end)) },
            text = { Text(stringResource(R.string.assignment_end_confirm, assignment.plate)) },
            confirmButton = {
                TreepButton(text = stringResource(R.string.assignment_end), onClick = {
                    ending = null
                    scope.launch {
                        request {
                            viewModel.call("endOperatorDriverAssignment", mapOf(
                                "operatorId" to operatorId, "assignmentId" to assignment.id,
                                "expectedRevision" to assignment.revision,
                            ))
                            saved = true
                            loadAssignments()
                        }
                    }
                })
            },
            dismissButton = {
                TreepOutlinedButton(text = stringResource(R.string.vehicle_cancel), onClick = { ending = null })
            },
        )
    }
    TreepScaffold(topBar = { TreepTopAppBar(title = stringResource(R.string.assignments_title)) }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = TreepSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                TreepOutlinedButton(text = stringResource(R.string.vehicle_back), onClick = onBack)
                TreepOutlinedButton(text = stringResource(R.string.vehicle_refresh), enabled = !busy,
                    onClick = { scope.launch { request { refresh() } } })
            }
            if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (error) item { Text(stringResource(R.string.assignment_error), color = MaterialTheme.colorScheme.error) }
            if (saved) item { Text(stringResource(R.string.assignment_saved)) }
            if (creating && canManage) {
                item { Text(stringResource(R.string.assignment_choose_driver)) }
                items(drivers.rows, key = { "driver-${it.id}" }) { option ->
                    FilterChip(
                        selected = driver == option.id,
                        onClick = { driver = option.id; requestId = UUID.randomUUID().toString() },
                        label = { Text(option.label.ifBlank { stringResource(R.string.driver_unnamed) }) },
                        enabled = !busy,
                    )
                }
                if (drivers.next != null) item {
                    TreepOutlinedButton(text = stringResource(R.string.assignment_more_drivers), enabled = !busy,
                        onClick = { scope.launch { request { loadDrivers(append = true) } } })
                }
                item { Text(stringResource(R.string.assignment_choose_vehicle)) }
                items(vehicles.rows, key = { "vehicle-${it.id}" }) { option ->
                    FilterChip(
                        selected = plate == option.id,
                        onClick = { plate = option.id; requestId = UUID.randomUUID().toString() },
                        label = { Text(option.label) },
                        enabled = !busy,
                    )
                }
                if (vehicles.next != null) item {
                    TreepOutlinedButton(text = stringResource(R.string.assignment_more_vehicles), enabled = !busy,
                        onClick = { scope.launch { request { loadVehicles(append = true) } } })
                }
                if (!busy && (drivers.rows.isEmpty() && drivers.next == null || vehicles.rows.isEmpty() && vehicles.next == null)) {
                    item { Text(stringResource(R.string.assignment_no_candidates)) }
                }
                item {
                    TreepButton(
                        text = stringResource(R.string.assignment_create),
                        enabled = !busy && drivers.rows.any { it.id == driver } && vehicles.rows.any { it.id == plate },
                        onClick = {
                            scope.launch {
                                request {
                                    viewModel.call("createOperatorDriverAssignment", mapOf(
                                        "operatorId" to operatorId, "requestId" to requestId,
                                        "driverUid" to driver, "plate" to plate,
                                    ))
                                    creating = false
                                    saved = true
                                    loadAssignments()
                                }
                            }
                        },
                    )
                    TreepOutlinedButton(text = stringResource(R.string.vehicle_cancel), enabled = !busy,
                        onClick = {
                            creating = false
                            scope.launch { request { loadAssignments() } }
                        })
                }
            } else {
                if (canManage) item {
                    TreepButton(text = stringResource(R.string.assignment_create), enabled = !busy, onClick = {
                        driver = null
                        plate = null
                        requestId = UUID.randomUUID().toString()
                        creating = true
                        scope.launch { request { refresh() } }
                    })
                }
                if (!busy && !error && assignments.rows.isEmpty()) item { Text(stringResource(R.string.assignments_empty)) }
                items(assignments.rows, key = { it.id }) { assignment ->
                    TreepCard {
                        Text(assignment.driver.ifBlank { stringResource(R.string.driver_unnamed) })
                        Text(assignment.plate)
                        Text(stringResource(if (assignment.active) R.string.vehicle_active else R.string.assignment_ended))
                        if (canManage && assignment.active) {
                            TreepOutlinedButton(text = stringResource(R.string.assignment_end), enabled = !busy,
                                onClick = { ending = assignment })
                        }
                    }
                }
                if (assignments.next != null) item {
                    TreepOutlinedButton(text = stringResource(R.string.vehicle_next), enabled = !busy,
                        onClick = { scope.launch { request { loadAssignments(append = true) } } })
                }
            }
        }
    }
}
