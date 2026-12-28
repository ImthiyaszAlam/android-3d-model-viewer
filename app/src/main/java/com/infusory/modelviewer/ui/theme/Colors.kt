package com.infusory.modelviewer.ui.theme


import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

private val Canvas = Color(0xFF121216)
private val Surface = Color(0xFF1C1C22)
private val SurfaceVariant = Color(0xFF2A2A34)
private val Outline = Color(0xFF3A3A46)
private val TextPrimary = Color(0xFFE8E8EE)
private val TextSecondary = Color(0xFF9A9AA8)
private val Accent = Color(0xFF64B5F6)
private val Amber = Color(0xFFFFD54F)
private val Danger = Color(0xFFE57373)

val ModelViewerColors = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF0D1B2A),
    tertiary = Amber,
    onTertiary = Color(0xFF2A1F00),
    error = Danger,
    onError = Color(0xFF3B0A0A),
    background = Canvas,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = Outline,
    outlineVariant = Color(0x1FFFFFFF),
)

/** Exposed so the Filament clear colour matches the Compose canvas. */
val CanvasColor = Canvas