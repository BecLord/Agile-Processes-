package com.example.scamshield.data

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object UserManager {

    private val inMemoryUsers = mutableMapOf<String, User>(
        "07123456789" to User(
            phoneNumber = "07123456789",
            email = "test@scamshield.com",
            passwordHash = "password123"
        )
    )

    var currentUser by mutableStateOf<User?>(null)
        private set

    var autoBlockingEnabled by mutableStateOf(true)
    var pushNotificationsOnly by mutableStateOf(false)

    // register a new user
    suspend fun registerUser(
        context: Context,
        phoneNumber: String,
        email: String,
        password: String
    ): String? {

        val trimmedPhone = phoneNumber.trim()
        val trimmedEmail = email.trim()

        if (trimmedPhone.isBlank()) return "Phone number cannot be empty"
        if (trimmedEmail.isBlank()) return "Email cannot be empty"
        if (!trimmedEmail.contains("@")) return "Invalid email address"
        if (password.length < 6) {
            return "Password must be at least 6 characters long"
        }

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)

                // check if user already exists locally
                val existingUser =
                    db.userDao().getUserByIdentifier(trimmedPhone)
                        ?: db.userDao().getUserByIdentifier(trimmedEmail)
                        ?: inMemoryUsers.values.find {
                            it.phoneNumber == trimmedPhone ||
                                    it.email == trimmedEmail
                        }

                if (existingUser != null) {
                    return@withContext "User is already registered"
                }

                // create account using Firebase Authentication
                val authResult = FirebaseAuth.getInstance()
                    .createUserWithEmailAndPassword(
                        trimmedEmail,
                        password
                    )
                    .await()

                val userId = authResult.user?.uid
                    ?: throw Exception("Firebase user ID not found")

                // prepare user details for Firestore
                val userMap = hashMapOf(
                    "phoneNumber" to trimmedPhone,
                    "name" to "Mobile User",
                    "email" to trimmedEmail,
                    "status" to "Active"
                )

                // save user details to Firestore using Firebase UID
                FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(userId)
                    .set(userMap)
                    .await()

                // save user locally using Room
                val newUser = User(
                    phoneNumber = trimmedPhone,
                    email = trimmedEmail,
                    passwordHash = password
                )

                db.userDao().insertUser(newUser)
                inMemoryUsers[trimmedPhone] = newUser

                null

            } catch (e: Exception) {
                Log.e("USER_REGISTRATION", "Registration failed", e)

                "Registration failed: ${e.message}"
            }
        }
    }

    // login user
    suspend fun loginUser(
        context: Context,
        identifier: String,
        password: String
    ): Boolean {

        val trimmedIdentifier = identifier.trim()

        if (trimmedIdentifier.isBlank() || password.isBlank()) {
            return false
        }

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)

                val user = db.userDao()
                    .getUserByIdentifier(trimmedIdentifier)
                    ?: inMemoryUsers.values.find {
                        it.phoneNumber == trimmedIdentifier ||
                                it.email == trimmedIdentifier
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
                Log.e("USER_LOGIN", "Login failed", e)
                false
            }
        }
    }

    // verify password reset details
    suspend fun verifyPasswordResetCredentials(
        context: Context,
        identifier: String
    ): Boolean {

        val trimmedIdentifier = identifier.trim()

        if (trimmedIdentifier.isBlank()) return false

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)

                val user = db.userDao()
                    .getUserByIdentifier(trimmedIdentifier)
                    ?: inMemoryUsers.values.find {
                        it.phoneNumber == trimmedIdentifier ||
                                it.email == trimmedIdentifier
                    }

                user != null

            } catch (e: Exception) {
                false
            }
        }
    }

    // reset password locally
    suspend fun resetPassword(
        context: Context,
        identifier: String,
        newPassword: String
    ): Boolean {

        val trimmedIdentifier = identifier.trim()

        if (trimmedIdentifier.isBlank() || newPassword.isBlank()) {
            return false
        }

        return withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)

                db.userDao().updatePassword(
                    trimmedIdentifier,
                    newPassword
                )

                val existing = inMemoryUsers.values.find {
                    it.phoneNumber == trimmedIdentifier ||
                            it.email == trimmedIdentifier
                }

                if (existing != null) {
                    inMemoryUsers[existing.phoneNumber] =
                        existing.copy(passwordHash = newPassword)
                }

                true

            } catch (e: Exception) {
                false
            }
        }
    }

    // logout user
    fun logout() {
        currentUser = null
        FirebaseAuth.getInstance().signOut()
    }
}