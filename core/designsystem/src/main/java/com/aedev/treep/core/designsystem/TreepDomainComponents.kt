package com.aedev.treep.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TreepAvatar(
    displayName: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    accentGold: Boolean = false,
) {
    val extended = TreepExtendedTheme.colors
    val initials = displayName
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "TR" }

    val palette = if (accentGold) extended.goldTone else extended.blueTone
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.container)
            .border(TreepBorders.thin, palette.border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp,
                color = palette.content,
            ),
        )
    }
}

@Composable
fun TreepListItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    iconTone: TreepStatusTone = TreepStatusTone.Info,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val extended = TreepExtendedTheme.colors
    val palette = when (iconTone) {
        TreepStatusTone.Neutral -> extended.neutralTone
        TreepStatusTone.Info -> extended.blueTone
        TreepStatusTone.Success -> extended.successTone
        TreepStatusTone.Warning -> extended.warningTone
        TreepStatusTone.Danger -> extended.dangerTone
        TreepStatusTone.Gold -> extended.goldTone
    }

    val rowModifier = modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = TreepDimensions.minTouchTarget)
        .then(
            if (onClick != null) {
                Modifier
                    .clip(RoundedCornerShape(TreepRadii.control))
                    .clickable(onClick = onClick)
            } else {
                Modifier
            },
        )
        .padding(vertical = 8.dp)

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leadingIcon != null) {
            Box(
                modifier = Modifier
                    .size(TreepDimensions.iconContainerSmall)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.container)
                    .border(TreepBorders.thin, palette.border, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = palette.content,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = extended.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.muted,
                )
            }
        }
        if (trailing != null) {
            trailing()
        } else if (onClick != null) {
            Icon(
                imageVector = TreepIcons.ChevronRight,
                contentDescription = null,
                tint = extended.subtleText,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun TreepDocumentUploadCard(
    categoryTitle: String,
    actionLabel: String,
    statusLabel: String,
    uploaded: Boolean,
    uploading: Boolean = false,
    progressPercent: Int = 0,
    formatHint: String = "JPEG, PNG, or PDF up to 10 MB",
    enabled: Boolean = true,
    onSelectFile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    TreepCard(
        modifier = modifier,
        borderColor = if (uploaded) extended.successTone.border else extended.border,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val iconPalette = if (uploaded) extended.successTone else extended.blueTone
            Box(
                modifier = Modifier
                    .size(TreepDimensions.iconContainerMedium)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconPalette.container)
                    .border(TreepBorders.thin, iconPalette.border, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (uploaded) TreepIcons.CheckCircle else TreepIcons.FileText,
                    contentDescription = null,
                    tint = iconPalette.content,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = categoryTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = extended.ink,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    TreepStatusBadge(
                        label = statusLabel,
                        tone = if (uploaded) TreepStatusTone.Success else TreepStatusTone.Neutral,
                        icon = if (uploaded) TreepIcons.CheckCircle else TreepIcons.Upload,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = formatHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.muted,
                )
                if (uploading) {
                    Spacer(Modifier.height(10.dp))
                    TreepUploadProgressBar(
                        progressPercent = progressPercent,
                        label = "$progressPercent%",
                    )
                }
                Spacer(Modifier.height(12.dp))
                TreepOutlinedButton(
                    text = actionLabel,
                    onClick = onSelectFile,
                    enabled = enabled && !uploading,
                    leadingIcon = if (uploaded) TreepIcons.Refresh else TreepIcons.Upload,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun TreepVerificationStatusCard(
    statusBadgeLabel: String,
    statusTone: TreepStatusTone,
    headline: String,
    partnerTypeLabel: String? = null,
    decisionNoteTitle: String? = null,
    decisionNote: String? = null,
    additionalInfoTitle: String? = null,
    additionalInfoNote: String? = null,
    primaryActionText: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    footerNote: String? = null,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    TreepCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TreepStatusBadge(label = statusBadgeLabel, tone = statusTone)
            if (!partnerTypeLabel.isNullOrBlank()) {
                Text(
                    text = partnerTypeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.muted,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = headline,
            style = MaterialTheme.typography.titleLarge,
            color = extended.ink,
        )
        if (!decisionNote.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            TreepInlineBanner(
                title = decisionNoteTitle,
                message = decisionNote,
                tone = if (statusTone == TreepStatusTone.Danger) TreepStatusTone.Danger else TreepStatusTone.Warning,
            )
        }
        if (!additionalInfoNote.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            TreepInlineBanner(
                title = additionalInfoTitle,
                message = additionalInfoNote,
                tone = TreepStatusTone.Warning,
                icon = TreepIcons.AlertCircle,
            )
        }
        if (!footerNote.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = footerNote,
                style = MaterialTheme.typography.bodyMedium,
                color = extended.muted,
            )
        }
        if (!primaryActionText.isNullOrBlank() && onPrimaryAction != null) {
            Spacer(Modifier.height(18.dp))
            TreepButton(
                text = primaryActionText,
                onClick = onPrimaryAction,
                trailingIcon = TreepIcons.ArrowForward,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
