
package com.ryle.eloqua.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = DeepForestGreen,
    secondary = SoftGold,
    onSecondary = DeepForestGreen,
    tertiary = SoftForestGreen,
    onTertiary = PureWhite,
    background = DarkBackground,
    onBackground = LightText,
    surface = DarkSurface,
    onSurface = LightText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFD0D8D2),
    error = EmergencyRed,
    onError = PureWhite
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = PureWhite,
    secondary = ChampagneGold,
    onSecondary = DeepForestGreen,
    tertiary = SoftForestGreen,
    onTertiary = PureWhite,
    background = LightBackground,
    onBackground = DarkText,
    surface = LightSurface,
    onSurface = DarkText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = SecondaryText,
    error = EmergencyRed,
    onError = PureWhite
)

@Composable
fun ELOQUATheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
