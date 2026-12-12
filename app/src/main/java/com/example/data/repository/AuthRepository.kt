package com.example.data.repository

import com.example.core.i18n.AppLanguage
import com.example.data.local.PasswordHasher
import com.example.data.local.SessionPreferences
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.util.UUID

sealed class AuthError(message: String) : Exception(message) {
    data object EmptyFields : AuthError("empty_fields")
    data object PasswordTooShort : AuthError("password_short")
    data object PasswordMismatch : AuthError("password_mismatch")
    data object AccountExists : AuthError("account_exists")
    data object InvalidCredentials : AuthError("invalid_credentials")
}

class AuthRepository(
    private val userDao: UserDao,
    private val sessionPrefs: SessionPreferences
) {
    fun observeUser(userId: String): Flow<UserEntity?> = userDao.observeUserById(userId)

    suspend fun register(
        fullName: String,
        identifier: String,
        country: String,
        language: AppLanguage,
        password: String,
        confirmPassword: String
    ): Result<UserEntity> {
        val cleanName = fullName.trim()
        val cleanId = identifier.trim()
        val cleanCountry = country.trim().ifEmpty { "Bangladesh" }

        if (cleanName.isEmpty() || cleanId.isEmpty() || password.isEmpty()) {
            return Result.failure(AuthError.EmptyFields)
        }
        if (password.length < 6) {
            return Result.failure(AuthError.PasswordTooShort)
        }
        if (password != confirmPassword) {
            return Result.failure(AuthError.PasswordMismatch)
        }

        return try {
            val existing = userDao.getUserByIdentifier(cleanId)
            if (existing != null) {
                return Result.failure(AuthError.AccountExists)
            }
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(password, salt)
            val uid = UUID.randomUUID().toString()
            val memberCode = "RBU-${uid.take(6).uppercase()}"
            val user = UserEntity(
                id = uid,
                fullName = cleanName,
                identifier = cleanId,
                country = cleanCountry,
                languageCode = language.code,
                passwordHash = hash,
                passwordSalt = salt,
                memberCode = memberCode
            )
            userDao.insertUser(user)
            sessionPrefs.setLanguage(language)
            sessionPrefs.setLoggedInUserId(uid)
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(identifier: String, password: String): Result<UserEntity> {
        val cleanId = identifier.trim()
        if (cleanId.isEmpty() || password.isEmpty()) {
            return Result.failure(AuthError.EmptyFields)
        }
        return try {
            val user = userDao.getUserByIdentifier(cleanId)
                ?: return Result.failure(AuthError.InvalidCredentials)
            if (!PasswordHasher.verify(password, user.passwordSalt, user.passwordHash)) {
                return Result.failure(AuthError.InvalidCredentials)
            }
            sessionPrefs.setLoggedInUserId(user.id)
            sessionPrefs.setLanguage(AppLanguage.fromCode(user.languageCode))
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginOrCreateDemoUser(preferredLanguage: AppLanguage): Result<UserEntity> {
        val demoIdentifier = "demo@rajbookingultra.app"
        return try {
            val existing = userDao.getUserByIdentifier(demoIdentifier)
            if (existing != null) {
                sessionPrefs.setLoggedInUserId(existing.id)
                return Result.success(existing)
            }
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword("DemoRaj#2026", salt)
            val demoUser = UserEntity(
                id = "demo-user-001",
                fullName = if (preferredLanguage == AppLanguage.BENGALI) "রাজ ডেমো ব্যবহারকারী" else "Raj Demo Member",
                identifier = demoIdentifier,
                country = "Bangladesh",
                languageCode = preferredLanguage.code,
                passwordHash = hash,
                passwordSalt = salt,
                memberCode = "RBU-DEMO01"
            )
            userDao.insertUser(demoUser)
            sessionPrefs.setLoggedInUserId(demoUser.id)
            Result.success(demoUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recoverDemoUserIfMissing(userId: String, preferredLanguage: AppLanguage) {
        if (userId != "demo-user-001") return
        try {
            val byId = userDao.getUserById(userId)
            if (byId == null) {
                loginOrCreateDemoUser(preferredLanguage)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    suspend fun updateProfile(
        userId: String,
        fullName: String,
        country: String,
        language: AppLanguage
    ): Result<Unit> {
        val cleanName = fullName.trim()
        val cleanCountry = country.trim().ifEmpty { "Bangladesh" }
        if (cleanName.isEmpty()) {
            return Result.failure(AuthError.EmptyFields)
        }
        return try {
            userDao.updateProfile(userId, cleanName, cleanCountry, language.code)
            sessionPrefs.setLanguage(language)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAvatar(userId: String, avatarUri: String?): Result<Unit> {
        return try {
            userDao.updateAvatar(userId, avatarUri)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        sessionPrefs.setLoggedInUserId(null)
    }
}
