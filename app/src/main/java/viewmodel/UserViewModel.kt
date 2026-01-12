package com.example.conferenceregistrationsystem.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.conferenceregistrationsystem.data.User
import com.example.conferenceregistrationsystem.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserViewModel(private val repository: UserRepository) : ViewModel() {

    private val _searchResult = MutableLiveData<User?>()
    val searchResult: LiveData<User?> = _searchResult

    private val _insertStatus = MutableLiveData<Boolean>()
    val insertStatus: LiveData<Boolean> = _insertStatus

    val allUsers: LiveData<List<User>> = repository.observeAllUsers()

    fun insertUser(user: User) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.insertUser(user)
                }
                _insertStatus.value = true
            } catch (e: Exception) {
                _insertStatus.value = false
            }
        }
    }

    fun getUserById(id: Int) {
        viewModelScope.launch {
            val user = withContext(Dispatchers.IO) {
                repository.getUserById(id)
            }
            _searchResult.value = user
        }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteUser(user)
            }
        }
    }

    fun deleteAllUsers() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteAllUsers()
            }
        }
    }
}

class UserViewModelFactory(private val repository: UserRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
