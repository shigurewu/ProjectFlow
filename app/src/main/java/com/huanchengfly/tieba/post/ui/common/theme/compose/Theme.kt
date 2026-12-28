package com.huanchengfly.tieba.post.ui.common.theme.compose

import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Colors
import androidx.compose.material.ContentAlpha
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import com.huanchengfly.tieba.post.ui.theme.flow.GlassEffect
import com.huanchengfly.tieba.post.ui.theme.flow.GlassEffects
import com.huanchengfly.tieba.post.ui.theme.flow.GlassRegion
import androidx.datastore.preferences.core.stringPreferencesKey
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.readablePreferences
import com.huanchengfly.tieba.post.valueOrDefault
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import com.huanchengfly.tieba.post.textScaleSettingsAsState
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesignKey
import com.huanchengfly.tieba.post.ui.theme.flow.LegacyFontKey
import com.huanchengfly.tieba.post.ui.theme.flow.LegacyLayoutKey
import com.huanchengfly.tieba.post.ui.theme.flow.LegacyFeedbackKey
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.utils.DEFAULT_SEED_COLOR
import com.huanchengfly.tieba.post.utils.ThemeUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.huanchengfly.tieba.post.utils.parseColorHexOrNull
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import com.materialkolor.hct.Hct
import com.materialkolor.ktx.from
import com.materialkolor.ktx.toneColor
import com.materialkolor.palettes.TonalPalette as MaterialTonalPalette
import com.materialkolor.ktx.toColor
import com.materialkolor.ktx.toHct


@Stable
data class ExtendedColors(
    val theme: String,
    val isNightMode: Boolean,
    val primary: Color = Color.Unspecified,
    val onPrimary: Color = Color.Unspecified,
    val accent: Color = Color.Unspecified,
    val onAccent: Color = Color.Unspecified,
    val primaryContainer: Color = Color.Unspecified,
    val onPrimaryContainer: Color = Color.Unspecified,
    val secondaryContainer: Color = Color.Unspecified,
    val onSecondaryContainer: Color = Color.Unspecified,
    val topBar: Color = Color.Unspecified,
    val onTopBar: Color = Color.Unspecified,
    val onTopBarSecondary: Color = Color.Unspecified,
    val onTopBarActive: Color = Color.Unspecified,
    val topBarSurface: Color = Color.Unspecified,
    val onTopBarSurface: Color = Color.Unspecified,
    val bottomBar: Color = Color.Unspecified,
    val bottomBarSurface: Color = Color.Unspecified,
    val onBottomBarSurface: Color = Color.Unspecified,
    val text: Color = Color.Unspecified,
    val textSecondary: Color = Color.Unspecified,
    val textDisabled: Color = Color.Unspecified,
    val background: Color = Color.Unspecified,
    val chip: Color = Color.Unspecified,
    val onChip: Color = Color.Unspecified,
    val unselected: Color = Color.Unspecified,
    val card: Color = Color.Unspecified,
    val floorCard: Color = Color.Unspecified,
    val divider: Color = Color.Unspecified,
    val shadow: Color = Color.Unspecified,
    val indicator: Color = Color.Unspecified,
    val windowBackground: Color = Color.Unspecified,
    val placeholder: Color = Color.Unspecified,
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        ThemeUtil.THEME_DEFAULT,
        false,
    )
}

@SuppressLint("ConflictingOnColor")
fun getColorPalette(
    darkTheme: Boolean,
    extendedColors: ExtendedColors
): Colors {
    val base = if (darkTheme) darkColors() else lightColors()
    return base.copy(
        primary = extendedColors.primary,
        onPrimary = extendedColors.onPrimary,
        primaryVariant = extendedColors.primaryContainer.takeUnless { it == Color.Unspecified } ?: extendedColors.primary,
        secondary = extendedColors.accent,
        onSecondary = extendedColors.onAccent,
        secondaryVariant = extendedColors.secondaryContainer.takeUnless { it == Color.Unspecified } ?: extendedColors.accent,
        background = extendedColors.background,
        onBackground = extendedColors.text,
        surface = extendedColors.card,
        onSurface = extendedColors.text,
    )
}

