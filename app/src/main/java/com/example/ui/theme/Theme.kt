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
    primary = Burgundy80,
    secondary = AmberGold80,
    tertiary = Forest80,
    background = ParchmentDark,
    surface = ParchmentDarkSurface,
    onPrimary = Burgundy30,
    onSecondary = ParchmentDark,
    onBackground = ParchmentLight,
    onSurface = ParchmentLight
  )

private val LightColorScheme =
  lightColorScheme(
    primary = Burgundy40,
    secondary = AmberGold40,
    tertiary = Forest40,
    background = ParchmentLight,
    surface = ParchmentSurface,
    onPrimary = ParchmentLight,
    onSecondary = ParchmentLight,
    onBackground = Burgundy30,
    onSurface = Burgundy30
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = true,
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
