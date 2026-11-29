package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = MidnightNavy,
    primaryContainer = MaroonDark,
    onPrimaryContainer = GoldLight,
    secondary = GoldLight,
    onSecondary = MidnightNavy,
    tertiary = RoseBlush,
    background = Color(0xFF0B0F19),
    surface = Color(0xFF131B2E),
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF334155)
)

private val LightColorScheme = lightColorScheme(
    primary = MaroonPrimary,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFFFDF2F8),
    onPrimaryContainer = MaroonDark,
    secondary = GoldAccent,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = GoldDark,
    tertiary = EmeraldGreen,
    background = CreamBackground,
    surface = PureWhite,
    onBackground = MidnightNavy,
    onSurface = MidnightNavy,
    surfaceVariant = Color(0xFFF8FAFC),
    onSurfaceVariant = SlateMuted,
    outline = CardBorderColor
)

@Composable
fun InviteXTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
