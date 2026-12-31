package com.huanchengfly.tieba.post.ui.page.settings.custom

import com.huanchengfly.tieba.post.ui.theme.flow.platformFling

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesignKey
import com.huanchengfly.tieba.post.ui.theme.flow.GlassRegion
import com.huanchengfly.tieba.post.ui.common.theme.compose.currentGlassEffects
import androidx.datastore.preferences.core.edit
import com.huanchengfly.tieba.post.ui.common.theme.compose.glassColorScheme
import androidx.compose.foundation.background
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoSizeSelectActual
import androidx.compose.material.icons.rounded.Upcoming
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import android.app.Activity
import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.ViewCompact
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.ui.common.theme.compose.flowDisplayScheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.flowPaletteStyle

import com.huanchengfly.tieba.post.R
import androidx.compose.runtime.rememberCoroutineScope
import com.huanchengfly.tieba.post.setCustomTextScale
import com.huanchengfly.tieba.post.setTextScaleMode
import com.huanchengfly.tieba.post.textScaleSettingsAsState
import kotlinx.coroutines.launch
import com.huanchengfly.tieba.post.collectPreferenceAsState
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.goToActivity
import com.huanchengfly.tieba.post.rememberPreferenceAsMutableState
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.settings.components.AppearanceCard
import com.huanchengfly.tieba.post.ui.page.settings.components.CardDivider
import com.huanchengfly.tieba.post.ui.page.settings.components.SectionLabel
import com.huanchengfly.tieba.post.ui.page.settings.components.SettingRow
import com.huanchengfly.tieba.post.ui.page.settings.components.SwitchSettingRow
import com.huanchengfly.tieba.post.ui.page.settings.custom.components.ColorDotGrid
import com.huanchengfly.tieba.post.ui.page.settings.custom.components.HctColorPickerDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.utils.AppIconUtil
import com.huanchengfly.tieba.post.utils.LauncherIcons
import com.huanchengfly.tieba.post.utils.appPreferences
import com.huanchengfly.tieba.post.utils.ThemeUtil
import com.huanchengfly.tieba.post.utils.formatColorHex
import com.huanchengfly.tieba.post.utils.parseColorHexOrNull
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

private fun parseSeedColor(hex: String): Color =
    Color(parseColorHexOrNull(hex) ?: 0xFF4E9EF5.toInt())

/** 外观设置各分组 itemKey（顺序即列表顺序），供搜索锚点定位。 */
internal fun appearanceOptionVisible(key: String, glass: Boolean, api: Int): Boolean = when (key) {
    "dark_style" -> !glass
    "monet" -> api >= Build.VERSION_CODES.S
    "soft_dark_text" -> glass
    else -> true
}

internal fun appearanceSections(glass: Boolean, api: Int) = mapOf(
    "外观与主题" to listOf("flow_preview", "theme_mode_label", "theme_mode", "dark_style", "monet",
        "theme_color_label", "theme_color", "palette_style_label", "palette_style", "app_icon_label", "app_icon", "more_label", "more")
        .filter { appearanceOptionVisible(it, glass, api) },
    "字体与显示" to listOf("flow_font", "font_size_label", "font_size"),
    "底栏与导航" to listOf("flow_navigation"),
    "列表与页面" to listOf("layout_options", "flow_list_layout"),
    "动画与视觉效果" to listOf("flow_motion_preview", "flow_motion", "motion_options")
)

@Destination
@Composable
fun CustomSettingsPage(
    navigator: DestinationsNavigator,
    anchor: String = "",
) {
    val design = LocalFlowDesign.current
    androidx.compose.runtime.key(design) {
        AppearanceSettings(navigator, anchor, design)
    }
}

