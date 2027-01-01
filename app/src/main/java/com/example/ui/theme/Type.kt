package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLang

val OutfitFontFamily = FontFamily(
  Font(R.font.outfit, FontWeight.Normal),
  Font(R.font.outfit, FontWeight.Medium),
  Font(R.font.outfit, FontWeight.SemiBold),
  Font(R.font.outfit, FontWeight.Bold),
  Font(R.font.outfit, FontWeight.ExtraBold),
  Font(R.font.outfit, FontWeight.Black)
)

val JakartaFontFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold),
  Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold)
)

val NotoArabicFontFamily = FontFamily(
  Font(R.font.noto_sans_arabic, FontWeight.Normal),
  Font(R.font.noto_sans_arabic, FontWeight.Medium),
  Font(R.font.noto_sans_arabic, FontWeight.SemiBold),
  Font(R.font.noto_sans_arabic, FontWeight.Bold),
  Font(R.font.noto_sans_arabic, FontWeight.ExtraBold)
)

fun typographyForLang(lang: AppLang): Typography {
  val bodyFamily = if (lang == AppLang.UR) NotoArabicFontFamily else JakartaFontFamily
  val displayFamily = if (lang == AppLang.UR) NotoArabicFontFamily else OutfitFontFamily

  return Typography(
    displayLarge = TextStyle(
      fontFamily = OutfitFontFamily,
      fontWeight = FontWeight.Black,
      fontSize = 36.sp,
      lineHeight = 42.sp,
      letterSpacing = (-0.5).sp
    ),
    displaySmall = TextStyle(
      fontFamily = OutfitFontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = 28.sp,
      lineHeight = 34.sp,
      letterSpacing = (-0.25).sp
    ),
    headlineMedium = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 22.sp,
      lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
      fontFamily = displayFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 18.sp,
      lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 16.sp,
      lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.sp,
      lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Normal,
      fontSize = 15.sp,
      lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Normal,
      fontSize = 14.sp,
      lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Normal,
      fontSize = 12.sp,
      lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.sp,
      lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 12.sp,
      lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
      fontFamily = bodyFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 11.sp,
      lineHeight = 14.sp
    )
  )
}

val Typography = typographyForLang(AppLang.EN)
