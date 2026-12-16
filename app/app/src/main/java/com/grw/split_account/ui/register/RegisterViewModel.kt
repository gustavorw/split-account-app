package com.grw.split_account.ui.register

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.grw.split_account.data.local.database.AppDatabase
import com.grw.split_account.data.local.entity.PersonEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) : AndroidViewModel(application) {
    private val personDao = AppDatabase.getDatabase(application).personDao()

    val persons: Flow<List<PersonEntity>> = personDao.getAllPersons()

    fun addPerson(name: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return

        viewModelScope.launch {
            personDao.insertPerson(PersonEntity(name = trimmedName))
        }
    }

    fun updatePerson(person: PersonEntity, name: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return

        viewModelScope.launch {
            personDao.updatePerson(person.copy(name = trimmedName))
        }
    }

    fun deletePerson(person: PersonEntity) {
        viewModelScope.launch {
            personDao.deletePerson(person)
        }
    }
}
