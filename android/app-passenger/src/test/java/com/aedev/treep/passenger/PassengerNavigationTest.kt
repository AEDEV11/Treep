package com.aedev.treep.passenger

import com.aedev.treep.core.identity.model.IdentityStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PassengerNavigationTest {
    @Test
    fun unauthenticatedGuestCanRemainOnPublicBrowseRoute() {
        assertFalse(shouldRedirectToPassengerEntry(IdentityStatus.UNAUTHENTICATED, PassengerRoutes.PUBLIC))
    }

    @Test
    fun unauthenticatedUserOnPrivateRouteReturnsToEntry() {
        assertTrue(shouldRedirectToPassengerEntry(IdentityStatus.UNAUTHENTICATED, PassengerRoutes.SETTINGS))
        assertTrue(shouldRedirectToPassengerEntry(IdentityStatus.UNAUTHENTICATED, PassengerRoutes.PHONE))
    }

    @Test
    fun identityStatesThatRequireEntryReturnThereFromOtherRoutes() {
        val states = listOf(
            IdentityStatus.PROFILE_INCOMPLETE,
            IdentityStatus.PROFILE_COMPLETE,
            IdentityStatus.ACCOUNT_SUSPENDED,
            IdentityStatus.RECOVERABLE_ERROR,
        )

        states.forEach { status ->
            assertTrue("$status should return to entry", shouldRedirectToPassengerEntry(status, PassengerRoutes.SETTINGS))
            assertFalse("$status is already at entry", shouldRedirectToPassengerEntry(status, PassengerRoutes.ENTRY))
        }
    }

    @Test
    fun initializingAndAuthenticatedSessionsDoNotRedirect() {
        assertFalse(shouldRedirectToPassengerEntry(IdentityStatus.INITIALIZING, PassengerRoutes.SETTINGS))
        assertFalse(shouldRedirectToPassengerEntry(IdentityStatus.AUTHENTICATED, PassengerRoutes.SETTINGS))
    }
}
