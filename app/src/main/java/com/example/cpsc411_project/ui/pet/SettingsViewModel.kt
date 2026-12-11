package com.example.cpsc411_project.ui.pet

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.cpsc411_project.SoundManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val _volume = MutableStateFlow(SoundManager.getVolume())
    val volume: StateFlow<Float> = _volume.asStateFlow()

    fun onScreenShown() {
        SoundManager.startMusic(getApplication()) // starts music when in game
    }

    fun setVolume(value: Float) {
        _volume.value = value
        SoundManager.setVolume(getApplication(), value) // sets volume and persists when modified by user
    }
}