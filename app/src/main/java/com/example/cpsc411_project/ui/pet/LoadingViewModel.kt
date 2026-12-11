package com.example.cpsc411_project.ui.pet

import android.app.Application
import android.content.Context
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import com.example.cpsc411_project.SoundManager

class LoadingViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("pet", Context.MODE_PRIVATE)
    fun onScreenShown() {
        SoundManager.pauseMusic() // no music on loading screen
    }
    // save which pet user picked
    fun choosePet(type: String) {
        prefs.edit(commit = true) { putString("pet_type", type) }
    }
}