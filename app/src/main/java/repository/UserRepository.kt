package com.example.conferenceregistrationsystem.repository

import androidx.lifecycle.LiveData
import com.example.conferenceregistrationsystem.data.User
import com.example.conferenceregistrationsystem.data.UserDao

class UserRepository(private val userDao: UserDao) {

    suspend fun insertUser(user: User) = userDao.insertUser(user)

    suspend fun getUserById(id: Int): User? = userDao.getUserById(id)

    fun observeAllUsers(): LiveData<List<User>> = userDao.observeAllUsers()

    suspend fun deleteUser(user: User) = userDao.deleteUser(user)

    suspend fun deleteAllUsers() = userDao.deleteAllUsers()
}
