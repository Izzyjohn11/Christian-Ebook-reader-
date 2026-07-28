package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val passwordHash: String,
    val displayName: String,
    val bio: String,
    val avatarStyle: String,
    val isEmailVerified: Boolean,
    val verificationCode: String?,
    val memberSinceTimestamp: Long,
    val isLoggedIn: Boolean
)
