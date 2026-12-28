package com.huanchengfly.tieba.post.ui.page.main

import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.huanchengfly.tieba.post.R

internal val glassTabIcons = mapOf(
    "explore" to (R.drawable.glass_tab_explore to R.drawable.glass_tab_explore_active),
    "home" to (R.drawable.glass_tab_groups to R.drawable.glass_tab_groups_active),
    MAIN_TAB_ID_NOTIFICATION to (R.drawable.glass_tab_home to R.drawable.glass_tab_home_active),
    "user" to (R.drawable.glass_tab_user to R.drawable.glass_tab_user_active),
)

@Composable
internal fun GlassTabIcon(item: NavigationItem, selected: Boolean, size: Dp) {
    val (outline, filled) = glassTabIcons.getValue(item.id)
    Icon(
        painterResource(if (selected) filled else outline),
        contentDescription = item.title(selected),
        modifier = Modifier.size(size),
    )
}
