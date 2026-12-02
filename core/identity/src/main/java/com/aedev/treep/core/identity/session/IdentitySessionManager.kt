package com.aedev.treep.core.identity.session

import com.aedev.treep.core.identity.auth.IdentityAuthRepository
import com.aedev.treep.core.identity.auth.IdentityErrorMapper
import com.aedev.treep.core.firebase.FirebaseEnvironment
import com.aedev.treep.core.identity.data.IdentityProfileRepository
import com.aedev.treep.core.identity.model.AccountStatus
import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.model.IdentityError
import com.aedev.treep.core.identity.model.IdentityErrorCode
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.model.SignedInUser
import com.aedev.treep.core.identity.model.UserProfile
import com.aedev.treep.core.identity.model.VerificationStatus
import com.aedev.treep.core.identity.model.VerificationSummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

enum class IdentityAppMode { PASSENGER, PARTNER }

@Singleton
class IdentitySessionManager @Inject constructor(
    private val firebaseEnvironment: FirebaseEnvironment,
    private val authRepository: IdentityAuthRepository,
    private val profileRepository: IdentityProfileRepository,
    @Named("treep.identity.mode") private val appMode: IdentityAppMode,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refreshRequests = MutableStateFlow(0)
    private val mutableSession = MutableStateFlow(IdentitySession(IdentityStatus.INITIALIZING))
    val session = mutableSession.asStateFlow()

    init {
        if (!firebaseEnvironment.isConfigured) {
            mutableSession.value = IdentitySession(
                status = IdentityStatus.RECOVERABLE_ERROR,
                error = IdentityError(
                    code = IdentityErrorCode.CONFIGURATION,
                    message = "Identity services are not configured for this environment.",
                    retryable = false,
                ),
            )
        } else {
            scope.launch {
                combine(
                    authRepository.observeSignedInUser().distinctUntilChanged(),
                    refreshRequests,
                ) { user, _ -> user }
                    .collectLatest { user -> observeUser(user) }
            }
        }
    }

    fun refresh() {
        refreshRequests.update { it + 1 }
    }

    private suspend fun observeUser(user: SignedInUser?) {
        if (user == null) {
            mutableSession.value = IdentitySession(IdentityStatus.UNAUTHENTICATED)
            return
        }

        mutableSession.value = IdentitySession(IdentityStatus.AUTHENTICATED, user = user)
        try {
            profileRepository.ensureProfile(user)
            val policies = profileRepository.getPolicyDocuments()
            val verificationFlow = if (appMode == IdentityAppMode.PARTNER) {
                profileRepository.observeLatestVerification(user.uid)
            } else {
                flowOf(null)
            }
            combine(profileRepository.observeProfile(user.uid), verificationFlow) { profile, verification ->
                resolveIdentitySession(user, profile, verification, policies, appMode)
            }.collect { mutableSession.value = it }
        } catch (error: Throwable) {
            if (error is CancellationException) throw error
            mutableSession.value = IdentitySession(
                status = IdentityStatus.RECOVERABLE_ERROR,
                user = user,
                error = IdentityErrorMapper.map(error),
            )
        }
    }
}

internal fun resolveIdentitySession(
    user: SignedInUser,
    profile: UserProfile?,
    verification: VerificationSummary?,
    policies: com.aedev.treep.core.identity.model.PolicyDocuments,
    mode: IdentityAppMode,
): IdentitySession {
    if (profile == null) return IdentitySession(IdentityStatus.PROFILE_INCOMPLETE, user = user, policies = policies)
    if (profile.accountStatus != AccountStatus.ACTIVE) {
        return IdentitySession(IdentityStatus.ACCOUNT_SUSPENDED, user, profile, verification, policies)
    }
    if (
        !profile.profileCompleted ||
        profile.acceptedTermsVersion != policies.termsVersion ||
        profile.acceptedPrivacyVersion != policies.privacyVersion
    ) {
        return IdentitySession(IdentityStatus.PROFILE_INCOMPLETE, user, profile, verification, policies)
    }
    if (mode == IdentityAppMode.PASSENGER) {
        return IdentitySession(IdentityStatus.PROFILE_COMPLETE, user, profile, verification, policies)
    }
    val status = when (verification?.status) {
        null, VerificationStatus.DRAFT, VerificationStatus.EXPIRED -> IdentityStatus.VERIFICATION_REQUIRED
        VerificationStatus.SUBMITTED, VerificationStatus.UNDER_REVIEW -> IdentityStatus.VERIFICATION_PENDING
        VerificationStatus.APPROVED -> IdentityStatus.VERIFICATION_APPROVED
        VerificationStatus.REJECTED, VerificationStatus.ADDITIONAL_INFORMATION_REQUIRED -> IdentityStatus.VERIFICATION_REJECTED
        VerificationStatus.SUSPENDED -> IdentityStatus.ACCOUNT_SUSPENDED
    }
    return IdentitySession(status, user, profile, verification, policies)
}