@Composable
private fun getDynamicColor(
    theme: String,
    tonalPalette: TonalPalette,
): ExtendedColors {
    val isDarkColorPalette = ThemeUtil.isNightMode(theme)
    return if (isDarkColorPalette) {
        if (theme == ThemeUtil.THEME_AMOLED_DARK) {
            getBlackDarkDynamicColor(tonalPalette)
        } else {
            getDarkDynamicColor(tonalPalette)
        }
    } else {
        getLightDynamicColor(tonalPalette)
    }
}

@Composable
private fun getDynamicTopBarColor(
    tonalPalette: TonalPalette,
    isNightMode: Boolean = false,
): Color {
    val topBarUsePrimaryColor =
        LocalContext.current.appPreferences.toolbarPrimaryColor
    val primaryColor = tonalPalette.primary40
    val backgroundColor = tonalPalette.neutralVariant99
    return if (topBarUsePrimaryColor) {
        primaryColor
    } else {
        backgroundColor
    }
}

@Composable
private fun getDynamicOnTopBarColor(
    tonalPalette: TonalPalette,
): Color {
    val topBarUsePrimaryColor =
        LocalContext.current.appPreferences.toolbarPrimaryColor
    val onPrimaryColor = tonalPalette.primary100
    val onBackgroundColor = tonalPalette.neutralVariant10
    return if (topBarUsePrimaryColor) {
        onPrimaryColor
    } else {
        onBackgroundColor
    }
}

@Composable
private fun getDynamicOnTopBarSecondaryColor(
    tonalPalette: TonalPalette,
    isNightMode: Boolean = false,
): Color {
    val topBarUsePrimaryColor =
        LocalContext.current.appPreferences.toolbarPrimaryColor
    val primaryColor = tonalPalette.primary80
    val backgroundColor = tonalPalette.neutralVariant40
    return if (topBarUsePrimaryColor) {
        primaryColor
    } else {
        backgroundColor
    }
}

@Composable
private fun getDynamicOnTopBarActiveColor(
    tonalPalette: TonalPalette,
): Color {
    val topBarUsePrimaryColor =
        LocalContext.current.appPreferences.toolbarPrimaryColor
    val primaryColor = tonalPalette.primary100
    val backgroundColor = tonalPalette.neutralVariant0
    return if (topBarUsePrimaryColor) {
        primaryColor
    } else {
        backgroundColor
    }
}

@Composable
private fun getDynamicTopBarSurfaceColor(
    tonalPalette: TonalPalette,
): Color {
    val topBarUsePrimaryColor =
        LocalContext.current.appPreferences.toolbarPrimaryColor
    val primaryColor = tonalPalette.primary90
    val backgroundColor = tonalPalette.neutralVariant95
    return if (topBarUsePrimaryColor) {
        primaryColor
    } else {
        backgroundColor
    }
}

@Composable
private fun getDynamicOnTopBarSurfaceColor(
    tonalPalette: TonalPalette,
): Color {
    val topBarUsePrimaryColor =
        LocalContext.current.appPreferences.toolbarPrimaryColor
    val primaryColor = tonalPalette.primary10
    val backgroundColor = tonalPalette.neutralVariant30
    return if (topBarUsePrimaryColor) {
        primaryColor
    } else {
        backgroundColor
    }
}

@Composable
private fun getLightDynamicColor(tonalPalette: TonalPalette): ExtendedColors {
    return ExtendedColors(
        theme = "dynamic",
        isNightMode = false,
        primary = tonalPalette.primary40,
        onPrimary = tonalPalette.primary100,
        accent = tonalPalette.secondary40,
        onAccent = tonalPalette.secondary100,
        topBar = getDynamicTopBarColor(tonalPalette),
        onTopBar = getDynamicOnTopBarColor(tonalPalette),
        onTopBarSecondary = getDynamicOnTopBarSecondaryColor(tonalPalette),
        onTopBarActive = getDynamicOnTopBarActiveColor(tonalPalette),
        topBarSurface = getDynamicTopBarSurfaceColor(tonalPalette),
        onTopBarSurface = getDynamicOnTopBarSurfaceColor(tonalPalette),
        bottomBar = tonalPalette.neutralVariant99,
        bottomBarSurface = tonalPalette.neutralVariant95,
        onBottomBarSurface = tonalPalette.neutralVariant30,
        text = tonalPalette.neutralVariant10,
        textSecondary = tonalPalette.neutralVariant40,
        textDisabled = tonalPalette.neutralVariant70,
        background = tonalPalette.neutralVariant99,
        chip = tonalPalette.neutralVariant95,
        onChip = tonalPalette.neutralVariant40,
        unselected = tonalPalette.neutralVariant60,
        card = lerp(tonalPalette.neutralVariant99, tonalPalette.neutralVariant95, 0.65f),
        floorCard = lerp(tonalPalette.neutralVariant95, tonalPalette.neutralVariant90, 0.35f),
        divider = tonalPalette.neutralVariant95,
        shadow = tonalPalette.neutralVariant90,
        indicator = tonalPalette.neutralVariant95,
        windowBackground = tonalPalette.neutralVariant99,
        placeholder = tonalPalette.neutralVariant100,
    )
}

