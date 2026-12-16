package com.grw.split_account.ui.splits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.grw.split_account.data.local.database.AppDatabase
import com.grw.split_account.data.local.entity.PersonEntity
import com.grw.split_account.data.local.entity.SplitEntity
import com.grw.split_account.data.local.entity.SplitParticipantEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateSplitUiState(
    val splitName: String = "",
    val availablePersons: List<PersonEntity> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
) {
    val canCreate: Boolean
        get() = splitName.isNotBlank() && selectedIds.isNotEmpty()
}

sealed interface CreateSplitEvent {
    data class NameChanged(val name: String) : CreateSplitEvent
    data class ToggleParticipant(val personId: Long) : CreateSplitEvent
    data object CreateClick : CreateSplitEvent
}

class CreateSplitViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val splitDao = db.splitDao()
    private val personDao = db.personDao()

    private val _uiState = MutableStateFlow(CreateSplitUiState())
    val uiState: StateFlow<CreateSplitUiState> = _uiState.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    init {
        viewModelScope.launch {
            personDao.getAllPersons().collect { persons ->
                _uiState.update { it.copy(availablePersons = persons) }
            }
        }
    }

    fun onEvent(event: CreateSplitEvent, onSuccess: () -> Unit) {
        when (event) {
            is CreateSplitEvent.NameChanged -> {
                _uiState.update { it.copy(splitName = event.name) }
            }
            is CreateSplitEvent.ToggleParticipant -> {
                _uiState.update { current ->
                    val newSelected = if (event.personId in current.selectedIds) {
                        current.selectedIds - event.personId
                    } else {
                        current.selectedIds + event.personId
                    }
                    current.copy(selectedIds = newSelected)
                }
            }
            CreateSplitEvent.CreateClick -> {
                val state = _uiState.value
                if (!state.canCreate || _isSubmitting.value) return
                _isSubmitting.value = true
                viewModelScope.launch {
                    try {
                        val splitId = splitDao.insertSplit(SplitEntity(name = state.splitName.trim()))
                        val participants = state.selectedIds.map { personId ->
                            SplitParticipantEntity(splitId = splitId, personId = personId)
                        }
                        splitDao.insertParticipants(participants)
                        onSuccess()
                    } finally {
                        _isSubmitting.value = false
                    }
                }
            }
        }
    }
}
