package com.grw.split_account.ui.register

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.grw.split_account.data.local.database.AppDatabase
import com.grw.split_account.data.local.entity.PersonEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) : AndroidViewModel(application) {
    private val personDao = AppDatabase.getDatabase(application).personDao()

    val persons: Flow<List<PersonEntity>> = personDao.getAllPersons()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    fun addPerson(name: String, onComplete: () -> Unit = {}) {
        if (_isSubmitting.value) return
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return

        _isSubmitting.value = true
        viewModelScope.launch {
            try {
                personDao.insertPerson(PersonEntity(name = trimmedName))
                onComplete()
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun updatePerson(person: PersonEntity, name: String, onComplete: () -> Unit = {}) {
        if (_isSubmitting.value) return
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return

        _isSubmitting.value = true
        viewModelScope.launch {
            try {
                personDao.updatePerson(person.copy(name = trimmedName))
                onComplete()
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun deletePerson(person: PersonEntity) {
        viewModelScope.launch {
            personDao.deletePerson(person)
        }
    }
}
