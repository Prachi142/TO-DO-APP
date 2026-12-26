package com.example.to_do_app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class AppExtraColors(
    val isDark: Boolean,
    val cardBorder: Color,
    val surfaceElevated: Color,
    val inkMuted: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val selectedCard: Color,
    val selectedBorder: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroGlow: Color
)

val LocalAppColors = staticCompositionLocalOf {
    AppExtraColors(
        isDark = false,
        cardBorder = LightCardBorder,
        surfaceElevated = LightSurfaceElevated,
        inkMuted = LightInkMuted,
        success = LightSuccess,
        warning = LightWarning,
        danger = LightDanger,
        selectedCard = LightSelectedCard,
        selectedBorder = LightSelectedBorder,
        heroStart = Color(0xFF4F46E5),
        heroEnd = Color(0xFF7C3AED),
        heroGlow = Color(0xFF38BDF8)
    )
}

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = Color(0xFF1F1D6D),
    secondary = LightSecondary,
    onSecondary = Color.White,
    tertiary = LightTertiary,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightInkMuted,
    error = LightDanger,
    onError = Color.White,
    outline = LightCardBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = Color(0xFFE0E1FF),
    secondary = DarkSecondary,
    onSecondary = Color(0xFF042F2E),
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF4C0519),
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    error = DarkDanger,
    onError = Color(0xFF450A0A),
    outline = DarkCardBorder
)

private val LightExtraColors = AppExtraColors(
    isDark = false,
    cardBorder = LightCardBorder,
    surfaceElevated = LightSurfaceElevated,
    inkMuted = LightInkMuted,
    success = LightSuccess,
    warning = LightWarning,
    danger = LightDanger,
    selectedCard = LightSelectedCard,
    selectedBorder = LightSelectedBorder,
    heroStart = Color(0xFF4F46E5),
    heroEnd = Color(0xFF7C3AED),
    heroGlow = Color(0xFF22D3EE)
)

private val DarkExtraColors = AppExtraColors(
    isDark = true,
    cardBorder = DarkCardBorder,
    surfaceElevated = DarkSurfaceElevated,
    inkMuted = DarkInkMuted,
    success = DarkSuccess,
    warning = DarkWarning,
    danger = DarkDanger,
    selectedCard = DarkSelectedCard,
    selectedBorder = DarkSelectedBorder,
    heroStart = Color(0xFF312E81),
    heroEnd = Color(0xFF581C87),
    heroGlow = Color(0xFF38BDF8)
)

@Composable
fun TODOAPPTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalAppColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

object AppTheme {
    val extra: AppExtraColors
        @Composable get() = LocalAppColors.current
}
