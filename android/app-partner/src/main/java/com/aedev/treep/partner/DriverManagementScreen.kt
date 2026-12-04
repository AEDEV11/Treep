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
import com.aedev.treep.core.designsystem.TreepButton
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private data class Driver(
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
    var busy by remember(operatorId) { mutableStateOf(true) }
    var error by remember(operatorId) { mutableStateOf(false) }
    var saved by remember(operatorId) { mutableStateOf(false) }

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

    LaunchedEffect(operatorId) { request { load() } }
    TreepScaffold(topBar = { TreepTopAppBar(title = stringResource(R.string.drivers_title)) }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = TreepSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                TreepOutlinedButton(text = stringResource(R.string.vehicle_back), onClick = onBack)
                TreepOutlinedButton(
                    text = stringResource(R.string.vehicle_refresh),
                    enabled = !busy,
                    onClick = { scope.launch { request { load() } } },
                )
            }
            if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (error) item { Text(stringResource(R.string.driver_error), color = MaterialTheme.colorScheme.error) }
            if (saved) item { Text(stringResource(R.string.driver_saved)) }
            if (drivers?.isEmpty() == true && cursor == null) item { Text(stringResource(R.string.drivers_empty)) }
            items(drivers.orEmpty(), key = { it.uid }) { driver ->
                TreepCard {
                    Text(driver.name.ifBlank { stringResource(R.string.driver_unnamed) }, style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(when {
                        !driver.isMember -> R.string.driver_membership_ended
                        driver.eligible -> R.string.driver_eligible
                        driver.active -> R.string.driver_unavailable
                        else -> R.string.vehicle_inactive
                    }))
                    if (driver.isMember) {
                        TreepButton(
                            text = stringResource(if (driver.active) R.string.driver_deactivate else R.string.driver_activate),
                            enabled = !busy,
                            onClick = {
                                scope.launch {
                                    request {
                                        viewModel.call(
                                            "setOperatorDriverStatus",
                                            mapOf(
                                                "operatorId" to operatorId,
                                                "driverUid" to driver.uid,
                                                "expectedRevision" to driver.revision,
                                                "status" to if (driver.active) "INACTIVE" else "ACTIVE",
                                            ),
                                        )
                                        saved = true
                                        load()
                                    }
                                }
                            },
                        )
                    }
                }
            }
            cursor?.let { after ->
                item {
                    TreepOutlinedButton(
                        text = stringResource(R.string.vehicle_next),
                        enabled = !busy,
                        onClick = { scope.launch { request { load(after) } } },
                    )
                }
            }
        }
    }
}
