package com.aedev.treep.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TreepTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    errorMessage: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val extended = TreepExtendedTheme.colors
    val isError = !errorMessage.isNullOrBlank()

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = placeholder?.let { { Text(it, color = extended.subtleText) } },
            leadingIcon = leadingIcon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = if (isError) MaterialTheme.colorScheme.error else extended.muted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            },
            trailingIcon = trailingContent,
            enabled = enabled,
            readOnly = readOnly,
            isError = isError,
            singleLine = singleLine,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            shape = RoundedCornerShape(TreepRadii.input),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = extended.ink),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = extended.cardSurface,
                unfocusedContainerColor = extended.cardSurface,
                disabledContainerColor = extended.subtleSurface,
                errorContainerColor = extended.cardSurface,
                focusedBorderColor = extended.brandBlue,
                unfocusedBorderColor = extended.borderStrong,
                disabledBorderColor = extended.border,
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = extended.brandBlue,
                unfocusedLabelColor = extended.muted,
                disabledLabelColor = extended.subtleText,
                disabledTextColor = extended.muted,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        val helper = errorMessage ?: supportingText
        if (!helper.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = helper,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) MaterialTheme.colorScheme.error else extended.muted,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
fun TreepPhoneNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    errorMessage: String? = null,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: (() -> Unit)? = null,
) {
    val extended = TreepExtendedTheme.colors
    val isError = !errorMessage.isNullOrBlank()

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = { onValueChange(it.take(24)) },
            label = { Text(label) },
            placeholder = { Text("0917 123 4567", color = extended.subtleText) },
            leadingIcon = {
                Box(
                    modifier = Modifier
                        .padding(start = 10.dp, end = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(extended.blueTone.container)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .clearAndSetSemantics {},
                ) {
                    Text(
                        text = "PH +63",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            letterSpacing = 0.3.sp,
                            color = extended.blueTone.content,
                        ),
                    )
                }
            },
            enabled = enabled,
            isError = isError,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(onAny = { onImeAction?.invoke() }),
            shape = RoundedCornerShape(TreepRadii.input),
            textStyle = MaterialTheme.typography.bodyLarge.withTabularNumerals().copy(color = extended.ink),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = extended.cardSurface,
                unfocusedContainerColor = extended.cardSurface,
                disabledContainerColor = extended.subtleSurface,
                errorContainerColor = extended.cardSurface,
                focusedBorderColor = extended.brandBlue,
                unfocusedBorderColor = extended.borderStrong,
                disabledBorderColor = extended.border,
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = extended.brandBlue,
                unfocusedLabelColor = extended.muted,
                disabledLabelColor = extended.subtleText,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        val helper = errorMessage ?: supportingText
        if (!helper.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = helper,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) MaterialTheme.colorScheme.error else extended.muted,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
fun TreepOtpField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    errorMessage: String? = null,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: (() -> Unit)? = null,
) {
    val extended = TreepExtendedTheme.colors
    val isError = !errorMessage.isNullOrBlank()
    val sanitized = value.filter(Char::isDigit).take(6)

    Column(modifier = modifier.fillMaxWidth()) {
        // Decorative visual 6-cell progress preview (excluded from accessibility/test tree
        // so the single OutlinedTextField below remains the sole editable node).
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clearAndSetSemantics {},
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(6) { index ->
                val char = sanitized.getOrNull(index)
                val isCurrent = index == sanitized.length && enabled
                val borderColor = when {
                    isError -> MaterialTheme.colorScheme.error
                    char != null -> extended.brandBlue
                    isCurrent -> extended.deepBlue
                    else -> extended.borderStrong
                }
                val bgColor = when {
                    char != null -> extended.blueTone.container
                    else -> extended.cardSurface
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(TreepRadii.control))
                        .background(bgColor)
                        .border(
                            width = if (char != null || isCurrent) TreepBorders.focused else TreepBorders.thin,
                            color = borderColor,
                            shape = RoundedCornerShape(TreepRadii.control),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = char?.toString() ?: "•",
                        style = MaterialTheme.typography.titleLarge.withTabularNumerals().copy(
                            fontWeight = FontWeight.Bold,
                            color = if (char != null) extended.ink else extended.subtleText,
                        ),
                    )
                }
            }
        }

        OutlinedTextField(
            value = sanitized,
            onValueChange = { next -> onValueChange(next.filter(Char::isDigit).take(6)) },
            label = { Text(label) },
            placeholder = { Text("000000", color = extended.subtleText) },
            leadingIcon = {
                Icon(
                    imageVector = TreepIcons.ShieldCheck,
                    contentDescription = null,
                    tint = if (isError) MaterialTheme.colorScheme.error else extended.brandBlue,
                    modifier = Modifier.size(18.dp),
                )
            },
            trailingIcon = {
                Text(
                    text = "${sanitized.length}/6",
                    style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
                    color = extended.muted,
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .clearAndSetSemantics {},
                )
            },
            enabled = enabled,
            isError = isError,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(onAny = { onImeAction?.invoke() }),
            shape = RoundedCornerShape(TreepRadii.input),
            textStyle = MaterialTheme.typography.titleMedium.withTabularNumerals().copy(
                letterSpacing = 4.sp,
                color = extended.ink,
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = extended.cardSurface,
                unfocusedContainerColor = extended.cardSurface,
                disabledContainerColor = extended.subtleSurface,
                errorContainerColor = extended.cardSurface,
                focusedBorderColor = extended.brandBlue,
                unfocusedBorderColor = extended.borderStrong,
                disabledBorderColor = extended.border,
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = extended.brandBlue,
                unfocusedLabelColor = extended.muted,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        if (!errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}
