package com.aedev.treep.core.identity.ui

import android.app.Activity
import com.aedev.treep.core.identity.auth.PhoneVerificationStart
import com.aedev.treep.core.identity.model.SignedInUser

interface PhoneAuthenticationActions {
    suspend fun requestPhoneCode(
        activity: Activity,
        phoneNumber: String,
        resendId: String? = null,
        linkToCurrentUser: Boolean = false,
        reauthenticate: Boolean = false,
    ): PhoneVerificationStart

    suspend fun verifyPhoneCode(
        verificationId: String,
        code: String,
        linkToCurrentUser: Boolean,
        reauthenticate: Boolean = false,
    ): SignedInUser
}
