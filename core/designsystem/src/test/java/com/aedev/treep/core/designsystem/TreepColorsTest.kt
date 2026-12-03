package com.aedev.treep.core.designsystem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TreepColorsTest {
    @Test
    fun `brand tokens match the approved design reference`() {
        assertEquals(0xFF1455D9, TreepColors.brandBlueArgb)
        assertEquals(0xFF004BE8, TreepColors.deepBlueArgb)
        assertEquals(0xFFFFB000, TreepColors.roadGoldArgb)
        assertEquals(0xFF0F172A, TreepColors.primaryTextArgb)
        assertEquals(0xFFF8FAFC, TreepColors.lightBackgroundArgb)
    }

    @Test
    fun `semantic and surface tokens match shared web branding`() {
        assertEquals(0xFFFFFFFF, TreepColors.surfaceArgb)
        assertEquals(0xFF192235, TreepColors.inkArgb)
        assertEquals(0xFF526176, TreepColors.mutedTextArgb)
        assertEquals(0xFF65748A, TreepColors.mutedLightArgb)
        assertEquals(0xFFE2E8F0, TreepColors.borderArgb)
        assertEquals(0xFFCBD5E1, TreepColors.borderStrongArgb)
        assertEquals(0xFF166534, TreepColors.successArgb)
        assertEquals(0xFFB42318, TreepColors.errorArgb)
        assertEquals(0xFF92400E, TreepColors.warningArgb)
        assertEquals(0xFF1E40AF, TreepColors.infoArgb)
    }

    @Test
    fun `light and dark extended palettes maintain distinct surface hierarchy and minimum touch targets`() {
        assertFalse(LightTreepExtendedColors.isDark)
        assertTrue(DarkTreepExtendedColors.isDark)
        assertNotEquals(LightTreepExtendedColors.canvas, DarkTreepExtendedColors.canvas)
        assertNotEquals(LightTreepExtendedColors.cardSurface, DarkTreepExtendedColors.cardSurface)
        assertTrue(TreepDimensions.minTouchTarget.value >= 48f)
        assertTrue(TreepDimensions.buttonHeight.value >= 48f)
    }
}