@Composable
private fun AppearanceSettings(navigator: DestinationsNavigator, anchor: String, design: FlowDesign) {
    val glass = design == FlowDesign.Glass
    val targetAnchor = when (anchor) {
        "flow_navigation_preview", "flow_glass" -> "flow_navigation"
        "soft_dark_text" -> "more"
        else -> anchor
    }
    val sections = remember(glass) { appearanceSections(glass, Build.VERSION.SDK_INT) }
    val section = sections.entries.firstOrNull { targetAnchor in it.value } ?: sections.entries.first()
    fun androidx.compose.foundation.lazy.LazyListScope.sectionItem(key: String, content: @Composable androidx.compose.foundation.lazy.LazyItemScope.() -> Unit) {
        if (key in section.value) item(key = key, content = content)
    }
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current

    var comfortableList by rememberPreferenceAsMutableState(booleanPreferencesKey(design.layoutKey),
        com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowListLayout.current == com.huanchengfly.tieba.post.ui.theme.flow.FlowListLayout.Comfortable)
    var floating by rememberPreferenceAsMutableState(
        booleanPreferencesKey(if (glass) "floatingBottomNav" else com.huanchengfly.tieba.post.ui.theme.flow.PixelFloatingNavigationKey), glass,
    )
    var fadePages by rememberPreferenceAsMutableState(booleanPreferencesKey(design.fadePagesKey), false)
    var fadeTabs by rememberPreferenceAsMutableState(booleanPreferencesKey(design.fadeTabsKey), false)

    var family by rememberPreferenceAsMutableState(stringPreferencesKey(design.fontKey),
        com.huanchengfly.tieba.post.ui.common.theme.compose.currentAppearanceFont)
    val textScaleSettings by context.textScaleSettingsAsState()
    val textScale = textScaleSettings.scale
    val systemScale = textScaleSettings.followSystem
    val fontSettingsScope = rememberCoroutineScope()
    val currentTheme by remember { ThemeUtil.themeState }
    var followSystemNight by rememberPreferenceAsMutableState(
        key = booleanPreferencesKey("follow_system_night"),
        defaultValue = true
    )
    var schemeVariant by rememberPreferenceAsMutableState(
        key = if (glass) stringPreferencesKey("flow_glass_variant") else com.huanchengfly.tieba.post.ui.common.theme.compose.flowPaletteKey,
        defaultValue = "TonalSpot"
    )
    var useSeedTheme by rememberPreferenceAsMutableState(booleanPreferencesKey("use_seed_theme"), true)
    var seedColorPref by rememberPreferenceAsMutableState(
        key = stringPreferencesKey(if (glass) "flow_glass_seed" else "custom_primary_color"),
        defaultValue = "#FF4E9EF5"
    )
    var customColorsRaw by rememberPreferenceAsMutableState(
        key = stringPreferencesKey(KEY_CUSTOM_SEED_COLORS),
        defaultValue = ""
    )
    val customColors = remember(customColorsRaw) { parseCustomSeedColors(customColorsRaw) }
    // 「跟随系统」= Monet（与种子色互斥：选色卡/自定义色会关掉 dynamic）
    val useDynamicColorTheme by context.dataStore.collectPreferenceAsState(
        key = booleanPreferencesKey(if (glass) "flow_glass_dynamic" else "useDynamicColorTheme"),
        defaultValue = false
    )
    val dynamicSelected = useDynamicColorTheme
    fun selectDynamic(enabled: Boolean) {
        if (glass) {
            fontSettingsScope.launch {
                context.dataStore.edit { it[booleanPreferencesKey("flow_glass_dynamic")] = enabled }
            }
        } else {
            useSeedTheme = !enabled
            ThemeUtil.setUseDynamicTheme(enabled)
        }
    }

    val currentIsNight = ThemeUtil.isNightMode(currentTheme)
    val hapticFeedback = LocalHapticFeedback.current
    val schemeStyleLabel = stringResource(id = R.string.title_scheme_style)
    val styles = listOf("TonalSpot" to if (glass) "柔和蓝调" else "Pixel 柔和色阶", "Vibrant" to "清爽高对比", "Neutral" to "低饱和中性")
    val activeStyle = flowPaletteStyle(schemeVariant).name
    val wallpaper = com.huanchengfly.tieba.post.ui.common.theme.compose.LocalPixelWallpaper.current
        .takeIf { dynamicSelected && !glass }
    val previewSeed = wallpaper ?: parseSeedColor(seedColorPref)
    val previewSystemScheme = if (wallpaper == null && dynamicSelected && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !ThemeUtil.isTranslucentTheme(currentTheme)) {
        if (currentIsNight) androidx.compose.material3.dynamicDarkColorScheme(context)
        else androidx.compose.material3.dynamicLightColorScheme(context)
    } else null

    // HCT 自定义取色器
    val hctPickerDialogState = rememberDialogState()
    val initialPickerColor = parseSeedColor(seedColorPref)

    /** 选定种子色的统一写入（预设/自定义共用） */
    fun applySeedColor(hex: String) {
        seedColorPref = hex

        selectDynamic(false)
        if (ThemeUtil.isTranslucentTheme(currentTheme)) ThemeUtil.switchTheme(ThemeUtil.THEME_CUSTOM)
    }

    MyScaffold(
        backgroundColor = com.huanchengfly.tieba.post.ui.page.settings.components.settingsCanvas,
        topBar = {
            com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar(
                title = { Text(section.key, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
                navigationIcon = { BackNavigationIcon(onBackPressed = { navigator.navigateUp() }) }
            )
        },
    ) { paddingValues ->
        // 设置搜索锚点定位
        val listState = rememberLazyListState()
        var initialAnchorHandled by androidx.compose.runtime.saveable.rememberSaveable(anchor) { mutableStateOf(false) }
        LaunchedEffect(anchor) {
            if (!initialAnchorHandled && anchor.isNotBlank()) {
                initialAnchorHandled = true
                val index = section.value.indexOf(targetAnchor)
                if (index >= 0) {
                    listState.animateScrollToItem(index)
                }
            }
        }
        LazyColumn(
            flingBehavior = platformFling(),
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            sectionItem("flow_preview") {
                SectionLabel(text = stringResource(R.string.flow_design_label))
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowDesign.entries.forEach { option ->
                        DesignPreview(option, design == option, floating, Modifier.weight(1f)) {
                            fontSettingsScope.launch {
                                context.dataStore.edit { it[stringPreferencesKey(FlowDesignKey)] = option.name }
                            }
                        }
                    }
                }
            }
            // ── 主题模式
            sectionItem("theme_mode_label") {
                SectionLabel(text = stringResource(id = R.string.title_theme_mode), icon = Icons.Rounded.BrightnessAuto)
            }
            sectionItem("theme_mode") {
                val track = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                Row(
                    if (glass) track.background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape).padding(3.dp) else track,
                    horizontalArrangement = Arrangement.spacedBy(if (glass) 2.dp else 8.dp)
                ) {
                    ThemeModeCard(stringResource(R.string.title_theme_mode_light), Icons.Rounded.LightMode, !followSystemNight && !currentIsNight, Modifier.weight(1f)) {
                        followSystemNight = false
                        if (ThemeUtil.isNightMode()) ThemeUtil.switchNightMode()
                    }
                    ThemeModeCard(stringResource(R.string.title_theme_mode_dark), Icons.Rounded.DarkMode, !followSystemNight && currentIsNight, Modifier.weight(1f)) {
                        followSystemNight = false
                        if (!ThemeUtil.isNightMode()) ThemeUtil.switchNightMode()
                    }
                    ThemeModeCard(stringResource(R.string.title_theme_mode_auto), Icons.Rounded.BrightnessAuto, followSystemNight, Modifier.weight(1f)) {
                        followSystemNight = true
                        (context as? Activity)?.let { activity ->
                            if (App.isSystemNight && !ThemeUtil.isNightMode()) ThemeUtil.switchToNightMode(activity, false)
                            else if (!App.isSystemNight && ThemeUtil.isNightMode()) ThemeUtil.switchFromNightMode(activity, false)
                        }
                    }
                }
            }
            sectionItem("dark_style") {
                var preferred by rememberPreferenceAsMutableState(
                    stringPreferencesKey(ThemeUtil.KEY_DARK_THEME), ThemeUtil.THEME_GREY_DARK
                )
                val active = if (currentIsNight) currentTheme else preferred
                Spacer(Modifier.height(8.dp))
                AppearanceCard {
                    ThemeToggle("AMOLED 纯黑背景", "仅在深色模式下使用纯黑背景", active == ThemeUtil.THEME_AMOLED_DARK) { enabled ->
                        val next = if (enabled) ThemeUtil.THEME_AMOLED_DARK else ThemeUtil.THEME_GREY_DARK
                        preferred = next
                        if (currentIsNight) ThemeUtil.switchTheme(next, recordOldTheme = false)
                    }
                }
            }
            sectionItem("monet") {
                Spacer(Modifier.height(8.dp))
                AppearanceCard {
                    ThemeToggle("Monet 动态取色", "使用壁纸生成主题颜色", dynamicSelected) { enabled ->
                        selectDynamic(enabled)
                        if (enabled && ThemeUtil.isTranslucentTheme(currentTheme)) ThemeUtil.switchTheme(ThemeUtil.THEME_CUSTOM)
                    }
                }
            }
            // ── 主题色彩（MD3 种子色点网格 + 跟随系统 + HCT 自定义取色器）
            sectionItem("theme_color_label") {
                SectionLabel(text = stringResource(id = R.string.title_theme_color), icon = Icons.Rounded.Palette)
            }
            sectionItem("theme_color") {
                ColorDotGrid(
                    currentSeedHex = seedColorPref,
                    dynamicSelected = dynamicSelected,
                    showFollowSystem = false,
                    isNight = currentIsNight,
                    schemeVariant = activeStyle,
                    customColors = customColors,
                    onSelectFollowSystem = {

                        selectDynamic(true)
                        if (ThemeUtil.isTranslucentTheme(currentTheme)) ThemeUtil.switchTheme(ThemeUtil.THEME_CUSTOM)
                    },
                    onSelectColor = { hex -> applySeedColor(hex) },
                    onAddColor = { hctPickerDialogState.show() },
                    onDeleteColor = { hex ->
                        customColorsRaw = serializeCustomSeedColors(customColors - hex)
                    },
                )
            }

            // ── 配色风格（MD3 DynamicSchemeVariant，色卡即预览）
            sectionItem("palette_style_label") {
                SectionLabel(text = schemeStyleLabel)
            }
            sectionItem("palette_style") {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    styles.forEach { (id, label) ->
                        val palette = remember(previewSeed, previewSystemScheme, id, currentTheme, currentIsNight) {
                            if (glass) glassColorScheme(previewSeed, id, currentIsNight, currentTheme == ThemeUtil.THEME_AMOLED_DARK, previewSystemScheme)
                            else flowDisplayScheme(previewSeed, id, currentIsNight, currentTheme == ThemeUtil.THEME_AMOLED_DARK, previewSystemScheme)
                        }
                        VariantCard(label, palette, activeStyle == id, Modifier.weight(1f)) { schemeVariant = id }
                    }
                }
            }

            sectionItem("flow_navigation") {
                FlowChoiceGroup("设计风格", FlowDesign.entries.map { it.name }, design.ordinal) { index ->
                    fontSettingsScope.launch { context.dataStore.edit { it[stringPreferencesKey(FlowDesignKey)] = FlowDesign.entries[index].name } }
                }
                val sampling = glass && com.huanchengfly.tieba.post.ui.designsystem.glass.supportsGlassSampling() &&
                    androidx.compose.ui.platform.LocalView.current.isHardwareAccelerated
                val dockEffect = currentGlassEffects.dock
                var draftStrength by remember(dockEffect, floating) { mutableStateOf<Float?>(null) }
                SectionLabel(text = stringResource(R.string.flow_navigation_label))
                val legacyRightHand by rememberPreferenceAsMutableState(
                    booleanPreferencesKey(com.huanchengfly.tieba.post.ui.theme.flow.RightHandNavigationKey), false,
                )
                var savedHand by rememberPreferenceAsMutableState(
                    stringPreferencesKey(com.huanchengfly.tieba.post.ui.theme.flow.NavigationHandKey), "",
                )
                val handOptions = listOf("default", "left", "right")
                val currentHand = savedHand.ifEmpty { if (legacyRightHand) "right" else "default" }
                NavigationSample(floating, draftStrength, currentHand)
                run {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clip(CircleShape)
                        .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
                        .padding(3.dp)) {
                        listOf(true, false).forEach { mode ->
                            val selected = mode == floating
                            val colors = androidx.compose.material3.MaterialTheme.colorScheme
                            Box(Modifier.weight(1f).clip(CircleShape)
                                .background(if (selected) colors.surface else Color.Transparent)
                                .selectable(selected, role = androidx.compose.ui.semantics.Role.RadioButton) {
                                    floating = mode
                                }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Text(stringResource(if (mode) R.string.flow_nav_floating else R.string.flow_nav_attached),
                                    color = colors.onSurface, fontSize = 15.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                            }
                        }
                    }
                }
                AppearanceCard {
                    SwitchSettingRow(
                        icon = Icons.Rounded.Upcoming,
                        title = stringResource(R.string.title_auto_hide_bottom_bar),
                        summary = stringResource(R.string.tip_auto_hide_bottom_bar_summary),
                        key = design.hideBarKey,
                        defaultValue = glass,
                    )
                }
                FlowChoiceGroup("单手操作", listOf("默认", "左手", "右手"),
                    handOptions.indexOf(currentHand).coerceAtLeast(0)) { savedHand = handOptions[it] }
                if (glass) {
                    Spacer(Modifier.height(8.dp))
                    AppearanceCard {
                        if (sampling) {
                            GlassEffectSetting(GlassRegion.Dock, floating) { draftStrength = it }
                            CardDivider()
                            GlassEffectSetting(GlassRegion.Interface, true)
                        } else {
                            Text(stringResource(R.string.flow_glass_fallback),
                                modifier = Modifier.padding(16.dp),
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            sectionItem("flow_motion_preview") {
                MotionPreview(fadePages, fadeTabs)
            }
            sectionItem("flow_motion") {
                FlowChoiceGroup("页面转场动画", listOf("滑动", "淡入"), if (fadePages) 1 else 0) { fadePages = it == 1 }
                FlowChoiceGroup("Tab 切换动画", listOf("滑动", "淡入"), if (fadeTabs) 1 else 0) { fadeTabs = it == 1 }
            }
            sectionItem("flow_font") {
                val keys = listOf("default", "serif", "mono")
                FlowChoiceGroup("${design.name} 字体", listOf("系统默认", "系统衬线", "系统等宽"), keys.indexOf(family).coerceAtLeast(0)) {
                    family = keys[it]
                }
            }
            sectionItem("app_icon_label") {
                SectionLabel(text = stringResource(id = R.string.settings_app_icon))
            }
            sectionItem("app_icon") {
                AppearanceCard {
                    var selectedIcon by remember {
                        mutableStateOf(context.appPreferences.appIcon)
                    }
                    var useThemed by remember { mutableStateOf(context.appPreferences.useThemedIcon) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconOptionCard(
                            label = stringResource(id = R.string.title_app_icon_new),
                            componentClass = LauncherIcons.NEW_ICON,
                            selected = selectedIcon == LauncherIcons.NEW_ICON && !useThemed,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedIcon = LauncherIcons.NEW_ICON
                                useThemed = false
                                context.appPreferences.appIcon = LauncherIcons.NEW_ICON
                                context.appPreferences.useThemedIcon = false
                                AppIconUtil.setIcon(LauncherIcons.NEW_ICON, isThemed = false)
                            }
                        )
                        IconOptionCard(
                            label = stringResource(id = R.string.title_app_icon_themed),
                            componentClass = LauncherIcons.NEW_ICON_THEMED,
                            selected = selectedIcon == LauncherIcons.NEW_ICON && useThemed,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedIcon = LauncherIcons.NEW_ICON
                                useThemed = true
                                context.appPreferences.appIcon = LauncherIcons.NEW_ICON
                                context.appPreferences.useThemedIcon = true
                                AppIconUtil.setIcon(LauncherIcons.NEW_ICON, isThemed = true)
                            }
                        )
                        IconOptionCard(
                            label = stringResource(id = R.string.title_app_icon_invert),
                            componentClass = LauncherIcons.NEW_ICON_INVERT,
                            selected = selectedIcon == LauncherIcons.NEW_ICON_INVERT,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedIcon = LauncherIcons.NEW_ICON_INVERT
                                useThemed = false
                                context.appPreferences.appIcon = LauncherIcons.NEW_ICON_INVERT
                                context.appPreferences.useThemedIcon = false
                                AppIconUtil.setIcon(LauncherIcons.NEW_ICON_INVERT, isThemed = false)
                            }
                        )
                        IconOptionCard(
                            label = stringResource(id = R.string.title_app_icon_classic),
                            componentClass = LauncherIcons.OLD_ICON,
                            selected = selectedIcon == LauncherIcons.OLD_ICON,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedIcon = LauncherIcons.OLD_ICON
                                useThemed = false
                                context.appPreferences.appIcon = LauncherIcons.OLD_ICON
                                context.appPreferences.useThemedIcon = false
                                AppIconUtil.setIcon(LauncherIcons.OLD_ICON, isThemed = false)
                            }
                        )
                    }
                    Text(
                        text = stringResource(id = R.string.tip_app_icon_summary),
                        style = MaterialTheme.typography.caption,
                        color = ExtendedTheme.colors.textSecondary,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                    )
                }
            }

            // ── 更多
            sectionItem("more_label") {
                SectionLabel(text = stringResource(id = R.string.title_theme_more))
            }
            sectionItem("more") {
                AppearanceCard {
                    SwitchSettingRow(
                        icon = Icons.Rounded.PhotoSizeSelectActual,
                        title = stringResource(id = R.string.title_settings_status_bar_darker),
                        summary = stringResource(id = R.string.summary_settings_status_bar_darker),
                        key = "status_bar_darker",
                        defaultValue = true,
                    )
                    val showSoftText = appearanceOptionVisible("soft_dark_text", glass, Build.VERSION.SDK_INT)
                    if (showSoftText) CardDivider()
                    if (showSoftText) SwitchSettingRow(
                        icon = Icons.Rounded.DarkMode,
                        title = stringResource(id = R.string.title_soft_dark_text),
                        summary = stringResource(id = R.string.summary_soft_dark_text),
                        key = "soft_dark_text",
                        defaultValue = true,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.FormatColorFill,
                        title = stringResource(id = R.string.tip_toolbar_primary_color),
                        summary = stringResource(id = R.string.tip_toolbar_primary_color_summary),
                        key = "custom_toolbar_primary_color",
                        defaultValue = false,
                    )
                }
            }
            sectionItem("layout_options") {
                AppearanceCard {
                    com.huanchengfly.tieba.post.ui.page.settings.habit.StartPageSelector()
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.ViewAgenda,
                        title = stringResource(id = R.string.settings_forum_single),
                        key = "listSingle",
                        defaultValue = false,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.Explore,
                        title = stringResource(id = R.string.title_hide_explore),
                        key = "hideExplore",
                        defaultValue = false,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.Forum,
                        title = stringResource(id = R.string.title_feed_card_show_forum_name),
                        summary = stringResource(id = R.string.tip_feed_card_show_forum_name_summary),
                        key = "feed_card_show_forum_name",
                        defaultValue = false,
                    )
                }
            }
            sectionItem("flow_list_layout") {
                FlowChoiceGroup("${design.name} 列表圆角与间距", listOf("紧凑", "舒展"), if (comfortableList) 1 else 0) {
                    comfortableList = it == 1
                }
            }
            sectionItem("motion_options") {
                AppearanceCard {
                    SwitchSettingRow(
                        icon = Icons.Rounded.Animation,
                        title = "${design.name} 界面动效",
                        summary = if (glass) "按压缩放与点赞动画" else "按钮涟漪与点赞动画",
                        key = design.feedbackKey,
                        defaultValue = com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowFeedback.current,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.Vibration,
                        title = stringResource(R.string.flow_haptics_label),
                        summary = stringResource(R.string.flow_haptics_summary, design.name),
                        key = design.hapticsKey,
                        defaultValue = true,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.Animation,
                        title = stringResource(id = R.string.title_predictive_back),
                        summaryProvider = { resources.getString(R.string.summary_predictive_back) },
                        key = "predictive_back",
                        defaultValue = true,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.Animation,
                        title = stringResource(id = R.string.title_splash_animation),
                        summary = "启动屏由 Android 系统管理", enabled = false,
                        key = "splash_animation_enabled",
                        defaultValue = true,
                    )
                }
            }

            // ── 字体
            sectionItem("font_size_label") {
                SectionLabel(text = stringResource(id = R.string.title_custom_font_size))
            }
            sectionItem("font_size") {
                FlowChoiceGroup("文字大小", listOf("跟随系统", "自定义"), if (systemScale) 0 else 1) {
                    fontSettingsScope.launch { context.setTextScaleMode(it == 0) }
                }
                AppearanceCard {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text("文字预览 · Conversation 日本語 🙂", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
                        Text(if (systemScale) "使用系统设置" else "${(com.huanchengfly.tieba.post.safeTextScale(textScale) * 100).toInt()}%")
                        if (!systemScale) {
                            var pendingScale by androidx.compose.runtime.remember(textScale) {
                                androidx.compose.runtime.mutableFloatStateOf(com.huanchengfly.tieba.post.safeTextScale(textScale).coerceIn(0.85f, 1.5f))
                            }
                            com.huanchengfly.tieba.post.ui.widgets.compose.PlatformSlider(
                                value = pendingScale,
                                onValueChange = { pendingScale = it },
                                onValueChangeFinished = { fontSettingsScope.launch { context.setCustomTextScale(pendingScale) } },
                                valueRange = 0.85f..1.5f,
                            )
                            Text("调整预览 · Aa", fontSize = (16 * pendingScale / com.huanchengfly.tieba.post.safeTextScale(textScale)).sp)
                        }
                    }
                }
            }
        }
    }

    HctColorPickerDialog(
        dialogState = hctPickerDialogState,
        initialColor = initialPickerColor,
        isNight = currentIsNight,
        schemeVariant = activeStyle,
        onConfirm = { color ->
            val hex = formatColorHex(color.toArgb())
            applySeedColor(hex)
            customColorsRaw = serializeCustomSeedColors(customColors + hex)
        }
    )
}

