package com.Zawsuvo2.Lantol.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val MarketColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = TextOnDark,
    primaryContainer = TerracottaLight,
    onPrimaryContainer = TextOnDark,
    secondary = Sage,
    onSecondary = TextOnDark,
    secondaryContainer = SurfaceRaised,
    onSecondaryContainer = TextPrimary,
    tertiary = AmberMid,
    onTertiary = Dusk900,
    background = BackgroundBase,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    outline = BorderSoft,
    outlineVariant = BorderSoft,
    error = DangerRed,
    onError = TextOnDark
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MarketColorScheme,
        typography = AppTypography,
        content = content
    )
}
