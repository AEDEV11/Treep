package com.aedev.treep.core.identity.domain

import com.aedev.treep.core.identity.model.IdentityError
import com.aedev.treep.core.identity.model.IdentityStartupOperation

interface IdentityErrorClassifier {
    fun map(error: Throwable): IdentityError
    fun mapStartupFailure(error: Throwable, operation: IdentityStartupOperation): IdentityError
}
