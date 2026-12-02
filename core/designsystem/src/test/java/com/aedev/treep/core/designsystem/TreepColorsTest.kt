package com.aedev.treep.core.designsystem

import org.junit.Assert.assertEquals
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
}
