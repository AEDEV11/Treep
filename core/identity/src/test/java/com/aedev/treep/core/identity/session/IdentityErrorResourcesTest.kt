package com.aedev.treep.core.identity.session

import com.aedev.treep.core.identity.R
import com.aedev.treep.core.identity.model.IdentityErrorCode
import com.aedev.treep.core.identity.ui.identityErrorStringRes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IdentityErrorResourcesTest {
    @Test
    fun everyIdentityErrorCodeHasAUserFacingResource() {
        IdentityErrorCode.entries.forEach { code ->
            assertTrue("$code should map to a string resource", identityErrorStringRes(code) != 0)
        }
    }

    @Test
    fun sensitiveActionErrorUsesTheRecentLoginMessage() {
        assertEquals(
            R.string.identity_error_recent_login,
            identityErrorStringRes(IdentityErrorCode.RECENT_LOGIN_REQUIRED),
        )
    }
}
