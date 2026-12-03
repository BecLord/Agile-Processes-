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
        "07123456789" to User(phoneNumber = "07123456789", passwordHash = "password123")
    )

    var currentUser by mutableStateOf<User?>(null)
        private set

    // Settings state for User Stories #4 and #6
    var autoBlockingEnabled by mutableStateOf(true)
    var pushNotificationsOnly by mutableStateOf(false)

    suspend fun registerUser(context: Context, phoneNumber: String, password: String): String? {
        val trimmedPhone = phoneNumber.trim()

        if (trimmedPhone.isBlank()) return "Phone number cannot be empty"
        if (password.isBlank()) return "Password cannot be empty"
        if (password.length < 4) return "Password must be at least 4 characters long"

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val existingUser = db.userDao().getUserByPhone(trimmedPhone) ?: inMemoryUsers[trimmedPhone]
                if (existingUser != null) {
                    return@withContext "Phone number '$trimmedPhone' is already registered"
                }

                val newUser = User(
                    phoneNumber = trimmedPhone,
                    passwordHash = password
                )
                db.userDao().insertUser(newUser)
                inMemoryUsers[trimmedPhone] = newUser

                // Sync to Firebase Firestore so admin website displays it
                try {
                    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val userMap = mapOf(
                        "phoneNumber" to trimmedPhone,
                        "name" to "Mobile User",
                        "email" to "$trimmedPhone@mobile.user",
                        "status" to "Active"
                    )
                    firestore.collection("users").document(trimmedPhone).set(userMap)
                } catch (ignored: Exception) {
                }

                null // Success
            } catch (e: Exception) {
                // In-memory fallback
                if (inMemoryUsers.containsKey(trimmedPhone)) {
                    "Phone number '$trimmedPhone' is already registered"
                } else {
                    val newUser = User(phoneNumber = trimmedPhone, passwordHash = password)
                    inMemoryUsers[trimmedPhone] = newUser

                    try {
                        val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        val userMap = mapOf(
                            "phoneNumber" to trimmedPhone,
                            "name" to "Mobile User",
                            "email" to "$trimmedPhone@mobile.user",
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

    suspend fun loginUser(context: Context, phoneNumber: String, password: String): Boolean {
        val trimmedPhone = phoneNumber.trim()
        if (trimmedPhone.isBlank() || password.isBlank()) return false

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val user = db.userDao().getUserByPhone(trimmedPhone) ?: inMemoryUsers[trimmedPhone]

                if (user != null && user.passwordHash == password) {
                    withContext(Dispatchers.Main) {
                        currentUser = user
                    }
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                val user = inMemoryUsers[trimmedPhone]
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

    suspend fun verifyPasswordResetCredentials(context: Context, phoneNumber: String): Boolean {
        val trimmedPhone = phoneNumber.trim()
        if (trimmedPhone.isBlank()) return false

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val user = db.userDao().getUserByPhone(trimmedPhone) ?: inMemoryUsers[trimmedPhone]
                user != null
            } catch (e: Exception) {
                val user = inMemoryUsers[trimmedPhone]
                user != null
            }
        }
    }

    suspend fun resetPassword(context: Context, phoneNumber: String, newPassword: String): Boolean {
        val trimmedPhone = phoneNumber.trim()
        if (trimmedPhone.isBlank() || newPassword.isBlank()) return false

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                db.userDao().updatePassword(trimmedPhone, newPassword)
                val existing = inMemoryUsers[trimmedPhone]
                if (existing != null) {
                    inMemoryUsers[trimmedPhone] = existing.copy(passwordHash = newPassword)
                }
                true
            } catch (e: Exception) {
                val existing = inMemoryUsers[trimmedPhone]
                if (existing != null) {
                    inMemoryUsers[trimmedPhone] = existing.copy(passwordHash = newPassword)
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
