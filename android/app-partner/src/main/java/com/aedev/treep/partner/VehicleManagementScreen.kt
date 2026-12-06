package com.aedev.treep.partner

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepBorders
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
import com.aedev.treep.core.designsystem.TreepTextField
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale

internal data class Vehicle(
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
    var loading by remember(operatorId) { mutableStateOf(true) }
    var loadingMore by remember(operatorId) { mutableStateOf(false) }
    var mutation by remember(operatorId) { mutableStateOf<PartnerMutationState?>(null) }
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

    suspend fun runLoad(append: Boolean = false, action: suspend () -> Unit) {
        if (append) loadingMore = true else loading = true
        failed = false
        try {
            action()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        } finally {
            loading = false
            loadingMore = false
        }
    }

    suspend fun runMutation(state: PartnerMutationState, action: suspend () -> Unit) {
        mutation = state
        failed = false
        try {
            action()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        } finally {
            mutation = null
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

    LaunchedEffect(operatorId) { runLoad { load() } }
    BackHandler(enabled = editing && mutation == null) {
        editing = false
        failed = false
    }

    VehicleManagementContent(
        vehicles = vehicles,
        nextCursor = next,
        loading = loading,
        loadingMore = loadingMore,
        mutation = mutation,
        failed = failed,
        saved = saved,
        editing = editing,
        plate = plate,
        label = label,
        capacity = capacity,
        revision = revision,
        active = active,
        onBack = {
            if (mutation != null) return@VehicleManagementContent
            if (editing) {
                editing = false
                failed = false
            } else {
                onBack()
            }
        },
        onRefresh = { scope.launch { runLoad { load() } } },
        onLoadMore = { cursor -> scope.launch { runLoad(append = true) { load(cursor) } } },
        onStartEdit = ::edit,
        onPlateChange = { plate = it },
        onLabelChange = { label = it },
        onCapacityChange = { capacity = it },
        onToggleActive = { active = !active },
        onCancelEdit = { editing = false; failed = false },
        onSave = { seats ->
            val state = PartnerMutationState(if (revision == 0L) R.string.partner_saving else R.string.partner_updating)
            scope.launch {
                runMutation(state) {
                    viewModel.call(
                        "saveOperatorVehicle",
                        mapOf(
                            "operatorId" to operatorId,
                            "plate" to plate,
                            "label" to label,
                            "seatCapacity" to seats,
                            "expectedRevision" to revision,
                            "status" to if (active) "ACTIVE" else "INACTIVE",
                        ),
                    )
                    editing = false
                    saved = true
                    try { load() } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { failed = true }
                }
            }
        },
    )
}

@Composable
internal fun VehicleManagementContent(
    vehicles: List<Vehicle>?,
    nextCursor: String?,
    loading: Boolean,
    failed: Boolean,
    saved: Boolean,
    editing: Boolean,
    plate: String,
    label: String,
    capacity: String,
    revision: Long,
    active: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: (String) -> Unit,
    onStartEdit: (Vehicle?) -> Unit,
    onPlateChange: (String) -> Unit,
    onLabelChange: (String) -> Unit,
    onCapacityChange: (String) -> Unit,
    onToggleActive: () -> Unit,
    onCancelEdit: () -> Unit,
    onSave: (Int) -> Unit,
    loadingMore: Boolean = false,
    mutation: PartnerMutationState? = null,
) {
    val extended = TreepExtendedTheme.colors
    val isBusy = loading || loadingMore || mutation != null
    Box(modifier = Modifier.fillMaxSize()) {
        TreepScaffold(
            topBar = {
                TreepTopAppBar(
                    title = stringResource(if (editing) (if (revision == 0L) R.string.vehicle_add else R.string.vehicle_edit) else R.string.vehicles_title),
                    onBack = onBack,
                    backContentDescription = stringResource(R.string.vehicle_back),
                    actions = {
                        if (!editing) {
                            IconButton(onClick = onRefresh, enabled = !isBusy) {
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (failed) {
                    item {
                        TreepInlineBanner(
                            message = stringResource(if (saved) R.string.vehicle_refresh_error else R.string.vehicle_error),
                            tone = TreepStatusTone.Danger,
                        )
                    }
                }
                if (saved) {
                    item {
                        TreepInlineBanner(
                            message = stringResource(R.string.vehicle_saved),
                            tone = TreepStatusTone.Success,
                        )
                    }
                }
                if (editing) {
                    item {
                        TreepCard {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = stringResource(if (revision == 0L) R.string.vehicle_add else R.string.vehicle_edit),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = extended.ink,
                                )
                                TreepTextField(
                                    value = plate,
                                    onValueChange = onPlateChange,
                                    label = stringResource(R.string.vehicle_plate),
                                    leadingIcon = TreepIcons.Car,
                                    enabled = !isBusy,
                                    readOnly = revision > 0,
                                )
                                TreepTextField(
                                    value = label,
                                    onValueChange = onLabelChange,
                                    label = stringResource(R.string.vehicle_label),
                                    enabled = !isBusy,
                                )
                                TreepTextField(
                                    value = capacity,
                                    onValueChange = onCapacityChange,
                                    label = stringResource(R.string.vehicle_capacity),
                                    leadingIcon = TreepIcons.Users,
                                    enabled = !isBusy,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                )
                                if (revision > 0) {
                                    PartnerStatusToggleRow(
                                        active = active,
                                        activeLabel = stringResource(R.string.vehicle_active),
                                        inactiveLabel = stringResource(R.string.vehicle_inactive),
                                        enabled = !isBusy,
                                        onToggle = onToggleActive,
                                    )
                                }
                                val seats = capacity.toIntOrNull()
                                val validPlate = plate.trim().uppercase(Locale.ROOT).replace(Regex("[ -]"), "")
                                    .matches(Regex("[A-Z0-9]{3,16}"))
                                val canSave = !isBusy && plate.trim().length <= 24 && validPlate &&
                                    label.trim().length in 1..80 && seats != null && seats > 0
                                TreepDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    TreepOutlinedButton(
                                        text = stringResource(R.string.vehicle_cancel),
                                        enabled = !isBusy,
                                        onClick = onCancelEdit,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TreepButton(
                                        text = stringResource(R.string.vehicle_save),
                                        enabled = canSave,
                                        onClick = { if (seats != null) onSave(seats) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                } else if (loading) {
                    item {
                        PartnerListSkeleton(
                            itemCount = 4,
                            showLeadingIcon = true,
                            showPrimaryAction = true,
                        )
                    }
                } else {
                    if (vehicles?.isNotEmpty() == true) {
                        item {
                            PartnerListActionHeader(
                                countLabel = stringResource(R.string.partner_items_count, vehicles.size),
                                actionText = stringResource(R.string.vehicle_add),
                                actionIcon = TreepIcons.Car,
                                actionEnabled = !isBusy,
                                onAction = { onStartEdit(null) },
                            )
                        }
                    }
                    if (vehicles?.isEmpty() == true && !failed) {
                        item {
                            TreepEmptyState(
                                title = stringResource(R.string.vehicle_empty),
                                description = stringResource(R.string.vehicle_empty_help),
                                icon = TreepIcons.Car,
                                actionText = stringResource(R.string.vehicle_add),
                                onAction = { onStartEdit(null) },
                            )
                        }
                    }
                    items(vehicles.orEmpty(), key = { it.plate }) { vehicle ->
                        TreepCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(extended.subtleSurface)
                                            .border(TreepBorders.thin, extended.border, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = TreepIcons.Car,
                                            contentDescription = null,
                                            tint = extended.brandBlue,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(vehicle.label, style = MaterialTheme.typography.titleMedium, color = extended.ink)
                                        PartnerSubtleTag(text = vehicle.plate)
                                    }
                                    TreepStatusBadge(
                                        label = stringResource(if (vehicle.active) R.string.vehicle_active else R.string.vehicle_inactive),
                                        tone = if (vehicle.active) TreepStatusTone.Success else TreepStatusTone.Neutral,
                                    )
                                }
                                TreepDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    PartnerMetaRow(
                                        icon = TreepIcons.Users,
                                        text = stringResource(R.string.vehicle_seats, vehicle.seats),
                                        modifier = Modifier.weight(1f),
                                    )
                                    TreepTextAction(
                                        text = stringResource(R.string.vehicle_edit),
                                        enabled = !isBusy,
                                        onClick = { onStartEdit(vehicle) },
                                    )
                                }
                            }
                        }
                    }
                    if (loadingMore) {
                        item { PartnerListSkeleton(itemCount = 2, showLeadingIcon = true) }
                    } else {
                        nextCursor?.let { cursor ->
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
        PartnerMutationLoadingOverlay(mutation = mutation)
    }
}
