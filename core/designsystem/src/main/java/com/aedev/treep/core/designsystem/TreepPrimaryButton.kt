package com.aedev.treep.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

enum class TreepButtonTone {
    Primary,
    Gold,
    Danger,
}

@Composable
fun TreepButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    tone: TreepButtonTone = TreepButtonTone.Primary,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
) {
    val extended = TreepExtendedTheme.colors
    val containerColor = when (tone) {
        TreepButtonTone.Primary -> MaterialTheme.colorScheme.primary
        TreepButtonTone.Gold -> extended.roadGold
        TreepButtonTone.Danger -> MaterialTheme.colorScheme.error
    }
    val contentColor = when (tone) {
        TreepButtonTone.Primary -> MaterialTheme.colorScheme.onPrimary
        TreepButtonTone.Gold -> Color(0xFF0F172A)
        TreepButtonTone.Danger -> MaterialTheme.colorScheme.onError
    }

    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = RoundedCornerShape(TreepRadii.button),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = extended.subtleSurface,
            disabledContentColor = extended.subtleText,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = TreepElevation.none,
            pressedElevation = TreepElevation.none,
            disabledElevation = TreepElevation.none,
        ),
        modifier = modifier
            .defaultMinSize(minWidth = TreepDimensions.minTouchTarget, minHeight = TreepDimensions.buttonHeight)
            .semantics {
                if (loading) {
                    contentDescription = "$text, loading"
                }
            },
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.2.dp,
                color = extended.brandBlue,
            )
            Spacer(Modifier.width(10.dp))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 2,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
        )
        if (!loading && trailingIcon != null) {
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun TreepPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TreepButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
fun TreepOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    destructive: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
) {
    val extended = TreepExtendedTheme.colors
    val borderColor = when {
        !enabled || loading -> extended.border
        destructive -> extended.dangerTone.border
        else -> extended.borderStrong
    }
    val containerColor = if (destructive) extended.dangerTone.container else extended.cardSurface
    val contentColor = if (destructive) extended.dangerTone.content else extended.ink

    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = RoundedCornerShape(TreepRadii.button),
        border = BorderStroke(TreepBorders.thin, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = extended.subtleSurface,
            disabledContentColor = extended.subtleText,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier.defaultMinSize(
            minWidth = TreepDimensions.minTouchTarget,
            minHeight = TreepDimensions.buttonHeight,
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.2.dp,
                color = contentColor,
            )
            Spacer(Modifier.width(10.dp))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 2,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
        )
        if (!loading && trailingIcon != null) {
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun TreepGoogleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val extended = TreepExtendedTheme.colors
    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = RoundedCornerShape(TreepRadii.button),
        border = BorderStroke(TreepBorders.thin, extended.borderStrong),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = extended.cardSurface,
            contentColor = extended.ink,
            disabledContainerColor = extended.subtleSurface,
            disabledContentColor = extended.subtleText,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier.defaultMinSize(
            minWidth = TreepDimensions.minTouchTarget,
            minHeight = TreepDimensions.buttonHeight,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.2.dp,
                    color = extended.brandBlue,
                )
            } else {
                GoogleBrandMark(size = 20.dp)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = text,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                softWrap = true,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun TreepTextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
    leadingIcon: ImageVector? = null,
) {
    val extended = TreepExtendedTheme.colors
    val color = if (destructive) extended.dangerTone.content else extended.brandBlue
    TextButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(TreepRadii.control),
        colors = ButtonDefaults.textButtonColors(
            contentColor = color,
            disabledContentColor = extended.subtleText,
        ),
        modifier = modifier.defaultMinSize(
            minWidth = TreepDimensions.minTouchTarget,
            minHeight = TreepDimensions.minTouchTarget,
        ),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        )
    }
}
