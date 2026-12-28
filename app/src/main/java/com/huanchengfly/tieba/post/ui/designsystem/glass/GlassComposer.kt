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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformLoading
import com.huanchengfly.tieba.post.ui.widgets.compose.replyGlassSurface
import com.kyant.backdrop.Backdrop

@Composable
internal fun GlassComposer(
    modifier: Modifier,
    canSend: Boolean,
    sendLabel: String,
    onSend: () -> Unit,
    leading: @Composable () -> Unit,
    backdrop: Backdrop? = null,
    sending: Boolean = false,
    editor: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    @Composable
    fun surface(shape: Shape) = Modifier.replyGlassSurface(backdrop, shape)
    Row(modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(surface(CircleShape).size(48.dp), contentAlignment = Alignment.Center) { leading() }
        Row(Modifier.weight(1f).then(surface(FlowGlassShapes.group)), verticalAlignment = Alignment.Bottom) {
            Box(Modifier.weight(1f).heightIn(min = 48.dp), contentAlignment = Alignment.CenterStart) { editor() }
            Box(Modifier.size(48.dp).clip(CircleShape)
                .clickable(enabled = canSend && !sending, role = Role.Button, onClick = onSend),
                contentAlignment = Alignment.Center) {
                Box(Modifier.size(34.dp).background(
                    if (canSend || sending) colors.primary else colors.surfaceContainerHighest, CircleShape
                ), contentAlignment = Alignment.Center) {
                    if (sending) PlatformLoading(Modifier.size(19.dp), colors.onPrimary)
                    else Icon(GlassSymbols.send(), sendLabel, Modifier.size(22.dp),
                        tint = if (canSend) colors.onPrimary else colors.onSurfaceVariant)
                }
            }
        }
    }
}
