package com.aedev.treep.partner

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aedev.treep.core.designsystem.TreepBorders
import com.aedev.treep.core.designsystem.TreepDimensions
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepRadii
import com.aedev.treep.core.designsystem.TreepTextAction
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.designsystem.withTabularNumerals

internal enum class PartnerCompactButtonTone {
    Primary,
    Tonal,
    Danger,
}

/**
 * Sleek, content-wrapping minimalist action button with an accessible 48dp touch height.
 * Replaces heavy full-width slabs in list headers, card footers, and modal dialogs.
 */
@Composable
internal fun PartnerCompactButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    tone: PartnerCompactButtonTone = PartnerCompactButtonTone.Primary,
) {
    val extended = TreepExtendedTheme.colors
    val containerColor = when (tone) {
        PartnerCompactButtonTone.Primary -> MaterialTheme.colorScheme.primary
        PartnerCompactButtonTone.Tonal -> extended.blueTone.container
        PartnerCompactButtonTone.Danger -> MaterialTheme.colorScheme.error
    }
    val contentColor = when (tone) {
        PartnerCompactButtonTone.Primary -> MaterialTheme.colorScheme.onPrimary
        PartnerCompactButtonTone.Tonal -> extended.blueTone.content
        PartnerCompactButtonTone.Danger -> MaterialTheme.colorScheme.onError
    }
    val border = when (tone) {
        PartnerCompactButtonTone.Tonal -> BorderStroke(TreepBorders.thin, extended.blueTone.border)
        else -> null
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(TreepRadii.pill),
        border = border,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = extended.subtleSurface,
            disabledContentColor = extended.subtleText,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = modifier.defaultMinSize(minHeight = TreepDimensions.compactButtonHeight),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Minimalist list header pairing an optional count/title on the left with a compact action pill.
 * Uses FlowRow so large fonts and Filipino translations wrap gracefully without clipping.
 */
@Composable
internal fun PartnerListActionHeader(
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    countLabel: String? = null,
    actionIcon: ImageVector? = null,
    actionEnabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val extended = TreepExtendedTheme.colors
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        if (!title.isNullOrBlank() || !countLabel.isNullOrBlank()) {
            Column(
                modifier = Modifier.padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = extended.ink,
                    )
                }
                if (!countLabel.isNullOrBlank()) {
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
                        color = extended.muted,
                    )
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PartnerCompactButton(
                text = actionText,
                onClick = onAction,
                enabled = actionEnabled,
                leadingIcon = actionIcon,
                tone = PartnerCompactButtonTone.Primary,
            )
            trailing?.invoke()
        }
    }
}

/**
 * Quiet, scannable metadata row pairing a subtle 15dp icon with crisp text.
 */
@Composable
internal fun PartnerMetaRow(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    iconTint: Color = TreepExtendedTheme.colors.muted,
) {
    val extended = TreepExtendedTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(15.dp),
        )
        Text(
            text = text,
            style = (if (emphasized) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall)
                .withTabularNumerals()
                .copy(fontWeight = if (emphasized) FontWeight.Medium else FontWeight.Normal),
            color = if (emphasized) extended.ink else extended.muted,
        )
    }
}

/**
 * Minimalist monospaced/tabular pill for vehicle plate numbers or subtle metadata tags.
 */
@Composable
internal fun PartnerSubtleTag(
    text: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    val extended = TreepExtendedTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(extended.subtleSurface)
            .border(TreepBorders.thin, extended.border, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = extended.muted,
                modifier = Modifier.size(13.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.withTabularNumerals().copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp,
            ),
            color = extended.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Minimalist Treep-styled selectable chip replacing raw Material FilterChips.
 */
@Composable
internal fun PartnerSelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val extended = TreepExtendedTheme.colors
    val shape = RoundedCornerShape(TreepRadii.pill)
    val bgColor = when {
        !enabled -> extended.subtleSurface
        selected -> extended.blueTone.container
        else -> extended.cardSurface
    }
    val borderColor = when {
        !enabled -> extended.border
        selected -> extended.brandBlue
        else -> extended.borderStrong
    }
    val textColor = when {
        !enabled -> extended.subtleText
        selected -> extended.blueTone.content
        else -> extended.ink
    }
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(shape)
            .background(bgColor)
            .border(if (selected) 1.5.dp else TreepBorders.thin, borderColor, shape)
            .clickable(enabled = enabled, role = Role.Checkbox, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (selected) {
            Icon(
                imageVector = TreepIcons.Check,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.withTabularNumerals().copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = textColor,
        )
    }
}

/**
 * Minimalist status toggle row for Active / Inactive form controls.
 */
@Composable
internal fun PartnerStatusToggleRow(
    active: Boolean,
    activeLabel: String,
    inactiveLabel: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val extended = TreepExtendedTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(TreepRadii.input))
            .background(extended.subtleSurface)
            .border(TreepBorders.thin, extended.border, RoundedCornerShape(TreepRadii.input))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.partner_status_label),
            style = MaterialTheme.typography.labelLarge,
            color = extended.muted,
        )
        PartnerSelectChip(
            label = if (active) activeLabel else inactiveLabel,
            selected = active,
            enabled = enabled,
            onClick = onToggle,
        )
    }
}

