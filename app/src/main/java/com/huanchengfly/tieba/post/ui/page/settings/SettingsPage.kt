package com.huanchengfly.tieba.post.ui.page.settings

import com.huanchengfly.tieba.post.ui.designsystem.pixel.PixelAccent
import com.huanchengfly.tieba.post.ui.designsystem.pixel.PixelFill
import com.huanchengfly.tieba.post.ui.designsystem.pixel.pixelAccent

import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.theme.flow.platformFling
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Info
import androidx.compose.foundation.layout.Box

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.collectPreferenceAsState
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.SettingsPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.SettingsSearchPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.AccountManagePageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.BlockSettingsPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.CustomSettingsPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.HabitSettingsPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.LoginPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.MemeEmoticonPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.OKSignSettingsPageDestination
import com.huanchengfly.tieba.post.ui.page.settings.components.AppearanceCard
import com.huanchengfly.tieba.post.ui.page.settings.components.CardDivider
import com.huanchengfly.tieba.post.ui.page.settings.components.ListSettingRow
import com.huanchengfly.tieba.post.ui.page.settings.components.SectionLabel
import com.huanchengfly.tieba.post.ui.page.settings.components.SettingRow
import com.huanchengfly.tieba.post.ui.page.settings.components.SwitchSettingRow
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.Toolbar
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.ImageCacheUtil
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.AboutPageDestination
import androidx.compose.material.icons.outlined.FormatPaint
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.NotificationsOff
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class SettingsCategoryPage(val title: String, val anchor: String) {
    Reading("阅读与内容", "reading"),
    Notifications("通知与消息", "feature"),
    Storage("数据与存储", "general"),
}