@Composable
private fun ChoiceRow(
    label: String, selected: Boolean, onClick: () -> Unit,
    enabled: Boolean = true, preview: (@Composable () -> Unit)? = null,
) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val feedback = LocalHapticFeedback.current
    Row(Modifier.fillMaxWidth().selectable(selected = selected, enabled = enabled,
        role = androidx.compose.ui.semantics.Role.RadioButton, onClick = {
            feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        val pixel = LocalFlowDesign.current == FlowDesign.Pixel
        if (pixel) androidx.compose.material3.RadioButton(selected = selected, onClick = null, enabled = enabled)
        if (preview != null) Box(Modifier.width(48.dp).height(32.dp).clip(RoundedCornerShape(8.dp))) { preview() }
        Text(label, Modifier.weight(1f), style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
            color = colors.onSurface.copy(alpha = if (enabled) 1f else 0.38f))
        if (!pixel) Box(Modifier.size(24.dp)) {
            if (selected) Icon(Icons.Rounded.Check, null, tint = if (enabled) colors.primary else colors.outline)
        }
    }
}

@Composable
private fun VariantCard(label: String, scheme: androidx.compose.material3.ColorScheme, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val shape = com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.item
    androidx.compose.material3.Surface(
        modifier = modifier.selectable(selected, role = androidx.compose.ui.semantics.Role.RadioButton, onClick = onClick),
        shape = shape,
        color = colors.surfaceContainerLow,
        border = if (selected) androidx.compose.foundation.BorderStroke(1.dp, colors.primary) else null,
    ) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.fillMaxWidth().background(scheme.surface, shape).padding(5.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Spacer(Modifier.size(12.dp).background(scheme.primary, CircleShape))
                    Spacer(Modifier.weight(1f).height(4.dp).background(scheme.outlineVariant, CircleShape))
                    if (selected) Icon(Icons.Rounded.Check, null, Modifier.size(12.dp), tint = scheme.primary)
                }
                Spacer(Modifier.fillMaxWidth().height(22.dp).background(scheme.surfaceContainerHigh, shape))
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Spacer(Modifier.weight(1f).height(5.dp).background(scheme.primaryContainer, CircleShape))
                    Spacer(Modifier.weight(1f).height(5.dp).background(scheme.secondaryContainer, CircleShape))
                    Spacer(Modifier.weight(1f).height(5.dp).background(scheme.tertiaryContainer, CircleShape))
                }
            }
            Text(label, style = androidx.compose.material3.MaterialTheme.typography.labelMedium)
        }
    }
}