@Composable
private fun getDarkDynamicColor(tonalPalette: TonalPalette): ExtendedColors {
    return ExtendedColors(
        theme = "dynamic",
        isNightMode = true,
        primary = tonalPalette.primary80,
        onPrimary = tonalPalette.primary10,
        accent = tonalPalette.secondary80,
        onAccent = tonalPalette.secondary20,
        topBar = tonalPalette.neutralVariant10,
        onTopBar = tonalPalette.neutralVariant90,
        onTopBarSecondary = tonalPalette.neutralVariant70,
        onTopBarActive = tonalPalette.neutralVariant100,
        topBarSurface = tonalPalette.neutralVariant20,
        onTopBarSurface = tonalPalette.neutralVariant70,
        bottomBar = tonalPalette.neutralVariant10,
        bottomBarSurface = tonalPalette.neutralVariant20,
        onBottomBarSurface = tonalPalette.neutralVariant70,
        text = tonalPalette.neutralVariant90,
        textSecondary = tonalPalette.neutralVariant70,
        textDisabled = tonalPalette.neutralVariant50,
        background = tonalPalette.neutralVariant10,
        chip = tonalPalette.neutralVariant20,
        onChip = tonalPalette.neutralVariant60,
        unselected = tonalPalette.neutralVariant40,
        card = tonalPalette.neutralVariant20,
        floorCard = tonalPalette.neutralVariant20,
        divider = tonalPalette.neutralVariant20,
        shadow = tonalPalette.neutralVariant20,
        indicator = tonalPalette.neutralVariant10,
        windowBackground = tonalPalette.neutralVariant10,
        placeholder = tonalPalette.neutralVariant50,
    )
}

@Composable
private fun getBlackDarkDynamicColor(tonalPalette: TonalPalette): ExtendedColors {
    return ExtendedColors(
        theme = "dynamic",
        isNightMode = true,
        primary = tonalPalette.primary80,
        onPrimary = tonalPalette.primary10,
        accent = tonalPalette.secondary80,
        onAccent = tonalPalette.secondary20,
        topBar = tonalPalette.neutralVariant0,
        onTopBar = tonalPalette.neutralVariant90,
        onTopBarSecondary = tonalPalette.neutralVariant70,
        onTopBarActive = tonalPalette.neutralVariant100,
        topBarSurface = tonalPalette.neutralVariant10,
        onTopBarSurface = tonalPalette.neutralVariant70,
        bottomBar = tonalPalette.neutralVariant0,
        bottomBarSurface = tonalPalette.neutralVariant10,
        onBottomBarSurface = tonalPalette.neutralVariant70,
        text = tonalPalette.neutralVariant90,
        textSecondary = tonalPalette.neutralVariant70,
        textDisabled = tonalPalette.neutralVariant50,
        background = tonalPalette.neutralVariant0,
        chip = tonalPalette.neutralVariant10,
        onChip = tonalPalette.neutralVariant50,
        unselected = tonalPalette.neutralVariant40,
        card = tonalPalette.neutralVariant10,
        floorCard = tonalPalette.neutralVariant10,
        divider = tonalPalette.neutralVariant10,
        shadow = tonalPalette.neutralVariant10,
        indicator = tonalPalette.neutralVariant10,
        windowBackground = tonalPalette.neutralVariant0,
        placeholder = tonalPalette.neutralVariant50,
    )
}

