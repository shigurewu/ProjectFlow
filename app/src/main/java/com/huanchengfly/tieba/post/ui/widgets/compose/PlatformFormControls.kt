package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.theme.flow.*

@Composable
internal fun PlatformChoice(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val palette = MaterialTheme.colorScheme
    Row(modifier.heightIn(min = FlowSpacing.touch)
        .clip(if (glass) FlowGlassShapes.item else FlowShapes.item)
        .toggleable(checked, role = Role.Checkbox, onValueChange = onChange)
        .padding(horizontal = FlowSpacing.medium),
        horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium),
        verticalAlignment = Alignment.CenterVertically) {
        if (glass) {
            val fill by animateColorAsState(if (checked) palette.primary else Color.Transparent, label = "choice")
            Box(Modifier.size(22.dp).background(fill, CircleShape)
                .border(1.5.dp, if (checked) palette.primary else palette.onSurfaceVariant, CircleShape),
                contentAlignment = Alignment.Center) {
                if (checked) Icon(Icons.Rounded.Check, null, Modifier.size(16.dp), tint = palette.onPrimary)
            }
        } else {
            androidx.compose.material3.Checkbox(checked = checked, onCheckedChange = null)
        }
        Text(label, style = if (glass) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.labelLarge,
            color = palette.onSurface)
    }
}

@Composable
internal fun PlatformDialogAction(
    label: String, primary: Boolean, enabled: Boolean = true, onClick: () -> Unit,
) {
    val palette = MaterialTheme.colorScheme
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        val foreground = when {
            !enabled -> palette.onSurfaceVariant
            primary -> palette.onPrimary
            else -> palette.onSurface
        }
        val fill = if (primary && enabled) palette.primary else palette.surfaceContainerHighest
        Box(Modifier.fillMaxWidth().heightIn(min = FlowSpacing.touch)
            .clip(CircleShape).background(fill)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = FlowSpacing.postPadding, vertical = FlowSpacing.medium),
            contentAlignment = Alignment.Center) {
            Text(label, color = foreground, textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (primary) FontWeight.SemiBold else FontWeight.Medium)
        }
    } else if (primary) {
        androidx.compose.material3.Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
            Text(label, textAlign = TextAlign.Center)
        }
    } else {
        androidx.compose.material3.TextButton(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
            Text(label, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun PlatformInlineAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val colors = MaterialTheme.colorScheme
    val tint = if (enabled) colors.primary else colors.onSurface.copy(alpha = .38f)
    val label = if (glass) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
        else MaterialTheme.typography.labelLarge
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material.LocalContentColor provides tint,
        androidx.compose.material.LocalContentAlpha provides 1f,
        androidx.compose.material.LocalTextStyle provides label,
        androidx.compose.material3.LocalContentColor provides tint,
    ) {
        if (glass) {
            Row(modifier.heightIn(min = FlowSpacing.touch).clip(FlowGlassShapes.control)
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                .padding(horizontal = FlowSpacing.medium),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center, content = content)
        } else {
            androidx.compose.material3.TextButton(onClick = onClick, modifier = modifier,
                enabled = enabled, content = content)
        }
    }
}
