package com.linuxlingo.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.R

/** Texto de interfaz y lectura. */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_semibold, FontWeight.SemiBold)
)

/** Comandos, salidas de terminal, cifras y títulos de marca. */
val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_bold, FontWeight.Bold)
)

private fun inter(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp
)

private fun mono(size: Int, line: Int) = TextStyle(
    fontFamily = JetBrainsMono,
    fontWeight = FontWeight.Bold,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = (-0.5).sp
)

val LinuxTypography = Typography(
    displaySmall = mono(32, 38),
    headlineLarge = mono(28, 34),
    headlineMedium = mono(24, 31),
    headlineSmall = mono(20, 27),
    titleLarge = inter(20, 28, FontWeight.SemiBold),
    titleMedium = inter(16, 22, FontWeight.SemiBold),
    titleSmall = inter(14, 20, FontWeight.SemiBold),
    bodyLarge = inter(16, 24),
    bodyMedium = inter(14, 21),
    bodySmall = inter(12, 17),
    labelLarge = inter(15, 20, FontWeight.SemiBold),
    labelMedium = inter(12, 16, FontWeight.SemiBold),
    labelSmall = inter(11, 14, FontWeight.SemiBold)
)