@Composable
private fun getThemeColorForTheme(theme: String): ExtendedColors {
    val context = LocalContext.current
    val nowTheme = ThemeUtil.getCurrentTheme(theme)
    val textColor =
        Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorText, nowTheme))
    val bottomBarColor =
        Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorNavBar, nowTheme))
    return ExtendedColors(
        theme = nowTheme,
        isNightMode = ThemeUtil.isNightMode(nowTheme),
        primary = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorNewPrimary,
                nowTheme
            )
        ),
        onPrimary = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorOnAccent,
                nowTheme
            )
        ),
        accent = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorAccent, nowTheme)),
        onAccent = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorOnAccent, nowTheme)),
        topBar = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorToolbar, nowTheme)),
        onTopBar = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorToolbarItem,
                nowTheme
            )
        ),
        onTopBarSecondary = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorToolbarItemSecondary,
                nowTheme
            )
        ),
        onTopBarActive = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorToolbarItemActive,
                nowTheme
            )
        ),
        topBarSurface = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorToolbarSurface,
                nowTheme
            )
        ),
        onTopBarSurface = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorOnToolbarSurface,
                nowTheme
            )
        ),
        bottomBar = bottomBarColor,
        bottomBarSurface = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorNavBarSurface,
                nowTheme
            )
        ),
        onBottomBarSurface = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorOnNavBarSurface,
                nowTheme
            )
        ),
        text = textColor.copy(alpha = ContentAlpha.high),
        textSecondary = textColor.copy(alpha = ContentAlpha.medium),
        textDisabled = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.color_text_disabled,
                nowTheme
            )
        ),
        background = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorBackground,
                nowTheme
            )
        ),
        chip = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorChip, nowTheme)),
        onChip = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorOnChip, nowTheme)),
        unselected = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorUnselected,
                nowTheme
            )
        ),
        card = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorCard, nowTheme)),
        floorCard = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorFloorCard,
                nowTheme
            )
        ),
        divider = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorDivider, nowTheme)),
        shadow = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.shadow_color, nowTheme)),
        indicator = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorIndicator,
                nowTheme
            )
        ),
        windowBackground = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorWindowBackground,
                nowTheme
            )
        ),
        placeholder = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorPlaceholder,
                nowTheme
            )
        ),
    )
}

/**
 * MD3 种子配色：从种子色 + DynamicSchemeVariant（高保真/内容/鲜明等）生成完整配色。
 */
internal val flowPaletteKey = stringPreferencesKey("theme_scheme_variant")

internal fun flowPaletteStyle(value: String): PaletteStyle = when (value) {
    "Vibrant", "Expressive", "Rainbow", "FruitSalad" -> PaletteStyle.Vibrant
    "Neutral", "Monochrome" -> PaletteStyle.Neutral
    else -> PaletteStyle.TonalSpot
}

internal fun flowColorScheme(
    seed: Color,
    variant: String,
    dark: Boolean,
    amoled: Boolean,
    systemScheme: androidx.compose.material3.ColorScheme? = null,
): androidx.compose.material3.ColorScheme {
    val style = flowPaletteStyle(variant)
    val defaultSeed = Color(0xFF6750A4)
    val styleSeed = systemScheme?.primary ?: if (seed == defaultSeed && style == PaletteStyle.Vibrant) Color(0xFF0B57D0) else seed
    val scheme = when {
        systemScheme != null && style == PaletteStyle.TonalSpot -> systemScheme
        systemScheme == null && seed == defaultSeed && style == PaletteStyle.TonalSpot -> pixelColorScheme(dark)
        else -> dynamicColorScheme(
            seedColor = styleSeed,
            isDark = dark,
            style = style,
            contrastLevel = if (style == PaletteStyle.Vibrant) 0.45 else 0.0,
        )
    }
    if (!dark || !amoled) return scheme
    fun dimContainer(color: Color) = androidx.compose.ui.graphics.lerp(color, Color.Black, 0.18f)
    return scheme.copy(
        surface = Color.Black,
        background = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = dimContainer(scheme.surfaceContainerLow),
        surfaceContainer = dimContainer(scheme.surfaceContainer),
        surfaceContainerHigh = dimContainer(scheme.surfaceContainerHigh),
        surfaceContainerHighest = dimContainer(scheme.surfaceContainerHighest),
    )
}

