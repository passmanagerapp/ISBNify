package com.example.isbnfinder.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

object PreferencesKeys {
    val SETUP_COMPLETE = booleanPreferencesKey("setup_complete")
    val USERNAME = stringPreferencesKey("username")
    val LIBRARY_NAME = stringPreferencesKey("library_name")
    val SCAN_TIP_SHOWN = booleanPreferencesKey("scan_tip_shown")
    val THEME_MODE = stringPreferencesKey("theme_mode") // "system" | "light" | "dark"
}