/**
 * Minimalist interactive Date & Time picker field replacing plain outlined buttons.
 */
@Composable
internal fun PartnerDateTimePickerRow(
    label: String,
    value: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    val hasValue = value.isNotBlank()
    val shape = RoundedCornerShape(TreepRadii.input)
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = if (enabled) extended.cardSurface else extended.subtleSurface,
        border = BorderStroke(
            width = TreepBorders.thin,
            color = if (hasValue) extended.borderStrong else extended.border,
        ),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 62.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (hasValue) extended.blueTone.container else extended.subtleSurface)
                    .border(
                        TreepBorders.thin,
                        if (hasValue) extended.blueTone.border else extended.border,
                        RoundedCornerShape(10.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = TreepIcons.Clock,
                    contentDescription = null,
                    tint = if (hasValue) extended.blueTone.content else extended.muted,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.2.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = extended.muted,
                )
                Text(
                    text = if (hasValue) value else stringResource(R.string.partner_select_date_time),
                    style = MaterialTheme.typography.bodyLarge.withTabularNumerals().copy(
                        fontWeight = if (hasValue) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (hasValue) extended.ink else extended.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = TreepIcons.ChevronRight,
                contentDescription = null,
                tint = extended.subtleText,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Unified modern minimalist Partner dialog with crisp typography, 24dp surface, hairline border,
 * and balanced compact action buttons.
 */
@Composable
internal fun PartnerMinimalDialog(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    destructive: Boolean = false,
    confirmText: String? = null,
    confirmEnabled: Boolean = true,
    onConfirm: (() -> Unit)? = null,
    dismissText: String? = null,
    onDismiss: (() -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        PartnerMinimalDialogSurface(
            title = title,
            description = description,
            icon = icon,
            destructive = destructive,
            confirmText = confirmText,
            confirmEnabled = confirmEnabled,
            onConfirm = onConfirm,
            dismissText = dismissText,
            onDismiss = onDismiss ?: onDismissRequest,
            content = content,
            modifier = modifier.padding(horizontal = 24.dp),
        )
    }
}

@Composable
internal fun PartnerMinimalDialogSurface(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    destructive: Boolean = false,
    confirmText: String? = null,
    confirmEnabled: Boolean = true,
    onConfirm: (() -> Unit)? = null,
    dismissText: String? = null,
    onDismiss: (() -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val extended = TreepExtendedTheme.colors
    val badgeTone = if (destructive) extended.dangerTone else extended.blueTone
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp),
        shape = RoundedCornerShape(TreepRadii.sheet),
        color = extended.cardSurface,
        border = BorderStroke(TreepBorders.thin, extended.border),
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(badgeTone.container)
                            .border(TreepBorders.thin, badgeTone.border, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = badgeTone.content,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = extended.ink,
                    modifier = Modifier.weight(1f),
                )
            }
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extended.muted,
                )
            }
            if (content != null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = content,
                )
            }
            if ((dismissText != null && onDismiss != null) || (confirmText != null && onConfirm != null)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (dismissText != null && onDismiss != null) {
                        TreepTextAction(
                            text = dismissText,
                            onClick = onDismiss,
                        )
                    }
                    if (confirmText != null && onConfirm != null) {
                        Spacer(Modifier.width(8.dp))
                        PartnerCompactButton(
                            text = confirmText,
                            onClick = onConfirm,
                            enabled = confirmEnabled,
                            tone = if (destructive) PartnerCompactButtonTone.Danger else PartnerCompactButtonTone.Primary,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Modern minimalist Treep-themed DatePicker modal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PartnerDatePickerModal(
    label: String,
    state: DatePickerState,
    confirmText: String,
    dismissText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        PartnerDatePickerSurface(
            label = label,
            state = state,
            confirmText = confirmText,
            dismissText = dismissText,
            onDismiss = onDismiss,
            onConfirm = onConfirm,
            modifier = modifier.padding(horizontal = 16.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PartnerDatePickerSurface(
    label: String,
    state: DatePickerState,
    confirmText: String,
    dismissText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 400.dp),
        shape = RoundedCornerShape(TreepRadii.sheet),
        color = extended.cardSurface,
        border = BorderStroke(TreepBorders.thin, extended.border),
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.partner_pick_date).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.brandBlue,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = extended.ink,
                )
            }
            DatePicker(
                state = state,
                title = null,
                showModeToggle = true,
                colors = DatePickerDefaults.colors(
                    containerColor = extended.cardSurface,
                    titleContentColor = extended.muted,
                    headlineContentColor = extended.ink,
                    weekdayContentColor = extended.muted,
                    subheadContentColor = extended.ink,
                    navigationContentColor = extended.ink,
                    yearContentColor = extended.ink,
                    currentYearContentColor = extended.brandBlue,
                    selectedYearContentColor = MaterialTheme.colorScheme.onPrimary,
                    selectedYearContainerColor = MaterialTheme.colorScheme.primary,
                    dayContentColor = extended.ink,
                    disabledDayContentColor = extended.subtleText,
                    selectedDayContentColor = MaterialTheme.colorScheme.onPrimary,
                    selectedDayContainerColor = MaterialTheme.colorScheme.primary,
                    todayContentColor = extended.brandBlue,
                    todayDateBorderColor = extended.brandBlue,
                    dividerColor = extended.divider,
                ),
            )
            TreepDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TreepTextAction(
                    text = dismissText,
                    onClick = onDismiss,
                )
                Spacer(Modifier.width(8.dp))
                PartnerCompactButton(
                    text = confirmText,
                    enabled = state.selectedDateMillis != null,
                    onClick = onConfirm,
                )
            }
        }
    }
}

