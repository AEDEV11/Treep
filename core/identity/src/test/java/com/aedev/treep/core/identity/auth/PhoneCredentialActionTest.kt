package com.aedev.treep.core.identity.auth

import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneCredentialActionTest {
    @Test
    fun `explicit sign in intent is preserved even when another user is current`() {
        assertEquals(
            PhoneCredentialAction.SIGN_IN,
            phoneCredentialAction(hasCurrentUser = true, linkToCurrentUser = false, reauthenticate = false),
        )
    }

    @Test
    fun `link intent requires the original signed in account`() {
        assertEquals(
            PhoneCredentialAction.LINK,
            phoneCredentialAction(hasCurrentUser = true, linkToCurrentUser = true, reauthenticate = false),
        )
        assertEquals(
            PhoneCredentialAction.CURRENT_USER_REQUIRED,
            phoneCredentialAction(hasCurrentUser = false, linkToCurrentUser = true, reauthenticate = false),
        )
    }

    @Test
    fun `reauthentication intent requires the original signed in account`() {
        assertEquals(
            PhoneCredentialAction.REAUTHENTICATE,
            phoneCredentialAction(hasCurrentUser = true, linkToCurrentUser = false, reauthenticate = true),
        )
        assertEquals(
            PhoneCredentialAction.CURRENT_USER_REQUIRED,
            phoneCredentialAction(hasCurrentUser = false, linkToCurrentUser = false, reauthenticate = true),
        )
    }
}
