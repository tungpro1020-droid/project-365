package com.project365.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF09090B)
val CardDark = Color(0xFF141417)
val CardBorder = Color(0xFF27272A)
val SurfaceMuted = Color(0xFF1E1E22)
val TextPrimary = Color(0xFFFAFAFA)
val TextSecondary = Color(0xFFA1A1AA)
val TextMuted = Color(0xFF71717A)

val FireOrange = Color(0xFFF97316)
val AmberGlow = Color(0xFFFBBF24)
val Emerald = Color(0xFF34D399)
val SkyBlue = Color(0xFF38BDF8)
val DangerRed = Color(0xFFEF4444)

private val Project365ColorScheme = darkColorScheme(
    primary = FireOrange,
    onPrimary = Color.White,
    secondary = AmberGlow,
    onSecondary = Color.Black,
    tertiary = Emerald,
    background = BgDark,
    onBackground = TextPrimary,
    surface = CardDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder,
    error = DangerRed
)

@Composable
fun Project365Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Project365ColorScheme,
        content = content
    )
}
