package com.aedev.treep.core.identity.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.identity.R
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.session.IdentityViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun PartnerOnboardingScreen(
    viewModel: IdentityViewModel,
    requestId: String,
    partnerType: PartnerType,
    userPhoneNumber: String,
    initialData: Map<String, Any?>,
    requiredDocuments: List<String>,
    uploadedCategoriesForRevision: List<String>,
    startResubmission: Boolean,
    onSubmitted: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var saveAttempt by remember { mutableIntStateOf(0) }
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
                    message = "${categoryLabel(context, category)} uploaded for review."
                } catch (failure: Throwable) {
                    error = safeIdentityMessage(failure)
                } finally {
                    loading = false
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
            mapOf("requestId" to requestId, "onboarding" to data, "startResubmission" to (startResubmission && saveAttempt == 0)),
        )
        saveAttempt += 1
    }

    val personalComplete = legalName.isNotBlank() && userPhoneNumber.startsWith("+63") && addressLine.isNotBlank() &&
        barangay.isNotBlank() && city.isNotBlank() && province.isNotBlank()
    val operatorComplete = partnerType != PartnerType.FLEET_OPERATOR ||
        (operatorName.isNotBlank() && operatorContactName.isNotBlank() && operatingAddress.isNotBlank())
    val documentsComplete = requiredDocuments.isNotEmpty() && requiredDocuments.all { it in uploadedCategories }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(stringResource(R.string.identity_onboarding_title), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.identity_step_count, stage + 1, totalSteps))

        when {
            stage == 0 -> {
                FormField(legalName, { legalName = it }, R.string.identity_legal_name)
                FormField(email, { email = it }, R.string.identity_email, keyboardType = KeyboardType.Email)
                OutlinedTextField(
                    value = userPhoneNumber,
                    onValueChange = {},
                    label = { Text(stringResource(R.string.identity_phone_label)) },
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                FormField(addressLine, { addressLine = it }, R.string.identity_address_line)
                FormField(barangay, { barangay = it }, R.string.identity_barangay)
                FormField(city, { city = it }, R.string.identity_city)
                FormField(province, { province = it }, R.string.identity_province)
                FormField(postalCode, { postalCode = it }, R.string.identity_postal_code, required = false)
            }
            partnerType == PartnerType.FLEET_OPERATOR && stage == 1 -> {
                FormField(operatorName, { operatorName = it }, R.string.identity_business_name)
                FormField(operatorContactName, { operatorContactName = it }, R.string.identity_business_contact)
                FormField(operatorContactEmail, { operatorContactEmail = it }, R.string.identity_business_email, keyboardType = KeyboardType.Email, required = false)
                FormField(operatorContactPhone, { operatorContactPhone = it }, R.string.identity_business_phone, keyboardType = KeyboardType.Phone, required = false)
                FormField(operatingAddress, { operatingAddress = it }, R.string.identity_operating_address)
                FormField(registrationType, { registrationType = it }, R.string.identity_registration_type, required = false)
                FormField(registrationReference, { registrationReference = it }, R.string.identity_registration_reference, required = false)
            }
            (partnerType == PartnerType.FLEET_OPERATOR && stage == 2) ||
                (partnerType == PartnerType.INDEPENDENT_DRIVER && stage == 1) -> {
                Text(stringResource(R.string.identity_documents_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.identity_documents_policy_note))
                Text(stringResource(R.string.identity_document_not_scanned), color = MaterialTheme.colorScheme.tertiary)
                requiredDocuments.forEach { category ->
                    val uploaded = category in uploadedCategories
                    OutlinedButton(
                        enabled = !loading,
                        onClick = {
                            selectedCategory = category
                            picker.launch(arrayOf("image/jpeg", "image/png", "application/pdf"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("${if (uploaded) stringResource(R.string.identity_document_replace) else stringResource(R.string.identity_choose_file)} · ${categoryLabel(context, category)}")
                    }
                }
                if (loading) {
                    androidx.compose.material3.LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
                    Text(stringResource(R.string.identity_uploading, progress))
                }
                Text(stringResource(R.string.identity_document_uploaded) + " (${uploadedCategories.size}/${requiredDocuments.size})")
            }
            else -> {
                Text(stringResource(R.string.identity_review_title), style = MaterialTheme.typography.titleLarge)
                Text("$legalName · ${partnerTypeLabel(context, partnerType)}")
                Text("$addressLine, $barangay, $city, $province")
                if (partnerType == PartnerType.FLEET_OPERATOR) {
                    Text("$operatorName · $operatorContactName")
                    Text(operatingAddress)
                }
                Text("${stringResource(R.string.identity_documents_title)}: ${requiredDocuments.joinToString { categoryLabel(context, it) }}")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = declarationAccepted, onCheckedChange = { declarationAccepted = it })
                    Text(stringResource(R.string.identity_declaration))
                }
            }
        }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

        val isReview = stage == totalSteps - 1
        val canAdvance = when {
            stage == 0 -> personalComplete
            partnerType == PartnerType.FLEET_OPERATOR && stage == 1 -> operatorComplete
            !isReview -> documentsComplete
            else -> declarationAccepted
        }
        Button(
            enabled = canAdvance && !loading,
            onClick = {
                scope.launch {
                    loading = true
                    error = null
                    try {
                        if (isReview) {
                            saveDraft(includeDeclaration = true)
                            viewModel.call("submitVerification", mapOf("requestId" to requestId, "declarationAccepted" to true))
                            onSubmitted()
                        } else if (stage == 0 || partnerType == PartnerType.FLEET_OPERATOR && stage == 1) {
                            saveDraft()
                            stage += 1
                        } else {
                            stage += 1
                        }
                    } catch (failure: Throwable) {
                        error = safeIdentityMessage(failure)
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (loading) CircularProgressIndicator() else Text(stringResource(if (isReview) R.string.identity_submit_application else R.string.identity_continue))
        }
        if (stage > 0 && !loading) {
            TextButton(onClick = { stage -= 1 }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.identity_back)) }
        }
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: Int,
    keyboardType: KeyboardType = KeyboardType.Text,
    required: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.take(240)) },
        label = { Text(stringResource(label) + if (required) "" else " (${stringResource(R.string.identity_optional).lowercase()})") },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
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

private fun safeIdentityMessage(failure: Throwable): String {
    if (failure is CancellationException) throw failure
    return (failure as? com.aedev.treep.core.identity.auth.IdentityOperationException)?.identityError?.message
        ?: failure.message?.takeIf { it.length <= 180 }
        ?: "Please check your connection and try again."
}

@Composable
fun AssignedDriverInvitationScreen(
    viewModel: IdentityViewModel,
    onAccepted: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var token by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.identity_assigned_driver), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.identity_assigned_driver_help))
        OutlinedTextField(token, { token = it.take(128) }, label = { Text(stringResource(R.string.identity_invitation_token)) }, modifier = Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            enabled = token.length >= 32 && !loading,
            onClick = {
                scope.launch {
                    loading = true
                    error = null
                    try {
                        viewModel.call("acceptOperatorInvitation", mapOf("token" to token.trim()))
                        onAccepted()
                    } catch (failure: Throwable) {
                        error = safeIdentityMessage(failure)
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { if (loading) CircularProgressIndicator() else Text(stringResource(R.string.identity_join_operator)) }
    }
}

@Composable
fun InviteAssignedDriverScreen(
    viewModel: IdentityViewModel,
    operatorId: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var contact by remember { mutableStateOf("") }
    var usePhone by remember { mutableStateOf(false) }
    var token by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.identity_invite_title), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.identity_invite_contact_type))
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.RadioButton(!usePhone, onClick = { usePhone = false })
            Text(stringResource(R.string.identity_invite_email))
            androidx.compose.material3.RadioButton(usePhone, onClick = { usePhone = true })
            Text(stringResource(R.string.identity_invite_phone))
        }
        OutlinedTextField(
            value = contact,
            onValueChange = { contact = it.take(254) },
            label = { Text(stringResource(if (usePhone) R.string.identity_phone_label else R.string.identity_email)) },
            keyboardOptions = KeyboardOptions(keyboardType = if (usePhone) KeyboardType.Phone else KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        token?.let { value ->
            OutlinedTextField(value, {}, readOnly = true, label = { Text(stringResource(R.string.identity_invitation_token)) }, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Treep invitation", value))
                message = context.getString(R.string.identity_invite_copied)
            }) { Text(stringResource(R.string.identity_invite_copy)) }
        }
        Button(
            enabled = contact.isNotBlank() && token == null && !loading,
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
                        message = context.getString(R.string.identity_invite_success)
                    } catch (failure: Throwable) {
                        error = safeIdentityMessage(failure)
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { if (loading) CircularProgressIndicator() else Text(stringResource(R.string.identity_invite_send)) }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.identity_back)) }
    }
}
