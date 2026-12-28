package com.huanchengfly.tieba.post.ui.common.theme.compose

import androidx.compose.ui.graphics.Color

val Purple200 = Color(0xFFBB86FC)
val Purple500 = Color(0xFF6200EE)
val Purple700 = Color(0xFF3700B3)
val Teal200 = Color(0xFF03DAC5)
val White = Color(0xFFFFFFFF)
val RedA700 = Color(0xFFD50000)
val OrangeA700 = Color(0xFFFF6D00)
val Yellow = Color(0xFFFFD600)
internal fun pixelColorScheme(dark: Boolean): androidx.compose.material3.ColorScheme =
    if (dark) androidx.compose.material3.darkColorScheme(
        primary = Color(0xFFD0BCFF),
        secondaryContainer = Color(0xFF4A4458),
        surface = Color(0xFF141218),
        background = Color(0xFF141218),
        surfaceContainerLowest = Color(0xFF0F0D13),
        surfaceContainerLow = Color(0xFF1D1B20),
        surfaceContainer = Color(0xFF211F26),
        surfaceContainerHigh = Color(0xFF2B2930),
        surfaceContainerHighest = Color(0xFF36343B),
    ) else androidx.compose.material3.lightColorScheme(
        primary = Color(0xFF6750A4),
        surface = Color(0xFFFEF7FF),
        background = Color(0xFFFEF7FF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F2FA),
        surfaceContainer = Color(0xFFF3EDF7),
        surfaceContainerHigh = Color(0xFFECE6F0),
        surfaceContainerHighest = Color(0xFFE6E0E9),
    )
