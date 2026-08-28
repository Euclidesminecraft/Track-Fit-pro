package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TrackFitDarkColorScheme = darkColorScheme(
    primary = TrackFitLime,
    onPrimary = Color.Black,
    primaryContainer = TrackFitLimeDark,
    onPrimaryContainer = Color.Black,
    secondary = TrackFitBlue,
    onSecondary = Color.White,
    background = TrackFitBackground,
    onBackground = TrackFitOnBackground,
    surface = TrackFitSurface,
    onSurface = TrackFitOnSurface,
    surfaceVariant = TrackFitSurfaceVariant,
    onSurfaceVariant = TrackFitOnSurface,
    error = ErrorColor,
    onError = Color.White
)

@Composable
fun TrackFitTheme(
    content: @Composable () -> Unit
) {
    // We enforce our highly customized Strava-like dark theme as requested
    MaterialTheme(
        colorScheme = TrackFitDarkColorScheme,
        typography = Typography,
        content = content
    )
}
