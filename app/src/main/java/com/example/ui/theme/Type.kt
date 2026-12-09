package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val ArefRuqaaFontFamily =
    FontFamily(
        Font(R.font.aref_ruqaa, FontWeight.Normal),
        Font(R.font.aref_ruqaa, FontWeight.Bold),
    )

val AmiriFontFamily =
    FontFamily(
        Font(R.font.amiri, FontWeight.Normal),
        Font(R.font.amiri, FontWeight.Bold),
    )

val CairoFontFamily =
    FontFamily(
        Font(R.font.cairo, FontWeight.Normal),
        Font(R.font.cairo, FontWeight.Medium),
        Font(R.font.cairo, FontWeight.SemiBold),
        Font(R.font.cairo, FontWeight.Bold),
    )

val TajawalFontFamily =
    FontFamily(
        Font(R.font.tajawal, FontWeight.Normal),
        Font(R.font.tajawal, FontWeight.Medium),
        Font(R.font.tajawal, FontWeight.Bold),
    )

val CinzelFontFamily =
    FontFamily(
        Font(R.font.cinzel, FontWeight.Normal),
        Font(R.font.cinzel, FontWeight.SemiBold),
        Font(R.font.cinzel, FontWeight.Bold),
    )

object LuxuryTextStyles {
  val CalligraphicCounselorName =
      TextStyle(
          fontFamily = ArefRuqaaFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 31.sp,
          lineHeight = 46.sp,
      )

  val CalligraphicTitleSmall =
      TextStyle(
          fontFamily = ArefRuqaaFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 24.sp,
          lineHeight = 36.sp,
      )

  val EngravedLatinDisplay =
      TextStyle(
          fontFamily = CinzelFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 14.sp,
          lineHeight = 20.sp,
          letterSpacing = 1.4.sp,
      )

  val EngravedSealBadge =
      TextStyle(
          fontFamily = CinzelFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          lineHeight = 15.sp,
          letterSpacing = 0.8.sp,
      )
}

val AppTypography =
    Typography(
        displayLarge =
            TextStyle(
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                lineHeight = 48.sp,
            ),
        displayMedium =
            TextStyle(
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 40.sp,
            ),
        headlineLarge =
            TextStyle(
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 35.sp,
            ),
        headlineMedium =
            TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 31.sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.5.sp,
                lineHeight = 27.sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.5.sp,
                lineHeight = 25.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = TajawalFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 26.sp,
                letterSpacing = 0.1.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = TajawalFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.1.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
            ),
        labelSmall =
            TextStyle(
                fontFamily = TajawalFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
            ),
    )
