package com.grw.split_account.ui.splits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.grw.split_account.data.local.database.AppDatabase
import com.grw.split_account.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PersonItem(
    val id: Long,
    val name: String,
)

data class ExpenseItem(
    val id: Long,
    val description: String,
    val amountCents: Long,
    val sharedWithAll: Boolean,
    val participantIds: Set<Long>,
)

data class ParticipantSummary(
    val person: PersonItem,
    val dueCents: Long,
)

data class SplitDetailsUiState(
    val splitId: Long = 0L,
    val splitName: String = "",
    val participants: List<PersonItem> = emptyList(),
    val expenses: List<ExpenseItem> = emptyList(),
) {
    val totalCents: Long
        get() = expenses.sumOf { it.amountCents }

    val participantSummary: List<ParticipantSummary>
        get() {
            if (participants.isEmpty()) return emptyList()
            return participants.map { person ->
                val dueCents = expenses.sumOf { expense ->
                    val shared = expense.sharedWithAll || person.id in expense.participantIds
                    if (shared) {
                        val count = if (expense.sharedWithAll) participants.size else expense.participantIds.size.coerceAtLeast(1)
                        expense.amountCents / count
                    } else {
                        0L
                    }
                }
                ParticipantSummary(person = person, dueCents = dueCents)
            }
        }
}

class SplitDetailsViewModel(
    application: Application,
    private val splitId: Long,
) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val splitDao = db.splitDao()
    private val expenseDao = db.expenseDao()

    val uiState: StateFlow<SplitDetailsUiState> = combine(
        splitDao.getSplitWithDetails(splitId),
        expenseDao.getExpensesWithParticipantsForSplit(splitId)
    ) { splitDetail, expenseList ->
        if (splitDetail == null) {
            SplitDetailsUiState(splitId = splitId)
        } else {
            SplitDetailsUiState(
                splitId = splitId,
                splitName = splitDetail.split.name,
                participants = splitDetail.participants.map { PersonItem(it.id, it.name) },
                expenses = expenseList.map { expWithPart ->
                    ExpenseItem(
                        id = expWithPart.expense.id,
                        description = expWithPart.expense.name,
                        amountCents = expWithPart.expense.amountInCents,
                        sharedWithAll = expWithPart.expense.shareWithAll,
                        participantIds = expWithPart.participants.map { it.id }.toSet()
                    )
                }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SplitDetailsUiState(splitId = splitId)
    )

    fun deleteSplit(onDeleted: () -> Unit) {
        viewModelScope.launch {
            splitDao.getSplitById(splitId).collect { split ->
                if (split != null) {
                    splitDao.deleteSplit(split)
                    onDeleted()
                }
            }
        }
    }

    fun deleteExpense(expense: ExpenseItem) {
        viewModelScope.launch {
            expenseDao.deleteExpense(
                ExpenseEntity(
                    id = expense.id,
                    splitId = splitId,
                    name = expense.description,
                    amountInCents = expense.amountCents,
                    shareWithAll = expense.sharedWithAll
                )
            )
        }
    }

    companion object {
        fun provideFactory(application: Application, splitId: Long): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SplitDetailsViewModel(application, splitId) as T
                }
            }
    }
}
