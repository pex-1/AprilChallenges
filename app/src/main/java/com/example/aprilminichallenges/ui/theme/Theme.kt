package com.example.aprilminichallenges.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

val AppColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,

    background = Bg,
    surface = Surface,
    surfaceVariant = SurfaceHigher,

    onBackground = TextPrimary,
    onSurface = TextPrimary,

    secondary = Success, // used for success states
)

@Composable
fun AprilChallengesTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}