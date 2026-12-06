package com.aedev.treep.partner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepAvatar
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

internal data class Driver(
    val uid: String,
    val name: String,
    val isMember: Boolean,
    val active: Boolean,
    val eligible: Boolean,
    val revision: Long,
)

@Composable
internal fun DriverManagementScreen(operatorId: String, viewModel: IdentityViewModel, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var drivers by remember(operatorId) { mutableStateOf<List<Driver>?>(null) }
    var cursor by remember(operatorId) { mutableStateOf<String?>(null) }
    var loading by remember(operatorId) { mutableStateOf(true) }
    var loadingMore by remember(operatorId) { mutableStateOf(false) }
    var mutation by remember(operatorId) { mutableStateOf<PartnerMutationState?>(null) }
    var error by remember(operatorId) { mutableStateOf(false) }
    var saved by remember(operatorId) { mutableStateOf(false) }
    var changing by remember(operatorId) { mutableStateOf<Driver?>(null) }

    suspend fun load(after: String? = null) {
        val page = viewModel.call("listOperatorDrivers", mapOf("operatorId" to operatorId, "after" to after))
        val rows = (page["drivers"] as List<*>).map { value ->
            val item = value as Map<*, *>
            Driver(
                uid = item["uid"] as String,
                name = item["displayName"] as String,
                isMember = item["membershipStatus"] == "ACTIVE",
                active = item["status"] == "ACTIVE",
                eligible = item["eligible"] == true,
                revision = (item["revision"] as Number).toLong(),
            )
        }
        drivers = if (after == null) rows else (drivers.orEmpty() + rows).distinctBy { it.uid }
        cursor = page["next"] as? String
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

    LaunchedEffect(operatorId) { runLoad { load() } }
    DriverManagementContent(
        drivers = drivers,
        cursor = cursor,
        loading = loading,
        loadingMore = loadingMore,
        mutation = mutation,
        error = error,
        saved = saved,
        changing = changing,
        onBack = { if (mutation == null) onBack() },
        onRefresh = { scope.launch { runLoad { load() } } },
        onLoadMore = { after -> scope.launch { runLoad(append = true) { load(after) } } },
        onRequestToggle = { changing = it },
        onDismissToggle = { changing = null },
        onConfirmToggle = { selected ->
            changing = null
            val state = PartnerMutationState(
                messageRes = R.string.partner_updating,
                tone = if (selected.active) PartnerMutationTone.Danger else PartnerMutationTone.Primary,
            )
            scope.launch {
                runMutation(state) {
                    viewModel.call(
                        "setOperatorDriverStatus",
                        mapOf(
                            "operatorId" to operatorId,
                            "driverUid" to selected.uid,
                            "expectedRevision" to selected.revision,
                            "status" to if (selected.active) "INACTIVE" else "ACTIVE",
                        ),
                    )
                    saved = true
                    try { load() } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { error = true }
                }
            }
        },
    )
}

@Composable
internal fun DriverManagementContent(
    drivers: List<Driver>?,
    cursor: String?,
    loading: Boolean,
    error: Boolean,
    saved: Boolean,
    changing: Driver?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: (String) -> Unit,
    onRequestToggle: (Driver) -> Unit,
    onDismissToggle: () -> Unit,
    onConfirmToggle: (Driver) -> Unit,
    loadingMore: Boolean = false,
    mutation: PartnerMutationState? = null,
) {
    val extended = TreepExtendedTheme.colors
    val isBusy = loading || loadingMore || mutation != null
    changing?.let { selected ->
        PartnerMinimalDialog(
            title = stringResource(if (selected.active) R.string.driver_deactivate else R.string.driver_activate),
            description = stringResource(R.string.driver_status_confirm, selected.name.ifBlank { stringResource(R.string.driver_unnamed) }),
            icon = TreepIcons.Users,
            destructive = selected.active,
            confirmText = stringResource(if (selected.active) R.string.driver_deactivate else R.string.driver_activate),
            confirmEnabled = !isBusy,
            onConfirm = { onConfirmToggle(selected) },
            dismissText = stringResource(R.string.vehicle_cancel),
            onDismiss = onDismissToggle,
            onDismissRequest = { if (!isBusy) onDismissToggle() },
        )
    }
    Box(modifier = Modifier.fillMaxSize()) {
        TreepScaffold(
            topBar = {
                TreepTopAppBar(
                    title = stringResource(R.string.drivers_title),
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
                            message = stringResource(if (saved) R.string.partner_saved_refresh_failed else R.string.driver_error),
                            tone = TreepStatusTone.Danger,
                        )
                    }
                }
                if (saved) {
                    item {
                        TreepInlineBanner(
                            message = stringResource(R.string.driver_saved),
                            tone = TreepStatusTone.Success,
                        )
                    }
                }
                if (loading) {
                    item { PartnerListSkeleton(itemCount = 4, showLeadingIcon = true) }
                } else {
                    if (drivers?.isEmpty() == true && cursor == null && !error) {
                        item {
                            TreepEmptyState(
                                title = stringResource(R.string.drivers_empty),
                                description = stringResource(R.string.ops_no_drivers),
                                icon = TreepIcons.Users,
                            )
                        }
                    }
                    items(drivers.orEmpty(), key = { it.uid }) { driver ->
                        val displayName = driver.name.ifBlank { stringResource(R.string.driver_unnamed) }
                        TreepCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    TreepAvatar(
                                        displayName = displayName,
                                        size = 40.dp,
                                    )
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = extended.ink,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TreepStatusBadge(
                                        label = stringResource(if (driver.active) R.string.vehicle_active else R.string.vehicle_inactive),
                                        tone = if (driver.active) TreepStatusTone.Success else TreepStatusTone.Neutral,
                                    )
                                }
                                TreepDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    PartnerMetaRow(
                                        icon = when {
                                            !driver.isMember -> TreepIcons.AlertCircle
                                            driver.eligible -> TreepIcons.CheckCircle
                                            else -> TreepIcons.Clock
                                        },
                                        text = stringResource(
                                            when {
                                                !driver.isMember -> R.string.driver_membership_ended
                                                driver.eligible -> R.string.driver_eligible
                                                else -> R.string.driver_unavailable
                                            },
                                        ),
                                        iconTint = when {
                                            !driver.isMember -> extended.muted
                                            driver.eligible -> extended.successTone.content
                                            else -> extended.muted
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (driver.isMember) {
                                        TreepTextAction(
                                            text = stringResource(if (driver.active) R.string.driver_deactivate else R.string.driver_activate),
                                            enabled = !isBusy,
                                            destructive = driver.active,
                                            onClick = { onRequestToggle(driver) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (loadingMore) {
                        item { PartnerListSkeleton(itemCount = 2, showLeadingIcon = true) }
                    } else {
                        cursor?.let { after ->
                            item {
                                TreepOutlinedButton(
                                    text = stringResource(R.string.vehicle_next),
                                    enabled = !isBusy,
                                    onClick = { onLoadMore(after) },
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
