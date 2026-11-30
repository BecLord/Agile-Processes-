package com.example.scamshield.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object UserManager {
    // In-memory fallback cache so state works seamlessly immediately
    private val inMemoryUsers = mutableMapOf<String, User>(
        "demo" to User(username = "demo", phoneNumber = "07123456789", passwordHash = "password123")
    )

    var currentUser by mutableStateOf<User?>(null)
        private set

    // Settings state for User Stories #4 and #6
    var autoBlockingEnabled by mutableStateOf(true)
    var pushNotificationsOnly by mutableStateOf(false)

    suspend fun registerUser(context: Context, username: String, phoneNumber: String, password: String): String? {
        val trimmedUsername = username.trim()
        val trimmedPhone = phoneNumber.trim()

        if (trimmedUsername.isBlank()) return "Username cannot be empty"
        if (trimmedPhone.isBlank()) return "Phone number cannot be empty"
        if (password.isBlank()) return "Password cannot be empty"
        if (password.length < 4) return "Password must be at least 4 characters long"

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val existingUser = db.userDao().getUserByUsername(trimmedUsername) ?: inMemoryUsers[trimmedUsername]
                if (existingUser != null) {
                    return@withContext "Username '$trimmedUsername' is already taken"
                }

                val newUser = User(
                    username = trimmedUsername,
                    phoneNumber = trimmedPhone,
                    passwordHash = password
                )
                db.userDao().insertUser(newUser)
                inMemoryUsers[trimmedUsername] = newUser
                null // Success
            } catch (e: Exception) {
                // In-memory fallback
                if (inMemoryUsers.containsKey(trimmedUsername)) {
                    "Username '$trimmedUsername' is already taken"
                } else {
                    val newUser = User(username = trimmedUsername, phoneNumber = trimmedPhone, passwordHash = password)
                    inMemoryUsers[trimmedUsername] = newUser
                    null // Success
                }
            }
        }
    }

    suspend fun loginUser(context: Context, usernameOrPhone: String, password: String): Boolean {
        val trimmedInput = usernameOrPhone.trim()
        if (trimmedInput.isBlank() || password.isBlank()) return false

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                var user = db.userDao().getUserByUsername(trimmedInput)
                if (user == null) {
                    user = inMemoryUsers[trimmedInput] ?: inMemoryUsers.values.find { it.phoneNumber == trimmedInput }
                }

                if (user != null && user.passwordHash == password) {
                    withContext(Dispatchers.Main) {
                        currentUser = user
                    }
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                val user = inMemoryUsers[trimmedInput] ?: inMemoryUsers.values.find { it.phoneNumber == trimmedInput }
                if (user != null && user.passwordHash == password) {
                    withContext(Dispatchers.Main) {
                        currentUser = user
                    }
                    true
                } else {
                    false
                }
            }
        }
    }

    suspend fun verifyPasswordResetCredentials(context: Context, username: String, phoneNumber: String): Boolean {
        val trimmedUsername = username.trim()
        val trimmedPhone = phoneNumber.trim()

        if (trimmedUsername.isBlank() || trimmedPhone.isBlank()) return false

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val user = db.userDao().getUserByUsernameAndPhone(trimmedUsername, trimmedPhone)
                    ?: inMemoryUsers[trimmedUsername]?.takeIf { it.phoneNumber == trimmedPhone }
                user != null
            } catch (e: Exception) {
                val user = inMemoryUsers[trimmedUsername]
                user != null && user.phoneNumber == trimmedPhone
            }
        }
    }

    suspend fun resetPassword(context: Context, username: String, newPassword: String): Boolean {
        val trimmedUsername = username.trim()
        if (trimmedUsername.isBlank() || newPassword.isBlank()) return false

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                db.userDao().updatePassword(trimmedUsername, newPassword)
                val existing = inMemoryUsers[trimmedUsername]
                if (existing != null) {
                    inMemoryUsers[trimmedUsername] = existing.copy(passwordHash = newPassword)
                }
                true
            } catch (e: Exception) {
                val existing = inMemoryUsers[trimmedUsername]
                if (existing != null) {
                    inMemoryUsers[trimmedUsername] = existing.copy(passwordHash = newPassword)
                    true
                } else {
                    false
                }
            }
        }
    }

    fun logout() {
        currentUser = null
    }
}
