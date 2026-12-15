package com.grw.split_account.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.grw.split_account.data.local.entity.ExpenseEntity
import com.grw.split_account.data.local.entity.ExpenseParticipantEntity
import com.grw.split_account.data.local.relation.ExpenseWithParticipants
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Update
    suspend fun updateExpense(expense: ExpenseEntity): Int

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity): Int

    @Query("SELECT * FROM expense WHERE id = :id")
    fun getExpenseById(id: Long): Flow<ExpenseEntity?>

    @Query("SELECT * FROM expense WHERE split_id = :splitId ORDER BY created_at DESC")
    fun getExpensesForSplit(splitId: Long): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipant(crossRef: ExpenseParticipantEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipants(crossRefs: List<ExpenseParticipantEntity>): List<Long>

    @Delete
    suspend fun deleteParticipant(crossRef: ExpenseParticipantEntity): Int

    @Query("DELETE FROM expense_participant WHERE expense_id = :expenseId")
    suspend fun removeAllParticipantsFromExpense(expenseId: Long): Int

    @Transaction
    @Query("SELECT * FROM expense WHERE id = :expenseId")
    fun getExpenseWithParticipants(expenseId: Long): Flow<ExpenseWithParticipants?>

    @Transaction
    @Query("SELECT * FROM expense WHERE split_id = :splitId ORDER BY created_at DESC")
    fun getExpensesWithParticipantsForSplit(splitId: Long): Flow<List<ExpenseWithParticipants>>
}
