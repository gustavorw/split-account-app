package com.grw.split_account.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.grw.split_account.data.local.database.AppDatabase
import com.grw.split_account.data.local.entity.ExpenseEntity
import com.grw.split_account.data.local.entity.PersonEntity
import com.grw.split_account.data.local.entity.SplitEntity
import com.grw.split_account.data.local.entity.SplitParticipantEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SplitDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var splitDao: SplitDao
    private lateinit var personDao: PersonDao
    private lateinit var expenseDao: ExpenseDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        splitDao = db.splitDao()
        personDao = db.personDao()
        expenseDao = db.expenseDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndGetSplitById() = runTest {
        val splitId = splitDao.insertSplit(SplitEntity(name = "Weekend Trip"))

        val split = splitDao.getSplitById(splitId).first()
        assertNotNull(split)
        assertEquals("Weekend Trip", split?.name)
    }

    @Test
    fun getSplitWithParticipants() = runTest {
        val splitId = splitDao.insertSplit(SplitEntity(name = "Dinner"))
        val p1Id = personDao.insertPerson(PersonEntity(name = "Alice"))
        val p2Id = personDao.insertPerson(PersonEntity(name = "Bob"))

        splitDao.insertParticipant(SplitParticipantEntity(splitId, p1Id))
        splitDao.insertParticipant(SplitParticipantEntity(splitId, p2Id))

        val splitWithParticipants = splitDao.getSplitWithParticipants(splitId).first()
        assertNotNull(splitWithParticipants)
        assertEquals("Dinner", splitWithParticipants?.split?.name)
        assertEquals(2, splitWithParticipants?.participants?.size)
    }

    @Test
    fun getSplitWithExpenses() = runTest {
        val splitId = splitDao.insertSplit(SplitEntity(name = "Vacation"))
        expenseDao.insertExpense(ExpenseEntity(splitId = splitId, name = "Hotel", amountInCents = 15000))
        expenseDao.insertExpense(ExpenseEntity(splitId = splitId, name = "Flight", amountInCents = 30000))

        val splitWithExpenses = splitDao.getSplitWithExpenses(splitId).first()
        assertNotNull(splitWithExpenses)
        assertEquals(2, splitWithExpenses?.expenses?.size)
    }

    @Test
    fun deleteSplitCascadesToParticipantsAndExpenses() = runTest {
        val splitId = splitDao.insertSplit(SplitEntity(name = "Party"))
        val personId = personDao.insertPerson(PersonEntity(name = "Eve"))
        splitDao.insertParticipant(SplitParticipantEntity(splitId, personId))
        val expenseId = expenseDao.insertExpense(ExpenseEntity(splitId = splitId, name = "Drinks", amountInCents = 5000))

        val split = splitDao.getSplitById(splitId).first()!!
        splitDao.deleteSplit(split)

        assertNull(splitDao.getSplitById(splitId).first())
        assertNull(expenseDao.getExpenseById(expenseId).first())
    }
}
