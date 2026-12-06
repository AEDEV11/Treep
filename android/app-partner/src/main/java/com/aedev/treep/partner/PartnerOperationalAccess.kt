package com.aedev.treep.partner

import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.model.IdentityStatus

private val OPERATIONAL_SESSION_STATUSES = setOf(
    IdentityStatus.VERIFICATION_REQUIRED,
    IdentityStatus.VERIFICATION_PENDING,
    IdentityStatus.VERIFICATION_APPROVED,
    IdentityStatus.VERIFICATION_REJECTED,
)

internal fun canOpenPartnerOperationalDestination(session: IdentitySession, operatorId: String?): Boolean =
    operatorId != null && !session.user?.phoneNumber.isNullOrBlank() && session.status in OPERATIONAL_SESSION_STATUSES
