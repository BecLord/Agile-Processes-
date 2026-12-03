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
        "07123456789" to User(phoneNumber = "07123456789", email = "test@scamshield.com", passwordHash = "password123")
    )

    var currentUser by mutableStateOf<User?>(null)
        private set

    // Settings state for User Stories #4 and #6
    var autoBlockingEnabled by mutableStateOf(true)
    var pushNotificationsOnly by mutableStateOf(false)

    suspend fun registerUser(context: Context, phoneNumber: String, email: String, password: String): String? {
        val trimmedPhone = phoneNumber.trim()
        val trimmedEmail = email.trim()

        if (trimmedPhone.isBlank()) return "Phone number cannot be empty"
        if (trimmedEmail.isBlank()) return "Email cannot be empty"
        if (!trimmedEmail.contains("@")) return "Invalid email address"
        if (password.isBlank()) return "Password cannot be empty"
        if (password.length < 4) return "Password must be at least 4 characters long"

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val existingUser = db.userDao().getUserByIdentifier(trimmedPhone) 
                    ?: db.userDao().getUserByIdentifier(trimmedEmail)
                    ?: inMemoryUsers.values.find { it.phoneNumber == trimmedPhone || it.email == trimmedEmail }

                if (existingUser != null) {
                    return@withContext "User with this phone number or email is already registered"
                }

                val newUser = User(
                    phoneNumber = trimmedPhone,
                    email = trimmedEmail,
                    passwordHash = password
                )
                db.userDao().insertUser(newUser)
                inMemoryUsers[trimmedPhone] = newUser

                // Sync to Firebase Firestore so admin website displays it with email
                try {
                    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val userMap = mapOf(
                        "phoneNumber" to trimmedPhone,
                        "name" to "Mobile User",
                        "email" to trimmedEmail,
                        "status" to "Active"
                    )
                    firestore.collection("users").document(trimmedPhone).set(userMap)
                } catch (ignored: Exception) {
                }

                null // Success
            } catch (e: Exception) {
                // In-memory fallback
                val existingInMemory = inMemoryUsers.values.find { it.phoneNumber == trimmedPhone || it.email == trimmedEmail }
                if (existingInMemory != null) {
                    "User with this phone number or email is already registered"
                } else {
                    val newUser = User(phoneNumber = trimmedPhone, email = trimmedEmail, passwordHash = password)
                    inMemoryUsers[trimmedPhone] = newUser

                    try {
                        val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        val userMap = mapOf(
                            "phoneNumber" to trimmedPhone,
                            "name" to "Mobile User",
                            "email" to trimmedEmail,
                            "status" to "Active"
                        )
                        firestore.collection("users").document(trimmedPhone).set(userMap)
                    } catch (ignored: Exception) {
                    }

                    null // Success
                }
            }
        }
    }

    suspend fun loginUser(context: Context, identifier: String, password: String): Boolean {
        val trimmedIdentifier = identifier.trim()
        if (trimmedIdentifier.isBlank() || password.isBlank()) return false

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val user = db.userDao().getUserByIdentifier(trimmedIdentifier) 
                    ?: inMemoryUsers.values.find { it.phoneNumber == trimmedIdentifier || it.email == trimmedIdentifier }

                if (user != null && user.passwordHash == password) {
                    withContext(Dispatchers.Main) {
                        currentUser = user
                    }
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                val user = inMemoryUsers.values.find { it.phoneNumber == trimmedIdentifier || it.email == trimmedIdentifier }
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

    suspend fun verifyPasswordResetCredentials(context: Context, identifier: String): Boolean {
        val trimmedIdentifier = identifier.trim()
        if (trimmedIdentifier.isBlank()) return false

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val user = db.userDao().getUserByIdentifier(trimmedIdentifier) 
                    ?: inMemoryUsers.values.find { it.phoneNumber == trimmedIdentifier || it.email == trimmedIdentifier }
                user != null
            } catch (e: Exception) {
                val user = inMemoryUsers.values.find { it.phoneNumber == trimmedIdentifier || it.email == trimmedIdentifier }
                user != null
            }
        }
    }

    suspend fun resetPassword(context: Context, identifier: String, newPassword: String): Boolean {
        val trimmedIdentifier = identifier.trim()
        if (trimmedIdentifier.isBlank() || newPassword.isBlank()) return false

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                db.userDao().updatePassword(trimmedIdentifier, newPassword)
                val existing = inMemoryUsers.values.find { it.phoneNumber == trimmedIdentifier || it.email == trimmedIdentifier }
                if (existing != null) {
                    inMemoryUsers[existing.phoneNumber] = existing.copy(passwordHash = newPassword)
                }
                true
            } catch (e: Exception) {
                val existing = inMemoryUsers.values.find { it.phoneNumber == trimmedIdentifier || it.email == trimmedIdentifier }
                if (existing != null) {
                    inMemoryUsers[existing.phoneNumber] = existing.copy(passwordHash = newPassword)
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
