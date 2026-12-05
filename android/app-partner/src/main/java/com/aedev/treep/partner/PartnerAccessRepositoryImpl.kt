package com.aedev.treep.partner

import com.aedev.treep.core.identity.domain.IdentityUseCases
import com.aedev.treep.core.identity.model.PartnerType
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import java.util.UUID

@Singleton
class DefaultPartnerAccessRepository @Inject constructor(
    private val identityUseCases: IdentityUseCases,
) : PartnerAccessRepository {
    override suspend fun loadAccess(): PartnerAccess {
        val verificationResponse = identityUseCases.call("getMyVerificationRequest")
        val membershipResponse = identityUseCases.call("getMyOperatorMemberships")

        return PartnerAccess(
            application = verificationResponse["request"].asPartnerApplication(),
            uploadedDocuments = verificationResponse["documents"].asPartnerDocuments(),
            memberships = membershipResponse["memberships"].asPartnerMemberships(),
        )
    }

    override suspend fun createVerificationDraft(type: PartnerType) {
        identityUseCases.call(
            "createVerificationDraft",
            mapOf("partnerType" to type.name, "idempotencyKey" to UUID.randomUUID().toString()),
        )
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class PartnerAccessRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindPartnerAccessRepository(
        repository: DefaultPartnerAccessRepository,
    ): PartnerAccessRepository
}

private fun Any?.asPartnerApplication(): PartnerVerificationApplication? {
    val fields = asStringMap() ?: return null
    val requiredDocuments = (fields["requiredDocuments"] as? List<*>)
        ?.mapNotNull { it as? String }
        .orEmpty()
    val onboardingData = fields["onboardingData"].asStringMap().orEmpty()

    return PartnerVerificationApplication(
        requestId = fields["requestId"] as? String,
        partnerType = parsePartnerApplicationType(fields["partnerType"] as? String),
        status = fields["status"] as? String,
        operatorId = fields["operatorId"] as? String,
        onboardingData = onboardingData,
        requiredDocuments = requiredDocuments,
        requirementsVersion = fields["requirementsVersion"] as? String,
        revision = (fields["revision"] as? Number)?.toInt() ?: 1,
    )
}

private fun Any?.asPartnerDocuments(): List<PartnerUploadedDocument> =
    (this as? List<*>)?.mapNotNull { value ->
        val fields = value.asStringMap() ?: return@mapNotNull null
        PartnerUploadedDocument(
            category = fields["category"] as? String,
            revision = (fields["revision"] as? Number)?.toInt(),
            status = fields["status"] as? String,
        )
    }.orEmpty()

private fun Any?.asPartnerMemberships(): List<PartnerMembership> =
    (this as? List<*>)?.mapNotNull { value ->
        val fields = value.asStringMap() ?: return@mapNotNull null
        PartnerMembership(
            operatorId = fields["operatorId"] as? String,
            role = fields["role"] as? String,
            operatorStatus = fields["operatorStatus"] as? String,
            verificationStatus = fields["verificationStatus"] as? String,
        )
    }.orEmpty()

private fun Any?.asStringMap(): Map<String, Any?>? {
    if (this !is Map<*, *>) return null
    return entries.mapNotNull { (key, value) ->
        (key as? String)?.let { it to value }
    }.toMap()
}
