package com.aedev.treep.partner

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.aedev.treep.core.designsystem.TreepListItem
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepStatusBadge
import com.aedev.treep.core.designsystem.TreepStatusTone
import com.aedev.treep.core.designsystem.TreepTextAction
import com.aedev.treep.core.designsystem.TreepTextField
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.designsystem.withTabularNumerals
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID

internal data class Locality(val id: String, val name: String)
internal data class Stop(val locality: Locality, val label: String)
internal data class Fare(val from: Int, val to: Int, val centavos: Long)

private fun farePesos(centavos: Long): String = BigDecimal.valueOf(centavos, 2).toPlainString()

private val fareInputPattern = Regex("[0-9]*\\.?[0-9]{0,2}")

internal fun isValidFareDraftInput(input: String): Boolean =
    input.length <= 18 && input.matches(fareInputPattern)

internal fun parseFarePesos(value: String): Long? = try {
    BigDecimal(value.trim()).setScale(2, RoundingMode.UNNECESSARY)
        .movePointRight(2).longValueExact().takeIf { it in 0..9_007_199_254_740_991L }
} catch (_: NumberFormatException) {
    null
} catch (_: ArithmeticException) {
    null
}

internal data class Route(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val stops: List<Stop> = emptyList(),
    val fares: List<Fare> = emptyList(),
    val active: Boolean = true,
    val revision: Long = 0,
)

