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
    primary = IslamicGold,
    secondary = IslamicGreenLight,
    tertiary = IslamicGoldLight,
    background = DarkBackground,
    surface = IslamicGreenDark,
    onPrimary = IslamicGreenDark,
    onSecondary = PureWhite,
    onTertiary = IslamicGreenDark,
    onBackground = LightBackground,
    onSurface = SandalwoodCream
  )

private val LightColorScheme =
  lightColorScheme(
    primary = IslamicGreenMedium,
    secondary = IslamicGold,
    tertiary = IslamicGreenLight,
    background = LightBackground,
    surface = MintyGray,
    onPrimary = PureWhite,
    onSecondary = TextDark,
    onTertiary = PureWhite,
    onBackground = TextDark,
    onSurface = TextDark
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic colors by default so our custom Islamic Green and Gold theme matches the user request perfectly
  dynamicColor: Boolean = false,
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
