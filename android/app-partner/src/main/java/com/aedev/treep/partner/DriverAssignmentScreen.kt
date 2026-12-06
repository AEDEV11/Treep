package com.aedev.treep.partner

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepAvatar
import com.aedev.treep.core.designsystem.TreepButton
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepEmptyState
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepInlineBanner
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepStatusBadge
import com.aedev.treep.core.designsystem.TreepStatusTone
import com.aedev.treep.core.designsystem.TreepTextAction
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.UUID

internal data class Assignment(
    val id: String,
    val driver: String,
    val plate: String,
    val revision: Long,
    val active: Boolean,
)
internal data class AssignmentChoice(val id: String, val label: String, val seats: Long? = null)
internal data class AssignmentPage<T>(val rows: List<T> = emptyList(), val next: String? = null)

@Composable
internal fun DriverAssignmentScreen(operatorId: String, canManage: Boolean, viewModel: IdentityViewModel, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var assignments by remember(operatorId) { mutableStateOf(AssignmentPage<Assignment>()) }
    var drivers by remember(operatorId) { mutableStateOf(AssignmentPage<AssignmentChoice>()) }
    var vehicles by remember(operatorId) { mutableStateOf(AssignmentPage<AssignmentChoice>()) }
    var creating by rememberSaveable(operatorId) { mutableStateOf(false) }
    var driver by rememberSaveable(operatorId) { mutableStateOf<String?>(null) }
    var plate by rememberSaveable(operatorId) { mutableStateOf<String?>(null) }
    var requestId by rememberSaveable(operatorId) { mutableStateOf(UUID.randomUUID().toString()) }
    var ending by remember(operatorId) { mutableStateOf<Assignment?>(null) }
    var loading by remember(operatorId) { mutableStateOf(true) }
    var loadingMore by remember(operatorId) { mutableStateOf(false) }
    var mutation by remember(operatorId) { mutableStateOf<PartnerMutationState?>(null) }
    var error by remember(operatorId) { mutableStateOf(false) }
    var saved by remember(operatorId) { mutableStateOf(false) }

    suspend fun <T> load(name: String, key: String, page: AssignmentPage<T>, append: Boolean, decode: (Map<*, *>) -> T?): AssignmentPage<T> {
        val result = viewModel.call(name, mapOf("operatorId" to operatorId, "after" to if (append) page.next else null))
        val rows = (result[key] as List<*>).mapNotNull { decode(it as Map<*, *>) }
        return AssignmentPage(if (append) (page.rows + rows).distinct() else rows, result["next"] as? String)
    }

    suspend fun loadAssignments(append: Boolean = false) {
        assignments = load("listOperatorDriverAssignments", "assignments", assignments, append) {
            Assignment(
                it["id"] as String,
                it["driverName"] as String,
                it["plate"] as String,
                (it["revision"] as Number).toLong(),
                it["status"] == "ACTIVE",
            )
        }
    }

    suspend fun loadDrivers(append: Boolean = false) {
        drivers = load("listOperatorDrivers", "drivers", drivers, append) {
            if (it["eligible"] == true && it["assigned"] != true) AssignmentChoice(it["uid"] as String, it["displayName"] as String)
            else null
        }
    }

    suspend fun loadVehicles(append: Boolean = false) {
        vehicles = load("listOperatorVehicles", "vehicles", vehicles, append) {
            if (it["status"] == "ACTIVE" && it["assigned"] != true) {
                AssignmentChoice(it["plate"] as String, "${it["label"]} · ${it["plate"]}", (it["seatCapacity"] as? Number)?.toLong())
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

    suspend fun runLoad(append: Boolean = false, action: suspend () -> Unit) {
        if (append) loadingMore = true else loading = true
        error = false
        saved = false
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

    suspend fun runMutation(state: PartnerMutationState, action: suspend () -> Unit) {
        mutation = state
        error = false
        saved = false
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

    LaunchedEffect(operatorId, canManage) { runLoad { refresh() } }
    BackHandler(enabled = creating && mutation == null) {
        creating = false
        scope.launch { runLoad { loadAssignments() } }
    }

    DriverAssignmentContent(
        canManage = canManage,
        assignments = assignments,
        drivers = drivers,
        vehicles = vehicles,
        creating = creating,
        selectedDriver = driver,
        selectedPlate = plate,
        ending = ending,
        loading = loading,
        loadingMore = loadingMore,
        mutation = mutation,
        error = error,
        saved = saved,
        onBack = {
            if (mutation != null) return@DriverAssignmentContent
            if (creating) {
                creating = false
                scope.launch { runLoad { loadAssignments() } }
            } else {
                onBack()
            }
        },
        onRefresh = { scope.launch { runLoad { refresh() } } },
        onStartCreate = {
            driver = null
            plate = null
            requestId = UUID.randomUUID().toString()
            creating = true
            scope.launch { runLoad { refresh() } }
        },
        onSelectDriver = { id ->
            driver = id
            requestId = UUID.randomUUID().toString()
        },
        onSelectPlate = { id ->
            plate = id
            requestId = UUID.randomUUID().toString()
        },
        onMoreDrivers = { scope.launch { runLoad(append = true) { loadDrivers(append = true) } } },
        onMoreVehicles = { scope.launch { runLoad(append = true) { loadVehicles(append = true) } } },
        onMoreAssignments = { scope.launch { runLoad(append = true) { loadAssignments(append = true) } } },
        onCancelCreate = {
            creating = false
            scope.launch { runLoad { loadAssignments() } }
        },
        onConfirmCreate = {
            scope.launch {
                runMutation(PartnerMutationState(R.string.partner_saving)) {
                    viewModel.call(
                        "createOperatorDriverAssignment",
                        mapOf(
                            "operatorId" to operatorId,
                            "requestId" to requestId,
                            "driverUid" to driver,
                            "plate" to plate,
                        ),
                    )
                    creating = false
                    saved = true
                    try { loadAssignments() } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { error = true }
                }
            }
        },
        onRequestEnd = { ending = it },
        onDismissEnd = { ending = null },
        onConfirmEnd = { assignment ->
            ending = null
            scope.launch {
                runMutation(PartnerMutationState(R.string.partner_ending_assignment, PartnerMutationTone.Danger)) {
                    viewModel.call(
                        "endOperatorDriverAssignment",
                        mapOf(
                            "operatorId" to operatorId,
                            "assignmentId" to assignment.id,
                            "expectedRevision" to assignment.revision,
                        ),
                    )
                    saved = true
                    try { loadAssignments() } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { error = true }
                }
            }
        },
    )
}

@Composable
internal fun DriverAssignmentContent(
    canManage: Boolean,
    assignments: AssignmentPage<Assignment>,
    drivers: AssignmentPage<AssignmentChoice>,
    vehicles: AssignmentPage<AssignmentChoice>,
    creating: Boolean,
    selectedDriver: String?,
    selectedPlate: String?,
    ending: Assignment?,
    loading: Boolean,
    error: Boolean,
    saved: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onStartCreate: () -> Unit,
    onSelectDriver: (String) -> Unit,
    onSelectPlate: (String) -> Unit,
    onMoreDrivers: () -> Unit,
    onMoreVehicles: () -> Unit,
    onMoreAssignments: () -> Unit,
    onCancelCreate: () -> Unit,
    onConfirmCreate: () -> Unit,
    onRequestEnd: (Assignment) -> Unit,
    onDismissEnd: () -> Unit,
    onConfirmEnd: (Assignment) -> Unit,
    loadingMore: Boolean = false,
    mutation: PartnerMutationState? = null,
) {
    val extended = TreepExtendedTheme.colors
    val isBusy = loading || loadingMore || mutation != null
    ending?.let { assignment ->
        PartnerMinimalDialog(
            title = stringResource(R.string.assignment_end),
            description = stringResource(R.string.assignment_end_confirm, assignment.plate),
            icon = TreepIcons.Briefcase,
            destructive = true,
            confirmText = stringResource(R.string.assignment_end),
            confirmEnabled = !isBusy,
            onConfirm = { onConfirmEnd(assignment) },
            dismissText = stringResource(R.string.vehicle_cancel),
            onDismiss = onDismissEnd,
            onDismissRequest = { if (!isBusy) onDismissEnd() },
        )
    }
    Box(modifier = Modifier.fillMaxSize()) {
        TreepScaffold(
            topBar = {
                TreepTopAppBar(
                    title = stringResource(if (creating && canManage) R.string.assignment_create else R.string.assignments_title),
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
                            message = stringResource(if (saved) R.string.partner_saved_refresh_failed else R.string.assignment_error),
                            tone = TreepStatusTone.Danger,
                        )
                    }
                }
                if (saved) {
                    item {
                        TreepInlineBanner(
                            message = stringResource(R.string.assignment_saved),
                            tone = TreepStatusTone.Success,
                        )
                    }
                }
                if (loading) {
                    item {
                        PartnerListSkeleton(
                            itemCount = 4,
                            showLeadingIcon = true,
                            showPrimaryAction = !creating && canManage,
                        )
                    }
                } else if (creating && canManage) {
                    item {
                        Text(
                            text = stringResource(R.string.assignment_choose_driver),
                            style = MaterialTheme.typography.titleSmall,
                            color = extended.muted,
                        )
                    }
                    items(drivers.rows, key = { "driver-${it.id}" }) { option ->
                        val isSelected = selectedDriver == option.id
                        val name = option.label.ifBlank { stringResource(R.string.driver_unnamed) }
                        TreepCard(
                            onClick = if (!isBusy) ({ onSelectDriver(option.id) }) else null,
                            borderColor = if (isSelected) extended.brandBlue else extended.border,
                            containerColor = if (isSelected) extended.blueTone.container.copy(alpha = 0.35f) else extended.cardSurface,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                TreepAvatar(displayName = name, size = 38.dp)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = extended.ink,
                                    )
                                    Text(
                                        text = stringResource(R.string.driver_eligible),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extended.muted,
                                    )
                                }
                                if (isSelected) {
                                    TreepStatusBadge(
                                        label = stringResource(R.string.assignment_selected),
                                        tone = TreepStatusTone.Info,
                                        icon = TreepIcons.Check,
                                    )
                                } else {
                                    TreepTextAction(
                                        text = stringResource(R.string.assignment_select_driver),
                                        enabled = !isBusy,
                                        onClick = { onSelectDriver(option.id) },
                                    )
                                }
                            }
                        }
                    }
                    if (drivers.next != null) {
                        item {
                            TreepOutlinedButton(
                                text = stringResource(R.string.assignment_more_drivers),
                                enabled = !isBusy,
                                onClick = onMoreDrivers,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    item {
                        Text(
                            text = stringResource(R.string.assignment_choose_vehicle),
                            style = MaterialTheme.typography.titleSmall,
                            color = extended.muted,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    items(vehicles.rows, key = { "vehicle-${it.id}" }) { option ->
                        val isSelected = selectedPlate == option.id
                        TreepCard(
                            onClick = if (!isBusy) ({ onSelectPlate(option.id) }) else null,
                            borderColor = if (isSelected) extended.brandBlue else extended.border,
                            containerColor = if (isSelected) extended.blueTone.container.copy(alpha = 0.35f) else extended.cardSurface,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = TreepIcons.Car,
                                    contentDescription = null,
                                    tint = if (isSelected) extended.brandBlue else extended.muted,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = extended.ink,
                                    )
                                    Text(
                                        text = option.seats?.let { stringResource(R.string.vehicle_seats, it) }
                                            ?: stringResource(R.string.vehicle_active),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extended.muted,
                                    )
                                }
                                if (isSelected) {
                                    TreepStatusBadge(
                                        label = stringResource(R.string.assignment_selected),
                                        tone = TreepStatusTone.Info,
                                        icon = TreepIcons.Check,
                                    )
                                } else {
                                    TreepTextAction(
                                        text = stringResource(R.string.assignment_select_vehicle),
                                        enabled = !isBusy,
                                        onClick = { onSelectPlate(option.id) },
                                    )
                                }
                            }
                        }
                    }
                    if (vehicles.next != null) {
                        item {
                            TreepOutlinedButton(
                                text = stringResource(R.string.assignment_more_vehicles),
                                enabled = !isBusy,
                                onClick = onMoreVehicles,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    if (loadingMore) {
                        item { PartnerListSkeleton(itemCount = 2, showLeadingIcon = true) }
                    }
                    if (!isBusy && ((drivers.rows.isEmpty() && drivers.next == null) || (vehicles.rows.isEmpty() && vehicles.next == null))) {
                        item {
                            TreepInlineBanner(
                                message = stringResource(R.string.assignment_no_candidates),
                                tone = TreepStatusTone.Warning,
                            )
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (selectedDriver == null || selectedPlate == null) {
                                Text(
                                    text = stringResource(R.string.assignment_selection_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extended.muted,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                TreepOutlinedButton(
                                    text = stringResource(R.string.vehicle_cancel),
                                    enabled = !isBusy,
                                    onClick = onCancelCreate,
                                    modifier = Modifier.weight(1f),
                                )
                                TreepButton(
                                    text = stringResource(R.string.assignment_create),
                                    enabled = !isBusy && drivers.rows.any { it.id == selectedDriver } && vehicles.rows.any { it.id == selectedPlate },
                                    onClick = onConfirmCreate,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                } else {
                    if (canManage && assignments.rows.isNotEmpty()) {
                        item {
                            PartnerListActionHeader(
                                countLabel = stringResource(R.string.partner_items_count, assignments.rows.size),
                                actionText = stringResource(R.string.assignment_create),
                                actionIcon = TreepIcons.Briefcase,
                                actionEnabled = !isBusy,
                                onAction = onStartCreate,
                            )
                        }
                    }
                    if (!error && assignments.rows.isEmpty()) {
                        item {
                            TreepEmptyState(
                                title = stringResource(R.string.assignments_empty),
                                description = stringResource(R.string.assignment_selection_hint),
                                icon = TreepIcons.Briefcase,
                                actionText = if (canManage) stringResource(R.string.assignment_create) else null,
                                onAction = if (canManage) onStartCreate else null,
                            )
                        }
                    }
                    items(assignments.rows, key = { it.id }) { assignment ->
                        val driverName = assignment.driver.ifBlank { stringResource(R.string.driver_unnamed) }
                        TreepCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    TreepAvatar(displayName = driverName, size = 38.dp)
                                    Text(
                                        text = driverName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = extended.ink,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TreepStatusBadge(
                                        label = stringResource(if (assignment.active) R.string.vehicle_active else R.string.assignment_ended),
                                        tone = if (assignment.active) TreepStatusTone.Success else TreepStatusTone.Neutral,
                                    )
                                }
                                TreepDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    PartnerSubtleTag(
                                        text = assignment.plate,
                                        leadingIcon = TreepIcons.Car,
                                    )
                                    if (canManage && assignment.active) {
                                        TreepTextAction(
                                            text = stringResource(R.string.assignment_end),
                                            enabled = !isBusy,
                                            destructive = true,
                                            onClick = { onRequestEnd(assignment) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (loadingMore) {
                        item { PartnerListSkeleton(itemCount = 2, showLeadingIcon = true) }
                    } else if (assignments.next != null) {
                        item {
                            TreepOutlinedButton(
                                text = stringResource(R.string.vehicle_next),
                                enabled = !isBusy,
                                onClick = onMoreAssignments,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
        PartnerMutationLoadingOverlay(mutation = mutation)
    }
}
