package com.grw.split_account.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.grw.split_account.data.local.entity.SplitEntity
import com.grw.split_account.data.local.entity.SplitParticipantEntity
import com.grw.split_account.data.local.relation.SplitWithDetails
import com.grw.split_account.data.local.relation.SplitWithExpenses
import com.grw.split_account.data.local.relation.SplitWithParticipants
import kotlinx.coroutines.flow.Flow

@Dao
interface SplitDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplit(split: SplitEntity): Long

    @Update
    suspend fun updateSplit(split: SplitEntity): Int

    @Delete
    suspend fun deleteSplit(split: SplitEntity): Int

    @Query("SELECT * FROM split WHERE id = :id")
    fun getSplitById(id: Long): Flow<SplitEntity?>

    @Query("SELECT * FROM split ORDER BY created_at DESC")
    fun getAllSplits(): Flow<List<SplitEntity>>

    @Transaction
    @Query("SELECT * FROM split ORDER BY created_at DESC")
    fun getAllSplitsWithDetails(): Flow<List<SplitWithDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipant(crossRef: SplitParticipantEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipants(crossRefs: List<SplitParticipantEntity>): List<Long>

    @Delete
    suspend fun deleteParticipant(crossRef: SplitParticipantEntity): Int

    @Query("DELETE FROM split_participant WHERE split_id = :splitId")
    suspend fun removeAllParticipantsFromSplit(splitId: Long): Int

    @Transaction
    @Query("SELECT * FROM split WHERE id = :splitId")
    fun getSplitWithParticipants(splitId: Long): Flow<SplitWithParticipants?>

    @Transaction
    @Query("SELECT * FROM split WHERE id = :splitId")
    fun getSplitWithExpenses(splitId: Long): Flow<SplitWithExpenses?>
}
