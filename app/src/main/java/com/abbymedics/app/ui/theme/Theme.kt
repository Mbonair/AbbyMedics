package com.abbymedics.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = TealOnPrimary,
    primaryContainer = TealContainer,
    onPrimaryContainer = TealOnContainer,
    secondary = SageSecondary,
    onSecondary = SageOnSecondary,
    secondaryContainer = SageContainer,
    onSecondaryContainer = SageOnContainer,
    tertiary = CoralTertiary,
    onTertiary = CoralOnTertiary,
    tertiaryContainer = CoralContainer,
    onTertiaryContainer = CoralOnContainer,
    background = Color(0xFFF4F7F9),
    onBackground = Color(0xFF002B36),
    surface = Color.White,
    onSurface = Color(0xFF002B36),
    surfaceVariant = Color(0xFFF4F8FA),
    onSurfaceVariant = Color(0xFF405762),
    outline = Color(0xFF78909C),
    outlineVariant = Color(0xFFD5E8EC),
    error = Color(0xFFC62828),
    onError = Color.White,
    errorContainer = Color(0xFFFFEBEE),
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = TealOnPrimaryDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = Color(0xFFB8EAFF),
    secondary = SageSecondaryDark,
    onSecondary = SageOnSecondaryDark,
    secondaryContainer = Color(0xFF31483E),
    onSecondaryContainer = Color(0xFFD2E9DB),
    tertiary = CoralTertiaryDark,
    onTertiary = CoralOnTertiaryDark,
    tertiaryContainer = Color(0xFF503543),
    onTertiaryContainer = Color(0xFFF8D9E2),
    background = Color(0xFF101419),
    onBackground = Color(0xFFE8EDF2),
    surface = Color(0xFF191F25),
    onSurface = Color(0xFFE8EDF2),
    surfaceVariant = Color(0xFF252D35),
    onSurfaceVariant = Color(0xFFD1DBE2),
    outline = Color(0xFF9AA9B4),
    outlineVariant = Color(0xFF52616C),
    errorContainer = Color(0xFF5D2525),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun AbbyMedicsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set default false to use custom medical theme
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
