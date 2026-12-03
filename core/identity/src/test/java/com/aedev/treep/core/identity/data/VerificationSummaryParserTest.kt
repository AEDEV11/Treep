package com.aedev.treep.core.identity.data

import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.model.VerificationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class VerificationSummaryParserTest {
    @Test
    fun `supported verification statuses are decoded exactly`() {
        VerificationStatus.entries.forEach { status ->
            assertEquals(status, parseVerificationStatus(status.name))
        }
    }

    @Test
    fun `missing and unsupported verification statuses are rejected`() {
        assertThrows(IllegalStateException::class.java) { parseVerificationStatus(null) }
        assertThrows(IllegalStateException::class.java) { parseVerificationStatus("FUTURE_STATUS") }
    }

    @Test
    fun `supported self service partner types are decoded exactly`() {
        assertEquals(
            PartnerType.INDEPENDENT_DRIVER,
            parseVerificationPartnerType(PartnerType.INDEPENDENT_DRIVER.name),
        )
        assertEquals(
            PartnerType.FLEET_OPERATOR,
            parseVerificationPartnerType(PartnerType.FLEET_OPERATOR.name),
        )
    }

    @Test
    fun `missing unsupported and invitation only types are rejected`() {
        assertThrows(IllegalStateException::class.java) { parseVerificationPartnerType(null) }
        assertThrows(IllegalStateException::class.java) { parseVerificationPartnerType("FUTURE_PARTNER") }
        assertThrows(IllegalStateException::class.java) {
            parseVerificationPartnerType(PartnerType.ASSIGNED_DRIVER.name)
        }
    }
}
