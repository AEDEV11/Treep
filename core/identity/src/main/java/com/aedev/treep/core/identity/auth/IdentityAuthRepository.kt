package com.aedev.treep.core.identity.auth

import com.aedev.treep.core.identity.model.IdentityError

/** Source-compatible aliases for callers that previously imported the contract from auth. */
typealias IdentityAuthRepository = com.aedev.treep.core.identity.domain.repository.IdentityAuthRepository
typealias PhoneVerificationStart = com.aedev.treep.core.identity.domain.repository.PhoneVerificationStart

class IdentityOperationException(val identityError: IdentityError, cause: Throwable? = null) :
    Exception(identityError.message, cause)