@Destination
@Composable
fun SettingsPage(
    navigator: DestinationsNavigator,
    anchor: String = "",
) {
    val category = when (anchor) {
        "reading", "reading_label", "content", "content_label" -> SettingsCategoryPage.Reading
        "feature", "feature_label" -> SettingsCategoryPage.Notifications
        "general", "general_label" -> SettingsCategoryPage.Storage
        else -> null
    }
    ProvideNavigator(navigator = navigator) {
        MyScaffold(
            backgroundColor = com.huanchengfly.tieba.post.ui.page.settings.components.settingsCanvas,
            topBar = {
                TitleCentredToolbar(
                    title = {
                        Text(
                            text = category?.title.orEmpty(),
                            fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        BackNavigationIcon(onBackPressed = { navigator.navigateUp() })
                    },
                    actions = {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .debounceClickable(
                                    indication = LocalIndication.current,
                                    onClick = { navigator.navigate(SettingsSearchPageDestination) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(id = R.string.tip_settings_search_hint),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                )
            },
        ) { paddingValues ->
            val context = LocalContext.current
            val snackbarHostState = LocalSnackbarHostState.current
            val coroutineScope = rememberCoroutineScope()


            // 「使用 Custom Tabs」仅在内置浏览器不接管全部链接时才有意义（只读依赖，不回写）
            val useWebView by context.dataStore.collectPreferenceAsState(
                key = booleanPreferencesKey("use_webview"),
                defaultValue = true
            )
            var cacheSize by remember { mutableStateOf<String?>(null) }
            var clearingCache by remember { mutableStateOf(false) }
            LaunchedEffect(category, clearingCache) {
                if (category == SettingsCategoryPage.Storage && !clearingCache) {
                    cacheSize = withContext(Dispatchers.IO) { ImageCacheUtil.getCacheSize(context) }
                }
            }

            LazyColumn(
                flingBehavior = platformFling(),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = 760.dp).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (category == null) {
                    item(key = "hero") { SettingsHero() }
                    item(key = "account") {
                        AppearanceCard { AccountRow() }
                    }
                    item(key = "appearance_categories") {
                        SettingsDirectory("显示与操作", PixelAccent.Primary) { categoryRow ->
                            categoryRow(Icons.Outlined.FormatPaint, "外观与主题", "Pixel / Glass、主题模式与配色") { navigator.navigate(CustomSettingsPageDestination()) }
                            categoryRow(Icons.Outlined.TextFields, "字体与显示", "字体与文字大小") { navigator.navigate(CustomSettingsPageDestination(anchor = "flow_font")) }
                            categoryRow(Icons.Outlined.Dashboard, "底栏与导航", "滚动收起与底栏外观") { navigator.navigate(CustomSettingsPageDestination(anchor = "flow_navigation")) }
                            categoryRow(Icons.Outlined.Animation, "动画与视觉效果", "转场、返回动画与触感") { navigator.navigate(CustomSettingsPageDestination(anchor = "flow_motion_preview")) }
                        }
                    }
                    item(key = "content_categories") {
                        SettingsDirectory("浏览与消息", PixelAccent.Tertiary) { categoryRow ->
                            categoryRow(Icons.Outlined.Dashboard, "列表与页面", "列表密度、动态入口与吧名显示") { navigator.navigate(CustomSettingsPageDestination(anchor = "layout_options")) }
                            categoryRow(Icons.Outlined.MenuBook, "阅读与内容", "阅读习惯、屏蔽、表情与链接") { navigator.navigate(SettingsPageDestination(anchor = SettingsCategoryPage.Reading.anchor)) }
                            categoryRow(Icons.Outlined.NotificationsOff, "通知与签到", "未读角标与自动签到") { navigator.navigate(SettingsPageDestination(anchor = SettingsCategoryPage.Notifications.anchor)) }
                        }
                    }
                    item(key = "system_categories") {
                        SettingsDirectory("存储与应用", PixelAccent.Neutral) { categoryRow ->
                            categoryRow(Icons.Outlined.Storage, "数据与存储", "图片缓存与退出时清理") { navigator.navigate(SettingsPageDestination(anchor = SettingsCategoryPage.Storage.anchor)) }
                            categoryRow(Icons.Outlined.Info, "关于", "版本、更新与开源信息") { navigator.navigate(AboutPageDestination) }
                        }
                    }

                }

                if (category == SettingsCategoryPage.Reading && anchor != "content" && anchor != "content_label") item(key = "reading") {
                    AppearanceCard {
                        SettingRow(
                            icon = ImageVector.vectorResource(id = R.drawable.ic_dashboard_customize_black_24),
                            title = stringResource(id = R.string.title_settings_read_habit),
                            summary = stringResource(id = R.string.summary_settings_habit),
                            onClick = { navigator.navigate(HabitSettingsPageDestination()) }
                        )
                        CardDivider()
                        SettingRow(
                            icon = ImageVector.vectorResource(id = R.drawable.ic_settings_block),
                            title = stringResource(id = R.string.title_block_settings),
                            summary = stringResource(id = R.string.summary_block_settings),
                            onClick = { navigator.navigate(BlockSettingsPageDestination) }
                        )
                        CardDivider()
                        SettingRow(
                            icon = Icons.Outlined.EmojiEmotions,
                            title = stringResource(id = R.string.title_meme_emoticon),
                            summary = stringResource(id = R.string.summary_meme_emoticon),
                            onClick = { navigator.navigate(MemeEmoticonPageDestination) }
                        )
                    }
                }
                if (category == SettingsCategoryPage.Reading) item(key = "content_label") { SectionLabel(text = "链接与浏览器") }
                if (category == SettingsCategoryPage.Reading) item(key = "content") {
                    AppearanceCard {
                        SwitchSettingRow(
                            icon = ImageVector.vectorResource(id = R.drawable.ic_chrome),
                            title = stringResource(id = R.string.title_use_webview),
                            summaryOn = stringResource(id = R.string.tip_use_webview_on),
                            summaryOff = stringResource(id = R.string.tip_use_webview),
                            key = "use_webview",
                            defaultValue = true,
                        )
                        CardDivider()
                        SwitchSettingRow(
                            icon = ImageVector.vectorResource(id = R.drawable.ic_today),
                            title = stringResource(id = R.string.title_use_custom_tabs),
                            summaryOn = stringResource(id = R.string.tip_use_custom_tab_on),
                            summaryOff = stringResource(id = R.string.tip_use_custom_tab),
                            key = "use_custom_tabs",
                            defaultValue = true,
                            enabled = !useWebView,
                        )
                        CardDivider()
                        SettingRow(
                            icon = ImageVector.vectorResource(id = R.drawable.ic_link),
                            title = stringResource(id = R.string.title_open_by_default),
                            summary = stringResource(id = R.string.tip_open_by_default),
                            onClick = {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
                                        Uri.parse("package:${context.packageName}")
                                    ).addFlags(
                                        Intent.FLAG_ACTIVITY_NO_HISTORY or
                                                Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                                    )
                                )
                            }
                        )
                    }
                }
                if (category == SettingsCategoryPage.Notifications) item(key = "feature") {
                    AppearanceCard {
                    SwitchSettingRow(
                        icon = Icons.Outlined.NotificationsOff,
                        title = stringResource(id = R.string.title_hide_notification_dot),
                        summary = stringResource(id = R.string.summary_hide_notification_dot),
                        key = "hideNotificationDot",
                        defaultValue = false,
                    )
                        CardDivider()
                        SettingRow(
                            icon = ImageVector.vectorResource(id = R.drawable.ic_rocket_launch_black_24),
                            title = stringResource(id = R.string.title_oksign),
                            summary = stringResource(id = R.string.summary_settings_oksign),
                            onClick = { navigator.navigate(OKSignSettingsPageDestination) }
                        )
                    }
                }
                if (category == SettingsCategoryPage.Storage) item(key = "general") {
                    val clearSuccess = stringResource(R.string.toast_clear_picture_cache_success)
                    val clearFailure = stringResource(R.string.toast_clear_picture_cache_failed)
                    AppearanceCard {
                        SettingRow(
                            icon = Icons.Outlined.OfflineBolt,
                            title = stringResource(id = R.string.title_clear_picture_cache),
                            summary = when (val size = cacheSize) {
                                null -> "…"
                                "" -> stringResource(R.string.picture_cache_unknown)
                                else -> stringResource(R.string.tip_cache, size)
                            },
                            enabled = !clearingCache,
                            onClick = {
                                coroutineScope.launch {
                                    if (clearingCache) return@launch
                                    clearingCache = true
                                    cacheSize = null
                                    val cleared = try {
                                        ImageCacheUtil.clearImageAllCache(context)
                                    } finally {
                                        clearingCache = false
                                    }
                                    snackbarHostState.showSnackbar(if (cleared) clearSuccess else clearFailure)
                                }
                            }
                        )
                        CardDivider()
                        SwitchSettingRow(
                            icon = Icons.Outlined.DeleteOutline,
                            title = stringResource(id = R.string.title_clear_cache_on_exit),
                            summary = stringResource(id = R.string.tip_clear_cache_on_exit_summary),
                            key = "clear_cache_on_exit",
                            defaultValue = false,
                        )
                    }
                }

            }
        }
    }
}

@Composable
private fun AccountRow() {
    val account = AccountUtil.currentAccount
    val navigator = LocalNavigator.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (AccountUtil.currentAccount != null) {
                        navigator.navigate(AccountManagePageDestination)
                    } else {
                        navigator.navigate(LoginPageDestination)
                    }
                }
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (account != null) {
            Avatar(
                data = StringUtil.getAvatarUrl(account.portrait),
                size = Sizes.Small,
                contentDescription = null
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.title_account_manage),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(
                        id = R.string.summary_now_account,
                        account.nameShow ?: account.name
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExtendedTheme.colors.textSecondary
                )
            }
        } else {
            Icon(
                imageVector = Icons.Rounded.AccountCircle,
                contentDescription = null,
                tint = ExtendedTheme.colors.textSecondary,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.title_account_manage),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(id = R.string.summary_not_logged_in),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExtendedTheme.colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun SettingsHero() {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        androidx.compose.material3.Text(
            stringResource(R.string.title_settings),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold,
            color = ExtendedTheme.colors.text
        )
        return
    }
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    androidx.compose.material3.Text(
        stringResource(R.string.title_settings),
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.SemiBold,
        color = colors.onSurface,
    )
}

