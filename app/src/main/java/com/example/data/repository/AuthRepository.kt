package com.example.data.repository

import android.content.Context
import com.example.data.database.AppDatabase
import com.example.data.database.entities.UserEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class AuthRepository(context: Context) {

    private val userDao = AppDatabase.getDatabase(context).userDao()

    val activeUserFlow: Flow<UserEntity?> = userDao.getActiveUserFlow()

    suspend fun initDemoUserIfNeeded() {
        userDao.deleteDemoUser()
    }

    suspend fun signUp(
        email: String,
        password: String,
        displayName: String,
        bio: String = "",
        avatarStyle: String = "GOLD"
    ): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please provide a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters long."))
        }

        val existing = userDao.getUserByEmail(cleanEmail)
        if (existing != null) {
            return Result.failure(IllegalStateException("An account with this email already exists. Please sign in."))
        }

        // Generate 6-digit verification code
        val generatedCode = (100000..999999).random().toString()

        userDao.clearActiveSessions()

        val newUser = UserEntity(
            id = "usr_" + UUID.randomUUID().toString().take(8),
            email = cleanEmail,
            passwordHash = password, // Local password validation
            displayName = displayName.ifBlank { cleanEmail.substringBefore("@") },
            bio = bio.ifBlank { "Passionate eBook reader & community member." },
            avatarStyle = avatarStyle,
            isEmailVerified = false,
            verificationCode = generatedCode,
            memberSinceTimestamp = System.currentTimeMillis(),
            isLoggedIn = true
        )

        userDao.insertUser(newUser)
        return Result.success(newUser)
    }

    suspend fun signIn(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        val user = userDao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account found with this email address."))

        if (user.passwordHash != password) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }

        userDao.clearActiveSessions()
        val loggedInUser = user.copy(isLoggedIn = true)
        userDao.updateUser(loggedInUser)
        return Result.success(loggedInUser)
    }

    suspend fun verifyEmailCode(code: String): Result<UserEntity> {
        val currentUser = userDao.getActiveUser()
            ?: return Result.failure(IllegalStateException("No active user session found."))

        if (currentUser.verificationCode != code.trim()) {
            return Result.failure(IllegalArgumentException("Invalid 6-digit verification code. Please check and try again."))
        }

        val verifiedUser = currentUser.copy(
            isEmailVerified = true,
            verificationCode = null
        )
        userDao.updateUser(verifiedUser)
        return Result.success(verifiedUser)
    }

    suspend fun resendVerificationCode(): Result<String> {
        val currentUser = userDao.getActiveUser()
            ?: return Result.failure(IllegalStateException("No active user session found."))

        val newCode = (100000..999999).random().toString()
        val updatedUser = currentUser.copy(verificationCode = newCode)
        userDao.updateUser(updatedUser)
        return Result.success(newCode)
    }

    suspend fun updateProfile(
        displayName: String,
        bio: String,
        avatarStyle: String
    ): Result<UserEntity> {
        val currentUser = userDao.getActiveUser()
            ?: return Result.failure(IllegalStateException("No active user session."))

        val updated = currentUser.copy(
            displayName = displayName.ifBlank { currentUser.displayName },
            bio = bio,
            avatarStyle = avatarStyle
        )
        userDao.updateUser(updated)
        return Result.success(updated)
    }

    suspend fun signOut() {
        userDao.clearActiveSessions()
    }
}
