package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Shared Accents
val NorthAccent = Color(0xFFE05A47)
val NorthAccentShade = Color(0xFFC44533)
val LampGlow = Color(0xFFF2C36B)

// Dark Theme Palette (Stitch Meridian Compass)
val DarkPrimary = Color(0xFFF2C36B)
val DarkOnPrimary = Color(0xFF412D00)
val DarkPrimaryContainer = Color(0xFFD4A853)
val DarkOnPrimaryContainer = Color(0xFF573D00)
val DarkSecondary = Color(0xFFDCC399)
val DarkOnSecondary = Color(0xFF3D2E10)
val DarkSecondaryContainer = Color(0xFF584626)
val DarkOnSecondaryContainer = Color(0xFFCEB58C)
val DarkTertiary = Color(0xFFFFB9AE)
val DarkOnTertiary = Color(0xFF680200)
val DarkTertiaryContainer = Color(0xFFFF907E)
val DarkOnTertiaryContainer = Color(0xFF83160C)
val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)
val DarkBackground = Color(0xFF111316)
val DarkOnBackground = Color(0xFFE2E2E6)
val DarkSurface = Color(0xFF111316)
val DarkSurfaceContainerLowest = Color(0xFF0C0E11)
val DarkSurfaceContainerLow = Color(0xFF1A1C1F)
val DarkSurfaceContainer = Color(0xFF1E2023)
val DarkSurfaceContainerHigh = Color(0xFF282A2D)
val DarkSurfaceContainerHighest = Color(0xFF333538)
val DarkOnSurface = Color(0xFFE2E2E6)
val DarkSurfaceVariant = Color(0xFF4E4637)
val DarkOnSurfaceVariant = Color(0xFFD2C5B2)
val DarkOutline = Color(0xFF9B8F7E)
val DarkOutlineVariant = Color(0xFF4E4637)
val DarkAxisTick = Color(0xFF675D4E)

// Light Theme Palette
val LightPrimary = Color(0xFF7B5804)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD4A853)
val LightOnPrimaryContainer = Color(0xFF573D00)
val LightSecondary = Color(0xFF6F5C39)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFF7DCB1)
val LightOnSecondaryContainer = Color(0xFF73603D)
val LightTertiary = Color(0xFFAB3425)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFF907E)
val LightOnTertiaryContainer = Color(0xFF83160C)
val LightBackground = Color(0xFFF9F9FD)
val LightOnBackground = Color(0xFF1A1C1F)
val LightSurface = Color(0xFFF9F9FD)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF3F3F7)
val LightSurfaceContainer = Color(0xFFEEEDF2)
val LightSurfaceContainerHigh = Color(0xFFE8E8EC)
val LightSurfaceContainerHighest = Color(0xFFE2E2E6)
val LightOnSurface = Color(0xFF1A1C1F)
val LightSurfaceVariant = Color(0xFFEFE1CD)
val LightOnSurfaceVariant = Color(0xFF4E4637)
val LightOutline = Color(0xFF807666)
val LightOutlineVariant = Color(0xFFD2C5B2)

@Immutable
data class MeridianInstrumentColors(
    val northAccent: Color,
    val northAccentShade: Color,
    val lampGlow: Color,
    val bezelSurface: Color,
    val wellSurface: Color,
    val pillSurface: Color,
    val pivotSurface: Color,
    val inactiveDot: Color,
    val ringOuter: Color,
    val ringInner: Color,
    val ringBullseyeInner: Color,
    val tickMinor: Color,
    val axisTick: Color,
    val needleSouthLight: Color,
    val needleSouthShade: Color,
    val highlightEdge: Color,
    val shadowDeep: Color,
)
