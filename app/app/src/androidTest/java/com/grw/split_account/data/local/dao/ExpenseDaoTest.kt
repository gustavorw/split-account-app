package com.grw.split_account.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.grw.split_account.data.local.database.AppDatabase
import com.grw.split_account.data.local.entity.ExpenseEntity
import com.grw.split_account.data.local.entity.ExpenseParticipantEntity
import com.grw.split_account.data.local.entity.PersonEntity
import com.grw.split_account.data.local.entity.SplitEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpenseDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var expenseDao: ExpenseDao
    private lateinit var splitDao: SplitDao
    private lateinit var personDao: PersonDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        expenseDao = db.expenseDao()
        splitDao = db.splitDao()
        personDao = db.personDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndGetExpenseById() = runTest {
        val splitId = splitDao.insertSplit(SplitEntity(name = "Lunch"))
        val expenseId = expenseDao.insertExpense(
            ExpenseEntity(splitId = splitId, name = "Pizza", amountInCents = 4500)
        )

        val expense = expenseDao.getExpenseById(expenseId).first()
        assertNotNull(expense)
        assertEquals("Pizza", expense?.name)
        assertEquals(4500L, expense?.amountInCents)
    }

    @Test
    fun getExpensesForSplit() = runTest {
        val s1 = splitDao.insertSplit(SplitEntity(name = "Split 1"))
        val s2 = splitDao.insertSplit(SplitEntity(name = "Split 2"))

        expenseDao.insertExpense(ExpenseEntity(splitId = s1, name = "Item 1", amountInCents = 1000))
        expenseDao.insertExpense(ExpenseEntity(splitId = s1, name = "Item 2", amountInCents = 2000))
        expenseDao.insertExpense(ExpenseEntity(splitId = s2, name = "Item 3", amountInCents = 3000))

        val s1Expenses = expenseDao.getExpensesForSplit(s1).first()
        assertEquals(2, s1Expenses.size)

        val s2Expenses = expenseDao.getExpensesForSplit(s2).first()
        assertEquals(1, s2Expenses.size)
    }

    @Test
    fun getExpenseWithParticipants() = runTest {
        val splitId = splitDao.insertSplit(SplitEntity(name = "Bar"))
        val p1 = personDao.insertPerson(PersonEntity(name = "John"))
        val p2 = personDao.insertPerson(PersonEntity(name = "Jane"))

        val expenseId = expenseDao.insertExpense(
            ExpenseEntity(splitId = splitId, name = "Cocktails", amountInCents = 8000, shareWithAll = false)
        )

        expenseDao.insertParticipant(ExpenseParticipantEntity(expenseId, p1))
        expenseDao.insertParticipant(ExpenseParticipantEntity(expenseId, p2))

        val expenseWithParticipants = expenseDao.getExpenseWithParticipants(expenseId).first()
        assertNotNull(expenseWithParticipants)
        assertEquals("Cocktails", expenseWithParticipants?.expense?.name)
        assertEquals(2, expenseWithParticipants?.participants?.size)
        assertTrue(expenseWithParticipants?.participants?.any { it.name == "John" } == true)
        assertTrue(expenseWithParticipants?.participants?.any { it.name == "Jane" } == true)
    }
}
