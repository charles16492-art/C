package com.docflow.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp

val DmSans = FontFamily(Font(R.font.dmsans, weight = FontWeight.Normal))
val Newsreader = FontFamily(Font(R.font.newsreader, weight = FontWeight.Normal))

class Pal(
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val soft: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val ink: Color,
    val onInk: Color,
    val accent: Color,
    val onAccent: Color,
    val danger: Color,
    val done: Color
)

val LightPal = Pal(
    dark = false,
    bg = Color(0xFFF5F4ED),
    surface = Color(0xFFFAF9F5),
    soft = Color(0xFFECEADF),
    border = Color(0xFFE5E2D6),
    text = Color(0xFF1F1E1D),
    muted = Color(0xFF7A786F),
    ink = Color(0xFF2B2A28),
    onInk = Color(0xFFFAF9F5),
    accent = Color(0xFFC6613F),
    onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFB5483A),
    done = Color(0xFF3A3936)
)

val DarkPal = Pal(
    dark = true,
    bg = Color(0xFF1F1E1D),
    surface = Color(0xFF2A2927),
    soft = Color(0xFF353432),
    border = Color(0xFF3F3E3A),
    text = Color(0xFFF5F4ED),
    muted = Color(0xFFA3A199),
    ink = Color(0xFFF0EEE6),
    onInk = Color(0xFF1F1E1D),
    accent = Color(0xFFC6613F),
    onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFE0796A),
    done = Color(0xFF1A1918)
)

val LocalPal = staticCompositionLocalOf { LightPal }

@Composable
fun pal(): Pal = LocalPal.current

private val AppTypography = Typography(
    bodyLarge = TextStyle(fontFamily = DmSans, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = DmSans, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = DmSans, fontSize = 12.sp),
    titleLarge = TextStyle(fontFamily = Newsreader, fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontFamily = DmSans, fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
    labelLarge = TextStyle(fontFamily = DmSans, fontSize = 14.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun DocTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val p = if (dark) DarkPal else LightPal
    val scheme = if (dark) {
        darkColorScheme(
            primary = p.ink, onPrimary = p.onInk,
            background = p.bg, surface = p.surface,
            onSurface = p.text, onBackground = p.text
        )
    } else {
        lightColorScheme(
            primary = p.ink, onPrimary = p.onInk,
            background = p.bg, surface = p.surface,
            onSurface = p.text, onBackground = p.text
        )
    }
    val d = LocalDensity.current
    val capped = Density(d.density, d.fontScale.coerceAtMost(1.1f))
    CompositionLocalProvider(LocalPal provides p, LocalDensity provides capped) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography, content = content)
    }
}
