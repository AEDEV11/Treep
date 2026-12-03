package com.aedev.treep.core.designsystem

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class TreepStatusTone {
    Neutral,
    Info,
    Success,
    Warning,
    Danger,
    Gold,
}

@Composable
fun TreepStatusBadge(
    label: String,
    tone: TreepStatusTone = TreepStatusTone.Neutral,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    val palette = when (tone) {
        TreepStatusTone.Neutral -> extended.neutralTone
        TreepStatusTone.Info -> extended.infoTone
        TreepStatusTone.Success -> extended.successTone
        TreepStatusTone.Warning -> extended.warningTone
        TreepStatusTone.Danger -> extended.dangerTone
        TreepStatusTone.Gold -> extended.goldTone
    }
    val resolvedIcon = icon ?: when (tone) {
        TreepStatusTone.Neutral -> TreepIcons.Clock
        TreepStatusTone.Info -> TreepIcons.Info
        TreepStatusTone.Success -> TreepIcons.CheckCircle
        TreepStatusTone.Warning -> TreepIcons.AlertCircle
        TreepStatusTone.Danger -> TreepIcons.ShieldAlert
        TreepStatusTone.Gold -> TreepIcons.Clock
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(TreepRadii.pill))
            .background(palette.container)
            .border(TreepBorders.thin, palette.border, RoundedCornerShape(TreepRadii.pill))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = resolvedIcon,
            contentDescription = null,
            tint = palette.content,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                letterSpacing = 0.2.sp,
                fontWeight = FontWeight.Bold,
                color = palette.content,
            ),
        )
    }
}

@Composable
fun TreepInlineBanner(
    message: String,
    tone: TreepStatusTone = TreepStatusTone.Info,
    title: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    val palette = when (tone) {
        TreepStatusTone.Neutral -> extended.neutralTone
        TreepStatusTone.Info -> extended.infoTone
        TreepStatusTone.Success -> extended.successTone
        TreepStatusTone.Warning -> extended.warningTone
        TreepStatusTone.Danger -> extended.dangerTone
        TreepStatusTone.Gold -> extended.goldTone
    }
    val resolvedIcon = icon ?: when (tone) {
        TreepStatusTone.Neutral -> TreepIcons.Info
        TreepStatusTone.Info -> TreepIcons.Info
        TreepStatusTone.Success -> TreepIcons.CheckCircle
        TreepStatusTone.Warning -> TreepIcons.AlertCircle
        TreepStatusTone.Danger -> TreepIcons.AlertCircle
        TreepStatusTone.Gold -> TreepIcons.ShieldCheck
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(TreepRadii.input))
            .background(palette.container)
            .border(TreepBorders.thin, palette.border, RoundedCornerShape(TreepRadii.input))
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .semantics {
                if (tone == TreepStatusTone.Danger) {
                    liveRegion = LiveRegionMode.Assertive
                } else {
                    liveRegion = LiveRegionMode.Polite
                }
            },
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = resolvedIcon,
            contentDescription = null,
            tint = palette.content,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.content,
                )
                Spacer(Modifier.height(2.dp))
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.content,
            )
        }
    }
}

@Composable
fun TreepLoadingIndicator(
    message: String,
    logoDescription: String = "Treep logo",
    roleBadge: String? = null,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(extended.canvas)
            .padding(TreepSpacing.large),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            color = if (extended.isDark) Color.White else extended.cardSurface,
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(TreepBorders.thin, extended.border),
            modifier = Modifier.size(80.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.treep_logo),
                    contentDescription = logoDescription,
                    modifier = Modifier.size(50.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "treep",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1.0).sp,
                    color = extended.ink,
                ),
            )
            if (!roleBadge.isNullOrBlank()) {
                TreepStatusBadge(label = roleBadge, tone = TreepStatusTone.Info, icon = TreepIcons.ShieldCheck)
            }
        }
        Spacer(Modifier.height(24.dp))
        CircularProgressIndicator(
            color = extended.brandBlue,
            strokeWidth = 3.dp,
            modifier = Modifier.size(28.dp),
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = extended.muted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Column(
            modifier = Modifier.width(200.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TreepSkeleton(width = 180.dp, height = 10.dp)
            TreepSkeleton(width = 130.dp, height = 10.dp)
        }
    }
}

@Composable
fun TreepSkeleton(
    modifier: Modifier = Modifier,
    width: Dp? = null,
    height: Dp = 14.dp,
) {
    val extended = TreepExtendedTheme.colors
    val transition = rememberInfiniteTransition(label = "treepSkeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skeletonAlpha",
    )
    val sizedModifier = if (width != null) modifier.width(width).height(height) else modifier.fillMaxWidth().height(height)
    Box(
        modifier = sizedModifier
            .alpha(alpha)
            .clip(RoundedCornerShape(8.dp))
            .background(extended.skeletonBase),
    )
}

