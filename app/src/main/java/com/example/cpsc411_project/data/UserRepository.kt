package com.example.cpsc411_project.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class UserRepository(context: Context) {
    private val appContext = context.applicationContext
    private val userDao = AppDatabase.getInstance(appContext).userDao()
    private val legacyPrefs = appContext.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    suspend fun signUp(email: String, password: String): String? = withContext(Dispatchers.IO) {
        ensureMigratedFromLegacyPrefs()
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            return@withContext "Please fill in all fields."
        }

        val existingUser = userDao.getUserByEmail(trimmedEmail)
        if (existingUser != null) {
            return@withContext "An account with this email already exists. Please log in."
        }

        userDao.insertUser(
            UserEntity(
                email = trimmedEmail,
                password = password
            )
        )
        userDao.setCurrentUser(CurrentUserEntity(email = trimmedEmail))
        null
    }

    suspend fun login(email: String, password: String): String? = withContext(Dispatchers.IO) {
        ensureMigratedFromLegacyPrefs()
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            return@withContext "Please fill in all fields."
        }

        val user = userDao.getUserByEmail(trimmedEmail)
        if (user != null && user.password == password) {
            userDao.setCurrentUser(CurrentUserEntity(email = trimmedEmail))
            null
        } else {
            "Incorrect email or password."
        }
    }

    suspend fun isLoggedIn(): Boolean = withContext(Dispatchers.IO) {
        ensureMigratedFromLegacyPrefs()
        userDao.getCurrentUserSession() != null
    }

    suspend fun getCurrentUser(): UserEntity? = withContext(Dispatchers.IO) {
        ensureMigratedFromLegacyPrefs()
        userDao.getCurrentUser()
    }

    suspend fun getAllUsers(): List<UserEntity> = withContext(Dispatchers.IO) {
        ensureMigratedFromLegacyPrefs()
        userDao.getAllUsers()
    }

    fun observeCurrentUser(): Flow<UserEntity?> = userDao.observeCurrentUser()

    fun observeAllUsers(): Flow<List<UserEntity>> = userDao.observeAllUsers()

    suspend fun logout() = withContext(Dispatchers.IO) {
        userDao.clearCurrentUser()
    }

    private suspend fun ensureMigratedFromLegacyPrefs() {
        val savedEmail = legacyPrefs.getString("email", null)?.trim()
        val savedPassword = legacyPrefs.getString("password", null)
        val wasLoggedIn = legacyPrefs.getBoolean("isLoggedIn", false)

        if (!savedEmail.isNullOrBlank() && savedPassword != null) {
            if (userDao.getUserByEmail(savedEmail) == null) {
                userDao.insertUser(
                    UserEntity(
                        email = savedEmail,
                        password = savedPassword
                    )
                )
            }
            if (wasLoggedIn && userDao.getCurrentUserSession() == null) {
                userDao.setCurrentUser(CurrentUserEntity(email = savedEmail))
            }
            legacyPrefs.edit(commit = true) {
                remove("email")
                remove("password")
                remove("isLoggedIn")
            }
        }
    }
}
