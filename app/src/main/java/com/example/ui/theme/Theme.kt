package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = ApexOrange,
    onPrimary = TextDark,
    secondary = ApexCyan,
    onSecondary = TextDark,
    tertiary = ApexGreen,
    onTertiary = TextDark,
    background = CanvasDark,
    onBackground = TextWhite,
    surface = SurfaceDark,
    onSurface = TextWhite,
    surfaceVariant = SurfaceHighlightDark,
    onSurfaceVariant = TextMuted,
    outline = CardBorderDark
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ApexOrange,
    onPrimary = TextWhite,
    secondary = ApexCyan,
    onSecondary = TextDark,
    tertiary = ApexGreen,
    onTertiary = TextDark,
    background = CanvasLight,
    onBackground = TextDark,
    surface = SurfaceLight,
    onSurface = TextDark,
    surfaceVariant = SurfaceHighlightLight,
    onSurfaceVariant = TextMuted,
    outline = CardBorderLight
  )

@Composable
fun ApexTheme(
  darkTheme: Boolean = true, // Default to dark sports watch aesthetic
  dynamicColor: Boolean = false, // Keep high-contrast custom sports color tokens
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit
) {
  ApexTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

