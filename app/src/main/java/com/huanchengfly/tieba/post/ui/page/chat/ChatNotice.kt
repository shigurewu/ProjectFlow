package com.huanchengfly.tieba.post.ui.page.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.*
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformLoading
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable

@Composable
internal fun ChatNotice(
    text: String,
    busy: Boolean = false,
    retry: (() -> Unit)? = null,
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val c = MaterialTheme.colorScheme
    val ink = when {
        retry != null && !busy -> c.primary
        glass -> c.onSurfaceVariant
        else -> c.onSecondaryContainer
    }
    val shell = Modifier.fillMaxWidth()
        .padding(horizontal = FlowSpacing.gutter, vertical = FlowSpacing.small)
        .clip(if (glass) FlowGlassShapes.control else FlowShapes.item)
        .background(if (glass) c.surfaceContainer else if (retry != null) c.surfaceContainerHigh else c.secondaryContainer)
        .then(if (retry == null) Modifier else Modifier.heightIn(min = FlowSpacing.touch)
            .debounceClickable(onClick = retry, role = Role.Button))
    Row(shell.padding(horizontal = FlowSpacing.postPadding, vertical = FlowSpacing.medium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium,
            if (glass) Alignment.CenterHorizontally else Alignment.Start)) {
        if (busy) PlatformLoading(Modifier.size(16.dp), color = ink, strokeWidth = 2.dp)
        Text(text, Modifier.weight(1f, fill = !glass), color = ink,
            textAlign = if (glass) TextAlign.Center else TextAlign.Start,
            style = if (glass) MaterialTheme.typography.bodySmall else MaterialTheme.typography.labelLarge)
        if (!busy && retry != null) Icon(Icons.Rounded.Refresh, null, Modifier.size(18.dp), tint = ink)
    }
}
