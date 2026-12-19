package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TalamikDarkColorScheme =
  darkColorScheme(
    primary = NightPrimary,
    onPrimary = OnNightPrimary,
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = OnNightPrimaryContainer,
    secondary = NightSecondary,
    onSecondary = Color(0xFF142724),
    secondaryContainer = NightSecondaryContainer,
    onSecondaryContainer = OnNightSecondaryContainer,
    tertiary = NightTertiary,
    onTertiary = OnNightTertiary,
    tertiaryContainer = NightTertiaryContainer,
    onTertiaryContainer = OnNightTertiaryContainer,
    background = NightBg,
    onBackground = NightText,
    surface = NightBg,
    onSurface = NightText,
    surfaceVariant = NightElevated,
    onSurfaceVariant = NightTextMuted,
    surfaceContainerLowest = NightDim,
    surfaceContainerLow = NightCard,
    surfaceContainer = NightElevated,
    surfaceContainerHigh = Color(0xFF283539),
    surfaceContainerHighest = Color(0xFF314044),
    outline = NightOutline,
    outlineVariant = NightOutlineSubtle,
    error = NightError,
    errorContainer = NightErrorContainer,
  )

private val TalamikLightColorScheme =
  lightColorScheme(
    primary = InkTeal,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = SeafoamMist,
    onPrimaryContainer = OnSeafoamMist,
    secondary = SlateSage,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = SageWash,
    onSecondaryContainer = OnSageWash,
    tertiary = Terracotta,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = TerracottaSoft,
    onTertiaryContainer = OnTerracottaSoft,
    background = ParchmentBg,
    onBackground = InkText,
    surface = ParchmentBg,
    onSurface = InkText,
    surfaceVariant = ParchmentElevated,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = ParchmentCard,
    surfaceContainerLow = Color(0xFFFAF6EE),
    surfaceContainer = ParchmentElevated,
    surfaceContainerHigh = ParchmentDim,
    surfaceContainerHighest = Color(0xFFDFD6C6),
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineSubtle,
    error = ErrorCrimson,
    errorContainer = ErrorWash,
  )

val TalamikShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun TalamikTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) TalamikDarkColorScheme else TalamikLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = TalamikTypography,
    shapes = TalamikShapes,
    content = content,
  )
}
