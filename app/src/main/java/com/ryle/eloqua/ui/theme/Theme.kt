
package com.ryle.eloqua.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object ELOQUAAppearance {
    const val LIGHT = "light"
    const val DARK = "dark"
    const val FOREST_GREEN = "forest"
}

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
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF193B32),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF193B32),
    surfaceVariant = Color(0xFFF1F3F1),
    onSurfaceVariant = Color(0xFF52645B),
    error = EmergencyRed,
    onError = PureWhite
)

private val ForestGreenColorScheme = lightColorScheme(
    primary = ChampagneGold,
    onPrimary = DeepForestGreen,
    secondary = SoftGold,
    onSecondary = DeepForestGreen,
    tertiary = SoftForestGreen,
    onTertiary = PureWhite,
    background = DeepForestGreen,
    onBackground = Color(0xFFF8F7F2),
    surface = Color(0xFF23483E),
    onSurface = Color(0xFFF8F7F2),
    surfaceVariant = Color(0xFF31574B),
    onSurfaceVariant = Color(0xFFE2E8E2),
    error = EmergencyRed,
    onError = PureWhite
)

@Composable
fun ELOQUATheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    appearance: String = ELOQUAAppearance.FOREST_GREEN,
    content: @Composable () -> Unit
) {
    val colorScheme = when (appearance) {
        ELOQUAAppearance.LIGHT -> LightColorScheme
        ELOQUAAppearance.DARK -> DarkColorScheme
        ELOQUAAppearance.FOREST_GREEN -> ForestGreenColorScheme
        else -> ForestGreenColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
