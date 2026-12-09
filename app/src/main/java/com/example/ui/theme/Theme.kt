package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AppThemeMode

private val SovereignDarkColorScheme =
    darkColorScheme(
        primary = ChampagneGold,
        onPrimary = EmeraldAbyss,
        primaryContainer = ChampagneGoldContainer,
        onPrimaryContainer = ChampagneGoldLight,
        secondary = EmeraldMint,
        onSecondary = EmeraldAbyss,
        secondaryContainer = EmeraldContainer,
        onSecondaryContainer = IvoryText,
        tertiary = ChampagneGoldLight,
        onTertiary = EmeraldAbyss,
        background = EmeraldAbyss,
        onBackground = IvoryText,
        surface = EmeraldRoyal,
        onSurface = IvoryText,
        surfaceVariant = EmeraldElevated,
        onSurfaceVariant = PlatinumMuted,
        outline = EmeraldCardBorder,
        outlineVariant = ChampagneGoldMuted,
        error = CrimsonAlertDark,
        onError = EmeraldAbyss,
        errorContainer = CrimsonContainerDark,
        onErrorContainer = IvoryText,
    )

private val SovereignLightColorScheme =
    lightColorScheme(
        primary = BurnishedGoldPrimary,
        onPrimary = Color.White,
        primaryContainer = ChampagneMistContainer,
        onPrimaryContainer = ChampagneDarkInk,
        secondary = RoyalEmeraldSecondary,
        onSecondary = Color.White,
        secondaryContainer = MintWashContainer,
        onSecondaryContainer = DeepMintText,
        tertiary = BurnishedGoldDeep,
        onTertiary = Color.White,
        background = IvoryParchmentBg,
        onBackground = DeepEmeraldInk,
        surface = PurePorcelainSurface,
        onSurface = DeepEmeraldInk,
        surfaceVariant = IvorySilkElevated,
        onSurfaceVariant = EmeraldSlateText,
        outline = ParchmentBorder,
        outlineVariant = BurnishedGoldMuted,
        error = CrimsonAlertLight,
        onError = Color.White,
        errorContainer = CrimsonContainerLight,
        onErrorContainer = CrimsonOnContainerLight,
    )

private val LuxuryShapes =
    Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(18.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

val LocalIsDarkTheme = staticCompositionLocalOf { true }

@Composable
fun MahaLegalTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val isDark =
      when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
      }
  val colorScheme = if (isDark) SovereignDarkColorScheme else SovereignLightColorScheme

  CompositionLocalProvider(LocalIsDarkTheme provides isDark) {
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = LuxuryShapes,
        content = content,
    )
  }
}