/**
 * 应用图标选项卡：经 PackageManager 解析对应 launcher alias 的实际图标做预览。
 */
@Composable
private fun IconOptionCard(
    label: String,
    componentClass: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    // 图标预览不依赖 alias 的启用状态：被 setComponentEnabledSetting 禁用的组件
    // 无法经 getActivityIcon 解析，需带 MATCH_DISABLED_COMPONENTS 取 ActivityInfo 后从资源加载。
    val iconSizePx = remember(density) { with(density) { 56.dp.roundToPx() } }
    val iconBitmap = remember(componentClass, iconSizePx) {
        runCatching {
            val pm = context.packageManager
            val info = pm.getActivityInfo(
                ComponentName(context, componentClass),
                PackageManager.MATCH_DISABLED_COMPONENTS or PackageManager.GET_META_DATA
            )
            val drawableId = info.icon.takeIf { it != 0 }
                ?: info.applicationInfo.icon.takeIf { it != 0 }
                ?: return@runCatching null
            val res = pm.getResourcesForApplication(info.applicationInfo)
            ResourcesCompat.getDrawable(res, drawableId, context.theme)
        }.getOrNull()?.toBitmap(iconSizePx, iconSizePx)
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(
                    width = if (selected) 2.dp else 0.5.dp,
                    color = if (selected) MaterialTheme.colors.primary
                    else ExtendedTheme.colors.divider.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp)
                )
                .debounceClickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap.asImageBitmap(),
                    contentDescription = label,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.caption,
            color = if (selected) MaterialTheme.colors.primary else ExtendedTheme.colors.textSecondary
        )
    }
}

