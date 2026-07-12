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
    primary = GitQuestPrimary,
    secondary = GitQuestSecondary,
    tertiary = GitQuestAccent,
    background = SpaceDark,
    surface = SpaceCard,
    onPrimary = TextPrimary,
    onSecondary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = SpaceCard,
    outline = SpaceCardBorder
  )

private val LightColorScheme = DarkColorScheme // Keep dark mode as core developer terminal experience

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Default to true for the dark developer mode
  dynamicColor: Boolean = false, // Disable dynamic colors to enforce the themed look
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
