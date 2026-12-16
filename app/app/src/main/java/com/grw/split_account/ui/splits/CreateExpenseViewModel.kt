package com.grw.split_account.ui.splits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.grw.split_account.data.local.database.AppDatabase
import com.grw.split_account.data.local.entity.ExpenseEntity
import com.grw.split_account.data.local.entity.ExpenseParticipantEntity
import com.grw.split_account.data.local.entity.PersonEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CreateExpenseViewModel(
    application: Application,
    private val splitId: Long,
    private val expenseId: Long? = null,
) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val splitDao = db.splitDao()
    private val expenseDao = db.expenseDao()

    private val _participants = MutableStateFlow<List<PersonEntity>>(emptyList())
    val participants: StateFlow<List<PersonEntity>> = _participants.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _amountText = MutableStateFlow("")
    val amountText: StateFlow<String> = _amountText.asStateFlow()

    private val _sharedWithAll = MutableStateFlow(true)
    val sharedWithAll: StateFlow<Boolean> = _sharedWithAll.asStateFlow()

    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedIds: StateFlow<Set<Long>> = _selectedIds.asStateFlow()

    private val _isEditing = MutableStateFlow(false)
    val isEditing: StateFlow<Boolean> = _isEditing.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    init {
        viewModelScope.launch {
            splitDao.getSplitWithDetails(splitId).collect { detail ->
                if (detail != null) {
                    _participants.update { detail.participants }
                }
            }
        }

        if (expenseId != null && expenseId > 0L) {
            _isEditing.value = true
            viewModelScope.launch {
                expenseDao.getExpenseWithParticipants(expenseId).collect { expWithPart ->
                    if (expWithPart != null) {
                        _description.value = expWithPart.expense.name
                        _amountText.value = centsToInput(expWithPart.expense.amountInCents)
                        _sharedWithAll.value = expWithPart.expense.shareWithAll
                        _selectedIds.value = expWithPart.participants.map { it.id }.toSet()
                    }
                }
            }
        }
    }

    fun updateDescription(text: String) {
        _description.value = text
    }

    fun updateAmountText(text: String) {
        _amountText.value = filterMoneyInput(text)
    }

    fun updateSharedWithAll(shared: Boolean) {
        _sharedWithAll.value = shared
        if (shared) {
            _selectedIds.value = emptySet()
        }
    }

    fun toggleParticipant(personId: Long) {
        _selectedIds.update { current ->
            val next = if (personId in current) current - personId else current + personId
            val allPersonIds = _participants.value.map { it.id }.toSet()
            if (allPersonIds.isNotEmpty() && next == allPersonIds) {
                _sharedWithAll.value = true
                emptySet()
            } else {
                next
            }
        }
    }

    fun saveExpense(onSuccess: () -> Unit) {
        if (_isSubmitting.value) return
        val trimmed = _description.value.trim()
        val amountCents = parseAmountCents(_amountText.value)
        if (trimmed.isEmpty() || amountCents <= 0L) return

        val shared = _sharedWithAll.value
        val participantIds = if (shared) emptySet() else _selectedIds.value

        _isSubmitting.value = true
        viewModelScope.launch {
            try {
                if (expenseId != null && expenseId > 0L) {
                    expenseDao.updateExpense(
                        ExpenseEntity(
                            id = expenseId,
                            splitId = splitId,
                            name = trimmed,
                            amountInCents = amountCents,
                            shareWithAll = shared
                        )
                    )
                    expenseDao.removeAllParticipantsFromExpense(expenseId)
                    if (!shared && participantIds.isNotEmpty()) {
                        val crossRefs = participantIds.map { personId ->
                            ExpenseParticipantEntity(expenseId = expenseId, personId = personId)
                        }
                        expenseDao.insertParticipants(crossRefs)
                    }
                } else {
                    val newExpenseId = expenseDao.insertExpense(
                        ExpenseEntity(
                            splitId = splitId,
                            name = trimmed,
                            amountInCents = amountCents,
                            shareWithAll = shared
                        )
                    )
                    if (!shared && participantIds.isNotEmpty()) {
                        val crossRefs = participantIds.map { personId ->
                            ExpenseParticipantEntity(expenseId = newExpenseId, personId = personId)
                        }
                        expenseDao.insertParticipants(crossRefs)
                    }
                }
                onSuccess()
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    companion object {
        fun provideFactory(
            application: Application,
            splitId: Long,
            expenseId: Long?
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CreateExpenseViewModel(application, splitId, expenseId) as T
                }
            }
    }
}

private fun filterMoneyInput(input: String): String {
    val clean = input.filter { it.isDigit() || it == ',' || it == '.' }
        .replace('.', ',')
    val parts = clean.split(',')
    return when {
        parts.size <= 1 -> clean
        else -> "${parts[0]},${parts[1].take(2)}"
    }
}

private fun parseAmountCents(text: String): Long {
    val normalized = text.trim().replace(".", "").replace(",", ".")
    val value = normalized.toBigDecimalOrNull() ?: return 0L
    return value.movePointRight(2).toLong().coerceAtLeast(0L)
}

private fun centsToInput(centavos: Long): String {
    val reais = centavos / 100
    val resto = centavos % 100
    return "$reais,${resto.toString().padStart(2, '0')}"
}
