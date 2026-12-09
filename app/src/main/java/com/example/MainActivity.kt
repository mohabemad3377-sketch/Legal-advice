package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.ThemePreferencesRepository
import com.example.firebase.configureAppCheck
import com.example.ui.AppNavigation
import com.example.ui.theme.MahaLegalTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Configure Firebase App Check with launch intent before rendering UI or creating ViewModels
    configureAppCheck(this, intent)

    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )

    setContent {
      val themeRepo = remember { ThemePreferencesRepository(applicationContext) }
      val themeMode by
          themeRepo.themeModeFlow.collectAsStateWithLifecycle(initialValue = AppThemeMode.SYSTEM)
      val scope = rememberCoroutineScope()
      val systemDark = isSystemInDarkTheme()
      val isDark =
          when (themeMode) {
            AppThemeMode.SYSTEM -> systemDark
            AppThemeMode.DARK -> true
            AppThemeMode.LIGHT -> false
          }

      LaunchedEffect(isDark) {
        val barStyle =
            if (isDark) {
              SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
              SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            }
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
      }

      MahaLegalTheme(themeMode = themeMode) {
        AppNavigation(
            themeMode = themeMode,
            onChangeThemeMode = { selected ->
              scope.launch { themeRepo.setThemeMode(selected) }
            },
        )
      }
    }
  }
}
