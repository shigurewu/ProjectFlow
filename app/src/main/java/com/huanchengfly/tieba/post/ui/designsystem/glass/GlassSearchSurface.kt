package com.huanchengfly.tieba.post.ui.designsystem.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols

@Composable
internal fun GlassSearchSurface(
    modifier: Modifier,
    clearLabel: String,
    showClear: Boolean,
    clear: () -> Unit,
    trailing: @Composable () -> Unit = {},
    editor: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.heightIn(min = 48.dp).clip(CircleShape)
        .background(colors.surfaceContainerHighest).padding(start = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(GlassSymbols.search(), null, Modifier.size(20.dp), tint = colors.onSurfaceVariant)
        Box(Modifier.weight(1f).padding(horizontal = 8.dp), contentAlignment = Alignment.CenterStart) {
            editor()
        }
        trailing()
        if (showClear) {
            Box(Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = clear),
                contentAlignment = Alignment.Center) {
                Icon(GlassSymbols.close(), clearLabel,
                    Modifier.size(19.dp).background(colors.onSurfaceVariant, CircleShape).padding(2.dp),
                    tint = colors.surfaceContainerHighest)
            }
        }
    }
}
