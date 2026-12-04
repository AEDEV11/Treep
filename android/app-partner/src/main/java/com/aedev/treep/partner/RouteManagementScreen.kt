package com.aedev.treep.partner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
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
import java.util.UUID

private data class Locality(val id: String, val name: String)
private data class Stop(val locality: Locality, val label: String)
private data class Fare(val from: Int, val to: Int, val centavos: Long)
private data class Route(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val stops: List<Stop> = emptyList(),
    val fares: List<Fare> = emptyList(),
    val active: Boolean = true,
    val revision: Long = 0,
)

@Composable
internal fun RouteManagementScreen(operatorId: String, viewModel: IdentityViewModel, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var routes by remember(operatorId) { mutableStateOf<List<Route>?>(null) }
    var localities by remember(operatorId) { mutableStateOf<List<Locality>?>(null) }
    var nextRoute by remember(operatorId) { mutableStateOf<String?>(null) }
    var nextLocality by remember(operatorId) { mutableStateOf<String?>(null) }
    var draft by remember(operatorId) { mutableStateOf<Route?>(null) }
    var choosingStop by remember(operatorId) { mutableStateOf(false) }
    var start by remember(operatorId) { mutableStateOf<Int?>(null) }
    var end by remember(operatorId) { mutableStateOf<Int?>(null) }
    var amount by remember(operatorId) { mutableStateOf("") }
    var busy by remember(operatorId) { mutableStateOf(true) }
    var error by remember(operatorId) { mutableStateOf(false) }
    var saved by remember(operatorId) { mutableStateOf(false) }

    suspend fun loadRoutes(after: String? = null) {
        val result = viewModel.call("listOperatorRoutes", mapOf("operatorId" to operatorId, "after" to after))
        val rows = (result["routes"] as List<*>).map { value ->
            val row = value as Map<*, *>
            val stops = (row["stops"] as List<*>).map {
                val stop = it as Map<*, *>
                Stop(Locality(stop["localityId"] as String, stop["localityName"] as String), stop["label"] as String)
            }
            val fares = (row["fares"] as List<*>).map {
                val fare = it as Map<*, *>
                Fare((fare["from"] as Number).toInt(), (fare["to"] as Number).toInt(), (fare["centavos"] as Number).toLong())
            }
            Route(row["id"] as String, row["name"] as String, stops, fares,
                row["status"] == "ACTIVE", (row["revision"] as Number).toLong())
        }
        routes = if (after == null) rows else (routes.orEmpty() + rows).distinctBy { it.id }
        nextRoute = result["next"] as? String
    }

    suspend fun loadLocalities(after: String? = null) {
        val result = viewModel.call("listRouteLocalities", mapOf("operatorId" to operatorId, "after" to after))
        val rows = (result["localities"] as List<*>).map {
            val locality = it as Map<*, *>
            Locality(locality["id"] as String, locality["name"] as String)
        }
        localities = if (after == null) rows else (localities.orEmpty() + rows).distinctBy { it.id }
        nextLocality = result["next"] as? String
    }

    suspend fun request(action: suspend () -> Unit) {
        busy = true
        error = false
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

    fun edit(route: Route?) {
        draft = route
        choosingStop = false
        start = null
        end = null
        amount = ""
        error = false
        saved = false
    }

    LaunchedEffect(operatorId) { request { loadRoutes() } }
    TreepScaffold(topBar = { TreepTopAppBar(title = stringResource(R.string.routes_title)) }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = TreepSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { TreepOutlinedButton(text = stringResource(R.string.vehicle_back), onClick = onBack) }
            if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (error) item { Text(stringResource(R.string.route_error), color = MaterialTheme.colorScheme.error) }
            if (saved) item { Text(stringResource(R.string.route_saved)) }

            val form = draft
            if (form == null) {
                item {
                    TreepButton(text = stringResource(R.string.route_add), enabled = !busy, onClick = { edit(Route()) })
                    TreepOutlinedButton(text = stringResource(R.string.vehicle_refresh), enabled = !busy,
                        onClick = { scope.launch { request { loadRoutes() } } })
                }
                if (routes?.isEmpty() == true) item { Text(stringResource(R.string.routes_empty)) }
                items(routes.orEmpty(), key = { it.id }) { route ->
                    TreepCard {
                        Text(route.name, style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.route_pair, route.stops.first().label, route.stops.last().label))
                        Text(stringResource(if (route.active) R.string.vehicle_active else R.string.vehicle_inactive))
                        TreepOutlinedButton(text = stringResource(R.string.route_edit), enabled = !busy, onClick = { edit(route) })
                    }
                }
                nextRoute?.let { after ->
                    item {
                        TreepOutlinedButton(text = stringResource(R.string.vehicle_next), enabled = !busy,
                            onClick = { scope.launch { request { loadRoutes(after) } } })
                    }
                }
            } else {
                item {
                    TreepTextField(form.name, { draft = form.copy(name = it.take(100)) },
                        stringResource(R.string.route_name), enabled = !busy)
                    FilterChip(selected = form.active, enabled = !busy,
                        onClick = { draft = form.copy(active = !form.active) },
                        label = { Text(stringResource(if (form.active) R.string.vehicle_active else R.string.vehicle_inactive)) })
                    Text(stringResource(R.string.route_order))
                }
                itemsIndexed(form.stops) { index, stop ->
                    TreepCard {
                        Text(stop.locality.name)
                        TreepTextField(stop.label, { label ->
                            val stops = form.stops.toMutableList()
                            stops[index] = stop.copy(label = label.take(100))
                            draft = form.copy(stops = stops)
                        }, stringResource(R.string.route_stop_label), enabled = !busy)
                        TreepOutlinedButton(text = stringResource(R.string.route_remove_stop), enabled = !busy, onClick = {
                            val stops = form.stops.filterIndexed { position, _ -> position != index }
                            val fares = form.fares.filter { it.from != index && it.to != index }.map {
                                it.copy(from = if (it.from > index) it.from - 1 else it.from,
                                    to = if (it.to > index) it.to - 1 else it.to)
                            }
                            draft = form.copy(stops = stops, fares = fares)
                            start = null
                            end = null
                            amount = ""
                        })
                    }
                }
                item {
                    TreepOutlinedButton(text = stringResource(R.string.route_add_stop), enabled = !busy && form.stops.size < 30,
                        onClick = {
                            choosingStop = !choosingStop
                            if (choosingStop) scope.launch { request { loadLocalities() } }
                        })
                }
                if (choosingStop) {
                    if (localities?.isEmpty() == true) item { Text(stringResource(R.string.route_no_localities)) }
                    items(localities.orEmpty(), key = { "locality-${it.id}" }) { locality ->
                        TreepOutlinedButton(text = locality.name, enabled = !busy, onClick = {
                            draft = form.copy(stops = form.stops + Stop(locality, locality.name.take(100)))
                            choosingStop = false
                        })
                    }
                    nextLocality?.let { after ->
                        item {
                            TreepOutlinedButton(text = stringResource(R.string.vehicle_next), enabled = !busy,
                                onClick = { scope.launch { request { loadLocalities(after) } } })
                        }
                    }
                }
                if (form.stops.size >= 2) {
                    item {
                        Text(stringResource(R.string.route_fares), style = MaterialTheme.typography.titleMedium)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(stringResource(R.string.route_pickup))
                            form.stops.dropLast(1).forEachIndexed { index, stop ->
                                FilterChip(selected = start == index, enabled = !busy,
                                    onClick = { start = index; end = null; amount = "" },
                                    label = { Text(stop.label) })
                            }
                            start?.let { from ->
                                Text(stringResource(R.string.route_dropoff))
                                form.stops.forEachIndexed { index, stop ->
                                    if (index > from) FilterChip(selected = end == index, enabled = !busy,
                                        onClick = {
                                            end = index
                                            amount = form.fares.firstOrNull { it.from == from && it.to == index }
                                                ?.centavos?.toString().orEmpty()
                                        },
                                        label = { Text(stop.label) })
                                }
                            }
                        }
                        val cents = amount.toLongOrNull()
                        val from = start
                        val to = end
                        if (from != null && to != null) {
                            TreepTextField(amount, { amount = it.filter(Char::isDigit).take(16) },
                                stringResource(R.string.route_centavos), enabled = !busy,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                            TreepOutlinedButton(text = stringResource(R.string.route_apply_fare),
                                enabled = !busy && cents != null && cents in 0..9_007_199_254_740_991L,
                                onClick = {
                                    val otherFares = form.fares.filter { it.from != from || it.to != to }
                                    draft = form.copy(fares = otherFares + Fare(from, to, requireNotNull(cents)))
                                    start = null
                                    end = null
                                    amount = ""
                                })
                        }
                    }
                    items(form.fares, key = { "fare-${it.from}-${it.to}" }) { fare ->
                        TreepCard {
                            Text(stringResource(R.string.route_pair, form.stops[fare.from].label, form.stops[fare.to].label))
                            Text(stringResource(R.string.route_fare_summary, fare.centavos))
                            TreepOutlinedButton(text = stringResource(R.string.route_remove_fare), enabled = !busy,
                                onClick = { draft = form.copy(fares = form.fares - fare) })
                        }
                    }
                }
                item {
                    TreepButton(text = stringResource(R.string.route_save),
                        enabled = !busy && form.name.isNotBlank() && form.stops.size >= 2 &&
                            form.stops.all { it.label.isNotBlank() } && form.fares.isNotEmpty(),
                        onClick = {
                            scope.launch {
                                request {
                                    viewModel.call("saveOperatorRoute", mapOf(
                                        "operatorId" to operatorId, "routeId" to form.id, "name" to form.name,
                                        "expectedRevision" to form.revision, "status" to if (form.active) "ACTIVE" else "INACTIVE",
                                        "stops" to form.stops.map { mapOf("localityId" to it.locality.id, "label" to it.label) },
                                        "fares" to form.fares.map { mapOf("from" to it.from, "to" to it.to, "centavos" to it.centavos) },
                                    ))
                                    edit(null)
                                    saved = true
                                    loadRoutes()
                                }
                            }
                        })
                    TreepOutlinedButton(text = stringResource(R.string.vehicle_cancel), enabled = !busy,
                        onClick = { edit(null) })
                }
            }
        }
    }
}
