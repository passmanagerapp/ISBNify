package com.example.isbnfinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.isbnfinder.data.preferences.PreferencesKeys
import com.example.isbnfinder.data.preferences.dataStore
import com.example.isbnfinder.ui.navigation.AppNavigation
import com.example.isbnfinder.ui.theme.IsbnFinderTheme
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by dataStore.data
                .map { it[PreferencesKeys.THEME_MODE] ?: "system" }
                .collectAsState(initial = "system")

            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> systemDark
            }

            IsbnFinderTheme(darkTheme = darkTheme) {
                AppNavigation()
            }
        }
    }
}
