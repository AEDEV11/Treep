package com.aedev.treep.partner

import com.aedev.treep.core.identity.model.PartnerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PartnerOperationalLogicTest {
    @Test
    fun fareDraftInputAcceptsValidWholeAndDecimalPesosAndRejectsInvalidCharacters() {
        assertTrue(isValidFareDraftInput(""))
        assertTrue(isValidFareDraftInput("150"))
        assertTrue(isValidFareDraftInput("150."))
        assertTrue(isValidFareDraftInput("150.2"))
        assertTrue(isValidFareDraftInput("150.25"))
        assertFalse(isValidFareDraftInput("150.251"))
        assertFalse(isValidFareDraftInput("150\\25"))
        assertFalse(isValidFareDraftInput("-10"))
        assertFalse(isValidFareDraftInput("abc"))
    }

    @Test
    fun farePesoParserConvertsExactCentavos() {
        assertEquals(15000L, parseFarePesos("150"))
        assertEquals(15025L, parseFarePesos("150.25"))
        assertEquals(0L, parseFarePesos("0"))
        assertNull(parseFarePesos("150.255"))
        assertNull(parseFarePesos("-1"))
    }

    @Test
    fun moveStopRemapsForwardFaresAndDropsReversedPairs() {
        val a = Stop(Locality("1", "Sablayan"), "Sablayan")
        val b = Stop(Locality("2", "Santa Cruz"), "Santa Cruz")
        val c = Stop(Locality("3", "Mamburao"), "Mamburao")
        val route = Route(
            name = "Test",
            stops = listOf(a, b, c),
            fares = listOf(
                Fare(0, 1, 15000),
                Fare(1, 2, 10000),
                Fare(0, 2, 25000),
            ),
        )
        val reordered = moveStop(route, 0, 1)
        assertEquals(listOf(b, a, c), reordered.stops)
        assertEquals(listOf(Fare(0, 2, 10000), Fare(1, 2, 25000)), reordered.fares)
    }

    @Test
    fun tripTimeConvertsPhilippineTimeAcrossMidnight() {
        val departure = parseTripTime("2026-12-10 23:30")
        val arrival = parseTripTime("2026-12-11 01:30")
        assertEquals(2 * 60 * 60 * 1000L, arrival!! - departure!!)
        assertEquals("2026-12-11 01:30", displayTripTime(arrival))
        assertNull(parseTripTime("2026-02-30 01:30"))
    }

    @Test
    fun partnerApplicationTypeParserRejectsUnsupportedTypes() {
        assertEquals(PartnerType.INDEPENDENT_DRIVER, parsePartnerApplicationType("INDEPENDENT_DRIVER"))
        assertEquals(PartnerType.FLEET_OPERATOR, parsePartnerApplicationType("FLEET_OPERATOR"))
        assertNull(parsePartnerApplicationType("ASSIGNED_DRIVER"))
        assertNull(parsePartnerApplicationType(null))
    }
}
