package com.aedev.treep.core.identity.auth

internal enum class PhoneCredentialAction {
    SIGN_IN,
    LINK,
    REAUTHENTICATE,
    CURRENT_USER_REQUIRED,
}

internal fun phoneCredentialAction(
    hasCurrentUser: Boolean,
    linkToCurrentUser: Boolean,
    reauthenticate: Boolean,
): PhoneCredentialAction = when {
    reauthenticate && hasCurrentUser -> PhoneCredentialAction.REAUTHENTICATE
    linkToCurrentUser && hasCurrentUser -> PhoneCredentialAction.LINK
    reauthenticate || linkToCurrentUser -> PhoneCredentialAction.CURRENT_USER_REQUIRED
    else -> PhoneCredentialAction.SIGN_IN
}
