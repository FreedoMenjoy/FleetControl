package com.fleetcontrol.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.fleetcontrol.app.R

val OnestFamily = FontFamily(
    Font(R.font.onest_regular, FontWeight.Normal),
    Font(R.font.onest_medium, FontWeight.Medium),
    Font(R.font.onest_semibold, FontWeight.SemiBold),
    Font(R.font.onest_bold, FontWeight.Bold),
)

private fun onest(weight: FontWeight, size: Int, line: Int, spacing: Float = 0f) = TextStyle(
    fontFamily = OnestFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = spacing.sp,
)

object FcType {
    val display = onest(FontWeight.Bold, 28, 34, -0.5f)
    val numericL = onest(FontWeight.SemiBold, 20, 24, -0.2f)
    val titleL = onest(FontWeight.SemiBold, 22, 28, -0.3f)
    val titleM = onest(FontWeight.SemiBold, 18, 24, -0.2f)
    val titleS = onest(FontWeight.SemiBold, 16, 22)
    val labelM = onest(FontWeight.SemiBold, 15, 20)
    val bodyM = onest(FontWeight.Normal, 15, 22)
    val bodyMMedium = onest(FontWeight.Medium, 15, 22)
    val bodyS = onest(FontWeight.Normal, 13, 18)
    val labelS = onest(FontWeight.Medium, 12, 16, 0.2f)
    val overline = onest(FontWeight.SemiBold, 11, 14, 0.8f)
}

val FcTypography = Typography(
    displayLarge = FcType.display,
    displayMedium = FcType.display,
    displaySmall = FcType.display,
    headlineLarge = FcType.display,
    headlineMedium = FcType.display,
    headlineSmall = FcType.titleM,
    titleLarge = FcType.titleL,
    titleMedium = FcType.titleS,
    titleSmall = FcType.labelM,
    bodyLarge = FcType.bodyM,
    bodyMedium = FcType.bodyM,
    bodySmall = FcType.bodyS,
    labelLarge = FcType.labelM,
    labelMedium = FcType.labelS,
    labelSmall = FcType.overline,
)
