package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class AppThemeMode(val labelAr: String, val labelEn: String) {
  SYSTEM("تلقائي", "System"),
  LIGHT("فاتح فاخر", "Light"),
  DARK("غامق ملكي", "Dark");

  companion object {
    fun fromRaw(raw: String?): AppThemeMode =
        entries.firstOrNull { it.name == raw } ?: SYSTEM
  }
}

private val Context.themeDataStore by preferencesDataStore(name = "maha_legal_theme_prefs")

class ThemePreferencesRepository(private val context: Context) {
  private val themeModeKey = stringPreferencesKey("app_theme_mode")

  val themeModeFlow: Flow<AppThemeMode> =
      context.themeDataStore.data
          .catch { exception ->
            if (exception is IOException) {
              emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
              throw exception
            }
          }
          .map { prefs -> AppThemeMode.fromRaw(prefs[themeModeKey]) }

  suspend fun setThemeMode(mode: AppThemeMode) {
    context.themeDataStore.edit { prefs -> prefs[themeModeKey] = mode.name }
  }
}
