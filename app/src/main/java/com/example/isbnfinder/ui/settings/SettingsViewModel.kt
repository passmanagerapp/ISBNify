package com.example.isbnfinder.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.datastore.preferences.core.edit
import com.example.isbnfinder.data.preferences.PreferencesKeys
import com.example.isbnfinder.data.preferences.dataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    val username: StateFlow<String> = application.dataStore.data
        .map { it[PreferencesKeys.USERNAME] ?: "" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    val libraryName: StateFlow<String> = application.dataStore.data
        .map { it[PreferencesKeys.LIBRARY_NAME] ?: "" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    val themeMode: StateFlow<String> = application.dataStore.data
        .map { it[PreferencesKeys.THEME_MODE] ?: "system" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "system")

    fun updateThemeMode(mode: String) {
        viewModelScope.launch {
            getApplication<Application>().dataStore.edit {
                it[PreferencesKeys.THEME_MODE] = mode
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                SettingsViewModel(app)
            }
        }
    }
}
