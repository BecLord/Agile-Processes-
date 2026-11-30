package com.example.scamshield.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val username: String,
    val phoneNumber: String,
    val passwordHash: String
)
