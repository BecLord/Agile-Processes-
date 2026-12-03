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

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE phoneNumber = :identifier OR email = :identifier LIMIT 1")
    suspend fun getUserByIdentifier(identifier: String): User?

    @Query("UPDATE users SET passwordHash = :newPasswordHash WHERE phoneNumber = :identifier OR email = :identifier")
    suspend fun updatePassword(identifier: String, newPasswordHash: String)

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>
}
