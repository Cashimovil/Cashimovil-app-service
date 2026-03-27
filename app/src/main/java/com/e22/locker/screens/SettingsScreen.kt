package com.e22.locker.screens

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.e22.locker.components.applayout.AppLayout
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.components.settings.SettingsContent
import com.e22.locker.presentation.AppViewModel

@Composable
fun SettingsScreen(
    navController: NavController,
    appViewModel: AppViewModel,
    snackbarHostState: SnackbarHostState
) {
    AppLayout(
        navController = navController,
        viewModel = appViewModel,
        content = { navCon, viewModel ->
            SettingsContent(navController = navCon, appViewModel = viewModel)
        },
        SharedPreferencesManager,
        snackbarHostState = snackbarHostState
    )
}