/**
 * Modern minimalist Treep-themed TimePicker modal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PartnerTimePickerModal(
    label: String,
    state: TimePickerState,
    confirmText: String,
    dismissText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        PartnerTimePickerSurface(
            label = label,
            state = state,
            confirmText = confirmText,
            dismissText = dismissText,
            onDismiss = onDismiss,
            onConfirm = onConfirm,
            modifier = modifier.padding(horizontal = 20.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PartnerTimePickerSurface(
    label: String,
    state: TimePickerState,
    confirmText: String,
    dismissText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 380.dp),
        shape = RoundedCornerShape(TreepRadii.sheet),
        color = extended.cardSurface,
        border = BorderStroke(TreepBorders.thin, extended.border),
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.partner_pick_time).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.brandBlue,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = extended.ink,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                TimePicker(
                    state = state,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = extended.subtleSurface,
                        clockDialSelectedContentColor = MaterialTheme.colorScheme.onPrimary,
                        clockDialContentColor = extended.ink,
                        selectorColor = MaterialTheme.colorScheme.primary,
                        containerColor = extended.cardSurface,
                        periodSelectorBorderColor = extended.borderStrong,
                        periodSelectorSelectedContainerColor = extended.blueTone.container,
                        periodSelectorContainerColor = extended.cardSurface,
                        periodSelectorSelectedContentColor = extended.blueTone.content,
                        periodSelectorContentColor = extended.muted,
                        timeSelectorSelectedContainerColor = extended.blueTone.container,
                        timeSelectorContainerColor = extended.subtleSurface,
                        timeSelectorSelectedContentColor = extended.blueTone.content,
                        timeSelectorContentColor = extended.ink,
                    ),
                )
            }
            Spacer(Modifier.height(8.dp))
            TreepDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TreepTextAction(
                    text = dismissText,
                    onClick = onDismiss,
                )
                Spacer(Modifier.width(8.dp))
                PartnerCompactButton(
                    text = confirmText,
                    onClick = onConfirm,
                )
            }
        }
    }
}

/**
 * Modern minimalist bottom sheet surface matching TreepExtendedTheme.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PartnerMinimalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val extended = TreepExtendedTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(topStart = TreepRadii.sheet, topEnd = TreepRadii.sheet),
        containerColor = extended.cardSurface,
        contentColor = extended.ink,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(extended.borderStrong),
            )
        },
        modifier = modifier,
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Minimal Date Picker - Light", showBackground = true, widthDp = 390, heightDp = 640)
@Preview(
    name = "Minimal Date Picker - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    widthDp = 390,
    heightDp = 640,
)
@Composable
private fun PreviewPartnerDatePickerSurface() {
    TreepTheme {
        val state = rememberDatePickerState(initialSelectedDateMillis = 1797206400000L)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(TreepExtendedTheme.colors.canvas)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            PartnerDatePickerSurface(
                label = "Departure",
                state = state,
                confirmText = "Choose time",
                dismissText = "Cancel",
                onDismiss = {},
                onConfirm = {},
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Minimal Time Picker - Light", showBackground = true, widthDp = 390, heightDp = 560)
@Preview(
    name = "Minimal Time Picker - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    widthDp = 390,
    heightDp = 560,
)
@Composable
private fun PreviewPartnerTimePickerSurface() {
    TreepTheme {
        val state = rememberTimePickerState(initialHour = 12, initialMinute = 0, is24Hour = true)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(TreepExtendedTheme.colors.canvas)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            PartnerTimePickerSurface(
                label = "Departure",
                state = state,
                confirmText = "Set time",
                dismissText = "Cancel",
                onDismiss = {},
                onConfirm = {},
            )
        }
    }
}

@Preview(name = "Minimal Danger Dialog - Light", showBackground = true, widthDp = 390, heightDp = 340)
@Preview(
    name = "Minimal Danger Dialog - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    widthDp = 390,
    heightDp = 340,
)
@Composable
private fun PreviewPartnerMinimalDialogSurface() {
    TreepTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(TreepExtendedTheme.colors.canvas)
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            PartnerMinimalDialogSurface(
                title = "Discard trip draft?",
                description = "Your unsaved trip details will be lost.",
                icon = TreepIcons.AlertCircle,
                destructive = true,
                confirmText = "Discard draft",
                onConfirm = {},
                dismissText = "Back",
                onDismiss = {},
            )
        }
    }
}
