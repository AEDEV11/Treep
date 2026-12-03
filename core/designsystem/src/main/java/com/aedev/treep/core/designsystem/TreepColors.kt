package com.aedev.treep.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Canonical Treep brand and semantic color tokens aligned with `packages/branding/tokens.css`,
 * `apps/public-web/src/styles.css`, and `apps/admin-web/src/admin.css`.
 */
object TreepColors {
    const val brandBlueArgb: Long = 0xFF1455D9
    const val deepBlueArgb: Long = 0xFF004BE8
    const val roadGoldArgb: Long = 0xFFFFB000
    const val primaryTextArgb: Long = 0xFF0F172A
    const val inkArgb: Long = 0xFF192235
    const val mutedTextArgb: Long = 0xFF526176
    const val mutedLightArgb: Long = 0xFF65748A
    const val lightBackgroundArgb: Long = 0xFFF8FAFC
    const val surfaceArgb: Long = 0xFFFFFFFF
    const val borderArgb: Long = 0xFFE2E8F0
    const val borderStrongArgb: Long = 0xFFCBD5E1
    const val successArgb: Long = 0xFF166534
    const val errorArgb: Long = 0xFFB42318
    const val warningArgb: Long = 0xFF92400E
    const val infoArgb: Long = 0xFF1E40AF

    val brandBlue = Color(brandBlueArgb)
    val deepBlue = Color(deepBlueArgb)
    val roadGold = Color(roadGoldArgb)
    val primaryText = Color(primaryTextArgb)
    val ink = Color(inkArgb)
    val mutedText = Color(mutedTextArgb)
    val mutedLight = Color(mutedLightArgb)
    val lightBackground = Color(lightBackgroundArgb)
    val surface = Color(surfaceArgb)
    val border = Color(borderArgb)
    val borderStrong = Color(borderStrongArgb)
    val success = Color(successArgb)
    val error = Color(errorArgb)
    val warning = Color(warningArgb)
    val info = Color(infoArgb)
}

@Immutable
data class TreepSemanticToneColors(
    val container: Color,
    val content: Color,
    val border: Color,
)

@Immutable
data class TreepExtendedColors(
    val isDark: Boolean,
    val brandBlue: Color,
    val deepBlue: Color,
    val roadGold: Color,
    val goldAccentText: Color,
    val ink: Color,
    val muted: Color,
    val subtleText: Color,
    val canvas: Color,
    val cardSurface: Color,
    val subtleSurface: Color,
    val border: Color,
    val borderStrong: Color,
    val divider: Color,
    val skeletonBase: Color,
    val skeletonHighlight: Color,
    val blueTone: TreepSemanticToneColors,
    val goldTone: TreepSemanticToneColors,
    val successTone: TreepSemanticToneColors,
    val warningTone: TreepSemanticToneColors,
    val dangerTone: TreepSemanticToneColors,
    val infoTone: TreepSemanticToneColors,
    val neutralTone: TreepSemanticToneColors,
)

val LightTreepExtendedColors = TreepExtendedColors(
    isDark = false,
    brandBlue = TreepColors.brandBlue,
    deepBlue = TreepColors.deepBlue,
    roadGold = TreepColors.roadGold,
    goldAccentText = Color(0xFF744800),
    ink = TreepColors.primaryText,
    muted = TreepColors.mutedText,
    subtleText = TreepColors.mutedLight,
    canvas = TreepColors.lightBackground,
    cardSurface = TreepColors.surface,
    subtleSurface = Color(0xFFF1F5F9),
    border = TreepColors.border,
    borderStrong = TreepColors.borderStrong,
    divider = Color(0xFFEDF1F6),
    skeletonBase = Color(0xFFE9EEF5),
    skeletonHighlight = Color(0xFFF8FAFC),
    blueTone = TreepSemanticToneColors(
        container = Color(0xFFEDF3FF),
        content = Color(0xFF1455D9),
        border = Color(0xFFD4E4FF),
    ),
    goldTone = TreepSemanticToneColors(
        container = Color(0xFFFFF5DF),
        content = Color(0xFF744800),
        border = Color(0xFFF1DFB5),
    ),
    successTone = TreepSemanticToneColors(
        container = Color(0xFFEEFAF2),
        content = TreepColors.success,
        border = Color(0xFFCDEBD7),
    ),
    warningTone = TreepSemanticToneColors(
        container = Color(0xFFFFF8E8),
        content = Color(0xFF744800),
        border = Color(0xFFF1DFB5),
    ),
    dangerTone = TreepSemanticToneColors(
        container = Color(0xFFFFF3F1),
        content = Color(0xFF9A281E),
        border = Color(0xFFF2D5D2),
    ),
    infoTone = TreepSemanticToneColors(
        container = Color(0xFFEFF5FF),
        content = Color(0xFF1C4D9D),
        border = Color(0xFFD4E4FF),
    ),
    neutralTone = TreepSemanticToneColors(
        container = Color(0xFFF3F5F8),
        content = Color(0xFF515E70),
        border = Color(0xFFE4E9F0),
    ),
)

val DarkTreepExtendedColors = TreepExtendedColors(
    isDark = true,
    brandBlue = Color(0xFF6DA1FF),
    deepBlue = Color(0xFF8BB4FF),
    roadGold = Color(0xFFFFC233),
    goldAccentText = Color(0xFFFFD573),
    ink = Color(0xFFF1F5F9),
    muted = Color(0xFFA8B8CE),
    subtleText = Color(0xFF8FA2BC),
    canvas = Color(0xFF0B1120),
    cardSurface = Color(0xFF131C2E),
    subtleSurface = Color(0xFF1A263D),
    border = Color(0xFF24334C),
    borderStrong = Color(0xFF354969),
    divider = Color(0xFF1E2C43),
    skeletonBase = Color(0xFF1E2B42),
    skeletonHighlight = Color(0xFF2B3C5A),
    blueTone = TreepSemanticToneColors(
        container = Color(0xFF14294D),
        content = Color(0xFF9EC2FF),
        border = Color(0xFF254782),
    ),
    goldTone = TreepSemanticToneColors(
        container = Color(0xFF36260A),
        content = Color(0xFFFFD573),
        border = Color(0xFF664814),
    ),
    successTone = TreepSemanticToneColors(
        container = Color(0xFF0F2E1E),
        content = Color(0xFF86EFAC),
        border = Color(0xFF1E5638),
    ),
    warningTone = TreepSemanticToneColors(
        container = Color(0xFF36260A),
        content = Color(0xFFFCD34D),
        border = Color(0xFF664814),
    ),
    dangerTone = TreepSemanticToneColors(
        container = Color(0xFF3A1616),
        content = Color(0xFFFCA5A5),
        border = Color(0xFF6B2828),
    ),
    infoTone = TreepSemanticToneColors(
        container = Color(0xFF14294D),
        content = Color(0xFF93C5FD),
        border = Color(0xFF254782),
    ),
    neutralTone = TreepSemanticToneColors(
        container = Color(0xFF1C273B),
        content = Color(0xFFCBD5E1),
        border = Color(0xFF31425E),
    ),
)

val LocalTreepExtendedColors = staticCompositionLocalOf { LightTreepExtendedColors }