@Composable
private fun FlowChoiceGroup(title: String, options: List<String>, selected: Int, enabled: Boolean = true, onSelect: (Int) -> Unit) {
    SectionLabel(text = title)
    AppearanceCard {
        options.forEachIndexed { index, option ->
            if (index > 0) CardDivider()
            ChoiceRow(option, index == selected, { onSelect(index) }, enabled)
        }
    }
}

@Composable
private fun DesignPreview(design: FlowDesign, selected: Boolean, floating: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val glass = design == FlowDesign.Glass
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val shape = com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.item
    Column(
        modifier.clip(shape).background(if (selected) colors.primaryContainer else colors.surfaceContainerLow)
            .selectable(selected, role = androidx.compose.ui.semantics.Role.RadioButton, onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        androidx.compose.material3.MaterialTheme(
            colorScheme = com.huanchengfly.tieba.post.ui.common.theme.compose.previewScheme(design)
        ) {
            DesignMiniature(glass, floating)
        }
        Text(if (glass) "Glass · 玻璃" else "Pixel · 原生", color = if (selected) colors.onPrimaryContainer else colors.onSurface,
            fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal)
    }
}

@Composable
private fun ThemeModeCard(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        Box(modifier.clip(CircleShape)
            .background(if (selected) colors.surface else androidx.compose.ui.graphics.Color.Transparent)
            .selectable(selected, role = androidx.compose.ui.semantics.Role.RadioButton, onClick = onClick)
            .padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
            Text(label, fontSize = 15.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = colors.onSurface)
        }
        return
    }
    androidx.compose.material3.Surface(
        modifier = modifier.selectable(selected, role = androidx.compose.ui.semantics.Role.RadioButton, onClick = onClick),
        shape = com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.item,
        color = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
    ) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            androidx.compose.material3.Icon(icon, null, Modifier.size(20.dp))
            androidx.compose.material3.Text(label, style = androidx.compose.material3.MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun ThemeToggle(title: String, summary: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            androidx.compose.material3.Text(title, style = androidx.compose.material3.MaterialTheme.typography.titleSmall)
            androidx.compose.material3.Text(summary, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        com.huanchengfly.tieba.post.ui.widgets.compose.Switch(checked, onChange)
    }
}

@Composable
private fun GlassEffectSetting(region: GlassRegion, available: Boolean, onDraft: (Float) -> Unit = {}) {
    val dock = region == GlassRegion.Dock
    val effects = currentGlassEffects
    val current = if (dock) effects.dock else effects.controls
    var strength by rememberPreferenceAsMutableState(floatPreferencesKey(region.strengthKey), current.strength)
    var preview by remember(region, strength) {
        androidx.compose.runtime.mutableFloatStateOf(strength.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0.6f)
    }
    SwitchSettingRow(
        icon = Icons.Rounded.Animation,
        title = stringResource(if (dock) R.string.flow_glass_label else R.string.flow_interface_glass),
        summary = stringResource(when {
            !dock -> R.string.flow_interface_glass_summary
            available -> R.string.flow_nav_glass_summary
            else -> R.string.flow_nav_glass_requires_floating
        }),
        key = region.enabledKey, defaultValue = current.enabled, enabled = available
    )
    if (available && current.enabled) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(stringResource(R.string.flow_nav_glass_strength, (preview * 100).toInt()))
            com.huanchengfly.tieba.post.ui.widgets.compose.PlatformSlider(
                value = preview, onValueChange = { preview = it; onDraft(it) },
                onValueChangeFinished = { strength = preview }
            )
        }
    }
}
