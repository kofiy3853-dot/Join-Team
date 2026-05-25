package com.example.data

import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsersFlow()

    suspend fun getUserByEmail(email: String): UserEntity? = userDao.getUserByEmail(email)

    suspend fun getUserById(id: Int): UserEntity? = userDao.getUserById(id)

    suspend fun insertUser(user: UserEntity): Long = userDao.insertUser(user)

    suspend fun updateUserStatus(userId: Int, status: String) = userDao.updateUserStatus(userId, status)

    suspend fun updateUserStatusByEmail(email: String, status: String) = userDao.updateUserStatusByEmail(email, status)

    suspend fun clearAll() = userDao.deleteAllUsers()
}
