package com.huanchengfly.tieba.post.ui.page.settings.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.ui.platform.LocalConfiguration

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.huanchengfly.tieba.post.rememberPreferenceAsMutableState
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.widgets.compose.Switch

/**
 * 设置页统一组件（卡片五件套）：
 * 分组标题 [SectionLabel] + 分组卡片 [AppearanceCard] + 卡内分隔线 [CardDivider] +
 * 行式条目 [SettingRow] / [SwitchSettingRow]。
 * 全部设置页（主页 / 外观 / 使用习惯 / 屏蔽 / 签到 / 账号 / 关于）统一使用。
 */

internal val settingsCanvas: androidx.compose.ui.graphics.Color
    @Composable get() = with(androidx.compose.material3.MaterialTheme.colorScheme) {
        if (LocalFlowDesign.current == FlowDesign.Glass) background else if (ExtendedTheme.colors.isNightMode) surface else surfaceContainerLow
    }
@Composable
internal fun SectionLabel(text: String, icon: ImageVector? = null) {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        Text(text, Modifier.padding(start = 30.dp, end = 20.dp, top = 20.dp, bottom = 6.dp),
            color = ExtendedTheme.colors.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
        return
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 24.dp, bottom = 10.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Bettbox 风格分组卡片：圆角 24，组内行间细分隔线 */
@Composable
internal fun AppearanceCard(
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing.gutter, vertical = com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing.small)
            .clip(if (LocalFlowDesign.current == FlowDesign.Glass) com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes.item else com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.panel)
            .background(color = with(androidx.compose.material3.MaterialTheme.colorScheme) { if (ExtendedTheme.colors.isNightMode) surfaceContainer else surfaceContainerLowest }),
        content = content
    )
}

@Composable
internal fun CardDivider() {
    Divider(
        thickness = if (LocalFlowDesign.current == FlowDesign.Glass) 0.5.dp else 1.dp,
        color = ExtendedTheme.colors.divider.copy(alpha = if (ExtendedTheme.colors.isNightMode) 0.45f else 0.6f),
        modifier = Modifier.padding(start = 60.dp, end = 16.dp)
    )
}

@Composable
internal fun SettingRow(
    icon: ImageVector,
    title: String,
    summary: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        GlassSettingRow(icon, title, summary, enabled, onClick, trailing)
        return
    }
    val compactWindow = LocalConfiguration.current.screenWidthDp < 360
    val horizontalPadding = if (compactWindow) 12.dp else 16.dp
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(horizontalPadding),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(
                enabled = enabled && onClick != null,
                onClick = { onClick?.invoke() }
            )
            .padding(horizontal = horizontalPadding, vertical = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ExtendedTheme.colors.textSecondary,
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium, color = ExtendedTheme.colors.text)
            if (summary != null) {
                Text(
                    text = summary,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = ExtendedTheme.colors.textSecondary
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
internal fun SwitchSettingRow(
    icon: ImageVector,
    title: String,
    summary: String? = null,
    summaryOn: String? = null,
    summaryOff: String? = null,
    key: String,
    defaultValue: Boolean,
    enabled: Boolean = true,
    summaryProvider: ((Boolean) -> String)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
) {
    var checked by rememberPreferenceAsMutableState(
        key = booleanPreferencesKey(key),
        defaultValue = defaultValue
    )
    SettingRow(
        icon = icon,
        title = title,
        summary = summaryProvider?.invoke(checked)
            ?: if (checked) summaryOn ?: summary else summaryOff ?: summary,
        enabled = enabled,
        onClick = {
            checked = !checked
            onCheckedChange?.invoke(checked)
        },
        trailing = {
            Switch(checked = checked, onCheckedChange = null, enabled = enabled)
        }
    )
}


@Composable
private fun GlassSettingRow(
    icon: ImageVector, title: String, summary: String?, enabled: Boolean,
    onClick: (() -> Unit)?, trailing: (@Composable () -> Unit)?,
) {
    Row(
        Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.55f)
            .then(if (onClick == null) Modifier else Modifier.clickable(enabled = enabled, onClick = onClick))
            .heightIn(min = 50.dp).padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, Modifier.size(30.dp)
            .background(ExtendedTheme.colors.chip, RoundedCornerShape(8.dp)).padding(5.dp),
            tint = ExtendedTheme.colors.onChip)
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 17.sp, lineHeight = 22.sp, color = ExtendedTheme.colors.text)
            if (!summary.isNullOrBlank()) {
                Text(summary, fontSize = 13.sp, lineHeight = 18.sp, color = ExtendedTheme.colors.textSecondary)
            }
        }
        if (trailing != null) trailing()
        else if (onClick != null) Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null,
            Modifier.size(20.dp), tint = ExtendedTheme.colors.textSecondary)
    }
}
