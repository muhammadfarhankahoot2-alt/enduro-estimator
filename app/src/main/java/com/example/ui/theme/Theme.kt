package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLang
import com.example.data.model.AppThemeMode

@Immutable
data class EnduroExtraColors(
  val surface2: Color,
  val muted: Color,
  val border: Color,
  val accentSoft: Color,
  val danger: Color,
  val success: Color,
  val whatsApp: Color,
  val isLight: Boolean
)

val LocalEnduroColors = staticCompositionLocalOf {
  EnduroExtraColors(
    surface2 = DarkGoldSurface2,
    muted = DarkGoldMuted,
    border = DarkGoldBorder,
    accentSoft = DarkGoldAccentSoft,
    danger = EnduroDanger,
    success = EnduroSuccess,
    whatsApp = EnduroWhatsApp,
    isLight = false
  )
}

private val DarkGoldColorScheme: ColorScheme = darkColorScheme(
  primary = DarkGoldAccent,
  onPrimary = DarkGoldOnAccent,
  primaryContainer = DarkGoldAccentSoft,
  onPrimaryContainer = DarkGoldAccent,
  secondary = DarkGoldSurface2,
  onSecondary = DarkGoldText,
  secondaryContainer = DarkGoldSurface2,
  onSecondaryContainer = DarkGoldText,
  background = DarkGoldBg,
  onBackground = DarkGoldText,
  surface = DarkGoldSurface,
  onSurface = DarkGoldText,
  surfaceVariant = DarkGoldSurface2,
  onSurfaceVariant = DarkGoldMuted,
  outline = DarkGoldBorder,
  outlineVariant = DarkGoldBorder,
  error = EnduroDanger,
  onError = Color.White
)

private val LightProColorScheme: ColorScheme = lightColorScheme(
  primary = LightProAccent,
  onPrimary = LightProOnAccent,
  primaryContainer = LightProAccentSoft,
  onPrimaryContainer = LightProAccent,
  secondary = LightProSurface2,
  onSecondary = LightProText,
  secondaryContainer = LightProSurface2,
  onSecondaryContainer = LightProText,
  background = LightProBg,
  onBackground = LightProText,
  surface = LightProSurface,
  onSurface = LightProText,
  surfaceVariant = LightProSurface2,
  onSurfaceVariant = LightProMuted,
  outline = LightProBorder,
  outlineVariant = LightProBorder,
  error = EnduroDanger,
  onError = Color.White
)

private val EmeraldColorScheme: ColorScheme = darkColorScheme(
  primary = EmeraldAccent,
  onPrimary = EmeraldOnAccent,
  primaryContainer = EmeraldAccentSoft,
  onPrimaryContainer = EmeraldAccent,
  secondary = EmeraldSurface2,
  onSecondary = EmeraldText,
  secondaryContainer = EmeraldSurface2,
  onSecondaryContainer = EmeraldText,
  background = EmeraldBg,
  onBackground = EmeraldText,
  surface = EmeraldSurface,
  onSurface = EmeraldText,
  surfaceVariant = EmeraldSurface2,
  onSurfaceVariant = EmeraldMuted,
  outline = EmeraldBorder,
  outlineVariant = EmeraldBorder,
  error = EnduroDanger,
  onError = Color.White
)

val EnduroShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(18.dp),
  extraLarge = RoundedCornerShape(24.dp)
)

object EnduroThemeTokens {
  val colors: EnduroExtraColors
    @Composable
    @ReadOnlyComposable
    get() = LocalEnduroColors.current
}

@Composable
fun EnduroEstimatorTheme(
  themeMode: AppThemeMode = AppThemeMode.DARK_GOLD,
  lang: AppLang = AppLang.UR,
  content: @Composable () -> Unit
) {
  val colorScheme = when (themeMode) {
    AppThemeMode.DARK_GOLD -> DarkGoldColorScheme
    AppThemeMode.LIGHT_PRO -> LightProColorScheme
    AppThemeMode.EMERALD -> EmeraldColorScheme
  }

  val extraColors = when (themeMode) {
    AppThemeMode.DARK_GOLD -> EnduroExtraColors(
      surface2 = DarkGoldSurface2,
      muted = DarkGoldMuted,
      border = DarkGoldBorder,
      accentSoft = DarkGoldAccentSoft,
      danger = EnduroDanger,
      success = EnduroSuccess,
      whatsApp = EnduroWhatsApp,
      isLight = false
    )
    AppThemeMode.LIGHT_PRO -> EnduroExtraColors(
      surface2 = LightProSurface2,
      muted = LightProMuted,
      border = LightProBorder,
      accentSoft = LightProAccentSoft,
      danger = EnduroDanger,
      success = EnduroSuccess,
      whatsApp = EnduroWhatsApp,
      isLight = true
    )
    AppThemeMode.EMERALD -> EnduroExtraColors(
      surface2 = EmeraldSurface2,
      muted = EmeraldMuted,
      border = EmeraldBorder,
      accentSoft = EmeraldAccentSoft,
      danger = EnduroDanger,
      success = EnduroSuccess,
      whatsApp = EnduroWhatsApp,
      isLight = false
    )
  }

  CompositionLocalProvider(LocalEnduroColors provides extraColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typographyForLang(lang),
      shapes = EnduroShapes,
      content = content
    )
  }
}
