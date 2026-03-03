package com.gradeengine.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.gradeengine.R

// ─── Google Fonts ────────────────────────────────────────────────────────────

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val InterFamily = FontFamily(
    Font(googleFont = GoogleFont("Inter"), fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Inter"), fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("Inter"), fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = GoogleFont("Inter"), fontProvider = provider, weight = FontWeight.Bold),
)

// ─── Grade-Aware Color Palettes ──────────────────────────────────────────────

data class GradePalette(
    val orb1: Color,
    val orb2: Color,
    val orb3: Color,
    val accent: Color
)

val GradePaletteA = GradePalette(
    orb1   = Color(0xFF00C9A7),
    orb2   = Color(0xFF00897B),
    orb3   = Color(0xFF1DE9B6),
    accent = Color(0xFF00E5A0)
)
val GradePaletteB = GradePalette(
    orb1   = Color(0xFF3F5EFB),
    orb2   = Color(0xFF5C6BC0),
    orb3   = Color(0xFF42A5F5),
    accent = Color(0xFF5C9DFF)
)
val GradePaletteC = GradePalette(
    orb1   = Color(0xFF9B59B6),
    orb2   = Color(0xFF7B1FA2),
    orb3   = Color(0xFFCE93D8),
    accent = Color(0xFFBA68C8)
)
val GradePaletteD = GradePalette(
    orb1   = Color(0xFFFF8F00),
    orb2   = Color(0xFFF4511E),
    orb3   = Color(0xFFFFCC02),
    accent = Color(0xFFFFAB40)
)
val GradePaletteF = GradePalette(
    orb1   = Color(0xFFC62828),
    orb2   = Color(0xFFB71C1C),
    orb3   = Color(0xFFEF5350),
    accent = Color(0xFFFF5252)
)

fun paletteForGrade(pct: Double): GradePalette = when {
    pct >= 90.0 -> GradePaletteA
    pct >= 80.0 -> GradePaletteB
    pct >= 70.0 -> GradePaletteC
    pct >= 60.0 -> GradePaletteD
    else        -> GradePaletteF
}

// ─── Color Scheme ────────────────────────────────────────────────────────────

val DarkColorScheme = darkColorScheme(
    background        = Color(0xFF060812),
    surface           = Color.Transparent,
    onBackground      = Color.White,
    onSurface         = Color.White,
    primary           = Color(0xFF5C9DFF),
    onPrimary         = Color.White,
    secondary         = Color(0xFF00E5A0),
    onSecondary       = Color(0xFF060812),
    tertiary          = Color(0xFFBA68C8),
    error             = Color(0xFFFF5252),
    outline           = Color.White.copy(alpha = 0.15f),
)

// ─── Local Palette Provider ──────────────────────────────────────────────────

val LocalGradePalette = staticCompositionLocalOf { GradePaletteB }

@Composable
fun GlassGradeTheme(
    palette: GradePalette = GradePaletteB,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalGradePalette provides palette) {
        MaterialTheme(
            colorScheme = DarkColorScheme,
            typography  = GlassTypography,
            content     = content
        )
    }
}

// ─── Typography ──────────────────────────────────────────────────────────────

val GlassTypography = androidx.compose.material3.Typography(
    displayLarge  = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Bold, fontSize = 57.sp, letterSpacing = (-0.25).sp),
    displayMedium = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Bold, fontSize = 45.sp),
    headlineLarge = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 32.sp),
    headlineMedium= TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 28.sp),
    titleLarge    = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    titleMedium   = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Medium, fontSize = 16.sp),
    bodyLarge     = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium    = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    labelLarge    = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    labelSmall    = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.5.sp),
)
