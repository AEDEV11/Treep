package com.aedev.treep.core.identity.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhilippinePhoneNumberTest {
    @Test
    fun `normalizes common Philippine mobile formats to E164`() {
        assertEquals("+639171234567", PhilippinePhoneNumber.normalize("0917 123 4567"))
        assertEquals("+639171234567", PhilippinePhoneNumber.normalize("639171234567"))
        assertEquals("+639171234567", PhilippinePhoneNumber.normalize("+63 (917) 123-4567"))
    }

    @Test
    fun `rejects invalid and non mobile numbers`() {
        assertNull(PhilippinePhoneNumber.normalize("+1 415 555 0199"))
        assertNull(PhilippinePhoneNumber.normalize("0817 123 4567"))
        assertNull(PhilippinePhoneNumber.normalize("0917 123 456"))
        assertNull(PhilippinePhoneNumber.normalize("09AB 123 4567"))
    }
}
