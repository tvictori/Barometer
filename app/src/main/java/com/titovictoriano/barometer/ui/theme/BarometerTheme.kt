package com.titovictoriano.barometer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Palette ───────────────────────────────────────────────────────────────────
// Cockpit / instrument panel: near-black bg, phosphor-green primary,
// amber for warnings, red for alerts.

val Black         = Color(0xFF080C0A)
val SurfaceDark   = Color(0xFF0F1512)
val SurfaceMid    = Color(0xFF182018)
val GreenPhosphor = Color(0xFF39FF6A)
val GreenFaint    = Color(0xFF0D3D1C)
val AmberWarn     = Color(0xFFFFC107)
val RedAlert      = Color(0xFFFF6905)
val RedFaint      = Color(0xFF3D0D0D)
val TextPrimary   = Color(0xFFE8FFE8)
val TextSecondary = Color(0xFF6B9E78)
val BorderColor   = Color(0xFF1E3025)

private val CockpitColors = darkColorScheme(
    primary              = GreenPhosphor,
    onPrimary            = Black,
    primaryContainer     = GreenFaint,
    onPrimaryContainer   = GreenPhosphor,
    secondary            = AmberWarn,
    onSecondary          = Black,
    secondaryContainer   = Color(0xFF2E2200),
    onSecondaryContainer = AmberWarn,
    tertiary             = AmberWarn,
    onTertiary           = Black,
    tertiaryContainer    = Color(0xFF2E2200),
    onTertiaryContainer  = AmberWarn,
    error                = RedAlert,
    onError              = Color(0xFF1A0000),
    errorContainer       = RedFaint,
    onErrorContainer     = RedAlert,
    background           = Black,
    onBackground         = TextPrimary,
    surface              = SurfaceDark,
    onSurface            = TextPrimary,
    surfaceVariant       = SurfaceMid,
    onSurfaceVariant     = TextSecondary,
    outline              = BorderColor,
    outlineVariant       = BorderColor
)

@Composable
fun BarometerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CockpitColors,
        content = content
    )
}