internal fun moveStop(route: Route, from: Int, to: Int): Route {
    if (from !in route.stops.indices || to !in route.stops.indices || from == to) return route
    val oldIndices = route.stops.indices.toMutableList()
    oldIndices.add(to, oldIndices.removeAt(from))
    val stops = oldIndices.map(route.stops::get)
    val remapped = route.fares.mapNotNull { fare ->
        val pickup = oldIndices.indexOf(fare.from)
        val dropoff = oldIndices.indexOf(fare.to)
        if (pickup < dropoff) fare.copy(from = pickup, to = dropoff) else null
    }
    return route.copy(stops = stops, fares = remapped)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RouteManagementScreen(operatorId: String, viewModel: IdentityViewModel, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var routes by remember(operatorId) { mutableStateOf<List<Route>?>(null) }
    var localities by remember(operatorId) { mutableStateOf<List<Locality>?>(null) }
    var nextRoute by remember(operatorId) { mutableStateOf<String?>(null) }
    var nextLocality by remember(operatorId) { mutableStateOf<String?>(null) }
    var draft by remember(operatorId) { mutableStateOf<Route?>(null) }
    var choosingStop by remember(operatorId) { mutableStateOf(false) }
    var localityQuery by remember(operatorId) { mutableStateOf("") }
    var start by remember(operatorId) { mutableStateOf<Int?>(null) }
    var end by remember(operatorId) { mutableStateOf<Int?>(null) }
    var amount by remember(operatorId) { mutableStateOf("") }
    var loadingRoutes by remember(operatorId) { mutableStateOf(true) }
    var loadingMoreRoutes by remember(operatorId) { mutableStateOf(false) }
    var loadingLocalities by remember(operatorId) { mutableStateOf(false) }
    var mutation by remember(operatorId) { mutableStateOf<PartnerMutationState?>(null) }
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
            Route(
                row["id"] as String,
                row["name"] as String,
                stops,
                fares,
                row["status"] == "ACTIVE",
                (row["revision"] as Number).toLong(),
            )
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

    suspend fun runRouteLoad(append: Boolean = false, action: suspend () -> Unit) {
        if (append) loadingMoreRoutes = true else loadingRoutes = true
        error = false
        try {
            action()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            error = true
        } finally {
            loadingRoutes = false
            loadingMoreRoutes = false
        }
    }

    suspend fun runLocalityLoad(action: suspend () -> Unit) {
        loadingLocalities = true
        error = false
        try {
            action()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            error = true
        } finally {
            loadingLocalities = false
        }
    }

    suspend fun runMutation(state: PartnerMutationState, action: suspend () -> Unit) {
        mutation = state
        error = false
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

    fun edit(route: Route?) {
        draft = route
        choosingStop = false
        start = null
        end = null
        amount = ""
        error = false
        saved = false
    }

    LaunchedEffect(operatorId) { runRouteLoad { loadRoutes() } }
    BackHandler(enabled = draft != null && mutation == null) { edit(null) }

    RouteManagementContent(
        routes = routes,
        localities = localities,
        nextRoute = nextRoute,
        nextLocality = nextLocality,
        draft = draft,
        choosingStop = choosingStop,
        localityQuery = localityQuery,
        start = start,
        end = end,
        amount = amount,
        loading = loadingRoutes,
        loadingMore = loadingMoreRoutes,
        loadingLocalities = loadingLocalities,
        mutation = mutation,
        error = error,
        saved = saved,
        onBack = {
            if (mutation != null) return@RouteManagementContent
            if (draft != null) edit(null) else onBack()
        },
        onRefresh = { scope.launch { runRouteLoad { loadRoutes() } } },
        onLoadMoreRoutes = { after -> scope.launch { runRouteLoad(append = true) { loadRoutes(after) } } },
        onStartEdit = ::edit,
        onDraftChange = { draft = it },
        onResetFareSelection = { start = null; end = null; amount = "" },
        onOpenLocalityPicker = {
            localityQuery = ""
            choosingStop = true
            if (localities == null) scope.launch { runLocalityLoad { loadLocalities() } }
        },
        onDismissLocalityPicker = { choosingStop = false },
        onLocalityQueryChange = { localityQuery = it },
        onSelectLocality = { locality ->
            val current = draft
            if (current != null && current.stops.none { it.locality.id == locality.id }) {
                draft = current.copy(stops = current.stops + Stop(locality, locality.name.take(100)))
            }
            choosingStop = false
        },
        onLoadMoreLocalities = { after -> scope.launch { runLocalityLoad { loadLocalities(after) } } },
        onSelectStart = { index -> start = index; end = null; amount = "" },
        onSelectEnd = { index ->
            end = index
            val from = start
            amount = if (from != null) {
                draft?.fares?.firstOrNull { it.from == from && it.to == index }?.centavos?.let(::farePesos).orEmpty()
            } else {
                ""
            }
        },
        onAmountChange = { input -> if (isValidFareDraftInput(input)) amount = input },
        onApplyFare = { from, to, cents ->
            val current = draft ?: return@RouteManagementContent
            val otherFares = current.fares.filter { it.from != from || it.to != to }
            draft = current.copy(fares = otherFares + Fare(from, to, cents))
            start = null
            end = null
            amount = ""
        },
        onSaveRoute = { form ->
            val state = PartnerMutationState(if (form.revision == 0L) R.string.partner_saving else R.string.partner_updating)
            scope.launch {
                runMutation(state) {
                    viewModel.call(
                        "saveOperatorRoute",
                        mapOf(
                            "operatorId" to operatorId,
                            "routeId" to form.id,
                            "name" to form.name,
                            "expectedRevision" to form.revision,
                            "status" to if (form.active) "ACTIVE" else "INACTIVE",
                            "stops" to form.stops.map { mapOf("localityId" to it.locality.id, "label" to it.label) },
                            "fares" to form.fares.map { mapOf("from" to it.from, "to" to it.to, "centavos" to it.centavos) },
                        ),
                    )
                    edit(null)
                    saved = true
                    try { loadRoutes() } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { error = true }
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun RouteManagementContent(
    routes: List<Route>?,
    localities: List<Locality>?,
    nextRoute: String?,
    nextLocality: String?,
    draft: Route?,
    choosingStop: Boolean,
    localityQuery: String,
    start: Int?,
    end: Int?,
    amount: String,
    loading: Boolean,
    error: Boolean,
    saved: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMoreRoutes: (String) -> Unit,
    onStartEdit: (Route?) -> Unit,
    onDraftChange: (Route) -> Unit,
    onResetFareSelection: () -> Unit,
    onOpenLocalityPicker: () -> Unit,
    onDismissLocalityPicker: () -> Unit,
    onLocalityQueryChange: (String) -> Unit,
    onSelectLocality: (Locality) -> Unit,
    onLoadMoreLocalities: (String) -> Unit,
    onSelectStart: (Int) -> Unit,
    onSelectEnd: (Int) -> Unit,
    onAmountChange: (String) -> Unit,
    onApplyFare: (Int, Int, Long) -> Unit,
    onSaveRoute: (Route) -> Unit,
    loadingMore: Boolean = false,
    loadingLocalities: Boolean = false,
    mutation: PartnerMutationState? = null,
) {
    val extended = TreepExtendedTheme.colors
    val isBusy = loading || loadingMore || mutation != null
    Box(modifier = Modifier.fillMaxSize()) {
        TreepScaffold(
            topBar = {
                TreepTopAppBar(
                    title = stringResource(
                        when {
                            draft == null -> R.string.routes_title
                            draft.revision == 0L -> R.string.route_add
                            else -> R.string.route_edit
                        },
                    ),
                    onBack = onBack,
                    backContentDescription = stringResource(R.string.vehicle_back),
                    actions = {
                        if (draft == null) {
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
                if (error) {
                    item {
                        TreepInlineBanner(
                            message = stringResource(if (saved) R.string.partner_saved_refresh_failed else R.string.route_error),
                            tone = TreepStatusTone.Danger,
                        )
                    }
                }
                if (saved) {
                    item {
                        TreepInlineBanner(
                            message = stringResource(R.string.route_saved),
                            tone = TreepStatusTone.Success,
                        )
                    }
                }

                if (draft == null) {
                    if (loading) {
                        item {
                            PartnerListSkeleton(
                                itemCount = 4,
                                showLeadingIcon = false,
                                showPrimaryAction = true,
                            )
                        }
                    } else {
                        if (routes?.isNotEmpty() == true) {
                            item {
                                PartnerListActionHeader(
                                    countLabel = stringResource(R.string.partner_items_count, routes.size),
                                    actionText = stringResource(R.string.route_add),
                                    actionIcon = TreepIcons.MapPin,
                                    actionEnabled = !isBusy,
                                    onAction = { onStartEdit(Route()) },
                                )
                            }
                        }
                        if (routes?.isEmpty() == true && !error) {
                            item {
                                TreepEmptyState(
                                    title = stringResource(R.string.routes_empty),
                                    description = stringResource(R.string.ops_no_routes),
                                    icon = TreepIcons.MapPin,
                                    actionText = stringResource(R.string.route_add),
                                    onAction = { onStartEdit(Route()) },
                                )
                            }
                        }
                        items(routes.orEmpty(), key = { it.id }) { route ->
                            TreepCard {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            text = route.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extended.ink,
                                            modifier = Modifier.weight(1f),
                                        )
                                        TreepStatusBadge(
                                            label = stringResource(if (route.active) R.string.vehicle_active else R.string.vehicle_inactive),
                                            tone = if (route.active) TreepStatusTone.Success else TreepStatusTone.Neutral,
                                        )
                                    }
                                    val corridor = if (route.stops.size >= 2) {
                                        stringResource(R.string.route_pair, route.stops.first().label, route.stops.last().label)
                                    } else {
                                        route.stops.firstOrNull()?.label.orEmpty()
                                    }
                                    if (corridor.isNotBlank()) {
                                        PartnerMetaRow(
                                            icon = TreepIcons.MapPin,
                                            text = corridor,
                                            emphasized = true,
                                            iconTint = extended.brandBlue,
                                        )
                                    }
                                    TreepDivider()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        FlowRow(
                                            modifier = Modifier.weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            PartnerSubtleTag(
                                                text = pluralStringResource(R.plurals.partner_stop_count, route.stops.size, route.stops.size),
                                            )
                                            PartnerSubtleTag(
                                                text = pluralStringResource(R.plurals.partner_fare_count, route.fares.size, route.fares.size),
                                            )
                                        }
                                        TreepTextAction(
                                            text = stringResource(R.string.route_edit),
                                            enabled = !isBusy,
                                            onClick = { onStartEdit(route) },
                                        )
                                    }
                                }
                            }
                        }
                        if (loadingMore) {
                            item { PartnerListSkeleton(itemCount = 2, showLeadingIcon = false) }
                        } else {
                            nextRoute?.let { after ->
                                item {
                                    TreepOutlinedButton(
                                        text = stringResource(R.string.vehicle_next),
                                        enabled = !isBusy,
                                        onClick = { onLoadMoreRoutes(after) },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item {
                        TreepCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                TreepTextField(
                                    value = draft.name,
                                    onValueChange = { onDraftChange(draft.copy(name = it.take(100))) },
                                    label = stringResource(R.string.route_name),
                                    leadingIcon = TreepIcons.MapPin,
                                    enabled = !isBusy,
                                )
                                PartnerStatusToggleRow(
                                    active = draft.active,
                                    activeLabel = stringResource(R.string.vehicle_active),
                                    inactiveLabel = stringResource(R.string.vehicle_inactive),
                                    enabled = !isBusy,
                                    onToggle = { onDraftChange(draft.copy(active = !draft.active)) },
                                )
                            }
                        }
                    }
                    item {
                        Column(
                            modifier = Modifier.padding(top = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.route_order),
                                style = MaterialTheme.typography.titleSmall,
                                color = extended.ink,
                            )
                            Text(
                                text = stringResource(R.string.route_reorder_fares_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = extended.muted,
                            )
                        }
                    }
                    itemsIndexed(draft.stops, key = { index, stop -> "${stop.locality.id}-$index" }) { index, stop ->
                        TreepCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(extended.blueTone.container)
                                            .border(TreepBorders.thin, extended.blueTone.border, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelMedium.withTabularNumerals().copy(
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = extended.blueTone.content,
                                        )
                                    }
                                    Text(
                                        text = stop.locality.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = extended.ink,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                TreepTextField(
                                    value = stop.label,
                                    onValueChange = { label ->
                                        val stops = draft.stops.toMutableList()
                                        stops[index] = stop.copy(label = label.take(100))
                                        onDraftChange(draft.copy(stops = stops))
                                    },
                                    label = stringResource(R.string.route_stop_label),
                                    enabled = !isBusy,
                                )
                                TreepDivider()
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (index > 0) {
                                        TreepTextAction(
                                            text = stringResource(R.string.route_move_earlier),
                                            enabled = !isBusy,
                                            onClick = {
                                                onDraftChange(moveStop(draft, index, index - 1))
                                                onResetFareSelection()
                                            },
                                        )
                                    }
                                    if (index < draft.stops.lastIndex) {
                                        TreepTextAction(
                                            text = stringResource(R.string.route_move_later),
                                            enabled = !isBusy,
                                            onClick = {
                                                onDraftChange(moveStop(draft, index, index + 1))
                                                onResetFareSelection()
                                            },
                                        )
                                    }
                                    TreepTextAction(
                                        text = stringResource(R.string.route_remove_stop),
                                        enabled = !isBusy,
                                        destructive = true,
                                        onClick = {
                                            val stops = draft.stops.filterIndexed { position, _ -> position != index }
                                            val fares = draft.fares.filter { it.from != index && it.to != index }.map {
                                                it.copy(
                                                    from = if (it.from > index) it.from - 1 else it.from,
                                                    to = if (it.to > index) it.to - 1 else it.to,
                                                )
                                            }
                                            onDraftChange(draft.copy(stops = stops, fares = fares))
                                            onResetFareSelection()
                                        },
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                        ) {
                            PartnerCompactButton(
                                text = stringResource(R.string.route_add_stop),
                                enabled = !isBusy && draft.stops.size < 30,
                                leadingIcon = TreepIcons.MapPin,
                                tone = PartnerCompactButtonTone.Tonal,
                                onClick = onOpenLocalityPicker,
                            )
                        }
                    }
                    if (draft.stops.size >= 2) {
                        item {
                            TreepCard {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = stringResource(R.string.route_fares),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = extended.ink,
                                    )
                                    Text(
                                        text = stringResource(R.string.route_pickup),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = extended.muted,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        draft.stops.dropLast(1).forEachIndexed { index, stop ->
                                            PartnerSelectChip(
                                                label = stop.label,
                                                selected = start == index,
                                                enabled = !isBusy,
                                                onClick = { onSelectStart(index) },
                                            )
                                        }
                                    }
                                    start?.let { from ->
                                        Text(
                                            text = stringResource(R.string.route_dropoff),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extended.muted,
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            draft.stops.forEachIndexed { index, stop ->
                                                if (index > from) {
                                                    PartnerSelectChip(
                                                        label = stop.label,
                                                        selected = end == index,
                                                        enabled = !isBusy,
                                                        onClick = { onSelectEnd(index) },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    val cents = parseFarePesos(amount)
                                    if (start != null && end != null) {
                                        TreepTextField(
                                            value = amount,
                                            onValueChange = onAmountChange,
                                            label = stringResource(R.string.route_centavos),
                                            enabled = !isBusy,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                        ) {
                                            PartnerCompactButton(
                                                text = stringResource(R.string.route_apply_fare),
                                                enabled = !isBusy && cents != null && cents in 0..9_007_199_254_740_991L,
                                                tone = PartnerCompactButtonTone.Tonal,
                                                onClick = { onApplyFare(start, end, requireNotNull(cents)) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        items(draft.fares, key = { "fare-${it.from}-${it.to}" }) { fare ->
                            TreepCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = stringResource(R.string.route_pair, draft.stops[fare.from].label, draft.stops[fare.to].label),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = extended.ink,
                                        )
                                        Text(
                                            text = stringResource(R.string.route_fare_summary, farePesos(fare.centavos)),
                                            style = MaterialTheme.typography.titleSmall.withTabularNumerals(),
                                            color = extended.brandBlue,
                                        )
                                    }
                                    TreepTextAction(
                                        text = stringResource(R.string.route_remove_fare),
                                        enabled = !isBusy,
                                        destructive = true,
                                        onClick = { onDraftChange(draft.copy(fares = draft.fares - fare)) },
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            TreepOutlinedButton(
                                text = stringResource(R.string.vehicle_cancel),
                                enabled = !isBusy,
                                onClick = { onStartEdit(null) },
                                modifier = Modifier.weight(1f),
                            )
                            TreepButton(
                                text = stringResource(R.string.route_save),
                                enabled = !isBusy && draft.name.isNotBlank() && draft.stops.size >= 2 &&
                                    draft.stops.all { it.label.isNotBlank() } && draft.fares.isNotEmpty(),
                                onClick = { onSaveRoute(draft) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
        PartnerMutationLoadingOverlay(mutation = mutation)
    }
    if (choosingStop) {
        PartnerMinimalBottomSheet(onDismissRequest = onDismissLocalityPicker) {
            LocalitySelectionSheetContent(
                query = localityQuery,
                localities = localities,
                selectedIds = draft?.stops?.map { it.locality.id }?.toSet().orEmpty(),
                nextLocality = nextLocality,
                loading = loadingLocalities,
                onQueryChange = onLocalityQueryChange,
                onSelectLocality = onSelectLocality,
                onLoadMore = onLoadMoreLocalities,
            )
        }
    }
}

@Composable
internal fun LocalitySelectionSheetContent(
    query: String,
    localities: List<Locality>?,
    selectedIds: Set<String>,
    nextLocality: String?,
    loading: Boolean,
    onQueryChange: (String) -> Unit,
    onSelectLocality: (Locality) -> Unit,
    onLoadMore: (String) -> Unit,
) {
    val extended = TreepExtendedTheme.colors
    val choices = localities.orEmpty().filter {
        it.id !in selectedIds && it.name.contains(query.trim(), ignoreCase = true)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = TreepSpacing.screenHorizontal)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.route_select_locality),
            style = MaterialTheme.typography.titleLarge,
            color = extended.ink,
        )
        TreepTextField(
            value = query,
            onValueChange = onQueryChange,
            label = stringResource(R.string.route_search_locality),
            leadingIcon = TreepIcons.MapPin,
        )
        LazyColumn(
            modifier = Modifier.heightIn(max = 420.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (loading && localities == null) {
                item { PartnerCompactListSkeleton(rowCount = 5) }
            }
            if (choices.isEmpty() && !loading && nextLocality == null) {
                item {
                    TreepInlineBanner(
                        message = stringResource(R.string.route_no_localities),
                        tone = TreepStatusTone.Neutral,
                    )
                }
            }
            itemsIndexed(choices, key = { _, locality -> locality.id }) { index, locality ->
                if (index > 0) TreepDivider()
                TreepListItem(
                    title = locality.name,
                    leadingIcon = TreepIcons.MapPin,
                    onClick = if (!loading) ({ onSelectLocality(locality) }) else null,
                )
            }
            if (loading && localities != null) {
                item { PartnerCompactListSkeleton(rowCount = 2) }
            } else {
                nextLocality?.let { after ->
                    item {
                        TreepOutlinedButton(
                            text = stringResource(R.string.vehicle_next),
                            enabled = !loading,
                            onClick = { onLoadMore(after) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}
