package com.phishlens.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme =
  lightColorScheme(
    primary = PrimaryNavy,
    onPrimary = OnPrimaryNavy,
    primaryContainer = PrimaryNavyContainer,
    onPrimaryContainer = OnPrimaryNavyContainer,
    secondary = EnterpriseTeal,
    onSecondary = OnEnterpriseTeal,
    secondaryContainer = EnterpriseTealContainer,
    onSecondaryContainer = OnEnterpriseTealContainer,
    background = LightBackground,
    onBackground = OnLightBackground,
    surface = LightCardSurface,
    onSurface = OnLightCardSurface,
    surfaceVariant = SurfaceVariantMuted,
    onSurfaceVariant = TextSecondary,
    outline = BorderOutline,
    outlineVariant = BorderSubtle,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF0F131A),
    primaryContainer = Color(0xFF1B2A4A),
    onPrimaryContainer = Color(0xFFD6E2F5),
    secondary = Color(0xFF5CD2BC),
    onSecondary = Color(0xFF003730),
    secondaryContainer = Color(0xFF0F3831),
    onSecondaryContainer = Color(0xFFBCEEE5),
    background = DarkBackground,
    onBackground = OnDarkBackground,
    surface = DarkCardSurface,
    onSurface = OnDarkCardSurface,
    surfaceVariant = Color(0xFF222933),
    onSurfaceVariant = Color(0xFF9EABB8),
    outline = Color(0xFF2D3748),
    outlineVariant = Color(0xFF1F2633),
  )

@Composable
fun PhishLensTheme(
  darkTheme: Boolean = false, // Default to light enterprise theme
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

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) = PhishLensTheme(darkTheme, dynamicColor, content)


