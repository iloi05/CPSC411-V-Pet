package com.example.cpsc411_project.ui.pet

import android.app.Application
import android.content.Context
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import com.example.cpsc411_project.SoundManager

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    fun onScreenShown() {
        SoundManager.pauseMusic() // no music on sign in screen
    }

    fun submit(email: String, password: String, isLoginMode: Boolean): String? {
        if (email.isBlank() || password.isBlank()) {
            return "Please fill in all fields."
        }
        // if logging in then check saved credentials against input
        if (isLoginMode) {
            val savedEmail = prefs.getString("email", null)
            val savedPassword = prefs.getString("password", null)

            return if (email == savedEmail && password == savedPassword) {
                prefs.edit(commit = true) { putBoolean("isLoggedIn", true) }
                null
            } else {
                "Incorrect email or password."
            }
            // if creating account then save the credentials created
        } else {
            val existingEmail = prefs.getString("email", null)
            return if (existingEmail != null && existingEmail != email) {
                "An account already exists. Please log in or use a different email."
            } else {
                prefs.edit(commit = true) {
                    putString("email", email)
                    putString("password", password)
                    putBoolean("isLoggedIn", true)
                }
                null
            }
        }
    }
}