@Composable
private fun PixelCategory(icon: ImageVector, title: String, summary: String, accent: PixelFill, onClick: () -> Unit) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
            .heightIn(min = 56.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(36.dp).background(accent.background, CircleShape), contentAlignment = Alignment.Center) {
            androidx.compose.material3.Icon(icon, null, Modifier.size(20.dp), tint = accent.foreground)
        }
        Column(Modifier.weight(1f)) {
            androidx.compose.material3.Text(title, style = androidx.compose.material3.MaterialTheme.typography.titleSmall, color = colors.onSurface)
            androidx.compose.material3.Text(summary, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        androidx.compose.material3.Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(18.dp), tint = colors.onSurfaceVariant)
    }
}

private typealias CategoryRenderer = @Composable (ImageVector, String, String, () -> Unit) -> Unit

@Composable
private fun SettingsDirectory(title: String, accent: PixelAccent, entries: @Composable (CategoryRenderer) -> Unit) {
    if (LocalFlowDesign.current == FlowDesign.Pixel) {
        Column {
            SectionLabel(text = title)
            val colors = androidx.compose.material3.MaterialTheme.colorScheme
            val iconColors = colors.pixelAccent(accent)
            Column(
                Modifier.padding(horizontal = 16.dp)
                    .clip(com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.item)
                    .background(if (ExtendedTheme.colors.isNightMode) colors.surfaceContainerLow else colors.surfaceContainerLowest),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                entries { icon, label, summary, click -> PixelCategory(icon, label, summary, iconColors, click) }
            }
        }
    } else {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clip(FlowGlassShapes.group)
            .background(ExtendedTheme.colors.card)) {
            entries { icon, title, _, click -> GlassCategory(icon, title, click) }
        }
    }
}

@Composable
private fun GlassCategory(icon: ImageVector, title: String, click: () -> Unit) {
    val tint = when (icon) {
        Icons.Outlined.FormatPaint -> Color(0xFF8951D8)
        Icons.Outlined.TextFields -> Color(0xFF3478D4)
        Icons.Outlined.Dashboard -> Color(0xFF067F91)
        Icons.Outlined.Animation -> Color(0xFFBE4D88)
        Icons.Outlined.MenuBook -> Color(0xFFBD6118)
        Icons.Outlined.NotificationsOff -> Color(0xFFD43D42)
        else -> Color(0xFF697482)
    }
    Row(Modifier.fillMaxWidth().clickable(onClick = click).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(30.dp).background(tint, androidx.compose.foundation.shape.RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center) {
            androidx.compose.material3.Icon(icon, null, Modifier.size(20.dp), tint = Color.White)
        }
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 50.dp), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Text(title, Modifier.weight(1f), fontSize = 17.sp,
                    color = ExtendedTheme.colors.text)
                androidx.compose.material3.Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    null, Modifier.size(20.dp), tint = ExtendedTheme.colors.textSecondary)
            }
            if (icon != Icons.Outlined.Info) {
                Box(Modifier.fillMaxWidth().height(0.5.dp).background(ExtendedTheme.colors.divider))
            }
        }
    }
}
