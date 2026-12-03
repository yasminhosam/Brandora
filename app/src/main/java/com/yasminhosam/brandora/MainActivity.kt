package com.yasminhosam.brandora

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yasminhosam.brandora.core.network.SessionExpiredSignal
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.auth.domain.repository.SessionStore
import com.yasminhosam.brandora.feature.business.domain.usecase.ReconcileBusinessUseCase
import com.yasminhosam.brandora.feature.settings.data.local.AppPreferencesStore
import com.yasminhosam.brandora.feature.settings.domain.model.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var reconcileBusiness: ReconcileBusinessUseCase
    @Inject lateinit var sessionStore: SessionStore
    @Inject lateinit var sessionExpiredSignal: SessionExpiredSignal
    @Inject lateinit var appPreferences: AppPreferencesStore

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppPreferencesStore.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferences by appPreferences.preferences.collectAsStateWithLifecycle()
            val darkTheme = when (preferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
            BrandoraTheme(darkTheme = darkTheme) {
                BrandoraRoot(
                    reconcileBusiness = reconcileBusiness,
                    sessionStore = sessionStore,
                    sessionExpiredSignal = sessionExpiredSignal,
                )
            }
        }
    }
}
