package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SovereignLuxuryColorScheme =
    darkColorScheme(
        primary = ChampagneGold,
        onPrimary = ObsidianDeep,
        primaryContainer = ChampagneGoldContainer,
        onPrimaryContainer = ChampagneGoldLight,
        secondary = EmeraldMint,
        onSecondary = ObsidianDeep,
        secondaryContainer = EmeraldContainer,
        onSecondaryContainer = IvoryText,
        tertiary = ChampagneGoldLight,
        onTertiary = ObsidianDeep,
        background = ObsidianDeep,
        onBackground = IvoryText,
        surface = ObsidianSurface,
        onSurface = IvoryText,
        surfaceVariant = ObsidianElevated,
        onSurfaceVariant = PlatinumMuted,
        outline = ObsidianCardBorder,
        outlineVariant = ChampagneGoldMuted,
        error = CrimsonAlert,
        onError = ObsidianDeep,
        errorContainer = CrimsonContainer,
        onErrorContainer = IvoryText,
    )

private val LuxuryShapes =
    Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(18.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

@Composable
fun MahaLegalTheme(content: @Composable () -> Unit) {
  MaterialTheme(
      colorScheme = SovereignLuxuryColorScheme,
      typography = AppTypography,
      shapes = LuxuryShapes,
      content = content,
  )
}