internal fun flowDisplayScheme(
    seed: Color,
    variant: String,
    dark: Boolean,
    amoled: Boolean,
    systemScheme: androidx.compose.material3.ColorScheme?,
): androidx.compose.material3.ColorScheme {
    val style = flowPaletteStyle(variant)
    val source = systemScheme?.primary ?: seed
    if (systemScheme == null && source == Color(0xFF6750A4) && style == PaletteStyle.TonalSpot && !(amoled && dark)) {
        return pixelColorScheme(dark)
    }

    // Give MaterialKolor a single neutral palette for the whole elevation scale.
    // Keep the wallpaper hue without adding colour to genuinely grey seeds.
    val hct = source.toHct()
    // Large surfaces need less colour than controls. Keep more of the wallpaper
    // hue at low luminance, where small differences are harder to distinguish.
    val chroma = when (style) {
        PaletteStyle.Neutral -> if (dark) 6.0 else 4.0
        PaletteStyle.Vibrant -> if (dark) 16.0 else 12.0
        else -> if (dark) 10.0 else 7.0
    }
    val neutral = Hct.from(hct.hue, minOf(chroma, hct.chroma), 50.0).toColor()
    val palette = dynamicColorScheme(
        seedColor = source,
        isDark = dark,
        isAmoled = dark && amoled,
        style = style,
        neutral = neutral,
        contrastLevel = if (style == PaletteStyle.Vibrant) .45 else 0.0,
    ) { scheme ->
        // Tone 100 is pure white for every seed. Keep the lowest layer above the
        // light canvas (tone 98), with a trace of the same wallpaper hue.
        if (dark) scheme else scheme.copy(surfaceContainerLowest = MaterialTonalPalette.from(neutral).toneColor(99))
    }
    if (systemScheme == null || style != PaletteStyle.TonalSpot) return palette
    // Android's system colours remain authoritative for the accent pairs.
    return systemScheme.copy(
        surface = palette.surface, background = palette.background,
        surfaceDim = palette.surfaceDim, surfaceBright = palette.surfaceBright,
        onBackground = palette.onBackground, onSurface = palette.onSurface,
        onSurfaceVariant = palette.onSurfaceVariant, surfaceVariant = palette.surfaceVariant,
        surfaceContainerLowest = palette.surfaceContainerLowest,
        surfaceContainerLow = palette.surfaceContainerLow,
        surfaceContainer = palette.surfaceContainer,
        surfaceContainerHigh = palette.surfaceContainerHigh,
        surfaceContainerHighest = palette.surfaceContainerHighest,
    )
}

internal fun glassColorScheme(
    seed: Color,
    variant: String,
    dark: Boolean,
    amoled: Boolean,
    systemScheme: androidx.compose.material3.ColorScheme? = null,
): androidx.compose.material3.ColorScheme {
    val palette = flowColorScheme(seed, variant, dark, amoled, systemScheme)
    val frostBlue = systemScheme == null && seed == Color(0xFF4E9EF5)
        && flowPaletteStyle(variant) == PaletteStyle.TonalSpot
    val primary = when {
        !frostBlue -> palette.primary
        dark -> seed
        else -> Color(0xFF005BBF)
    }
    val onPrimary = when {
        !frostBlue -> palette.onPrimary
        dark -> Color(0xFF071E35)
        else -> Color.White
    }
    val background = when {
        !dark -> Color(0xFFF2F2F7)
        else -> Color.Black
    }
    val surface = if (dark) Color(0xFF1C1C1E) else Color.White
    val raised = if (dark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)
    val highest = if (dark) Color(0xFF3A3A3C) else Color(0xFFDCDCDF)
    val text = if (dark) Color.White else Color(0xFF161618)
    val secondary = if (dark) Color(0xFFAEAEB2) else Color(0xFF57575C)
    val outline = if (dark) Color(0xFF8E8E93) else Color(0xFF737378)
    val divider = if (dark) Color(0xFF424244) else Color(0xFFD1D1D6)
    return palette.copy(
        primary = primary,
        onPrimary = onPrimary,
        background = background,
        onBackground = text,
        surface = background,
        onSurface = text,
        onSurfaceVariant = secondary,
        surfaceVariant = raised,
        surfaceBright = if (dark) highest else surface,
        surfaceDim = if (dark) background else raised,
        surfaceContainerLowest = if (dark) background else surface,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = raised,
        surfaceContainerHighest = highest,
        outline = outline,
        outlineVariant = divider,
    )
}

