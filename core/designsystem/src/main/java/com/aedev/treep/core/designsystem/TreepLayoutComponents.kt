package com.aedev.treep.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class TreepNavDestination(
    val id: String,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun TreepScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    containerColor: Color = TreepExtendedTheme.colors.canvas,
    constrainMaxWidth: Boolean = true,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        containerColor = containerColor,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        if (constrainMaxWidth) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = TreepDimensions.maxContentWidth),
                ) {
                    content(PaddingValues(0.dp))
                }
            }
        } else {
            content(innerPadding)
        }
    }
}

@Composable
fun TreepBrandLockup(
    logoDescription: String,
    modifier: Modifier = Modifier,
    roleBadge: String? = null,
    logoSize: Dp = TreepDimensions.logoHeaderSize,
) {
    val extended = TreepExtendedTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Surface(
            color = if (extended.isDark) Color.White else Color.Transparent,
            shape = RoundedCornerShape(10.dp),
            modifier = if (extended.isDark) Modifier.padding(0.dp) else Modifier,
        ) {
            Image(
                painter = painterResource(R.drawable.treep_logo),
                contentDescription = logoDescription,
                modifier = Modifier
                    .size(logoSize)
                    .padding(if (extended.isDark) 3.dp else 0.dp),
            )
        }
        Text(
            text = "treep",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1.1).sp,
                color = extended.ink,
            ),
        )
        if (!roleBadge.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(TreepRadii.pill))
                    .background(extended.blueTone.container)
                    .border(TreepBorders.thin, extended.blueTone.border, RoundedCornerShape(TreepRadii.pill))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = roleBadge.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        color = extended.blueTone.content,
                    ),
                )
            }
        }
    }
}

@Composable
fun TreepTopAppBar(
    title: String? = null,
    subtitle: String? = null,
    showBrandLockup: Boolean = false,
    brandLogoDescription: String = "Treep logo",
    roleBadge: String? = null,
    onBack: (() -> Unit)? = null,
    backContentDescription: String = "Back",
    actions: @Composable RowScope.() -> Unit = {},
) {
    val extended = TreepExtendedTheme.colors
    Surface(
        color = extended.cardSurface,
        shadowElevation = TreepElevation.none,
    ) {
        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(TreepDimensions.minTouchTarget),
                    ) {
                        Icon(
                            imageVector = TreepIcons.ArrowBack,
                            contentDescription = backContentDescription,
                            tint = extended.ink,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                } else {
                    Spacer(Modifier.width(8.dp))
                }

                if (showBrandLockup) {
                    TreepBrandLockup(
                        logoDescription = brandLogoDescription,
                        roleBadge = roleBadge,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Column(modifier = Modifier.weight(1f)) {
                        if (!title.isNullOrBlank()) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                color = extended.ink,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = extended.muted,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    content = actions,
                )
            }
            TreepDivider()
        }
    }
}

@Composable
fun TreepBottomNavigation(
    destinations: List<TreepNavDestination>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        TreepDivider()
        NavigationBar(
            containerColor = extended.cardSurface,
            tonalElevation = TreepElevation.none,
            modifier = Modifier.navigationBarsPadding(),
        ) {
            destinations.forEach { destination ->
                val selected = destination.id == selectedId
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(destination.id) },
                    icon = {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    label = {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = destination.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = extended.blueTone.content,
                        selectedTextColor = extended.blueTone.content,
                        indicatorColor = extended.blueTone.container,
                        unselectedIconColor = extended.muted,
                        unselectedTextColor = extended.muted,
                    ),
                )
            }
        }
    }
}

@Composable
fun TreepCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    containerColor: Color = TreepExtendedTheme.colors.cardSurface,
    borderColor: Color = TreepExtendedTheme.colors.border,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(TreepRadii.card)
    val border = BorderStroke(TreepBorders.thin, borderColor)
    if (onClick != null) {
        Card(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            border = border,
            colors = CardDefaults.cardColors(
                containerColor = containerColor,
                contentColor = TreepExtendedTheme.colors.ink,
                disabledContainerColor = TreepExtendedTheme.colors.subtleSurface,
                disabledContentColor = TreepExtendedTheme.colors.subtleText,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = TreepElevation.none),
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Card(
            shape = shape,
            border = border,
            colors = CardDefaults.cardColors(
                containerColor = containerColor,
                contentColor = TreepExtendedTheme.colors.ink,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = TreepElevation.none),
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun TreepSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val extended = TreepExtendedTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        if (!eyebrow.isNullOrBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(extended.roadGold),
                )
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.brandBlue,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = extended.ink,
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.muted,
                    )
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(12.dp))
                trailing()
            }
        }
    }
}

@Composable
fun TreepDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = TreepBorders.thin,
        color = TreepExtendedTheme.colors.divider,
    )
}
