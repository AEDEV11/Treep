package com.aedev.treep.partner

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aedev.treep.core.identity.R as IdentityR
import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.session.IdentityViewModel
import com.aedev.treep.core.identity.ui.IdentityErrorScreen
import com.aedev.treep.core.identity.ui.IdentityLoadingScreen
import com.aedev.treep.core.identity.ui.PartnerOnboardingScreen

@Composable
internal fun PartnerOnboardingRoute(
    viewModel: IdentityViewModel,
    request: PartnerVerificationApplication?,
    uploadedDocuments: List<PartnerUploadedDocument>,
    session: IdentitySession,
    onSubmitted: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    if (request == null) {
        IdentityLoadingScreen(isPartner = true)
        return
    }
    val requestId = request.requestId?.takeIf { it.isNotBlank() }
    if (requestId == null) {
        IdentityErrorScreen(
            message = stringResource(IdentityR.string.identity_error_partner_details),
            onRetry = viewModel::refresh,
            onSignOut = viewModel::signOut,
            isPartner = true,
        )
        return
    }
    val partnerType = request.partnerType
    if (partnerType == null) {
        IdentityErrorScreen(
            message = stringResource(IdentityR.string.identity_error_partner_type),
            onRetry = viewModel::refresh,
            onSignOut = viewModel::signOut,
            isPartner = true,
        )
        return
    }
    val startResubmission = request.status in setOf(
        "ADDITIONAL_INFORMATION_REQUIRED",
        "REJECTED",
        "EXPIRED",
    )
    val uploadedCategories = if (startResubmission) {
        emptyList()
    } else {
        uploadedDocuments
            .filter { it.revision == request.revision && it.status == "QUARANTINED" }
            .mapNotNull { it.category }
            .distinct()
    }
    PartnerOnboardingScreen(
        viewModel = viewModel,
        requestId = requestId,
        partnerType = partnerType,
        userPhoneNumber = session.user?.phoneNumber.orEmpty(),
        initialData = request.onboardingData,
        requiredDocuments = request.requiredDocuments,
        requirementsVersion = request.requirementsVersion,
        uploadedCategoriesForRevision = uploadedCategories,
        startResubmission = startResubmission,
        onSubmitted = onSubmitted,
        onBack = onOpenSettings,
    )
}
