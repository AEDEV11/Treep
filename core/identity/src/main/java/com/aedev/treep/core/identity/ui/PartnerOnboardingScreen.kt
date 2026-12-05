package com.aedev.treep.core.identity.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepBorders
import com.aedev.treep.core.designsystem.TreepButton
import com.aedev.treep.core.designsystem.TreepCard
import com.aedev.treep.core.designsystem.TreepDimensions
import com.aedev.treep.core.designsystem.TreepDivider
import com.aedev.treep.core.designsystem.TreepDocumentUploadCard
import com.aedev.treep.core.designsystem.TreepExtendedTheme
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepInlineBanner
import com.aedev.treep.core.designsystem.TreepListItem
import com.aedev.treep.core.designsystem.TreepOutlinedButton
import com.aedev.treep.core.designsystem.TreepProgressIndicator
import com.aedev.treep.core.designsystem.TreepRadii
import com.aedev.treep.core.designsystem.TreepScaffold
import com.aedev.treep.core.designsystem.TreepSectionHeader
import com.aedev.treep.core.designsystem.TreepSpacing
import com.aedev.treep.core.designsystem.TreepStatusBadge
import com.aedev.treep.core.designsystem.TreepStatusTone
import com.aedev.treep.core.designsystem.TreepTextAction
import com.aedev.treep.core.designsystem.TreepTextField
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.designsystem.TreepTopAppBar
import com.aedev.treep.core.identity.R
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.model.PhilippinePhoneNumber
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.launch

