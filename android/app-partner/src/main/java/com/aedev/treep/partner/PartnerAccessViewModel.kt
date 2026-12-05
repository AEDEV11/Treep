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
    val ownerUid: String? = null,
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

    fun clear() {
        loadGeneration.incrementAndGet()
        if (_state.value != PartnerAccessUiState()) {
            _state.value = PartnerAccessUiState()
        }
    }

    suspend fun refresh(uid: String) {
        val generation = loadGeneration.incrementAndGet()
        _state.value = if (_state.value.ownerUid == uid) {
            _state.value.copy(isLoading = true, failure = null)
        } else {
            PartnerAccessUiState(ownerUid = uid, isLoading = true)
        }
        try {
            val access = repository.loadAccess()
            if (generation == loadGeneration.get()) {
                _state.value = _state.value.copy(ownerUid = uid, access = access)
            }
        } catch (failure: Throwable) {
            if (failure is CancellationException) throw failure
            if (generation == loadGeneration.get()) {
                _state.value = _state.value.copy(
                    ownerUid = uid,
                    failure = PartnerAccessFailure(failure, PartnerAccessFailureKind.LOAD),
                )
            }
        } finally {
            if (generation == loadGeneration.get()) {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    suspend fun createDraft(uid: String, type: PartnerType): Boolean {
        val generation = loadGeneration.get()
        _state.value = if (_state.value.ownerUid == uid) {
            _state.value.copy(failure = null)
        } else {
            PartnerAccessUiState(ownerUid = uid)
        }
        return try {
            repository.createVerificationDraft(type)
            generation == loadGeneration.get()
        } catch (failure: Throwable) {
            if (failure is CancellationException) throw failure
            if (generation == loadGeneration.get()) {
                _state.value = _state.value.copy(
                    ownerUid = uid,
                    failure = PartnerAccessFailure(failure, PartnerAccessFailureKind.CREATE_DRAFT),
                )
            }
            false
        }
    }
}
