package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import com.kyant.shapes.RoundedRectangle as ContinuousRoundedRectangle
import com.kyant.shapes.UnevenRoundedRectangle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.material3.Typography
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.sp
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedColors


internal val LocalFlowDesign = androidx.compose.runtime.staticCompositionLocalOf { FlowDesign.Pixel }

internal fun ColorScheme.pixelHeader(scrollFraction: Float, toolbar: Color = surface): Color = when {
    toolbar != surface && toolbar != surfaceContainerHigh -> toolbar
    scrollFraction <= 0f -> surface
    scrollFraction >= 1f -> surfaceContainerHigh
    else -> lerp(surface, surfaceContainerHigh, scrollFraction)
}

private class ContinuousCornerShape(
    topStart: CornerSize,
    topEnd: CornerSize = topStart,
    bottomEnd: CornerSize = topStart,
    bottomStart: CornerSize = topStart,
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {
    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ): ContinuousCornerShape = ContinuousCornerShape(topStart, topEnd, bottomEnd, bottomStart)

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline {
        // CornerBasedShape has already resolved each radius to pixels.
        val shape = if (topStart == topEnd && topStart == bottomEnd && topStart == bottomStart) {
            ContinuousRoundedRectangle(topStart.dp)
        } else {
            UnevenRoundedRectangle(topStart.dp, topEnd.dp, bottomEnd.dp, bottomStart.dp)
        }
        return shape.createOutline(size, layoutDirection, Density(1f))
    }
}

internal object FlowGlassShapes {
    private val controlRadius = 14.dp
    val control: CornerBasedShape = ContinuousCornerShape(CornerSize(controlRadius))
    val segment: CornerBasedShape = ContinuousCornerShape(CornerSize(controlRadius - FlowSpacing.segmentInset))
    val item: CornerBasedShape = ContinuousCornerShape(CornerSize(20.dp))
    val group: CornerBasedShape = ContinuousCornerShape(CornerSize(24.dp))
    val panel: CornerBasedShape = ContinuousCornerShape(CornerSize(32.dp))
    val material = Shapes(
        extraSmall = ContinuousCornerShape(CornerSize(8.dp)),
        small = control,
        medium = item,
        large = group,
        extraLarge = panel,
    )
}

internal object FlowShapes {
    val extraSmall = RoundedCornerShape(4.dp)
    val small = RoundedCornerShape(8.dp)
    val control = RoundedCornerShape(12.dp)
    val pill = CircleShape
    val item = RoundedCornerShape(16.dp)
    val discovery = item
    val postMedia = item
    val group = RoundedCornerShape(24.dp)
    val panel = RoundedCornerShape(28.dp)
    val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val material = Shapes(
        extraSmall = extraSmall, small = small, medium = control, large = item, extraLarge = panel,
    )
}

internal object FlowSpacing {
    val small = 4.dp
    val medium = 8.dp
    val gutter = 16.dp
    val postPadding = 12.dp
    val postAvatar = 36.dp
    val replyAvatar = 32.dp
    val touch = 48.dp
    val control = 40.dp
    val segmentInset = 3.dp
    val segmentHeight = 36.dp
    val toolbar = 56.dp
    val navWidth = 64.dp
    val navHeight = 32.dp
    val navBar = 56.dp
    val mediaGap = 3.dp
    val replyRail = 2.dp
    val replyGutter = 12.dp
    val replyCardPadding = 10.dp
    val replyOuterPadding = 3.dp
    val replyFilterGutter = 20.dp
    val replyFilterInset = 8.dp
    val replyFilterDividerHeight = 18.dp
    val replyQuotePadding = 14.dp
    val replyQuoteVerticalPadding = 6.dp
    val replyQuoteRadius = RoundedCornerShape(14.dp)
    val dialogListMax = 320.dp
}

internal enum class FlowListLayout(private val pixelCardShape: CornerBasedShape, val cardSpacing: androidx.compose.ui.unit.Dp) {
    Compact(FlowShapes.item, FlowSpacing.medium),
    Comfortable(FlowShapes.group, FlowSpacing.postPadding);

    val cardShape: CornerBasedShape
        @Composable get() = when {
            LocalFlowDesign.current == FlowDesign.Pixel -> pixelCardShape
            this == Compact -> FlowGlassShapes.item
            else -> FlowGlassShapes.group
        }
}

internal val LocalFlowListLayout = androidx.compose.runtime.staticCompositionLocalOf { FlowListLayout.Compact }

