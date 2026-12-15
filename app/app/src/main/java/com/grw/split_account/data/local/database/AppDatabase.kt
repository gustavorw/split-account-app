package com.grw.split_account.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.grw.split_account.data.local.dao.ExpenseDao
import com.grw.split_account.data.local.dao.PersonDao
import com.grw.split_account.data.local.dao.SplitDao
import com.grw.split_account.data.local.entity.ExpenseEntity
import com.grw.split_account.data.local.entity.ExpenseParticipantEntity
import com.grw.split_account.data.local.entity.PersonEntity
import com.grw.split_account.data.local.entity.SplitEntity
import com.grw.split_account.data.local.entity.SplitParticipantEntity

@Database(
    entities = [
        PersonEntity::class,
        SplitEntity::class,
        SplitParticipantEntity::class,
        ExpenseEntity::class,
        ExpenseParticipantEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun personDao(): PersonDao
    abstract fun splitDao(): SplitDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "split_account_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
