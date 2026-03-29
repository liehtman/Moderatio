package com.moderatio.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = ModeratioGreen,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = ModeratioGreenLight,
    secondary = ModeratioWarm,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = ModeratioWarmLight,
    tertiary = ModeratioAccent,
    tertiaryContainer = ModeratioAccentLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = ModeratioGreenLight,
    onPrimary = ModeratioGreenDark,
    primaryContainer = ModeratioGreen,
    secondary = ModeratioWarmLight,
    onSecondary = ModeratioWarmDark,
    secondaryContainer = ModeratioWarm,
    tertiary = ModeratioAccentLight,
    tertiaryContainer = ModeratioAccent,
)

@Composable
fun ModeratioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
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
        content = content,
    )
}
