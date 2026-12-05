package com.aedev.treep.partner

import com.aedev.treep.core.identity.model.PartnerType

data class PartnerVerificationApplication(
    val requestId: String?,
    val partnerType: PartnerType?,
    val status: String?,
    val operatorId: String?,
    val onboardingData: Map<String, Any?>,
    val requiredDocuments: List<String>,
    val requirementsVersion: String?,
    val revision: Int,
)

data class PartnerUploadedDocument(
    val category: String?,
    val revision: Int?,
    val status: String?,
)

data class PartnerMembership(
    val operatorId: String?,
    val role: String?,
    val operatorStatus: String?,
    val verificationStatus: String?,
)

data class PartnerAccess(
    val application: PartnerVerificationApplication?,
    val uploadedDocuments: List<PartnerUploadedDocument>,
    val memberships: List<PartnerMembership>,
) {
    val approvedMembership: PartnerMembership?
        get() = memberships.firstOrNull {
            it.operatorStatus == "ACTIVE" && it.verificationStatus == "APPROVED"
        }

    val vehicleOperatorId: String?
        get() = memberships.firstOrNull {
            it.operatorStatus == "ACTIVE" &&
                it.verificationStatus == "APPROVED" &&
                it.role in setOf("OPERATOR_OWNER", "INDEPENDENT_DRIVER")
        }?.operatorId

    val membershipOperatorId: String?
        get() = approvedMembership?.operatorId
}

internal fun parsePartnerApplicationType(value: String?): PartnerType? =
    PartnerType.entries.firstOrNull { it != PartnerType.ASSIGNED_DRIVER && it.name == value }

interface PartnerAccessRepository {
    suspend fun loadAccess(): PartnerAccess
    suspend fun createVerificationDraft(type: PartnerType)
}
