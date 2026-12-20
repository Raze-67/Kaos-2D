package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val KaosDarkColorScheme = darkColorScheme(
    primary = KaosElectricCyan,
    onPrimary = KaosNavyDeep,
    primaryContainer = KaosRoyalBlue,
    onPrimaryContainer = KaosIceWhite,
    secondary = KaosGold,
    onSecondary = KaosTigerBlack,
    secondaryContainer = KaosGoldDark,
    onSecondaryContainer = KaosIceWhite,
    tertiary = KaosEmerald,
    onTertiary = KaosNavyDeep,
    background = KaosNavyDeep,
    onBackground = KaosIceWhite,
    surface = KaosNavy,
    onSurface = KaosIceWhite,
    surfaceVariant = KaosNavySurface,
    onSurfaceVariant = KaosSlateText,
    error = KaosDangerRed,
    onError = KaosIceWhite,
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = KaosDarkColorScheme,
        typography = Typography,
        content = content,
    )
}
