package com.example.isbnfinder.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.isbnfinder.IsbnFinderApp
import com.example.isbnfinder.data.preferences.PreferencesKeys
import com.example.isbnfinder.data.preferences.dataStore
import com.example.isbnfinder.ui.history.HistoryScreen
import com.example.isbnfinder.ui.history.HistoryViewModel
import com.example.isbnfinder.ui.home.HomeScreen
import com.example.isbnfinder.ui.home.HomeViewModel
import com.example.isbnfinder.ui.settings.SettingsScreen
import com.example.isbnfinder.ui.settings.SettingsViewModel
import com.example.isbnfinder.ui.setup.SetupScreen
import com.example.isbnfinder.ui.setup.SetupViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

object Routes {
    const val SETUP = "setup"
    const val HOME = "home"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as IsbnFinderApp

    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val isSetupComplete = context.dataStore.data
            .map { prefs -> prefs[PreferencesKeys.SETUP_COMPLETE] ?: false }
            .first()
        startDestination = if (isSetupComplete) Routes.HOME else Routes.SETUP
    }

    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(app.repository))
    val historyViewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory(app.repository))
    val setupViewModel: SetupViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(app)
    )
    val settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)

    val destination = startDestination ?: return

    NavHost(navController = navController, startDestination = destination) {
        composable(Routes.SETUP) {
            SetupScreen(
                viewModel = setupViewModel,
                onSetupComplete = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SETUP) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = homeViewModel,
                onNavigateToHistory = { navController.navigate(Routes.HISTORY) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(
                viewModel = historyViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
