package com.huanchengfly.tieba.post.ui.common.theme.compose

import androidx.compose.material.Typography
import androidx.compose.ui.text.font.FontWeight

/** Resolve legacy slots after the active design and custom font have been applied. */
internal fun androidx.compose.material3.Typography.legacySlots() = Typography(
    h1 = displayLarge,
    h2 = displayMedium,
    h3 = displaySmall,
    h4 = headlineLarge,
    h5 = headlineSmall,
    h6 = titleLarge,
    subtitle1 = titleMedium.copy(fontWeight = FontWeight.SemiBold),
    subtitle2 = titleSmall,
    body1 = bodyLarge,
    body2 = bodyMedium,
    button = labelLarge,
    caption = labelMedium.copy(fontWeight = FontWeight.Normal),
    overline = labelSmall,
)