@Composable
fun PartnerOnboardingScreen(
    viewModel: IdentityViewModel,
    requestId: String,
    partnerType: PartnerType,
    userPhoneNumber: String,
    initialData: Map<String, Any?>,
    requiredDocuments: List<String>,
    requirementsVersion: String? = null,
    uploadedCategoriesForRevision: List<String>,
    startResubmission: Boolean,
    onSubmitted: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val extended = TreepExtendedTheme.colors
    var stage by remember(requestId) { mutableIntStateOf(0) }
    val totalSteps = if (partnerType == PartnerType.FLEET_OPERATOR) 4 else 3
    val uploadedCategories = remember(requestId) {
        mutableStateListOf<String>().also { it.addAll(uploadedCategoriesForRevision.distinct()) }
    }
    var legalName by remember(requestId) { mutableStateOf(initialData["legalName"] as? String ?: "") }
    var email by remember(requestId) { mutableStateOf(initialData["email"] as? String ?: "") }
    var addressLine by remember(requestId) { mutableStateOf(initialData["addressLine"] as? String ?: "") }
    var barangay by remember(requestId) { mutableStateOf(initialData["barangay"] as? String ?: "") }
    var city by remember(requestId) { mutableStateOf(initialData["cityOrMunicipality"] as? String ?: "") }
    var province by remember(requestId) { mutableStateOf(initialData["province"] as? String ?: "") }
    var postalCode by remember(requestId) { mutableStateOf(initialData["postalCode"] as? String ?: "") }
    var operatorName by remember(requestId) { mutableStateOf(initialData["operatorName"] as? String ?: "") }
    var operatorContactName by remember(requestId) { mutableStateOf(initialData["operatorContactName"] as? String ?: "") }
    var operatorContactEmail by remember(requestId) { mutableStateOf(initialData["operatorContactEmail"] as? String ?: "") }
    var operatorContactPhone by remember(requestId) { mutableStateOf(initialData["operatorContactPhone"] as? String ?: "") }
    var operatingAddress by remember(requestId) { mutableStateOf(initialData["operatingAddress"] as? String ?: "") }
    var registrationType by remember(requestId) { mutableStateOf(initialData["registrationType"] as? String ?: "") }
    var registrationReference by remember(requestId) { mutableStateOf(initialData["registrationReference"] as? String ?: "") }
    var declarationAccepted by remember(requestId) { mutableStateOf(initialData["declarationAccepted"] as? Boolean ?: false) }
    var selectedCategory by remember(requestId) { mutableStateOf<String?>(null) }
    var loading by remember(requestId) { mutableStateOf(false) }
    var progress by remember(requestId) { mutableIntStateOf(0) }
    var error by remember(requestId) { mutableStateOf<String?>(null) }
    var message by remember(requestId) { mutableStateOf<String?>(null) }
    var saveAttempt by remember(requestId) { mutableIntStateOf(0) }
    var showStepErrors by remember(requestId) { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        val category = selectedCategory
        if (uri != null && category != null) {
            scope.launch {
                loading = true
                progress = 0
                error = null
                message = null
                try {
                    viewModel.uploadVerificationDocument(uri, requestId, category) { progress = it }
                    if (category !in uploadedCategories) uploadedCategories.add(category)
                    message = resources.getString(
                        R.string.identity_document_uploaded,
                        categoryLabel(context, category),
                    )
                } catch (failure: Throwable) {
                    error = identityUserMessage(context, failure)
                } finally {
                    loading = false
                    selectedCategory = null
                }
            }
        }
    }

    fun collectCurrentStep(): Map<String, Any?> = buildMap {
        put("legalName", legalName.trim())
        put("phoneNumber", userPhoneNumber)
        put("addressLine", addressLine.trim())
        put("barangay", barangay.trim())
        put("cityOrMunicipality", city.trim())
        put("province", province.trim())
        if (email.isNotBlank()) put("email", email.trim())
        if (postalCode.isNotBlank()) put("postalCode", postalCode.trim())
        if (partnerType == PartnerType.FLEET_OPERATOR) {
            put("operatorName", operatorName.trim())
            put("operatorContactName", operatorContactName.trim())
            if (operatorContactEmail.isNotBlank()) put("operatorContactEmail", operatorContactEmail.trim())
            if (operatorContactPhone.isNotBlank()) put("operatorContactPhone", operatorContactPhone.trim())
            put("operatingAddress", operatingAddress.trim())
            if (registrationType.isNotBlank()) put("registrationType", registrationType.trim())
            if (registrationReference.isNotBlank()) put("registrationReference", registrationReference.trim())
        }
        if (declarationAccepted) put("declarationAccepted", true)
    }

    suspend fun saveDraft(includeDeclaration: Boolean = false) {
        val data = collectCurrentStep().toMutableMap()
        if (includeDeclaration) data["declarationAccepted"] = declarationAccepted
        viewModel.call(
            "updateVerificationDraft",
            mapOf(
                "requestId" to requestId,
                "onboarding" to data,
                "startResubmission" to (startResubmission && saveAttempt == 0),
            ),
        )
        saveAttempt += 1
    }

    val hasValidPhilippinePhone = PhilippinePhoneNumber.normalize(userPhoneNumber) != null
    val personalComplete = legalName.isNotBlank() && hasValidPhilippinePhone && addressLine.isNotBlank() &&
        barangay.isNotBlank() && city.isNotBlank() && province.isNotBlank()
    val operatorComplete = partnerType != PartnerType.FLEET_OPERATOR ||
        (operatorName.isNotBlank() && operatorContactName.isNotBlank() && operatingAddress.isNotBlank())
    val documentsComplete = requiredDocuments.isNotEmpty() && requiredDocuments.all { it in uploadedCategories }
    val isReview = stage == totalSteps - 1
    val isFormStage = stage == 0 || (partnerType == PartnerType.FLEET_OPERATOR && stage == 1)
    val canAdvance = when {
        stage == 0 -> personalComplete
        partnerType == PartnerType.FLEET_OPERATOR && stage == 1 -> operatorComplete
        !isReview -> documentsComplete
        else -> declarationAccepted
    }

    val validationMessage = when {
        stage == 0 && !hasValidPhilippinePhone -> R.string.identity_verify_phone_before_onboarding
        isFormStage -> R.string.identity_complete_required_fields
        !isReview -> R.string.identity_upload_required_documents
        else -> R.string.identity_accept_declaration
    }

    val currentStepTitle = when {
        stage == 0 -> stringResource(R.string.identity_step_personal_title)
        partnerType == PartnerType.FLEET_OPERATOR && stage == 1 -> stringResource(R.string.identity_step_operator_title)
        !isReview -> stringResource(R.string.identity_step_documents_title)
        else -> stringResource(R.string.identity_step_review_title)
    }

    val topBackHandler: (() -> Unit)? = when {
        loading -> null
        stage > 0 -> ({ stage -= 1; showStepErrors = false })
        onBack != null -> onBack
        else -> null
    }

    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                title = stringResource(R.string.identity_onboarding_title),
                subtitle = partnerTypeLabel(context, partnerType),
                onBack = topBackHandler,
                backContentDescription = stringResource(R.string.identity_back),
            )
        },
        bottomBar = {
            Surface(color = extended.cardSurface, shadowElevation = 0.dp) {
                Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                    TreepDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = TreepSpacing.screenHorizontal, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TreepButton(
                            text = stringResource(
                                if (isReview) R.string.identity_submit_application else R.string.identity_continue,
                            ),
                            enabled = !loading,
                            loading = loading && selectedCategory == null,
                            trailingIcon = if (isReview) TreepIcons.Check else TreepIcons.ArrowForward,
                            onClick = {
                                if (!canAdvance) {
                                    showStepErrors = true
                                } else {
                                    showStepErrors = false
                                    scope.launch {
                                        loading = true
                                        error = null
                                        message = null
                                        try {
                                            if (isReview) {
                                                saveDraft(includeDeclaration = true)
                                                viewModel.call(
                                                    "submitVerification",
                                                    mapOf("requestId" to requestId, "declarationAccepted" to true),
                                                )
                                                onSubmitted()
                                            } else if (isFormStage) {
                                                saveDraft()
                                                stage += 1
                                            } else {
                                                stage += 1
                                            }
                                        } catch (failure: Throwable) {
                                            error = identityUserMessage(context, failure)
                                        } finally {
                                            loading = false
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (stage > 0 && !loading) {
                                TreepTextAction(
                                    text = stringResource(R.string.identity_back),
                                    leadingIcon = TreepIcons.ArrowBack,
                                    onClick = { stage -= 1; showStepErrors = false },
                                )
                            } else {
                                Spacer(Modifier.height(1.dp))
                            }
                            if (isFormStage) {
                                val draftSavedMsg = stringResource(R.string.identity_draft_saved)
                                TreepTextAction(
                                    text = stringResource(R.string.identity_save_draft),
                                    enabled = !loading,
                                    onClick = {
                                        scope.launch {
                                            loading = true
                                            error = null
                                            try {
                                                saveDraft()
                                                message = draftSavedMsg
                                            } catch (failure: Throwable) {
                                                error = identityUserMessage(context, failure)
                                            } finally {
                                                loading = false
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TreepProgressIndicator(
                currentStep = stage + 1,
                totalSteps = totalSteps,
                stepLabel = stringResource(R.string.identity_step_count, stage + 1, totalSteps),
                stepTitle = currentStepTitle,
            )

            error?.let {
                TreepInlineBanner(message = it, tone = TreepStatusTone.Danger)
            }
            message?.let {
                TreepInlineBanner(message = it, tone = TreepStatusTone.Success, icon = TreepIcons.CheckCircle)
            }
            if (showStepErrors && !canAdvance) {
                TreepInlineBanner(
                    message = stringResource(validationMessage),
                    tone = TreepStatusTone.Warning,
                    icon = TreepIcons.Info,
                )
            }

            when {
                stage == 0 -> {
                    TreepCard {
                        Text(
                            text = stringResource(R.string.identity_section_applicant),
                            style = MaterialTheme.typography.titleMedium,
                            color = extended.ink,
                        )
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OnboardingFormField(
                                value = legalName,
                                onValueChange = { legalName = it },
                                labelRes = R.string.identity_legal_name,
                                leadingIcon = TreepIcons.User,
                                showRequiredError = showStepErrors,
                            )
                            OnboardingFormField(
                                value = email,
                                onValueChange = { email = it },
                                labelRes = R.string.identity_email,
                                keyboardType = KeyboardType.Email,
                                required = false,
                                leadingIcon = TreepIcons.Mail,
                            )
                            TreepTextField(
                                value = userPhoneNumber,
                                onValueChange = {},
                                label = stringResource(R.string.identity_phone_label),
                                enabled = false,
                                readOnly = true,
                                leadingIcon = TreepIcons.Phone,
                                trailingContent = {
                                    TreepStatusBadge(
                                        label = stringResource(R.string.identity_status_verified),
                                        tone = TreepStatusTone.Success,
                                        modifier = Modifier.padding(end = 8.dp),
                                    )
                                },
                            )
                        }
                    }

                    TreepCard {
                        Text(
                            text = stringResource(R.string.identity_section_address),
                            style = MaterialTheme.typography.titleMedium,
                            color = extended.ink,
                        )
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OnboardingFormField(addressLine, { addressLine = it }, R.string.identity_address_line, leadingIcon = TreepIcons.MapPin, showRequiredError = showStepErrors)
                            OnboardingFormField(barangay, { barangay = it }, R.string.identity_barangay, showRequiredError = showStepErrors)
                            OnboardingFormField(city, { city = it }, R.string.identity_city, showRequiredError = showStepErrors)
                            OnboardingFormField(province, { province = it }, R.string.identity_province, showRequiredError = showStepErrors)
                            OnboardingFormField(postalCode, { postalCode = it }, R.string.identity_postal_code, required = false)
                        }
                    }
                }

                partnerType == PartnerType.FLEET_OPERATOR && stage == 1 -> {
                    TreepCard {
                        Text(
                            text = stringResource(R.string.identity_section_business),
                            style = MaterialTheme.typography.titleMedium,
                            color = extended.ink,
                        )
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OnboardingFormField(operatorName, { operatorName = it }, R.string.identity_business_name, leadingIcon = TreepIcons.Briefcase, showRequiredError = showStepErrors)
                            OnboardingFormField(operatorContactName, { operatorContactName = it }, R.string.identity_business_contact, leadingIcon = TreepIcons.User, showRequiredError = showStepErrors)
                            OnboardingFormField(
                                operatorContactEmail,
                                { operatorContactEmail = it },
                                R.string.identity_business_email,
                                keyboardType = KeyboardType.Email,
                                required = false,
                                leadingIcon = TreepIcons.Mail,
                            )
                            OnboardingFormField(
                                operatorContactPhone,
                                { operatorContactPhone = it },
                                R.string.identity_business_phone,
                                keyboardType = KeyboardType.Phone,
                                required = false,
                                leadingIcon = TreepIcons.Phone,
                            )
                            OnboardingFormField(operatingAddress, { operatingAddress = it }, R.string.identity_operating_address, leadingIcon = TreepIcons.MapPin, showRequiredError = showStepErrors)
                            OnboardingFormField(registrationType, { registrationType = it }, R.string.identity_registration_type, required = false)
                            OnboardingFormField(registrationReference, { registrationReference = it }, R.string.identity_registration_reference, required = false)
                        }
                    }
                }

                (partnerType == PartnerType.FLEET_OPERATOR && stage == 2) ||
                    (partnerType == PartnerType.INDEPENDENT_DRIVER && stage == 1) -> {
                    TreepSectionHeader(
                        eyebrow = stringResource(R.string.identity_eyebrow_onboarding),
                        title = stringResource(R.string.identity_documents_title),
                        subtitle = pluralStringResource(
                            R.plurals.identity_documents_progress,
                            uploadedCategories.size,
                            uploadedCategories.size,
                            requiredDocuments.size,
                        ),
                    )

                    TreepInlineBanner(
                        message = stringResource(R.string.identity_documents_policy_note),
                        tone = TreepStatusTone.Info,
                    )
                    TreepStatusBadge(
                        label = requirementsVersion
                            ?.takeIf { it.isNotBlank() }
                            ?.let { stringResource(R.string.identity_requirements_version, it) }
                            ?: stringResource(R.string.identity_requirements_version_unavailable),
                        tone = TreepStatusTone.Info,
                        icon = TreepIcons.Info,
                    )
                    if (requiredDocuments.isEmpty()) {
                        TreepInlineBanner(
                            message = stringResource(R.string.identity_documents_not_configured),
                            tone = TreepStatusTone.Danger,
                            icon = TreepIcons.ShieldAlert,
                        )
                    } else {
                        TreepInlineBanner(
                            message = stringResource(R.string.identity_document_not_scanned),
                            tone = TreepStatusTone.Warning,
                        )
                    }

                    requiredDocuments.forEach { category ->
                        val uploaded = category in uploadedCategories
                        val uploadingThis = loading && selectedCategory == category
                        TreepDocumentUploadCard(
                            categoryTitle = categoryLabel(context, category),
                            actionLabel = stringResource(
                                if (uploaded) R.string.identity_document_replace else R.string.identity_choose_file,
                            ),
                            statusLabel = stringResource(
                                if (uploaded) R.string.identity_status_uploaded else R.string.identity_status_required,
                            ),
                            uploaded = uploaded,
                            uploading = uploadingThis,
                            progressPercent = if (uploadingThis) progress else 0,
                            formatHint = stringResource(R.string.identity_document_format_hint),
                            enabled = !loading,
                            onSelectFile = {
                                selectedCategory = category
                                picker.launch(arrayOf("image/jpeg", "image/png", "application/pdf"))
                            },
                        )
                    }
                }

                else -> {
                    TreepSectionHeader(
                        eyebrow = stringResource(R.string.identity_eyebrow_onboarding),
                        title = stringResource(R.string.identity_review_title),
                    )

                    TreepCard {
                        Text(
                            text = stringResource(R.string.identity_review_applicant_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = extended.ink,
                        )
                        Spacer(Modifier.height(10.dp))
                        ReviewSummaryRow(stringResource(R.string.identity_legal_name), legalName)
                        TreepDivider()
                        ReviewSummaryRow(stringResource(R.string.identity_account_type_title), partnerTypeLabel(context, partnerType))
                        TreepDivider()
                        ReviewSummaryRow(stringResource(R.string.identity_phone_label), userPhoneNumber)
                        if (email.isNotBlank()) {
                            TreepDivider()
                            ReviewSummaryRow(stringResource(R.string.identity_invite_email), email)
                        }
                        TreepDivider()
                        ReviewSummaryRow(
                            stringResource(R.string.identity_section_address),
                            listOf(addressLine, barangay, city, province, postalCode.takeIf { it.isNotBlank() })
                                .filterNotNull()
                                .joinToString(", "),
                        )
                    }

                    if (partnerType == PartnerType.FLEET_OPERATOR) {
                        TreepCard {
                            Text(
                                text = stringResource(R.string.identity_review_operator_section),
                                style = MaterialTheme.typography.titleMedium,
                                color = extended.ink,
                            )
                            Spacer(Modifier.height(10.dp))
                            ReviewSummaryRow(stringResource(R.string.identity_business_name), operatorName)
                            TreepDivider()
                            ReviewSummaryRow(stringResource(R.string.identity_business_contact), operatorContactName)
                            TreepDivider()
                            ReviewSummaryRow(stringResource(R.string.identity_operating_address), operatingAddress)
                        }
                    }

                    TreepCard {
                        Text(
                            text = stringResource(R.string.identity_review_documents_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = extended.ink,
                        )
                        Spacer(Modifier.height(8.dp))
                        requiredDocuments.forEachIndexed { index, category ->
                            if (index > 0) TreepDivider()
                            TreepListItem(
                                title = categoryLabel(context, category),
                                leadingIcon = TreepIcons.FileText,
                                iconTone = TreepStatusTone.Success,
                                trailing = {
                                    TreepStatusBadge(
                                        label = stringResource(R.string.identity_status_uploaded),
                                        tone = TreepStatusTone.Success,
                                    )
                                },
                            )
                        }
                    }

                    ConsentCheckboxCard(
                        label = stringResource(R.string.identity_declaration),
                        checked = declarationAccepted,
                        onCheckedChange = { declarationAccepted = it },
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewSummaryRow(label: String, value: String) {
    val extended = TreepExtendedTheme.colors
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = extended.muted,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = extended.ink,
        )
    }
}

@Composable
private fun OnboardingFormField(
    value: String,
    onValueChange: (String) -> Unit,
    labelRes: Int,
    keyboardType: KeyboardType = KeyboardType.Text,
    required: Boolean = true,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    showRequiredError: Boolean = false,
) {
    val baseLabel = stringResource(labelRes)
    val optionalSuffix = stringResource(R.string.identity_optional).lowercase()
    val resolvedLabel = when {
        required -> "$baseLabel (${stringResource(R.string.identity_required)})"
        baseLabel.contains(optionalSuffix, ignoreCase = true) -> baseLabel
        else -> "$baseLabel ($optionalSuffix)"
    }
    val errorMessage = if (required && showRequiredError && value.isBlank()) {
        stringResource(R.string.identity_required_field)
    } else {
        null
    }

    TreepTextField(
        value = value,
        onValueChange = { onValueChange(it.take(240)) },
        label = resolvedLabel,
        errorMessage = errorMessage,
        leadingIcon = leadingIcon,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
    )
}

private fun categoryLabel(context: Context, category: String): String = context.getString(
    when (category) {
        "DRIVERS_LICENSE" -> R.string.identity_document_drivers_license
        "AUTHORITY_TO_OPERATE" -> R.string.identity_document_authority_to_operate
        "VEHICLE_REGISTRATION" -> R.string.identity_document_vehicle_registration
        "INSURANCE" -> R.string.identity_document_insurance
        "BUSINESS_REGISTRATION" -> R.string.identity_document_business_registration
        else -> R.string.identity_documents_title
    },
)

private fun partnerTypeLabel(context: Context, partnerType: PartnerType): String = context.getString(
    when (partnerType) {
        PartnerType.INDEPENDENT_DRIVER -> R.string.identity_partner_independent_driver
        PartnerType.FLEET_OPERATOR -> R.string.identity_partner_fleet_operator
        PartnerType.ASSIGNED_DRIVER -> R.string.identity_partner_assigned_driver
    },
)

@Composable
fun AssignedDriverInvitationScreen(
    viewModel: IdentityViewModel,
    onBack: (() -> Unit)? = null,
    onAccepted: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    var token by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                title = stringResource(R.string.identity_assigned_driver),
                subtitle = stringResource(R.string.identity_role_partner),
                onBack = onBack,
                backContentDescription = stringResource(R.string.identity_back),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TreepSectionHeader(
                eyebrow = stringResource(R.string.identity_eyebrow_onboarding),
                title = stringResource(R.string.identity_assigned_driver),
                subtitle = stringResource(R.string.identity_invitation_subtitle),
            )

            TreepInlineBanner(
                message = stringResource(R.string.identity_assigned_driver_help),
                tone = TreepStatusTone.Info,
                icon = TreepIcons.Users,
            )

            TreepCard {
                TreepTextField(
                    value = token,
                    onValueChange = {
                        token = it.take(128)
                        if (error != null) error = null
                    },
                    label = stringResource(R.string.identity_invitation_token),
                    leadingIcon = TreepIcons.Lock,
                    errorMessage = error,
                    enabled = !loading,
                )
                Spacer(Modifier.height(16.dp))
                TreepButton(
                    text = stringResource(R.string.identity_join_operator),
                    enabled = token.trim().length >= 32 && !loading,
                    loading = loading,
                    trailingIcon = TreepIcons.ArrowForward,
                    onClick = {
                        scope.launch {
                            loading = true
                            error = null
                            try {
                                viewModel.call("acceptOperatorInvitation", mapOf("token" to token.trim()))
                                onAccepted()
                            } catch (failure: Throwable) {
                                error = identityUserMessage(context, failure)
                            } finally {
                                loading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (onBack != null) {
                TreepTextAction(
                    text = stringResource(R.string.identity_back),
                    leadingIcon = TreepIcons.ArrowBack,
                    onClick = onBack,
                )
            }
        }
    }
}

@Composable
fun InviteAssignedDriverScreen(
    viewModel: IdentityViewModel,
    operatorId: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val extended = TreepExtendedTheme.colors
    var contact by remember { mutableStateOf("") }
    var usePhone by remember { mutableStateOf(false) }
    var token by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    TreepScaffold(
        topBar = {
            TreepTopAppBar(
                title = stringResource(R.string.identity_invite_title),
                subtitle = stringResource(R.string.identity_eyebrow_operations),
                onBack = onBack,
                backContentDescription = stringResource(R.string.identity_back),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TreepSpacing.screenHorizontal, vertical = TreepSpacing.large),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TreepSectionHeader(
                eyebrow = stringResource(R.string.identity_eyebrow_operations),
                title = stringResource(R.string.identity_invite_title),
                subtitle = stringResource(R.string.identity_invite_subtitle),
            )

            error?.let {
                TreepInlineBanner(message = it, tone = TreepStatusTone.Danger)
            }
            message?.let {
                TreepInlineBanner(message = it, tone = TreepStatusTone.Success, icon = TreepIcons.CheckCircle)
            }

            TreepCard {
                Text(
                    text = stringResource(R.string.identity_invite_contact_type),
                    style = MaterialTheme.typography.titleSmall,
                    color = extended.ink,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ContactMethodChip(
                        label = stringResource(R.string.identity_invite_email),
                        selected = !usePhone,
                        onSelect = { usePhone = false },
                        modifier = Modifier.weight(1f),
                    )
                    ContactMethodChip(
                        label = stringResource(R.string.identity_invite_phone),
                        selected = usePhone,
                        onSelect = { usePhone = true },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(Modifier.height(14.dp))
                TreepTextField(
                    value = contact,
                    onValueChange = {
                        contact = it.take(254)
                        if (error != null) error = null
                    },
                    label = stringResource(if (usePhone) R.string.identity_phone_label else R.string.identity_email),
                    leadingIcon = if (usePhone) TreepIcons.Phone else TreepIcons.Mail,
                    keyboardOptions = KeyboardOptions(keyboardType = if (usePhone) KeyboardType.Phone else KeyboardType.Email),
                    enabled = !loading && token == null,
                )

                token?.let { generatedToken ->
                    Spacer(Modifier.height(14.dp))
                    TreepTextField(
                        value = generatedToken,
                        onValueChange = {},
                        readOnly = true,
                        label = stringResource(R.string.identity_invitation_token),
                        leadingIcon = TreepIcons.Lock,
                    )
                    Spacer(Modifier.height(10.dp))
                    TreepOutlinedButton(
                        text = stringResource(R.string.identity_invite_copy),
                        leadingIcon = TreepIcons.Copy,
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText(resources.getString(R.string.identity_invite_clipboard_label), generatedToken))
                            message = resources.getString(R.string.identity_invite_copied)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(Modifier.height(16.dp))
                TreepButton(
                    text = stringResource(R.string.identity_invite_send),
                    enabled = contact.isNotBlank() && token == null && !loading,
                    loading = loading,
                    trailingIcon = TreepIcons.ArrowForward,
                    onClick = {
                        scope.launch {
                            loading = true
                            error = null
                            try {
                                val result = viewModel.call(
                                    "inviteOperatorMember",
                                    mapOf(
                                        "operatorId" to operatorId,
                                        "contactType" to if (usePhone) "PHONE" else "EMAIL",
                                        "contact" to contact.trim(),
                                        "role" to "ASSIGNED_DRIVER",
                                    ),
                                )
                                token = result["token"] as? String
                                message = resources.getString(R.string.identity_invite_success)
                            } catch (failure: Throwable) {
                                error = identityUserMessage(context, failure)
                            } finally {
                                loading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            TreepTextAction(
                text = stringResource(R.string.identity_back),
                leadingIcon = TreepIcons.ArrowBack,
                onClick = onBack,
            )
        }
    }
}

@Composable
private fun ContactMethodChip(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = TreepExtendedTheme.colors
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = TreepDimensions.minTouchTarget)
            .clip(RoundedCornerShape(TreepRadii.input))
            .background(if (selected) extended.blueTone.container else extended.cardSurface)
            .border(
                width = if (selected) TreepBorders.focused else TreepBorders.thin,
                color = if (selected) extended.brandBlue else extended.border,
                shape = RoundedCornerShape(TreepRadii.input),
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onSelect,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = extended.ink,
        )
    }
}

@Preview(name = "Partner Document Step - Light", showBackground = true, widthDp = 390)
@Preview(
    name = "Partner Document Step - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    widthDp = 390,
)
@Composable
private fun PartnerDocumentCardPreview() {
    TreepTheme {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TreepProgressIndicator(
                currentStep = 2,
                totalSteps = 3,
                stepLabel = "Step 2 of 3",
                stepTitle = "Documents",
            )
            TreepDocumentUploadCard(
                categoryTitle = "Driver's license",
                actionLabel = "Replace document",
                statusLabel = "Uploaded",
                uploaded = true,
                onSelectFile = {},
            )
            TreepDocumentUploadCard(
                categoryTitle = "Authority to operate",
                actionLabel = "Choose image or PDF",
                statusLabel = "Required",
                uploaded = false,
                onSelectFile = {},
            )
        }
    }
}