internal val LocalFlowFeedback = androidx.compose.runtime.staticCompositionLocalOf { true }

internal object FlowPostType {
    val title = 19.sp
    val forum = 15.sp
    val body = 14.sp
    val bodyLine = 18.9.sp
    val metadata = 12.sp
    val badge = 11.sp
}

private val defaultTypography = Typography()
private val pixelTypography = Typography(
    titleLarge = defaultTypography.titleLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
    bodyMedium = defaultTypography.bodyMedium.copy(fontSize = FlowPostType.body, lineHeight = FlowPostType.bodyLine),
    labelMedium = defaultTypography.labelMedium.copy(fontSize = FlowPostType.metadata),
)

private val glassTypography = glassTypeScale()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FlowTheme(
    colors: ExtendedColors,
    dynamicScheme: ColorScheme? = null,
    family: FontFamily? = null,
    content: @Composable () -> Unit,
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val flowTypography = if (glass) glassTypography else pixelTypography
    val base = dynamicScheme ?: if (colors.isNightMode) darkColorScheme() else lightColorScheme()
    // Pixel already has the full M3 palette. Adapt only the legacy or Glass roles.
    val scheme = if (!glass && dynamicScheme != null) dynamicScheme else base.copy(
        primary = colors.primary,
        onPrimary = colors.onPrimary,
        primaryContainer = colors.primaryContainer.takeIf { it != Color.Unspecified } ?: colors.chip,
        onPrimaryContainer = colors.onPrimaryContainer.takeIf { it != Color.Unspecified } ?: colors.onChip,
        secondary = dynamicScheme?.secondary ?: colors.accent,
        onSecondary = dynamicScheme?.onSecondary ?: colors.onAccent,
        secondaryContainer = colors.secondaryContainer.takeIf { it != Color.Unspecified } ?: colors.chip,
        onSecondaryContainer = colors.onSecondaryContainer.takeIf { it != Color.Unspecified } ?: colors.onChip,
        tertiary = base.tertiary,
        onTertiary = base.onTertiary,
        background = colors.background,
        onBackground = colors.text,
        surface = colors.background,
        onSurface = colors.text,
        onSurfaceVariant = colors.textSecondary,
        surfaceContainerLow = dynamicScheme?.surfaceContainerLow ?: colors.card,
        surfaceContainer = dynamicScheme?.surfaceContainer ?: colors.bottomBarSurface,
        surfaceContainerHigh = dynamicScheme?.surfaceContainerHigh ?: colors.floorCard,
        surfaceContainerHighest = dynamicScheme?.surfaceContainerHighest ?: colors.chip,
        surfaceContainerLowest = dynamicScheme?.surfaceContainerLowest ?: colors.background,
        outline = colors.textDisabled,
        outlineVariant = colors.divider,
    )
    val typography = remember(family, flowTypography) {
        if (family == null) flowTypography else flowTypography.copy(
        displayLarge = flowTypography.displayLarge.copy(fontFamily = family),
        displayMedium = flowTypography.displayMedium.copy(fontFamily = family),
        displaySmall = flowTypography.displaySmall.copy(fontFamily = family),
        headlineLarge = flowTypography.headlineLarge.copy(fontFamily = family),
        headlineMedium = flowTypography.headlineMedium.copy(fontFamily = family),
        headlineSmall = flowTypography.headlineSmall.copy(fontFamily = family),
        titleLarge = flowTypography.titleLarge.copy(fontFamily = family),
        titleMedium = flowTypography.titleMedium.copy(fontFamily = family),
        titleSmall = flowTypography.titleSmall.copy(fontFamily = family),
        bodyLarge = flowTypography.bodyLarge.copy(fontFamily = family),
        bodyMedium = flowTypography.bodyMedium.copy(fontFamily = family),
        bodySmall = flowTypography.bodySmall.copy(fontFamily = family),
        labelLarge = flowTypography.labelLarge.copy(fontFamily = family),
        labelMedium = flowTypography.labelMedium.copy(fontFamily = family),
        labelSmall = flowTypography.labelSmall.copy(fontFamily = family),
        )
    }
    val ripple = remember(scheme.primary) {
        RippleConfiguration(scheme.primary, RippleAlpha(0.10f, 0.10f, 0.10f, 0.10f))
    }
    CompositionLocalProvider(LocalRippleConfiguration provides if (!glass && LocalFlowFeedback.current) ripple else null) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            shapes = if (glass) FlowGlassShapes.material else FlowShapes.material,
            content = content,
        )
    }
}