private fun getMaterialColors(
    scheme: androidx.compose.material3.ColorScheme,
    isDark: Boolean,
    toolbarPrimaryColor: Boolean,
): ExtendedColors {
    val onSurfaceSecondary = scheme.onSurfaceVariant
    return ExtendedColors(
        theme = ThemeUtil.THEME_CUSTOM,
        isNightMode = isDark,
        primary = scheme.primary,
        onPrimary = scheme.onPrimary,
        accent = scheme.primary,
        onAccent = scheme.onPrimary,
        primaryContainer = scheme.primaryContainer,
        onPrimaryContainer = scheme.onPrimaryContainer,
        secondaryContainer = scheme.secondaryContainer,
        onSecondaryContainer = scheme.onSecondaryContainer,
        topBar = if (toolbarPrimaryColor) scheme.primary else scheme.background,
        onTopBar = if (toolbarPrimaryColor) scheme.onPrimary else scheme.onBackground,
        onTopBarSecondary = if (toolbarPrimaryColor) {
            scheme.onPrimary.copy(alpha = 0.8f)
        } else {
            scheme.onBackground.copy(alpha = 0.6f)
        },
        onTopBarActive = if (toolbarPrimaryColor) scheme.onPrimary else scheme.primary,
        topBarSurface = if (toolbarPrimaryColor) scheme.primaryContainer else scheme.surfaceContainerHigh,
        onTopBarSurface = if (toolbarPrimaryColor) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
        bottomBar = scheme.surface,
        bottomBarSurface = scheme.surfaceContainer,
        onBottomBarSurface = scheme.onSurface,
        text = scheme.onBackground,
        textSecondary = onSurfaceSecondary,
        textDisabled = scheme.outline,
        background = scheme.background,
        chip = scheme.surfaceContainerHigh,
        onChip = scheme.onSurfaceVariant,
        unselected = scheme.onSurfaceVariant.copy(alpha = 0.6f),
        card = scheme.surfaceContainer,
        floorCard = scheme.surfaceContainerHigh,
        divider = scheme.outlineVariant,
        shadow = Color.Transparent,
        indicator = scheme.primary,
        windowBackground = scheme.background,
        placeholder = scheme.outlineVariant,
    )
}

private data class AppearanceSnapshot(
    val followSystemNight: Boolean,
    val design: FlowDesign,
    val glassDynamic: Boolean,
    val glassSeed: String,
    val glassVariant: String,
    val isDynamicTheme: Boolean,
    val softDarkText: Boolean,
    val seedVariant: String,
    val seedColorPref: String,
    val toolbarPrimary: Boolean,
    val fontKey: String,
    val interfaceFeedback: Boolean,
    val haptics: Boolean,
    val comfortableList: Boolean,
    val effects: GlassEffects,
)

private fun appearanceFrom(prefs: androidx.datastore.preferences.core.Preferences): AppearanceSnapshot {
    val design = FlowDesign.fromPreference(prefs.valueOrDefault(stringPreferencesKey(FlowDesignKey), FlowDesign.Pixel.name))
    // The original shared keys seed both regions until each independent preference is edited.
    val legacyEnabled = prefs.valueOrDefault(booleanPreferencesKey("flow_glass_enabled"), true)
    val legacyStrength = prefs.valueOrDefault(floatPreferencesKey("flow_glass_strength"), 0.6f)
    fun effect(region: GlassRegion) = GlassEffect.resolve(
        prefs.valueOrDefault(booleanPreferencesKey(region.enabledKey), legacyEnabled),
        prefs.valueOrDefault(floatPreferencesKey(region.strengthKey), legacyStrength)
    )
    return AppearanceSnapshot(
        followSystemNight = prefs.valueOrDefault(booleanPreferencesKey("follow_system_night"), true),
        effects = GlassEffects(effect(GlassRegion.Dock), effect(GlassRegion.Interface)),
        design = design,
        glassDynamic = prefs.valueOrDefault(booleanPreferencesKey("flow_glass_dynamic"), false),
        glassSeed = prefs.valueOrDefault(stringPreferencesKey("flow_glass_seed"), "#FF4E9EF5"),
        glassVariant = prefs.valueOrDefault(stringPreferencesKey("flow_glass_variant"), "TonalSpot"),
        isDynamicTheme = prefs.valueOrDefault(booleanPreferencesKey("useDynamicColorTheme"), false),
        softDarkText = prefs.valueOrDefault(booleanPreferencesKey("soft_dark_text"), true),
        seedVariant = prefs.valueOrDefault(flowPaletteKey, "TonalSpot"),
        seedColorPref = prefs.valueOrDefault(stringPreferencesKey("custom_primary_color"), "#FF4E9EF5"),
        toolbarPrimary = prefs.valueOrDefault(booleanPreferencesKey("custom_toolbar_primary_color"), false),
        fontKey = prefs.valueOrDefault(stringPreferencesKey(design.fontKey),
            prefs.valueOrDefault(stringPreferencesKey(LegacyFontKey), "default")),
        haptics = prefs.valueOrDefault(booleanPreferencesKey(design.hapticsKey), true),
        interfaceFeedback = prefs.valueOrDefault(booleanPreferencesKey(design.feedbackKey),
            prefs.valueOrDefault(booleanPreferencesKey(LegacyFeedbackKey), true)),
        comfortableList = prefs.valueOrDefault(booleanPreferencesKey(design.layoutKey),
            prefs.valueOrDefault(booleanPreferencesKey(LegacyLayoutKey), false)),
    )
}

