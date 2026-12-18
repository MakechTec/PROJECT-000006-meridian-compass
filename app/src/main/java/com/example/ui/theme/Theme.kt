package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val MeridianDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest
)

private val MeridianLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest
)

private val DarkInstrumentColors = MeridianInstrumentColors(
    northAccent = NorthAccent,
    northAccentShade = NorthAccentShade,
    lampGlow = LampGlow,
    bezelSurface = DarkSurfaceContainerLow,
    wellSurface = DarkSurfaceContainerLowest,
    pillSurface = DarkSurfaceContainer,
    pivotSurface = DarkSurfaceContainerHigh,
    inactiveDot = DarkSurfaceContainerHighest,
    ringOuter = DarkSurfaceContainerHigh,
    ringInner = DarkSurfaceContainer,
    ringBullseyeInner = DarkSurfaceContainerHighest,
    tickMinor = DarkOutlineVariant,
    axisTick = DarkAxisTick,
    needleSouthLight = DarkOnSurface,
    needleSouthShade = DarkOutline,
    highlightEdge = Color.White.copy(alpha = 0.06f),
    shadowDeep = Color.Black.copy(alpha = 0.78f)
)

private val LightInstrumentColors = MeridianInstrumentColors(
    northAccent = NorthAccent,
    northAccentShade = NorthAccentShade,
    lampGlow = LampGlow,
    bezelSurface = LightSurfaceContainerLow,
    wellSurface = LightSurfaceContainerLowest,
    pillSurface = LightSurfaceContainer,
    pivotSurface = LightSurfaceContainerHigh,
    inactiveDot = LightSurfaceContainerHighest,
    ringOuter = LightSurfaceContainerHigh,
    ringInner = LightSurfaceContainer,
    ringBullseyeInner = LightSurfaceContainerHighest,
    tickMinor = LightOutlineVariant,
    axisTick = LightOutline,
    needleSouthLight = LightOnSurface,
    needleSouthShade = LightOutline,
    highlightEdge = Color.White.copy(alpha = 0.65f),
    shadowDeep = Color.Black.copy(alpha = 0.16f)
)

val LocalMeridianInstrumentColors = staticCompositionLocalOf { DarkInstrumentColors }

object MeridianTheme {
    val instrumentColors: MeridianInstrumentColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMeridianInstrumentColors.current
}

@Composable
fun MeridianCompassTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) MeridianDarkColorScheme else MeridianLightColorScheme
    val instrumentColors = if (darkTheme) DarkInstrumentColors else LightInstrumentColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalMeridianInstrumentColors provides instrumentColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MeridianTypography,
            content = content
        )
    }
}
