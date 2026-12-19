package com.example.farmerdegital.data.local

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.languageDataStore by preferencesDataStore(
    name = "language_preferences"
)

class LanguageManager(private val context: Context) {

    companion object {
        const val KHMER = "km"
        const val ENGLISH = "en"
        private val LANGUAGE_KEY = stringPreferencesKey("language")
    }

    suspend fun getLanguage(): String? {
        return context.languageDataStore.data.first()[LANGUAGE_KEY]
    }

    suspend fun setLanguage(code: String) {
        context.languageDataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = code
        }
        applyLocale(code)
    }

    fun applyLocale(code: String) {
        val localeManager =
            context.getSystemService(Context.LOCALE_SERVICE) as LocaleManager
        localeManager.applicationLocales = LocaleList.forLanguageTags(code)
    }

    fun currentLanguage(): String {
        return context.resources.configuration.locales[0].language
    }
}