@Composable
fun TreepEmptyState(
    title: String,
    description: String,
    icon: ImageVector = TreepIcons.Compass,
    badgeLabel: String? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    TreepCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(TreepDimensions.iconContainerLarge)
                    .clip(RoundedCornerShape(16.dp))
                    .background(extended.blueTone.container)
                    .border(TreepBorders.thin, extended.blueTone.border, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = extended.blueTone.content,
                    modifier = Modifier.size(24.dp),
                )
            }
            if (!badgeLabel.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                TreepStatusBadge(label = badgeLabel, tone = TreepStatusTone.Gold, icon = TreepIcons.Clock)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = extended.ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = extended.muted,
                textAlign = TextAlign.Center,
            )
            if (!actionText.isNullOrBlank() && onAction != null) {
                Spacer(Modifier.height(18.dp))
                TreepOutlinedButton(
                    text = actionText,
                    onClick = onAction,
                )
            }
        }
    }
}

@Composable
fun TreepErrorState(
    title: String,
    message: String,
    primaryActionText: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    icon: ImageVector = TreepIcons.AlertCircle,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(extended.canvas)
            .padding(TreepSpacing.screenHorizontal),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TreepCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(TreepDimensions.iconContainerLarge)
                        .clip(RoundedCornerShape(16.dp))
                        .background(extended.dangerTone.container)
                        .border(TreepBorders.thin, extended.dangerTone.border, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = extended.dangerTone.content,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = extended.ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extended.dangerTone.content,
                    textAlign = TextAlign.Center,
                )
                if (!primaryActionText.isNullOrBlank() && onPrimaryAction != null) {
                    Spacer(Modifier.height(20.dp))
                    TreepButton(
                        text = primaryActionText,
                        onClick = onPrimaryAction,
                        leadingIcon = TreepIcons.Refresh,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (!secondaryActionText.isNullOrBlank() && onSecondaryAction != null) {
                    Spacer(Modifier.height(8.dp))
                    TreepOutlinedButton(
                        text = secondaryActionText,
                        onClick = onSecondaryAction,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun TreepSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        TreepSnackbar(message = data.visuals.message, extended = extended)
    }
}

@Composable
fun TreepSnackbar(
    message: String,
    extended: TreepExtendedColors = TreepExtendedTheme.colors,
    modifier: Modifier = Modifier,
) {
    Snackbar(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(TreepRadii.input),
        containerColor = if (extended.isDark) Color(0xFF1E2B44) else TreepColors.primaryText,
        contentColor = Color.White,
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun TreepDialog(
    title: String,
    description: String,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
    busy: Boolean = false,
) {
    val extended = TreepExtendedTheme.colors
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        shape = RoundedCornerShape(TreepRadii.sheet),
        containerColor = extended.cardSurface,
        titleContentColor = extended.ink,
        textContentColor = extended.muted,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            TreepButton(
                text = confirmText,
                onClick = onConfirm,
                enabled = !busy,
                loading = busy,
                tone = if (destructive) TreepButtonTone.Danger else TreepButtonTone.Primary,
            )
        },
        dismissButton = {
            TreepTextAction(
                text = dismissText,
                onClick = onDismiss,
                enabled = !busy,
            )
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreepBottomSheet(
    title: String,
    onDismissRequest: () -> Unit,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val extended = TreepExtendedTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = TreepRadii.sheet, topEnd = TreepRadii.sheet),
        containerColor = extended.cardSurface,
        contentColor = extended.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TreepSpacing.screenHorizontal)
                .padding(bottom = TreepSpacing.large),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = extended.ink,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.muted,
                )
            }
            Spacer(Modifier.height(14.dp))
            TreepDivider()
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun TreepProgressIndicator(
    currentStep: Int,
    totalSteps: Int,
    stepLabel: String,
    stepTitle: String? = null,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    val clampedTotal = totalSteps.coerceAtLeast(1)
    val clampedCurrent = currentStep.coerceIn(1, clampedTotal)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stepLabel,
                style = MaterialTheme.typography.labelMedium.withTabularNumerals().copy(
                    fontWeight = FontWeight.Bold,
                    color = extended.brandBlue,
                ),
            )
            if (!stepTitle.isNullOrBlank()) {
                Text(
                    text = stepTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.muted,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(clampedTotal) { index ->
                val completed = index < clampedCurrent
                val isCurrent = index == clampedCurrent - 1
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(TreepRadii.pill))
                        .background(
                            when {
                                isCurrent -> extended.brandBlue
                                completed -> extended.roadGold
                                else -> extended.border
                            },
                        ),
                )
            }
        }
    }
}

@Composable
fun TreepUploadProgressBar(
    progressPercent: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        LinearProgressIndicator(
            progress = { (progressPercent.coerceIn(0, 100)) / 100f },
            color = extended.brandBlue,
            trackColor = extended.subtleSurface,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
            color = extended.muted,
        )
    }
}
