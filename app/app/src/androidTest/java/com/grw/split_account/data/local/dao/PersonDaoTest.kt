package com.grw.split_account.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.grw.split_account.data.local.database.AppDatabase
import com.grw.split_account.data.local.entity.PersonEntity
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
class PersonDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var personDao: PersonDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        personDao = db.personDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertPersonAndGetById() = runTest {
        val person = PersonEntity(name = "Alice")
        val personId = personDao.insertPerson(person)

        val retrieved = personDao.getPersonById(personId).first()
        assertNotNull(retrieved)
        assertEquals("Alice", retrieved?.name)
    }

    @Test
    fun getAllPersonsSortedByName() = runTest {
        personDao.insertPerson(PersonEntity(name = "Charlie"))
        personDao.insertPerson(PersonEntity(name = "Bob"))
        personDao.insertPerson(PersonEntity(name = "Alice"))

        val allPersons = personDao.getAllPersons().first()
        assertEquals(3, allPersons.size)
        assertEquals("Alice", allPersons[0].name)
        assertEquals("Bob", allPersons[1].name)
        assertEquals("Charlie", allPersons[2].name)
    }

    @Test
    fun updatePerson() = runTest {
        val id = personDao.insertPerson(PersonEntity(name = "Bob"))
        val original = personDao.getPersonById(id).first()!!

        val updated = original.copy(name = "Robert")
        personDao.updatePerson(updated)

        val result = personDao.getPersonById(id).first()
        assertEquals("Robert", result?.name)
    }

    @Test
    fun deletePerson() = runTest {
        val id = personDao.insertPerson(PersonEntity(name = "David"))
        val person = personDao.getPersonById(id).first()!!

        personDao.deletePerson(person)

        val result = personDao.getPersonById(id).first()
        assertNull(result)
    }
}
