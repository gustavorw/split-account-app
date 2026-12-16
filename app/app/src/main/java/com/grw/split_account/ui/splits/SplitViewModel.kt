package com.grw.split_account.ui.splits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.grw.split_account.SplitItemUi
import com.grw.split_account.data.local.database.AppDatabase
import com.grw.split_account.data.local.entity.SplitEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class SplitViewModel(application: Application) : AndroidViewModel(application) {
    private val splitDao = AppDatabase.getDatabase(application).splitDao()

    val splits: Flow<List<SplitItemUi>> = splitDao.getAllSplitsWithDetails().map { list ->
        list.map { detail ->
            SplitItemUi(
                id = detail.split.id,
                name = detail.split.name,
                participantCount = detail.participants.size,
                totalCents = detail.expenses.sumOf { it.amountInCents }
            )
        }
    }

    fun addSplit(name: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return

        viewModelScope.launch {
            splitDao.insertSplit(SplitEntity(name = trimmedName))
        }
    }
}
