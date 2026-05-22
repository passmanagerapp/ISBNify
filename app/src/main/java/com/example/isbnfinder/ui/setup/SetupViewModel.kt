package com.example.isbnfinder.ui.setup

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.datastore.preferences.core.edit
import com.example.isbnfinder.data.preferences.PreferencesKeys
import com.example.isbnfinder.data.preferences.dataStore
import kotlinx.coroutines.launch

class SetupViewModel(application: Application) : AndroidViewModel(application) {

    fun completeSetup(username: String, libraryName: String) {
        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { prefs ->
                prefs[PreferencesKeys.USERNAME] = username.trim()
                prefs[PreferencesKeys.LIBRARY_NAME] = libraryName.trim()
                prefs[PreferencesKeys.SETUP_COMPLETE] = true
            }
        }
    }
}
