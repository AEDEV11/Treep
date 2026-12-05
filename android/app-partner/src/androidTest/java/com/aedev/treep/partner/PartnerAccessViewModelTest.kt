package com.aedev.treep.partner

import com.aedev.treep.core.identity.model.PartnerType
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class PartnerAccessViewModelTest {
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
}
