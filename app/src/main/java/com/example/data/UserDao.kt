package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Query("UPDATE users SET paymentStatus = :status WHERE id = :userId")
    suspend fun updateUserStatus(userId: Int, status: String)

    @Query("UPDATE users SET paymentStatus = :status WHERE email = :email")
    suspend fun updateUserStatusByEmail(email: String, status: String)

    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()
}
