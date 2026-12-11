package com.example.cpsc411_project.ui.pet

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.cpsc411_project.SoundManager
import com.example.cpsc411_project.data.UserEntity
import com.example.cpsc411_project.data.UserRepository
import kotlinx.coroutines.flow.Flow

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)

    val allUsers: Flow<List<UserEntity>> = userRepository.observeAllUsers()
    val currentUser: Flow<UserEntity?> = userRepository.observeCurrentUser()

    fun onScreenShown() {
        SoundManager.pauseMusic() // no music on sign in screen
    }

    suspend fun submit(email: String, password: String, isLoginMode: Boolean): String? {
        return if (isLoginMode) {
            userRepository.login(email, password)
        } else {
            userRepository.signUp(email, password)
        }
    }
}