private val defaultEffect = GlassEffect.resolve(true, 0.6f)
internal val currentGlassEffects: GlassEffects
    @Composable get() = LocalAppearanceSnapshot.current?.effects ?: GlassEffects(defaultEffect, defaultEffect)

internal val currentAppearanceFont: String
    @Composable get() = LocalAppearanceSnapshot.current?.fontKey ?: "default"

private val LocalAppearanceSnapshot = androidx.compose.runtime.staticCompositionLocalOf<AppearanceSnapshot?> { null }
internal val LocalPixelWallpaper = androidx.compose.runtime.compositionLocalOf<Color?> { null }

@Composable
internal fun followsSystemNight(): Boolean = LocalAppearanceSnapshot.current?.followSystemNight ?: true

@Composable
fun TiebaLiteTheme(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val theme by remember { ThemeUtil.themeState }
    // Resolve the entire appearance together, including during cold start and nested themes.
    val settings = LocalAppearanceSnapshot.current ?: if (androidx.compose.ui.platform.LocalInspectionMode.current) {
        appearanceFrom(androidx.datastore.preferences.core.emptyPreferences())
    } else {
        remember(context) {
            context.dataStore.readablePreferences().map(::appearanceFrom).distinctUntilChanged()
        }.collectAsState(initial = null).value ?: return
    }
    val design = settings.design
    val glass = design == FlowDesign.Glass
    // 深色下用柔和灰字（默认开）；关掉则恢复主题原始的纯白正文
    val softDarkText = settings.softDarkText
    val isDarkColorPalette by remember {
        derivedStateOf {
            ThemeUtil.isNightMode(theme)
                    || (ThemeUtil.isTranslucentTheme(theme) && theme.contains("light"))
        }
    }

    val translucent = ThemeUtil.isTranslucentTheme(theme)
    val wallpaper = if (LocalAppearanceSnapshot.current != null) LocalPixelWallpaper.current
        else if (settings.isDynamicTheme && !translucent && design == FlowDesign.Pixel)
            com.huanchengfly.tieba.post.ui.designsystem.theme.ThemeController.wallpaperSeed()
        else null
    val scheme = settings.schemeFor(design, theme, isDarkColorPalette, wallpaper)
    val toolbarPrimary = settings.toolbarPrimary
    val baseColors = if (translucent) getThemeColorForTheme(theme)
        else getMaterialColors(scheme, isDarkColorPalette, toolbarPrimary)
    val extendedColors = if (!glass && isDarkColorPalette && !translucent) {
        baseColors.copy(
            text = scheme.onSurface,
            textSecondary = scheme.onSurfaceVariant,
            topBar = if (toolbarPrimary) scheme.primary else scheme.surfaceContainerHigh,
            onTopBar = if (toolbarPrimary) scheme.onPrimary else scheme.onSurface,
            onTopBarSecondary = if (toolbarPrimary) baseColors.onTopBarSecondary else scheme.onSurfaceVariant,
            bottomBar = scheme.surfaceContainerHigh,
            bottomBarSurface = scheme.surfaceContainerHigh,
        )
    } else if (glass && isDarkColorPalette && !translucent) {
        baseColors.withSoftDarkText(softDarkText, true).copy(
            accent = scheme.onSurface,
            onAccent = scheme.surface,
            topBar = scheme.surface,
            onTopBar = scheme.onSurface,
            onTopBarSecondary = scheme.onSurfaceVariant,
            onTopBarActive = scheme.onSurface,
            indicator = scheme.onSurface,
        )
    } else baseColors.withSoftDarkText(softDarkText, isDarkColorPalette)

    val fontKey = settings.fontKey
    val textScale by context.textScaleSettingsAsState()
    val incomingDensity = LocalDensity.current
    val density = remember(incomingDensity, textScale) {
        if (textScale.followSystem) incomingDensity else Density(incomingDensity.density, textScale.scale)
    }
    val family = when (fontKey) {
        "serif" -> FontFamily.Serif
        "mono" -> FontFamily.Monospace
        else -> null
    }
    val colors = getColorPalette(isDarkColorPalette, extendedColors)

    val interfaceFeedback = settings.interfaceFeedback
    val comfortableList = settings.comfortableList
    val listLayout = if (comfortableList) com.huanchengfly.tieba.post.ui.theme.flow.FlowListLayout.Comfortable else com.huanchengfly.tieba.post.ui.theme.flow.FlowListLayout.Compact

    CompositionLocalProvider(
        LocalAppearanceSnapshot provides settings,
        LocalPixelWallpaper provides wallpaper,
        LocalFlowDesign provides design,
        com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowListLayout provides listLayout,
        com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowFeedback provides interfaceFeedback,
        LocalExtendedColors provides extendedColors,
        LocalDensity provides density,
        androidx.compose.material3.LocalContentColor provides extendedColors.text,
        LocalContentColor provides extendedColors.text
    ) {
        com.huanchengfly.tieba.post.ui.theme.flow.FlowTheme(extendedColors, scheme.takeUnless { translucent }, family) {
            val activeType = androidx.compose.material3.MaterialTheme.typography
            val legacyTypography = remember(activeType) { activeType.legacySlots() }
            MaterialTheme(
                colors = colors,
                typography = legacyTypography,
                shapes = if (glass) androidx.compose.material.Shapes(
                    small = FlowGlassShapes.control,
                    medium = FlowGlassShapes.item,
                    large = FlowGlassShapes.panel,
                ) else Shapes,
                content = { com.huanchengfly.tieba.post.ui.theme.flow.PlatformFeedback(settings.haptics, content) }
            )
        }
    }
}

