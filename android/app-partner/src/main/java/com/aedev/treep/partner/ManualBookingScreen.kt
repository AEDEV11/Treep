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
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepAvatar
import com.aedev.treep.core.designsystem.TreepBorders
import com.aedev.treep.core.designsystem.TreepButton
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepEmptyState
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepInlineBanner
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepRadii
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
import java.util.UUID

internal data class ManualFare(val from: Int, val to: Int, val pickup: String, val dropoff: String, val cents: Long)
internal data class ManualBooking(
    val id: String = UUID.randomUUID().toString(),
    val revision: Long = 0,
    val name: String = "",
    val contact: String = "",
    val pickup: String = "",
    val dropoff: String = "",
    val from: Int? = null,
    val to: Int? = null,
    val seats: String = "1",
    val totalFare: Long = 0,
    val cancelled: Boolean = false,
)
internal data class ManualBookingPage(
    val name: String,
    val available: Long,
    val capacity: Long,
    val editable: Boolean,
    val fares: List<ManualFare>,
    val bookings: List<ManualBooking>,
    val next: String?,
)

@Composable
internal fun ManualBookingScreen(operatorId: String, tripId: String, viewModel: IdentityViewModel, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var page by remember(operatorId, tripId) { mutableStateOf<ManualBookingPage?>(null) }
    var draft by remember(operatorId, tripId) { mutableStateOf<ManualBooking?>(null) }
    var cancelling by remember(operatorId, tripId) { mutableStateOf<ManualBooking?>(null) }
    var loading by remember(operatorId, tripId) { mutableStateOf(false) }
    var loadingMore by remember(operatorId, tripId) { mutableStateOf(false) }
    var mutation by remember(operatorId, tripId) { mutableStateOf<PartnerMutationState?>(null) }
    var error by remember(operatorId, tripId) { mutableStateOf(false) }
    var saved by remember(operatorId, tripId) { mutableStateOf(false) }
    val context = mapOf("operatorId" to operatorId, "tripId" to tripId)

    suspend fun load(after: String? = null) {
        val result = viewModel.call("listOperatorManualBookings", context + ("after" to after))
        val trip = result["trip"] as Map<*, *>
        val stops = (trip["stops"] as List<*>).map { (it as Map<*, *>)["label"] as String }
        val fares = (trip["fares"] as List<*>).map {
            val fare = it as Map<*, *>
            val from = (fare["from"] as Number).toInt()
            val to = (fare["to"] as Number).toInt()
            ManualFare(from, to, stops[from], stops[to], (fare["centavos"] as Number).toLong())
        }
        val bookings = (result["bookings"] as List<*>).map {
            val row = it as Map<*, *>
            ManualBooking(
                row["id"] as String,
                (row["revision"] as Number).toLong(),
                row["passengerName"] as String,
                row["contact"] as String,
                row["pickup"] as String,
                row["dropoff"] as String,
                (row["from"] as Number).toInt(),
                (row["to"] as Number).toInt(),
                (row["seats"] as Number).toLong().toString(),
                (row["totalFareCentavos"] as Number).toLong(),
                row["status"] == "CANCELLED",
            )
        }
        page = ManualBookingPage(
            name = trip["name"] as String,
            available = (trip["availableSeats"] as Number).toLong(),
            capacity = (trip["capacity"] as Number).toLong(),
            editable = trip["status"] in setOf("PUBLISHED", "BOOKING_CLOSED") &&
                (trip["departureAt"] as Number).toLong() > System.currentTimeMillis(),
            fares = fares,
            bookings = if (after == null) bookings else (page?.bookings.orEmpty() + bookings).distinctBy { it.id },
            next = result["next"] as? String,
        )
    }

    fun runLoad(append: Boolean = false, action: suspend () -> Unit) {
        if (loading || loadingMore || mutation != null) return
        if (append) loadingMore = true else loading = true
        error = false
        saved = false
        scope.launch {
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
    }

    fun runMutation(state: PartnerMutationState, action: suspend () -> Unit) {
        if (loading || loadingMore || mutation != null) return
        mutation = state
        error = false
        saved = false
        scope.launch {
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
    }

    LaunchedEffect(operatorId, tripId) { runLoad { load() } }
    BackHandler(enabled = draft != null && mutation == null) { draft = null }

    ManualBookingContent(
        page = page,
        draft = draft,
        cancelling = cancelling,
        loading = loading,
        loadingMore = loadingMore,
        mutation = mutation,
        error = error,
        saved = saved,
        onBack = {
            if (mutation != null) return@ManualBookingContent
            if (draft != null) draft = null else onBack()
        },
        onRefresh = { runLoad { load() } },
        onLoadMore = { cursor -> runLoad(append = true) { load(cursor) } },
        onStartEdit = { draft = it },
        onDraftChange = { draft = it },
        onCancelEdit = { draft = null },
        onSaveBooking = { form, seats ->
            val state = PartnerMutationState(if (form.revision == 0L) R.string.partner_saving else R.string.partner_updating)
            runMutation(state) {
                viewModel.call(
                    "saveOperatorManualBooking",
                    context + mapOf(
                        "bookingId" to form.id,
                        "expectedRevision" to form.revision,
                        "passengerName" to form.name,
                        "contact" to form.contact,
                        "pickup" to form.pickup,
                        "dropoff" to form.dropoff,
                        "from" to form.from,
                        "to" to form.to,
                        "seats" to seats,
                    ),
                )
                draft = null
                saved = true
                try { load() } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { error = true }
            }
        },
        onRequestCancel = { cancelling = it },
        onDismissCancel = { cancelling = null },
        onConfirmCancel = { booking ->
            cancelling = null
            runMutation(PartnerMutationState(R.string.partner_cancelling, PartnerMutationTone.Danger)) {
                viewModel.call(
                    "cancelOperatorManualBooking",
                    context + mapOf(
                        "bookingId" to booking.id,
                        "expectedRevision" to booking.revision,
                    ),
                )
                saved = true
                try { load() } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { error = true }
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ManualBookingContent(
    page: ManualBookingPage?,
    draft: ManualBooking?,
    cancelling: ManualBooking?,
    loading: Boolean,
    error: Boolean,
    saved: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: (String) -> Unit,
    onStartEdit: (ManualBooking) -> Unit,
    onDraftChange: (ManualBooking) -> Unit,
    onCancelEdit: () -> Unit,
    onSaveBooking: (ManualBooking, Long) -> Unit,
    onRequestCancel: (ManualBooking) -> Unit,
    onDismissCancel: () -> Unit,
    onConfirmCancel: (ManualBooking) -> Unit,
    loadingMore: Boolean = false,
    mutation: PartnerMutationState? = null,
) {
    val extended = TreepExtendedTheme.colors
    val isBusy = loading || loadingMore || mutation != null
    cancelling?.let { booking ->
        PartnerMinimalDialog(
            title = stringResource(R.string.manual_cancel_booking),
            description = stringResource(R.string.manual_cancel_confirm, booking.name),
            icon = TreepIcons.AlertCircle,
            destructive = true,
            confirmText = stringResource(R.string.manual_cancel_booking),
            confirmEnabled = !isBusy,
            onConfirm = { onConfirmCancel(booking) },
            dismissText = stringResource(R.string.vehicle_back),
            onDismiss = onDismissCancel,
            onDismissRequest = { if (!isBusy) onDismissCancel() },
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        TreepScaffold(
            topBar = {
                TreepTopAppBar(
                    title = stringResource(
                        when {
                            draft == null -> R.string.manual_title
                            draft.revision == 0L -> R.string.manual_add
                            else -> R.string.manual_edit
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
                            message = stringResource(if (saved) R.string.partner_saved_refresh_failed else R.string.manual_error),
                            tone = TreepStatusTone.Danger,
                        )
                    }
                }
                if (saved) {
                    item {
                        TreepInlineBanner(
                            message = stringResource(R.string.manual_saved),
                            tone = TreepStatusTone.Success,
                        )
                    }
                }
                if (loading) {
                    item { PartnerManifestSkeleton() }
                } else if (page != null) {
                    item {
                        TreepCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = page.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = extended.ink,
                                )
                                if (page.editable) {
                                    TreepStatusBadge(
                                        label = stringResource(R.string.manual_availability, page.available, page.capacity),
                                        tone = if (page.available > 0) TreepStatusTone.Info else TreepStatusTone.Warning,
                                    )
                                }
                            }
                        }
                    }
                    if (draft == null) {
                        if (page.editable && page.bookings.isNotEmpty()) {
                            item {
                                PartnerListActionHeader(
                                    countLabel = stringResource(R.string.partner_items_count, page.bookings.size),
                                    actionText = stringResource(R.string.manual_add),
                                    actionIcon = TreepIcons.Ticket,
                                    actionEnabled = !isBusy && page.available > 0,
                                    onAction = { onStartEdit(ManualBooking()) },
                                )
                            }
                        }
                        if (page.bookings.isEmpty() && !error) {
                            item {
                                TreepEmptyState(
                                    title = stringResource(R.string.manual_empty),
                                    description = stringResource(R.string.manual_platform_fee),
                                    icon = TreepIcons.Ticket,
                                    actionText = if (page.editable && page.available > 0) stringResource(R.string.manual_add) else null,
                                    onAction = if (page.editable && page.available > 0) ({ onStartEdit(ManualBooking()) }) else null,
                                )
                            }
                        }
                        items(page.bookings, key = { it.id }) { booking ->
                            TreepCard {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        TreepAvatar(displayName = booking.name, size = 38.dp)
                                        Text(
                                            text = booking.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extended.ink,
                                            modifier = Modifier.weight(1f),
                                        )
                                        TreepStatusBadge(
                                            label = stringResource(if (booking.cancelled) R.string.manual_cancelled else R.string.manual_confirmed),
                                            tone = if (booking.cancelled) TreepStatusTone.Danger else TreepStatusTone.Success,
                                        )
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(TreepRadii.input))
                                            .background(extended.subtleSurface)
                                            .border(TreepBorders.thin, extended.border, RoundedCornerShape(TreepRadii.input))
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        PartnerMetaRow(
                                            icon = TreepIcons.MapPin,
                                            text = booking.pickup,
                                            emphasized = true,
                                            iconTint = extended.brandBlue,
                                        )
                                        PartnerMetaRow(
                                            icon = TreepIcons.ArrowForward,
                                            text = booking.dropoff,
                                        )
                                    }
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        itemVerticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        PartnerSubtleTag(
                                            text = stringResource(R.string.manual_seats, booking.seats),
                                            leadingIcon = TreepIcons.Users,
                                        )
                                        PartnerSubtleTag(
                                            text = stringResource(
                                                R.string.manual_fare,
                                                BigDecimal.valueOf(booking.totalFare, 2).toPlainString(),
                                            ),
                                        )
                                    }
                                    if (page.editable && !booking.cancelled) {
                                        TreepDivider()
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            TreepTextAction(
                                                text = stringResource(R.string.manual_edit),
                                                enabled = !isBusy,
                                                onClick = { onStartEdit(booking) },
                                            )
                                            TreepTextAction(
                                                text = stringResource(R.string.manual_cancel_booking),
                                                enabled = !isBusy,
                                                destructive = true,
                                                onClick = { onRequestCancel(booking) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (loadingMore) {
                            item { PartnerListSkeleton(itemCount = 2, showLeadingIcon = true) }
                        } else {
                            page.next?.let { cursor ->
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
                    } else {
                        item {
                            TreepCard {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = stringResource(R.string.manual_passenger_section),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = extended.ink,
                                    )
                                    TreepTextField(
                                        value = draft.name,
                                        onValueChange = { onDraftChange(draft.copy(name = it.take(100))) },
                                        label = stringResource(R.string.manual_name),
                                        leadingIcon = TreepIcons.User,
                                        enabled = !isBusy,
                                    )
                                    TreepTextField(
                                        value = draft.contact,
                                        onValueChange = { onDraftChange(draft.copy(contact = it.take(32))) },
                                        label = stringResource(R.string.manual_contact),
                                        leadingIcon = TreepIcons.Phone,
                                        enabled = !isBusy,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    )
                                    TreepDivider()
                                    Text(
                                        text = stringResource(R.string.manual_journey_section),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = extended.ink,
                                    )
                                    TreepTextField(
                                        value = draft.pickup,
                                        onValueChange = { onDraftChange(draft.copy(pickup = it.take(200))) },
                                        label = stringResource(R.string.manual_pickup),
                                        leadingIcon = TreepIcons.MapPin,
                                        enabled = !isBusy,
                                    )
                                    TreepTextField(
                                        value = draft.dropoff,
                                        onValueChange = { onDraftChange(draft.copy(dropoff = it.take(200))) },
                                        label = stringResource(R.string.manual_dropoff),
                                        leadingIcon = TreepIcons.Navigation,
                                        enabled = !isBusy,
                                    )
                                    TreepTextField(
                                        value = draft.seats,
                                        onValueChange = { onDraftChange(draft.copy(seats = it.filter(Char::isDigit).take(9))) },
                                        label = stringResource(R.string.vehicle_capacity),
                                        leadingIcon = TreepIcons.Users,
                                        enabled = !isBusy,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    )
                                    TreepDivider()
                                    Text(
                                        text = stringResource(R.string.manual_choose_fare),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = extended.ink,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        page.fares.forEach { fare ->
                                            PartnerSelectChip(
                                                label = stringResource(
                                                    R.string.manual_fare_pair,
                                                    fare.pickup,
                                                    fare.dropoff,
                                                    BigDecimal.valueOf(fare.cents, 2).toPlainString(),
                                                ),
                                                selected = draft.from == fare.from && draft.to == fare.to,
                                                enabled = !isBusy && draft.revision == 0L,
                                                onClick = { onDraftChange(draft.copy(from = fare.from, to = fare.to)) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            val seats = draft.seats.toLongOrNull()
                            val fare = page.fares.firstOrNull { it.from == draft.from && it.to == draft.to }
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                TreepCard {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (fare != null && seats != null && seats > 0) {
                                            Text(
                                                text = stringResource(
                                                    R.string.manual_estimated_fare,
                                                    BigDecimal.valueOf(fare.cents, 2).multiply(BigDecimal.valueOf(seats)).toPlainString(),
                                                ),
                                                style = MaterialTheme.typography.titleMedium.withTabularNumerals(),
                                                color = extended.ink,
                                            )
                                        }
                                        Text(
                                            text = stringResource(R.string.manual_platform_fee),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extended.muted,
                                        )
                                    }
                                }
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
                                        text = stringResource(R.string.manual_save),
                                        enabled = !isBusy && page.editable &&
                                            draft.name.isNotBlank() && draft.pickup.isNotBlank() && draft.dropoff.isNotBlank() &&
                                            draft.from != null && draft.to != null && seats != null && seats > 0,
                                        onClick = { if (seats != null) onSaveBooking(draft, seats) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        PartnerMutationLoadingOverlay(mutation = mutation)
    }
}
