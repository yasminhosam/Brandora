package com.yasminhosam.brandora.feature.settings.domain.repository

import com.yasminhosam.brandora.feature.settings.domain.model.AppLanguage
import com.yasminhosam.brandora.feature.settings.domain.model.AppPreferences
import com.yasminhosam.brandora.feature.settings.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/** Local-only preferences. Theme and language apply immediately, without a network call. */
interface AppPreferencesRepository {
    val preferences: Flow<AppPreferences>

    fun setThemeMode(mode: ThemeMode)

    fun setLanguage(language: AppLanguage)
}