object ExtendedTheme {
    val colors: ExtendedColors
        @Composable
        get() = LocalExtendedColors.current
}

@Composable
internal fun previewScheme(design: FlowDesign): androidx.compose.material3.ColorScheme {
    val settings = LocalAppearanceSnapshot.current ?: return androidx.compose.material3.MaterialTheme.colorScheme
    val theme by ThemeUtil.themeState
    return settings.schemeFor(design, theme, ThemeUtil.isNightMode(theme) ||
        (ThemeUtil.isTranslucentTheme(theme) && theme.contains("light")))
}

@Composable
private fun AppearanceSnapshot.schemeFor(
    design: FlowDesign, theme: String, dark: Boolean, wallpaper: Color? = LocalPixelWallpaper.current,
): androidx.compose.material3.ColorScheme {
    val settings = this
    val glass = design == FlowDesign.Glass
    val translucent = ThemeUtil.isTranslucentTheme(theme)
    val fallback = if (glass) 0xFF4E9EF5.toInt() else 0xFF6750A4.toInt()
    val pixelSeed = wallpaper.takeIf { !glass && settings.isDynamicTheme && !translucent }
    return com.huanchengfly.tieba.post.ui.designsystem.theme.ThemeController.colors(
        design = design,
        dark = dark,
        amoled = theme == ThemeUtil.THEME_AMOLED_DARK,
        dynamic = pixelSeed == null && !translucent && (if (glass) settings.glassDynamic else settings.isDynamicTheme),
        seed = pixelSeed ?: Color(parseColorHexOrNull(if (glass) settings.glassSeed else settings.seedColorPref) ?: fallback),
        variant = if (glass) settings.glassVariant else settings.seedVariant,
    )
}
