package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.huanchengfly.tieba.post.R

internal object GlassSymbols {
    @Composable fun search() = ImageVector.vectorResource(R.drawable.glass_action_search)
    @Composable fun recent() = ImageVector.vectorResource(R.drawable.glass_action_recent)
    @Composable fun down() = ImageVector.vectorResource(R.drawable.glass_action_down)
    @Composable fun send() = ImageVector.vectorResource(R.drawable.glass_action_send)
    @Composable fun photos() = ImageVector.vectorResource(R.drawable.glass_action_photos)
    @Composable fun smile() = ImageVector.vectorResource(R.drawable.glass_action_smile)
    @Composable fun keyboard() = ImageVector.vectorResource(R.drawable.glass_action_keyboard)
    @Composable fun textSize() = ImageVector.vectorResource(R.drawable.glass_action_text_size)
    @Composable fun author() = ImageVector.vectorResource(R.drawable.glass_action_author)
    @Composable fun reader() = ImageVector.vectorResource(R.drawable.glass_action_reader)
    @Composable fun sort() = ImageVector.vectorResource(R.drawable.glass_action_sort)
    @Composable fun jump() = ImageVector.vectorResource(R.drawable.glass_action_jump)
    @Composable fun check() = ImageVector.vectorResource(R.drawable.glass_action_check)
    @Composable fun close() = ImageVector.vectorResource(R.drawable.glass_action_close)
    @Composable fun next() = ImageVector.vectorResource(R.drawable.glass_action_next)
    @Composable fun refresh() = ImageVector.vectorResource(R.drawable.glass_action_refresh)
    @Composable fun share() = ImageVector.vectorResource(R.drawable.glass_action_share)
    @Composable fun comment() = ImageVector.vectorResource(R.drawable.glass_action_comment)
    @Composable fun compose() = ImageVector.vectorResource(R.drawable.glass_action_compose)
    @Composable fun star() = ImageVector.vectorResource(R.drawable.glass_action_star)
    @Composable fun download() = ImageVector.vectorResource(R.drawable.glass_action_download)
    @Composable fun copy() = ImageVector.vectorResource(R.drawable.glass_action_copy)
    @Composable fun flag() = ImageVector.vectorResource(R.drawable.glass_action_flag)
    @Composable fun trash() = ImageVector.vectorResource(R.drawable.glass_action_trash)
    @Composable fun lock() = ImageVector.vectorResource(R.drawable.glass_action_lock)
    @Composable fun star(selected: Boolean) = ImageVector.vectorResource(
        if (selected) R.drawable.glass_action_star_filled else R.drawable.glass_action_star
    )
    @Composable fun heart(selected: Boolean) = ImageVector.vectorResource(
        if (selected) R.drawable.glass_heart_filled else R.drawable.glass_heart
    )
}
