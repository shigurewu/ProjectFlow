package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Keep font fallback on Android. The profile's family is applied by FlowTheme.
private fun glassText(size: Int, line: Int, weight: FontWeight, tracking: Float = 0f) =
    TextStyle(fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = tracking.sp)

internal fun glassTypeScale() = Typography(
    displayLarge = glassText(44, 52, FontWeight.Bold, -.55f),
    displayMedium = glassText(38, 46, FontWeight.Bold, -.45f),
    displaySmall = glassText(34, 41, FontWeight.Bold, -.40f),
    headlineLarge = glassText(30, 37, FontWeight.Bold, -.35f),
    headlineMedium = glassText(28, 34, FontWeight.Bold, -.30f),
    headlineSmall = glassText(22, 28, FontWeight.Bold, -.20f),
    titleLarge = glassText(20, 25, FontWeight.SemiBold, -.18f),
    titleMedium = glassText(17, 22, FontWeight.SemiBold, -.12f),
    titleSmall = glassText(15, 20, FontWeight.SemiBold, -.08f),
    bodyLarge = glassText(17, 22, FontWeight.Normal),
    bodyMedium = glassText(15, 20, FontWeight.Normal),
    bodySmall = glassText(13, 18, FontWeight.Normal),
    labelLarge = glassText(15, 20, FontWeight.Medium),
    labelMedium = glassText(12, 16, FontWeight.Medium),
    labelSmall = glassText(11, 14, FontWeight.Medium),
)
