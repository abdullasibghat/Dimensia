package com.memorelle.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PlumPrimary = Color(0xFF4A3F6B)
val RoseSecondary = Color(0xFFBE4B7B)
val SageSuccess = Color(0xFF15803D)
val AmberCalm = Color(0xFFD97706)
val AlertCrimson = Color(0xFFDC2626)
val WarmSurface = Color(0xFFFAF8FC)
val CardWhite = Color(0xFFFFFFFF)

private val MemorelleColorScheme = lightColorScheme(
    primary = PlumPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = RoseSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE7F3),
    onSecondaryContainer = Color(0xFF831843),
    background = WarmSurface,
    onBackground = Color(0xFF1E1B2E),
    surface = CardWhite,
    onSurface = Color(0xFF1E1B2E),
    surfaceVariant = Color(0xFFF3F0F9),
    onSurfaceVariant = Color(0xFF4B5563),
    error = AlertCrimson
)

@Composable
fun MemorelleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MemorelleColorScheme,
        content = content
    )
}
