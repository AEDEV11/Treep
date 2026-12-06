package com.aedev.treep.partner

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.R as DesignSystemR
import com.aedev.treep.core.designsystem.TreepBorders
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepRadii
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepTheme

internal enum class PartnerMutationTone {
    Primary,
    Danger,
}

internal data class PartnerMutationState(
    @StringRes val messageRes: Int,
    val tone: PartnerMutationTone = PartnerMutationTone.Primary,
)

@Composable
internal fun rememberPartnerShimmerBrush(): Brush {
    val extended = TreepExtendedTheme.colors
    val transition = rememberInfiniteTransition(label = "partnerShimmer")
    val translate by transition.animateFloat(
        initialValue = -320f,
        targetValue = 960f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerOffset",
    )
    return Brush.linearGradient(
        colors = listOf(
            extended.skeletonBase,
            extended.skeletonHighlight,
            extended.skeletonBase,
        ),
        start = Offset(translate, 0f),
        end = Offset(translate + 280f, 160f),
    )
}

@Composable
internal fun PartnerSkeletonBone(
    modifier: Modifier = Modifier,
    brush: Brush = rememberPartnerShimmerBrush(),
    shape: Shape = RoundedCornerShape(8.dp),
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush),
    )
}

@Composable
internal fun PartnerListSkeleton(
    modifier: Modifier = Modifier,
    itemCount: Int = 4,
    showLeadingIcon: Boolean = true,
    showPrimaryAction: Boolean = false,
) {
    val brush = rememberPartnerShimmerBrush()
    val loadingDescription = stringResource(R.string.partner_loading)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = loadingDescription },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showPrimaryAction) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PartnerSkeletonBone(
                    modifier = Modifier
                        .width(72.dp)
                        .height(14.dp),
                    brush = brush,
                )
                PartnerSkeletonBone(
                    modifier = Modifier
                        .width(136.dp)
                        .height(40.dp),
                    brush = brush,
                    shape = RoundedCornerShape(TreepRadii.pill),
                )
            }
        }
        repeat(itemCount) { index ->
            TreepCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (showLeadingIcon) {
                            PartnerSkeletonBone(
                                modifier = Modifier.size(40.dp),
                                brush = brush,
                                shape = RoundedCornerShape(12.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PartnerSkeletonBone(
                                modifier = Modifier
                                    .fillMaxWidth(if (index % 2 == 0) 0.72f else 0.62f)
                                    .height(16.dp),
                                brush = brush,
                            )
                            PartnerSkeletonBone(
                                modifier = Modifier
                                    .fillMaxWidth(if (index % 2 == 0) 0.44f else 0.52f)
                                    .height(12.dp),
                                brush = brush,
                            )
                        }
                        PartnerSkeletonBone(
                            modifier = Modifier
                                .width(64.dp)
                                .height(24.dp),
                            brush = brush,
                            shape = RoundedCornerShape(TreepRadii.pill),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        PartnerSkeletonBone(
                            modifier = Modifier
                                .fillMaxWidth(0.42f)
                                .height(13.dp),
                            brush = brush,
                        )
                        PartnerSkeletonBone(
                            modifier = Modifier
                                .width(52.dp)
                                .height(14.dp),
                            brush = brush,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PartnerKpiGridSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberPartnerShimmerBrush()
    val loadingDescription = stringResource(R.string.partner_loading)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = loadingDescription },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(2) {
                    TreepCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PartnerSkeletonBone(
                                modifier = Modifier.size(34.dp),
                                brush = brush,
                                shape = RoundedCornerShape(10.dp),
                            )
                            PartnerSkeletonBone(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(26.dp),
                                brush = brush,
                            )
                            PartnerSkeletonBone(
                                modifier = Modifier
                                    .fillMaxWidth(0.82f)
                                    .height(12.dp),
                                brush = brush,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PartnerManifestSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberPartnerShimmerBrush()
    val loadingDescription = stringResource(R.string.partner_loading)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = loadingDescription },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TreepCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PartnerSkeletonBone(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(18.dp),
                    brush = brush,
                )
                PartnerSkeletonBone(
                    modifier = Modifier
                        .fillMaxWidth(0.56f)
                        .height(13.dp),
                    brush = brush,
                )
                PartnerSkeletonBone(
                    modifier = Modifier
                        .fillMaxWidth(0.48f)
                        .height(13.dp),
                    brush = brush,
                )
                PartnerSkeletonBone(
                    modifier = Modifier
                        .width(128.dp)
                        .height(24.dp),
                    brush = brush,
                    shape = RoundedCornerShape(TreepRadii.pill),
                )
            }
        }
        PartnerListSkeleton(itemCount = 3, showLeadingIcon = false)
    }
}

@Composable
internal fun PartnerCompactListSkeleton(
    modifier: Modifier = Modifier,
    rowCount: Int = 5,
) {
    val brush = rememberPartnerShimmerBrush()
    val loadingDescription = stringResource(R.string.partner_loading)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = loadingDescription },
    ) {
        repeat(rowCount) { index ->
            if (index > 0) TreepDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PartnerSkeletonBone(
                    modifier = Modifier.size(34.dp),
                    brush = brush,
                    shape = RoundedCornerShape(10.dp),
                )
                PartnerSkeletonBone(
                    modifier = Modifier
                        .fillMaxWidth(if (index % 2 == 0) 0.56f else 0.44f)
                        .height(15.dp),
                    brush = brush,
                )
            }
        }
    }
}

