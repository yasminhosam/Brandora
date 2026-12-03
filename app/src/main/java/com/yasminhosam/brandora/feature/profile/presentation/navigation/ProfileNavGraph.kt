package com.yasminhosam.brandora.feature.profile.presentation.navigation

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
import com.yasminhosam.brandora.feature.profile.presentation.ProfileEffect
import com.yasminhosam.brandora.feature.profile.presentation.ProfileScreen
import com.yasminhosam.brandora.feature.profile.presentation.ProfileViewModel
import kotlinx.coroutines.launch

fun NavGraphBuilder.profileScreen(nav: NavHostController) {
    composable(Routes.PROFILE) {
        val viewModel: ProfileViewModel = hiltViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }
        val context = LocalContext.current
        val scope = rememberCoroutineScope()

        LaunchedEffect(viewModel) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    is ProfileEffect.ShowMessage -> scope.launch {
                        snackbarHostState.showSnackbar(context.getString(effect.messageRes))
                    }
                }
            }
        }

        ProfileScreen(
            state = state,
            onEvent = viewModel::onEvent,
            onBack = { nav.popBackStack() },
            onSettingsClick = { nav.navigate(Routes.SETTINGS) { launchSingleTop = true } },
            snackbarHostState = snackbarHostState
        )
    }
}
