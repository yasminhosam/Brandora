package com.yasminhosam.brandora.feature.settings.data.local

import android.content.Context
import android.content.res.Configuration
import com.yasminhosam.brandora.feature.settings.domain.model.AppLanguage
import com.yasminhosam.brandora.feature.settings.domain.model.AppPreferences
import com.yasminhosam.brandora.feature.settings.domain.model.ThemeMode
import com.yasminhosam.brandora.feature.settings.domain.repository.AppPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Theme/language are stored in SharedPreferences because [wrapContext] must read the chosen
 * language synchronously in Activity.attachBaseContext, before Hilt injects anything.
 */
@Singleton
class AppPreferencesStore @Inject constructor(
    @ApplicationContext context: Context,
) : AppPreferencesRepository {

    private val sharedPreferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val _preferences = MutableStateFlow(readPreferences(sharedPreferences))
    override val preferences: StateFlow<AppPreferences> = _preferences.asStateFlow()

    override fun setThemeMode(mode: ThemeMode) {
        sharedPreferences.edit().putString(KEY_THEME, mode.name).apply()
        _preferences.update { it.copy(themeMode = mode) }
    }

    override fun setLanguage(language: AppLanguage) {
        sharedPreferences.edit().putString(KEY_LANGUAGE, language.name).apply()
        _preferences.update { it.copy(language = language) }
    }

    companion object {
        private const val FILE_NAME = "app_preferences"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_LANGUAGE = "language"

        private fun readPreferences(
            preferences: android.content.SharedPreferences,
        ): AppPreferences = AppPreferences(
            themeMode = ThemeMode.entries.firstOrNull {
                it.name == preferences.getString(KEY_THEME, null)
            } ?: ThemeMode.SYSTEM,
            language = AppLanguage.entries.firstOrNull {
                it.name == preferences.getString(KEY_LANGUAGE, null)
            } ?: AppLanguage.SYSTEM,
        )

        /**
         * Applies the saved in-app language to the Activity's base context. Called from
         * attachBaseContext, so it cannot use injected state.
         */
        fun wrapContext(base: Context): Context {
            val stored = base.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LANGUAGE, null)
            val locale = when (stored) {
                AppLanguage.ENGLISH.name -> Locale.forLanguageTag("en")
                AppLanguage.ARABIC.name -> Locale.forLanguageTag("ar")
                else -> {
                    val systemLocale = Configuration(base.resources.configuration)
                        .locales[0]
                    Locale.setDefault(systemLocale)
                    return base
                }
            }

            Locale.setDefault(locale)
            val configuration = Configuration(base.resources.configuration)
            configuration.setLocale(locale)
            configuration.setLayoutDirection(locale)
            return base.createConfigurationContext(configuration)
        }
    }
}