@Composable
internal fun PartnerLoadingScreen(modifier: Modifier = Modifier) {
    val extended = TreepExtendedTheme.colors
    val brush = rememberPartnerShimmerBrush()
    val loadingDescription = stringResource(R.string.partner_loading)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(extended.canvas)
            .statusBarsPadding()
            .semantics { contentDescription = loadingDescription },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(extended.cardSurface)
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PartnerSkeletonBone(
                    modifier = Modifier.size(32.dp),
                    brush = brush,
                    shape = RoundedCornerShape(10.dp),
                )
                PartnerSkeletonBone(
                    modifier = Modifier
                        .width(108.dp)
                        .height(18.dp),
                    brush = brush,
                )
            }
            PartnerSkeletonBone(
                modifier = Modifier
                    .width(74.dp)
                    .height(24.dp),
                brush = brush,
                shape = RoundedCornerShape(TreepRadii.pill),
            )
        }
        TreepDivider()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PartnerSkeletonBone(
                    modifier = Modifier
                        .width(92.dp)
                        .height(12.dp),
                    brush = brush,
                )
                PartnerSkeletonBone(
                    modifier = Modifier
                        .width(172.dp)
                        .height(24.dp),
                    brush = brush,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(2) {
                    TreepCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PartnerSkeletonBone(
                                modifier = Modifier.size(34.dp),
                                brush = brush,
                                shape = RoundedCornerShape(10.dp),
                            )
                            PartnerSkeletonBone(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(24.dp),
                                brush = brush,
                            )
                            PartnerSkeletonBone(
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .height(12.dp),
                                brush = brush,
                            )
                        }
                    }
                }
            }
            PartnerListSkeleton(itemCount = 3, showLeadingIcon = true)
        }
    }
}

/**
 * Modern Treep-branded loading overlay used exclusively during write mutations
 * (saving, updating, deleting, cancelling, publishing).
 */
@Composable
internal fun PartnerMutationLoadingOverlay(
    mutation: PartnerMutationState?,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    AnimatedVisibility(
        visible = mutation != null,
        enter = fadeIn(animationSpec = tween(160)),
        exit = fadeOut(animationSpec = tween(140)),
        modifier = modifier.fillMaxSize(),
    ) {
        val activeMutation = mutation ?: return@AnimatedVisibility
        val message = stringResource(activeMutation.messageRes)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (extended.isDark) 0.60f else 0.34f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            PartnerMutationLoadingCard(
                message = message,
                tone = activeMutation.tone,
            )
        }
    }
}

