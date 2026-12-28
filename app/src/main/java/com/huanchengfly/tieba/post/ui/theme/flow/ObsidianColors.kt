package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.ui.graphics.Color
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedColors

// Both modes share a black reading canvas. AMOLED keeps large groups closer to black.
internal fun ExtendedColors.withObsidianSurfaces(
    amoled: Boolean,
    useBrandAccent: Boolean,
    softText: Boolean,
): ExtendedColors {
    val canvas = Color.Black
    val surface = if (amoled) Color(0xFF111113) else Color(0xFF1C1C1E)
    val raised = if (amoled) Color(0xFF1B1B1E) else Color(0xFF29292D)
    val control = if (amoled) Color(0xFF28282D) else Color(0xFF34343A)
    val body = if (softText) Color(0xFFE8E8ED) else Color(0xFFF5F5FA)
    val secondary = Color(0xFFA4A4AD)
    val muted = Color(0xFF73737C)
    val highlight = if (useBrandAccent) Color(0xFF3185FA) else primary
    val onHighlight = if (useBrandAccent) Color(0xFF081528) else onPrimary

    return copy(
        primary = highlight,
        onPrimary = onHighlight,
        accent = if (useBrandAccent) highlight else accent,
        onAccent = if (useBrandAccent) onHighlight else onAccent,
        primaryContainer = if (useBrandAccent) control else primaryContainer,
        onPrimaryContainer = if (useBrandAccent) body else onPrimaryContainer,
        secondaryContainer = if (useBrandAccent) control else secondaryContainer,
        onSecondaryContainer = if (useBrandAccent) body else onSecondaryContainer,
        background = canvas,
        windowBackground = canvas,
        card = surface,
        floorCard = raised,
        chip = control,
        divider = control,
        placeholder = raised,
        indicator = highlight,
        topBar = canvas,
        onTopBar = body,
        onTopBarSecondary = secondary,
        onTopBarActive = highlight,
        topBarSurface = control,
        onTopBarSurface = body,
        bottomBar = surface,
        bottomBarSurface = surface,
        onBottomBarSurface = body,
        onChip = body,
        text = body,
        textSecondary = secondary,
        textDisabled = muted,
        unselected = secondary,
    )
}
