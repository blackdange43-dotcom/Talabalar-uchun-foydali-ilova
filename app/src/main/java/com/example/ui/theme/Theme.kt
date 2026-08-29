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
    primary = StudentBluePrimaryDark,
    onPrimary = StudentBlueOnPrimaryDark,
    primaryContainer = StudentBluePrimaryContainerDark,
    onPrimaryContainer = StudentBlueOnPrimaryContainerDark,
    secondary = StudentSecondaryDark,
    onSecondary = StudentOnSecondaryDark,
    secondaryContainer = StudentSecondaryContainerDark,
    onSecondaryContainer = StudentOnSecondaryContainerDark,
    tertiary = StudentTertiaryDark,
    onTertiary = StudentOnTertiaryDark,
    tertiaryContainer = StudentTertiaryContainerDark,
    onTertiaryContainer = StudentOnTertiaryContainerDark,
    background = StudentBackgroundDark,
    onBackground = StudentOnBackgroundDark,
    surface = StudentSurfaceDark,
    onSurface = StudentOnSurfaceDark,
    surfaceVariant = StudentSurfaceVariantDark,
    onSurfaceVariant = StudentOnSurfaceVariantDark,
    outline = StudentOutlineDark
  )

private val LightColorScheme =
  lightColorScheme(
    primary = StudentBluePrimary,
    onPrimary = StudentBlueOnPrimary,
    primaryContainer = StudentBluePrimaryContainer,
    onPrimaryContainer = StudentBlueOnPrimaryContainer,
    secondary = StudentSecondary,
    onSecondary = StudentOnSecondary,
    secondaryContainer = StudentSecondaryContainer,
    onSecondaryContainer = StudentOnSecondaryContainer,
    tertiary = StudentTertiary,
    onTertiary = StudentOnTertiary,
    tertiaryContainer = StudentTertiaryContainer,
    onTertiaryContainer = StudentOnTertiaryContainer,
    background = StudentBackground,
    onBackground = StudentOnBackground,
    surface = StudentSurface,
    onSurface = StudentOnSurface,
    surfaceVariant = StudentSurfaceVariant,
    onSurfaceVariant = StudentOnSurfaceVariant,
    outline = StudentOutline
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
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

