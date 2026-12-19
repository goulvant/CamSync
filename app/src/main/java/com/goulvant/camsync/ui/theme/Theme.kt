package com.goulvant.camsync.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SlateBg = Color(0xFF0A0E17)
val SlateSurface = Color(0xFF131B2E)
val SlateSurfaceVariant = Color(0xFF1C2742)
val CyanPrimary = Color(0xFF38BDF8)
val CyanOnPrimary = Color(0xFF041C2C)
val TextPrimary = Color(0xFFF8FAFC)
val TextMuted = Color(0xFF94A3B8)
val BorderSubtle = Color(0xFF283552)

private val CamSyncDarkColors = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = CyanOnPrimary,
    secondary = Color(0xFF7DD3FC),
    onSecondary = Color(0xFF041C2C),
    background = SlateBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = TextMuted,
    outline = BorderSubtle
)

@Composable
fun CamSyncTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CamSyncDarkColors,
        content = content
    )
}
