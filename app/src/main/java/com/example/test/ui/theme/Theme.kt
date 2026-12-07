package com.example.test.ui.theme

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

private val ClmsDarkColorScheme = darkColorScheme(
    primary = ClmsRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = ClmsNavyBlue,
    onPrimaryContainer = ClmsBlueLight,
    secondary = ClmsAccentBlue,
    onSecondary = Color.Black,
    secondaryContainer = ClmsNavyBlue,
    onSecondaryContainer = Color.White,
    background = Color(0xFF0F172A),
    surface = Color(0xFF1E293B),
    onBackground = Color.White,
    onSurface = Color.White,
)

private val ClmsLightColorScheme = lightColorScheme(
    primary = ClmsRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = ClmsNavyBlue,
    onPrimaryContainer = Color.White,
    secondary = ClmsNavyBlue,
    onSecondary = Color.White,
    secondaryContainer = ClmsBlueLight,
    onSecondaryContainer = ClmsNavyBlue,
    background = ClmsBackground,
    surface = ClmsCardWhite,
    onBackground = ClmsTextDark,
    onSurface = ClmsTextDark,
    onSurfaceVariant = ClmsTextGrey,
)

@Composable
fun TestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ClmsDarkColorScheme
        else -> ClmsLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
