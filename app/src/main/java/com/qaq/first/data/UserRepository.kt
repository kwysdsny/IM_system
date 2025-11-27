package com.qaq.first.data

import android.content.Context

class UserRepository(context: Context) {
    private val userDao = UserDatabase.getDatabase(context).userDao()

    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    suspend fun getUserByUsernameAndPassword(username: String, password: String): User? {
        return userDao.getUserByUsernameAndPassword(username, password)
    }

    suspend fun getUserByUsername(username: String): User? {
        return userDao.getUserByUsername(username)
    }
}