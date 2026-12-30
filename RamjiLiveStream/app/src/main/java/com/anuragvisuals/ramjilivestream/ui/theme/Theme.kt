package com.anuragvisuals.ramjilivestream.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GamerDarkScheme = darkColorScheme(
    primary = CrimsonLive,
    onPrimary = TextPrimary,
    secondary = RamjiGold,
    onSecondary = ObsidianBackground,
    tertiary = EmeraldOnline,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle
)

@Composable
fun RamjiLiveStreamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GamerDarkScheme,
        typography = RamjiTypography,
        content = content
    )
}
