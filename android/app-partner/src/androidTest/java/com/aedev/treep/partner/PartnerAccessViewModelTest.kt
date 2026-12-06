package com.aedev.treep.partner

import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.model.SignedInUser
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PartnerAccessViewModelTest {
    @Test
    fun approvedIndependentDriverCanManageOnlyTheirOwnOperator() {
        val access = access(role = "INDEPENDENT_DRIVER")

        assertEquals("synthetic-operator", access.vehicleOperatorId)
        assertEquals("synthetic-operator", access.membershipOperatorId)
    }

    @Test
    fun approvedFleetOwnerCanManageTheirOperator() {
        val access = access(role = "OPERATOR_OWNER")

        assertEquals("synthetic-operator", access.vehicleOperatorId)
        assertEquals("synthetic-operator", access.membershipOperatorId)
    }

    @Test
    fun assignedDriverCanReadTheirMembershipOperationsButCannotManageFleetResources() {
        val access = access(role = "ASSIGNED_DRIVER")

        assertNull(access.vehicleOperatorId)
        assertEquals("synthetic-operator", access.membershipOperatorId)
        assertFalse(canOpenPartnerOperationalDestination(approvedSession(), access.vehicleOperatorId))
        assertTrue(canOpenPartnerOperationalDestination(approvedSession(), access.membershipOperatorId))
    }

    @Test
    fun unverifiedOrSuspendedMembershipDoesNotExposeOperatorScope() {
        listOf(
            access(role = "INDEPENDENT_DRIVER", verificationStatus = "UNDER_REVIEW"),
            access(role = "OPERATOR_OWNER", verificationStatus = "SUSPENDED"),
            access(role = "OPERATOR_OWNER", operatorStatus = "SUSPENDED"),
        ).forEach { access ->
            assertNull(access.vehicleOperatorId)
            assertNull(access.membershipOperatorId)
        }

        assertFalse(canOpenPartnerOperationalDestination(
            approvedSession().copy(status = IdentityStatus.ACCOUNT_SUSPENDED), "synthetic-operator",
        ))
    }

    @Test
    fun operationalDestinationRequiresVerifiedPhoneAndEligibleSession() {
        val session = approvedSession()

        assertTrue(canOpenPartnerOperationalDestination(session, "synthetic-operator"))
        assertFalse(canOpenPartnerOperationalDestination(session, null))
        assertFalse(canOpenPartnerOperationalDestination(
            session.copy(status = IdentityStatus.UNAUTHENTICATED), "synthetic-operator",
        ))
        assertFalse(canOpenPartnerOperationalDestination(
            session.copy(user = session.user?.copy(phoneNumber = null)), "synthetic-operator",
        ))
    }

    @Test
    fun clearInvalidatesInFlightRefreshAndResetsPartnerAccess() = runBlocking {
        val gate = CompletableDeferred<PartnerAccess>()
        val repository = object : PartnerAccessRepository {
            override suspend fun loadAccess(): PartnerAccess = gate.await()
            override suspend fun createVerificationDraft(type: PartnerType) = Unit
        }
        val viewModel = PartnerAccessViewModel(repository)

        val refreshJob = async { viewModel.refresh("partner-a") }
        while (!viewModel.state.value.isLoading) {
            yield()
        }

        viewModel.clear()
        gate.complete(
            PartnerAccess(
                application = null,
                uploadedDocuments = emptyList(),
                memberships = listOf(
                    PartnerMembership(
                        operatorId = "op-a",
                        role = "OPERATOR_OWNER",
                        operatorStatus = "ACTIVE",
                        verificationStatus = "APPROVED",
                    ),
                ),
            ),
        )
        refreshJob.await()

        assertEquals(PartnerAccessUiState(), viewModel.state.value)
    }

    @Test
    fun switchingUidDropsPreviousOperatorAccessBeforeNextRefreshCompletes() = runBlocking {
        var nextAccess = PartnerAccess(
            application = null,
            uploadedDocuments = emptyList(),
            memberships = listOf(
                PartnerMembership(
                    operatorId = "op-a",
                    role = "OPERATOR_OWNER",
                    operatorStatus = "ACTIVE",
                    verificationStatus = "APPROVED",
                ),
            ),
        )
        var failNext = false
        val repository = object : PartnerAccessRepository {
            override suspend fun loadAccess(): PartnerAccess {
                if (failNext) error("load failed")
                return nextAccess
            }

            override suspend fun createVerificationDraft(type: PartnerType) = Unit
        }
        val viewModel = PartnerAccessViewModel(repository)

        viewModel.refresh("partner-a")
        assertEquals("op-a", viewModel.state.value.access?.vehicleOperatorId)
        assertEquals("partner-a", viewModel.state.value.ownerUid)

        failNext = true
        viewModel.refresh("partner-b")
        assertEquals("partner-b", viewModel.state.value.ownerUid)
        assertNull(viewModel.state.value.access)
        assertFalse(viewModel.state.value.isLoading)

        failNext = false
        nextAccess = PartnerAccess(
            application = null,
            uploadedDocuments = emptyList(),
            memberships = listOf(
                PartnerMembership(
                    operatorId = "op-b",
                    role = "INDEPENDENT_DRIVER",
                    operatorStatus = "ACTIVE",
                    verificationStatus = "APPROVED",
                ),
            ),
        )
        viewModel.refresh("partner-b")
        assertEquals("op-b", viewModel.state.value.access?.vehicleOperatorId)
        assertNull(viewModel.state.value.failure)
    }

    private fun access(
        role: String,
        operatorStatus: String = "ACTIVE",
        verificationStatus: String = "APPROVED",
    ) = PartnerAccess(
        application = null,
        uploadedDocuments = emptyList(),
        memberships = listOf(
            PartnerMembership(
                operatorId = "synthetic-operator",
                role = role,
                operatorStatus = operatorStatus,
                verificationStatus = verificationStatus,
            ),
        ),
    )

    private fun approvedSession() = IdentitySession(
        status = IdentityStatus.VERIFICATION_APPROVED,
        user = SignedInUser(
            uid = "synthetic-uid",
            displayName = "Synthetic Driver",
            email = null,
            phoneNumber = "+639000000000",
            emailVerified = false,
            phoneVerified = true,
            photoUrl = null,
        ),
    )
}
