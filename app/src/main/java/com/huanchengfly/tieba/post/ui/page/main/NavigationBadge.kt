package com.huanchengfly.tieba.post.ui.page.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign

@Composable
internal fun NavigationBadge(count: Int) {
    if (count <= 0) return
    val description = stringResource(com.huanchengfly.tieba.post.R.string.flow_unread_description, count)
    val semantics = Modifier.clearAndSetSemantics { contentDescription = description }
    if (LocalFlowDesign.current == FlowDesign.Pixel) {
        Badge(modifier = semantics)
        return
    }
    val colors = MaterialTheme.colorScheme
    Box(semantics.sizeIn(minWidth = 16.dp, minHeight = 16.dp)
        .background(colors.onSurface, CircleShape).padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center) {
        Text(if (count > 99) "99+" else count.toString(), color = colors.surface,
            fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
