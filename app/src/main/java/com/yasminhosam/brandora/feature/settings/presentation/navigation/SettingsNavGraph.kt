package com.yasminhosam.brandora.feature.settings.presentation.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.yasminhosam.brandora.core.navigation.Routes
import com.yasminhosam.brandora.core.navigation.clearTo
import com.yasminhosam.brandora.feature.settings.presentation.SettingsEffect
import com.yasminhosam.brandora.feature.settings.presentation.SettingsScreen
import com.yasminhosam.brandora.feature.settings.presentation.SettingsViewModel
import kotlinx.coroutines.launch

fun NavGraphBuilder.settingsScreen(nav: NavHostController) {
    composable(Routes.SETTINGS) {
        val viewModel: SettingsViewModel = hiltViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }
        val context = LocalContext.current
        val activity = LocalActivity.current
        val scope = rememberCoroutineScope()

        LaunchedEffect(viewModel) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    is SettingsEffect.ShowMessage -> scope.launch {
                        snackbarHostState.showSnackbar(context.getString(effect.messageRes))
                    }

                    SettingsEffect.LoggedOut -> nav.clearTo(Routes.LOGIN)

                    SettingsEffect.LanguageChanged -> activity?.recreate()
                }
            }
        }

        SettingsScreen(
            state = state,
            onEvent = viewModel::onEvent,
            onBack = { nav.popBackStack() },
            snackbarHostState = snackbarHostState
        )
    }
}
