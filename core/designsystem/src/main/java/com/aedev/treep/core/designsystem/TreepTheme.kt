package com.aedev.treep.core.designsystem

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = TreepColors.brandBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDF3FF),
    onPrimaryContainer = Color(0xFF0B358F),
    secondary = TreepColors.roadGold,
    onSecondary = TreepColors.primaryText,
    secondaryContainer = Color(0xFFFFF5DF),
    onSecondaryContainer = Color(0xFF5C3800),
    tertiary = TreepColors.info,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEFF5FF),
    onTertiaryContainer = Color(0xFF1C4D9D),
    background = TreepColors.lightBackground,
    onBackground = TreepColors.primaryText,
    surface = TreepColors.surface,
    onSurface = TreepColors.primaryText,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = TreepColors.mutedText,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFF1F5F9),
    surfaceContainerHigh = Color(0xFFEAEFF7),
    surfaceContainerHighest = Color(0xFFE2E8F0),
    outline = TreepColors.borderStrong,
    outlineVariant = TreepColors.border,
    error = TreepColors.error,
    onError = Color.White,
    errorContainer = Color(0xFFFFF3F1),
    onErrorContainer = Color(0xFF8F261D),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6DA1FF),
    onPrimary = Color(0xFF041E49),
    primaryContainer = Color(0xFF14326B),
    onPrimaryContainer = Color(0xFFDCE8FF),
    secondary = Color(0xFFFFC233),
    onSecondary = Color(0xFF362200),
    secondaryContainer = Color(0xFF4C3300),
    onSecondaryContainer = Color(0xFFFFE5A6),
    tertiary = Color(0xFF93C5FD),
    onTertiary = Color(0xFF0B254D),
    tertiaryContainer = Color(0xFF14294D),
    onTertiaryContainer = Color(0xFFD6E6FF),
    background = Color(0xFF0B1120),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF131C2E),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1A263D),
    onSurfaceVariant = Color(0xFFA8B8CE),
    surfaceContainerLowest = Color(0xFF080D1A),
    surfaceContainerLow = Color(0xFF0F172A),
    surfaceContainer = Color(0xFF131C2E),
    surfaceContainerHigh = Color(0xFF1A263D),
    surfaceContainerHighest = Color(0xFF23324D),
    outline = Color(0xFF354969),
    outlineVariant = Color(0xFF24334C),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF561111),
    errorContainer = Color(0xFF3A1616),
    onErrorContainer = Color(0xFFFECACA),
)

@OptIn(ExperimentalTextApi::class)
val TreepFontFamily = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Normal.weight)),
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Medium.weight)),
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.SemiBold.weight)),
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Bold.weight)),
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.ExtraBold.weight)),
    ),
)

val TreepTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-1.0).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.75).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.35).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.25).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = TreepFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.8.sp,
    ),
)

fun TextStyle.withTabularNumerals(): TextStyle = copy(fontFeatureSettings = "tnum")

object TreepRadii {
    val control = 10.dp
    val button = 12.dp
    val input = 12.dp
    val card = 16.dp
    val sheet = 24.dp
    val pill = 999.dp
}

val TreepShapes = Shapes(
    extraSmall = RoundedCornerShape(TreepRadii.control),
    small = RoundedCornerShape(TreepRadii.input),
    medium = RoundedCornerShape(TreepRadii.card),
    large = RoundedCornerShape(TreepRadii.sheet),
    extraLarge = RoundedCornerShape(TreepRadii.sheet),
)

object TreepSpacing {
    val tiny = 2.dp
    val xSmall = 4.dp
    val small = 8.dp
    val mediumSmall = 12.dp
    val medium = 16.dp
    val screenHorizontal = 20.dp
    val large = 24.dp
    val xLarge = 32.dp
    val xxLarge = 48.dp
}

object TreepBorders {
    val thin = 1.dp
    val focused = 2.dp
}

object TreepElevation {
    val none = 0.dp
    val subtle = 1.dp
    val card = 2.dp
    val floating = 6.dp
}

object TreepDimensions {
    val minTouchTarget = 48.dp
    val buttonHeight = 52.dp
    val compactButtonHeight = 48.dp
    val iconSmall = 16.dp
    val iconMedium = 20.dp
    val iconLarge = 24.dp
    val iconContainerSmall = 36.dp
    val iconContainerMedium = 42.dp
    val iconContainerLarge = 52.dp
    val logoHeaderSize = 34.dp
    val logoHeroSize = 56.dp
    val maxContentWidth = 600.dp
}

object TreepMotion {
    const val fastMs = 150
    const val standardMs = 220
    const val slowMs = 350
}

object TreepExtendedTheme {
    val colors: TreepExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalTreepExtendedColors.current
}

@Composable
fun TreepTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val extendedColors = if (darkTheme) DarkTreepExtendedColors else LightTreepExtendedColors
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findWindowActivity()
            val window = activity?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalTreepExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TreepTypography,
            shapes = TreepShapes,
            content = content,
        )
    }
}

private tailrec fun Context.findWindowActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findWindowActivity()
    else -> null
}
