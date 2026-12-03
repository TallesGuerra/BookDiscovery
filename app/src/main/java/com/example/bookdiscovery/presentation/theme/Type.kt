package com.example.bookdiscovery.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.bookdiscovery.R

val CrimsonPro = FontFamily(
    Font(R.font.crimson_pro_semibold, FontWeight.SemiBold),
)

val Lato = FontFamily(
    Font(R.font.lato, FontWeight.Normal),
    Font(R.font.lato_bold, FontWeight.SemiBold), // Lato do Google Fonts não tem 600
    Font(R.font.lato_bold, FontWeight.Bold),
)

val SplineSansMono = FontFamily(
    Font(R.font.spline_sans_mono_medium, FontWeight.Medium),
)

private val Serif = TextStyle(fontFamily = CrimsonPro, fontWeight = FontWeight.SemiBold)
private val Sans = TextStyle(fontFamily = Lato, letterSpacing = 0.sp)

internal val AppTypography = Typography(
    displayLarge = Serif.copy(fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.25).sp),
    headlineLarge = Serif.copy(fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.2).sp),
    headlineMedium = Serif.copy(fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.15).sp),
    titleLarge = Serif.copy(fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = Sans.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = Sans.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = Sans.copy(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = Sans.copy(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = Sans.copy(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = Sans.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = Sans.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = Sans.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 14.sp),
)

/** ISBN, ano, páginas, progresso. */
val MonoMedium = TextStyle(
    fontFamily = SplineSansMono,
    fontWeight = FontWeight.Medium,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    fontFeatureSettings = "tnum",
)

val MonoSmall = MonoMedium.copy(fontSize = 12.sp, lineHeight = 16.sp)