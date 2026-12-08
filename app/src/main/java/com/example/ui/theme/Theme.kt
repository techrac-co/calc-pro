package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CalcExtendedColors(
  val isDark: Boolean,
  val bgTop: Color,
  val bgBottom: Color,
  val glassSurface: Color,
  val glassHighlight: Color,
  val glassBorder: Color,
  val keyDigit: Color,
  val keyDigitContent: Color,
  val keyOperator: Color,
  val keyOperatorContent: Color,
  val keyUtility: Color,
  val keyUtilityContent: Color,
  val keyFunction: Color,
  val keyFunctionContent: Color,
  val ambientGlowOne: Color,
  val ambientGlowTwo: Color,
  val liveMint: Color,
  val liveMintContainer: Color,
)

val LocalCalcColors =
  staticCompositionLocalOf {
    CalcExtendedColors(
      isDark = false,
      bgTop = IosLightBgTop,
      bgBottom = IosLightBgBottom,
      glassSurface = IosLightSurface,
      glassHighlight = Color.White,
      glassBorder = IosOutlineLight,
      keyDigit = IosLightKeyDigit,
      keyDigitContent = IosTextPrimaryLight,
      keyOperator = IosOrangeLight,
      keyOperatorContent = Color.White,
      keyUtility = IosLightKeyUtility,
      keyUtilityContent = IosTextPrimaryLight,
      keyFunction = IosLightKeySci,
      keyFunctionContent = IosTextPrimaryLight,
      ambientGlowOne = Color(0x3360A5FA),
      ambientGlowTwo = Color(0x2B38BDF8),
      liveMint = IosMintLight,
      liveMintContainer = IosMintContainerLight,
    )
  }

private val DarkColorScheme =
  darkColorScheme(
    primary = IosBlueDark,
    onPrimary = Color.White,
    primaryContainer = IosBlueContainerDark,
    onPrimaryContainer = Color(0xFFD6EAFF),
    secondary = IosOrangeDark,
    onSecondary = Color.White,
    secondaryContainer = IosOrangeContainerDark,
    onSecondaryContainer = Color(0xFFFFE5B8),
    tertiary = IosMintDark,
    onTertiary = Color(0xFF042F13),
    tertiaryContainer = IosMintContainerDark,
    onTertiaryContainer = Color(0xFFC5F9D5),
    background = IosDarkBgTop,
    onBackground = IosTextPrimaryDark,
    surface = IosDarkSurfaceSolid,
    onSurface = IosTextPrimaryDark,
    surfaceVariant = IosDarkSurfaceVariant,
    onSurfaceVariant = IosTextSecondaryDark,
    surfaceContainerLow = IosDarkBgBottom,
    surfaceContainer = IosDarkSurfaceSolid,
    surfaceContainerHigh = IosDarkSurfaceHigh,
    outline = IosOutlineDark,
    outlineVariant = IosOutlineDark.copy(alpha = 0.65f),
    error = IosRedDark,
    onError = Color.White,
    errorContainer = IosRedContainerDark,
    onErrorContainer = Color(0xFFFFDAD6),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = IosBlueLight,
    onPrimary = Color.White,
    primaryContainer = IosBlueContainerLight,
    onPrimaryContainer = Color(0xFF00326B),
    secondary = IosOrangeLight,
    onSecondary = Color.White,
    secondaryContainer = IosOrangeContainerLight,
    onSecondaryContainer = Color(0xFF4F2B00),
    tertiary = IosMintLight,
    onTertiary = Color.White,
    tertiaryContainer = IosMintContainerLight,
    onTertiaryContainer = Color(0xFF064E23),
    background = IosLightBgTop,
    onBackground = IosTextPrimaryLight,
    surface = IosLightSurfaceSolid,
    onSurface = IosTextPrimaryLight,
    surfaceVariant = IosLightSurfaceVariant,
    onSurfaceVariant = IosTextSecondaryLight,
    surfaceContainerLow = IosLightBgBottom,
    surfaceContainer = IosLightSurfaceSolid,
    surfaceContainerHigh = IosLightSurfaceHigh,
    outline = IosOutlineLight,
    outlineVariant = IosOutlineLight.copy(alpha = 0.7f),
    error = IosRedLight,
    onError = Color.White,
    errorContainer = IosRedContainerLight,
    onErrorContainer = Color(0xFF7F1D1D),
  )

val CalcShapes =
  Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun CalcProTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  val extendedColors =
    if (darkTheme) {
      CalcExtendedColors(
        isDark = true,
        bgTop = IosDarkBgTop,
        bgBottom = IosDarkBgBottom,
        glassSurface = IosDarkSurface,
        glassHighlight = Color(0x28FFFFFF),
        glassBorder = IosBorderDark,
        keyDigit = IosDarkKeyDigit,
        keyDigitContent = Color.White,
        keyOperator = IosOrangeDark,
        keyOperatorContent = Color.White,
        keyUtility = IosDarkKeyUtility,
        keyUtilityContent = Color.White,
        keyFunction = IosDarkKeySci,
        keyFunctionContent = Color(0xFFE2E8F0),
        ambientGlowOne = Color(0x380A84FF),
        ambientGlowTwo = Color(0x285E5CE6),
        liveMint = IosMintDark,
        liveMintContainer = IosMintContainerDark,
      )
    } else {
      CalcExtendedColors(
        isDark = false,
        bgTop = IosLightBgTop,
        bgBottom = IosLightBgBottom,
        glassSurface = IosLightSurface,
        glassHighlight = Color(0xFFFFFFFF),
        glassBorder = Color(0xE6FFFFFF),
        keyDigit = IosLightKeyDigit,
        keyDigitContent = IosTextPrimaryLight,
        keyOperator = IosOrangeLight,
        keyOperatorContent = Color.White,
        keyUtility = IosLightKeyUtility,
        keyUtilityContent = IosTextPrimaryLight,
        keyFunction = IosLightKeySci,
        keyFunctionContent = IosTextPrimaryLight,
        ambientGlowOne = Color(0x3860A5FA),
        ambientGlowTwo = Color(0x2E34D399),
        liveMint = IosMintLight,
        liveMintContainer = IosMintContainerLight,
      )
    }

  CompositionLocalProvider(LocalCalcColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = CalcShapes,
      content = content,
    )
  }
}
