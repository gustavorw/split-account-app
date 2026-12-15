package com.grw.split_account.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.grw.split_account.data.local.entity.PersonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerson(person: PersonEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersons(persons: List<PersonEntity>): List<Long>

    @Update
    suspend fun updatePerson(person: PersonEntity): Int

    @Delete
    suspend fun deletePerson(person: PersonEntity): Int

    @Query("SELECT * FROM person WHERE id = :id")
    fun getPersonById(id: Long): Flow<PersonEntity?>

    @Query("SELECT * FROM person ORDER BY name ASC")
    fun getAllPersons(): Flow<List<PersonEntity>>
}
