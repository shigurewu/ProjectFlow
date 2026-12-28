package com.huanchengfly.tieba.post.ui.theme.flow

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Feed-only type scale. Reading pages have their own user-adjustable typography. */
internal class FeedStyle(
    val title: TextStyle,
    val summary: TextStyle,
    val count: TextStyle,
    val textGap: Dp,
    val actionIcon: Dp,
    val actionGap: Dp,
)

private val pixelFeed = FeedStyle(
    title = TextStyle(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold),
    summary = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    count = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    textGap = 6.dp, actionIcon = 20.dp, actionGap = FlowSpacing.small,
)

private val glassFeed = FeedStyle(
    title = TextStyle(fontSize = 19.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold),
    summary = TextStyle(fontSize = 15.sp, lineHeight = 23.sp),
    count = TextStyle(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium),
    textGap = FlowSpacing.medium, actionIcon = 19.dp, actionGap = 6.dp,
)

internal val feedStyle: FeedStyle
    @Composable get() = if (LocalFlowDesign.current == FlowDesign.Glass) glassFeed else pixelFeed
