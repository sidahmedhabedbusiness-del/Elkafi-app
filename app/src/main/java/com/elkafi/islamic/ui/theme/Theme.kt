package com.elkafi.islamic.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldPrimary = Color(0xFF065F46)
val EmeraldLight = Color(0xFF10B981)
val GoldAccent = Color(0xFFB45309)
val IvoryBg = Color(0xFFFAF9F6)
val DarkBg = Color(0xFF0B1412)
val DarkCard = Color(0xFF11201C)

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    secondary = GoldAccent,
    background = IvoryBg,
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A)
)

private val DarkColors = darkColorScheme(
    primary = EmeraldLight,
    secondary = Color(0xFFF59E0B),
    background = DarkBg,
    surface = DarkCard,
    onPrimary = Color(0xFF062E24),
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9)
)

@Composable
fun ElkafiIslamicTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
