package com.example.scamshield.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM users WHERE username = :username AND phoneNumber = :phoneNumber LIMIT 1")
    suspend fun getUserByUsernameAndPhone(username: String, phoneNumber: String): User?

    @Query("UPDATE users SET passwordHash = :newPasswordHash WHERE username = :username")
    suspend fun updatePassword(username: String, newPasswordHash: String)

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>
}
