package com.aedev.treep.partner

import androidx.lifecycle.ViewModel
import com.aedev.treep.core.identity.model.PartnerType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject

enum class PartnerAccessFailureKind { LOAD, CREATE_DRAFT }

data class PartnerAccessFailure(
    val cause: Throwable,
    val kind: PartnerAccessFailureKind,
)

data class PartnerAccessUiState(
    val access: PartnerAccess? = null,
    val isLoading: Boolean = false,
    val failure: PartnerAccessFailure? = null,
)

@HiltViewModel
class PartnerAccessViewModel @Inject constructor(
    private val repository: PartnerAccessRepository,
) : ViewModel() {
    private val loadGeneration = AtomicInteger()
    private val _state = MutableStateFlow(PartnerAccessUiState())
    val state: StateFlow<PartnerAccessUiState> = _state

    suspend fun refresh() {
        val generation = loadGeneration.incrementAndGet()
        _state.value = _state.value.copy(isLoading = true, failure = null)
        try {
            val access = repository.loadAccess()
            if (generation == loadGeneration.get()) {
                _state.value = _state.value.copy(access = access)
            }
        } catch (failure: Throwable) {
            if (failure is CancellationException) throw failure
            if (generation == loadGeneration.get()) {
                _state.value = _state.value.copy(failure = PartnerAccessFailure(failure, PartnerAccessFailureKind.LOAD))
            }
        } finally {
            if (generation == loadGeneration.get()) {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    suspend fun createDraft(type: PartnerType): Boolean {
        _state.value = _state.value.copy(failure = null)
        return try {
            repository.createVerificationDraft(type)
            true
        } catch (failure: Throwable) {
            if (failure is CancellationException) throw failure
            _state.value = _state.value.copy(failure = PartnerAccessFailure(failure, PartnerAccessFailureKind.CREATE_DRAFT))
            false
        }
    }
}