@Composable
internal fun PartnerMutationLoadingCard(
    message: String,
    modifier: Modifier = Modifier,
    tone: PartnerMutationTone = PartnerMutationTone.Primary,
    subtitle: String = stringResource(R.string.partner_mutation_wait),
) {
    val extended = TreepExtendedTheme.colors
    val transition = rememberInfiniteTransition(label = "partnerMutationLoader")
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "orbitAngle",
    )
    val pulseScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "badgePulse",
    )
    val trackProgress by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "trackSweep",
    )

    val isDanger = tone == PartnerMutationTone.Danger
    val accentPrimary = if (isDanger) extended.dangerTone.content else extended.brandBlue
    val accentSecondary = if (isDanger) extended.dangerTone.border else extended.roadGold
    val badgeTone = if (isDanger) extended.dangerTone else extended.blueTone

    Surface(
        modifier = modifier
            .widthIn(min = 248.dp, max = 304.dp)
            .semantics {
                contentDescription = message
                liveRegion = LiveRegionMode.Polite
            },
        shape = RoundedCornerShape(24.dp),
        color = extended.cardSurface,
        border = BorderStroke(TreepBorders.thin, extended.border),
        shadowElevation = 14.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 26.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(72.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 3.5.dp.toPx()
                    val inset = strokeWidth / 2f + 2.dp.toPx()
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    val topLeft = Offset(inset, inset)

                    drawArc(
                        color = badgeTone.border.copy(alpha = 0.55f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = accentPrimary,
                        startAngle = orbitAngle - 90f,
                        sweepAngle = 116f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = accentSecondary,
                        startAngle = orbitAngle + 95f,
                        sweepAngle = 48f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(if (!isDanger && extended.isDark) Color.White else badgeTone.container)
                        .border(TreepBorders.thin, badgeTone.border, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isDanger) {
                        Icon(
                            imageVector = TreepIcons.Trash,
                            contentDescription = null,
                            tint = extended.dangerTone.content,
                            modifier = Modifier.size(22.dp),
                        )
                    } else {
                        Image(
                            painter = painterResource(DesignSystemR.drawable.treep_logo),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = extended.ink,
                textAlign = TextAlign.Center,
            )

            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.muted,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(18.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
            ) {
                val radius = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = extended.subtleSurface,
                    cornerRadius = radius,
                )
                val barWidth = size.width * 0.36f
                val startX = (trackProgress * size.width).coerceAtLeast(0f)
                val endX = (trackProgress * size.width + barWidth).coerceAtMost(size.width)
                if (endX > startX) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(accentPrimary, accentSecondary),
                            startX = startX,
                            endX = endX,
                        ),
                        topLeft = Offset(startX, 0f),
                        size = Size(endX - startX, size.height),
                        cornerRadius = radius,
                    )
                }
            }
        }
    }
}

@Preview(name = "Skeleton List - Light", showBackground = true, widthDp = 390, heightDp = 760)
@Preview(name = "Skeleton List - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, widthDp = 390, heightDp = 760)
@Composable
private fun PartnerListSkeletonPreview() {
    TreepTheme {
        Surface(color = TreepExtendedTheme.colors.canvas, modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.padding(TreepSpacing.screenHorizontal)) {
                PartnerListSkeleton(itemCount = 4, showLeadingIcon = true, showPrimaryAction = true)
            }
        }
    }
}

@Preview(name = "Skeleton Workspace Screen", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PartnerLoadingScreenPreview() {
    TreepTheme {
        PartnerLoadingScreen()
    }
}

@Preview(name = "Mutation Saving Overlay - Light", showBackground = true, widthDp = 390, heightDp = 640)
@Preview(name = "Mutation Saving Overlay - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun PartnerMutationSavingPreview() {
    TreepTheme {
        Box(modifier = Modifier.fillMaxSize().background(TreepExtendedTheme.colors.canvas)) {
            Box(modifier = Modifier.padding(TreepSpacing.screenHorizontal)) {
                PartnerListSkeleton(itemCount = 3, showLeadingIcon = true)
            }
            PartnerMutationLoadingOverlay(
                mutation = PartnerMutationState(R.string.partner_saving, PartnerMutationTone.Primary),
            )
        }
    }
}

@Preview(name = "Mutation Deleting Overlay - Light", showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun PartnerMutationDeletingPreview() {
    TreepTheme {
        Box(modifier = Modifier.fillMaxSize().background(TreepExtendedTheme.colors.canvas)) {
            Box(modifier = Modifier.padding(TreepSpacing.screenHorizontal)) {
                PartnerListSkeleton(itemCount = 3, showLeadingIcon = false)
            }
            PartnerMutationLoadingOverlay(
                mutation = PartnerMutationState(R.string.partner_deleting, PartnerMutationTone.Danger),
            )
        }
    }
}
