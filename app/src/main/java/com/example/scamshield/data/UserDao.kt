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

    @Query("SELECT * FROM users WHERE phoneNumber = :phoneNumber LIMIT 1")
    suspend fun getUserByPhone(phoneNumber: String): User?

    @Query("UPDATE users SET passwordHash = :newPasswordHash WHERE phoneNumber = :phoneNumber")
    suspend fun updatePassword(phoneNumber: String, newPasswordHash: String)

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>
}
