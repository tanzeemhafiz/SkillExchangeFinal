package com.skillexchange.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Brand Colors ──────────────────────────────────────────────────────────────
val Green900  = Color(0xFF1B5E20)
val Green700  = Color(0xFF388E3C)
val Green500  = Color(0xFF4CAF50)
val Green200  = Color(0xFFA5D6A7)
val Green50   = Color(0xFFE8F5E9)
val Amber600  = Color(0xFFFFB300)
val Amber100  = Color(0xFFFFF8E1)
val NeutralBg = Color(0xFFF5F5F0)

private val LightColors = lightColorScheme(
    primary          = Green700,
    onPrimary        = Color.White,
    primaryContainer = Green50,
    onPrimaryContainer = Green900,
    secondary        = Amber600,
    onSecondary      = Color.Black,
    secondaryContainer = Amber100,
    background       = NeutralBg,
    surface          = Color.White,
    surfaceVariant   = Green50,
    onBackground     = Color(0xFF1A1A1A),
    onSurface        = Color(0xFF1A1A1A),
)

private val DarkColors = darkColorScheme(
    primary          = Green200,
    onPrimary        = Green900,
    primaryContainer = Green900,
    onPrimaryContainer = Green200,
    secondary        = Amber600,
    onSecondary      = Color.Black,
    background       = Color(0xFF121212),
    surface          = Color(0xFF1E1E1E),
    onBackground     = Color(0xFFE8E8E8),
    onSurface        = Color(0xFFE8E8E8),
)

@Composable
fun SkillExchangeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
}
