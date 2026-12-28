package com.huanchengfly.tieba.post.ui.page.settings.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.theme.flow.*
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable

@Composable
internal fun AccountIdentity(name: String?, portrait: String?, open: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val title = name ?: stringResource(R.string.title_empty_login)
    val action = stringResource(if (name == null) R.string.title_new_account else R.string.title_switch_account)
    val outer = Modifier.fillMaxWidth().padding(horizontal = FlowSpacing.gutter, vertical = FlowSpacing.medium)
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        Column(outer.clip(FlowGlassShapes.group).debounceClickable(onClick = open, role = Role.Button)
            .padding(vertical = FlowSpacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
            IdentityPortrait(portrait, Modifier.size(76.dp))
            Text(title, color = c.onSurface, style = type.headlineSmall,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(action, color = c.primary, style = type.bodyLarge, fontWeight = FontWeight.Medium)
        }
    } else {
        Row(outer.clip(FlowShapes.panel).background(c.primaryContainer)
            .debounceClickable(onClick = open, role = Role.Button).padding(FlowSpacing.gutter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding)) {
            IdentityPortrait(portrait, Modifier.size(56.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
                Text(title, color = c.onPrimaryContainer, style = type.titleLarge, fontWeight = FontWeight.Bold)
                Text(action, color = c.onPrimaryContainer, style = type.labelLarge)
            }
            Icon(if (name == null) Icons.Rounded.Add else Icons.Rounded.KeyboardArrowDown,
                contentDescription = null, tint = c.onPrimary,
                modifier = Modifier.size(FlowSpacing.control).background(c.primary, FlowShapes.pill)
                    .padding(FlowSpacing.medium))
        }
    }
}

@Composable
private fun IdentityPortrait(portrait: String?, modifier: Modifier) {
    if (portrait.isNullOrBlank()) {
        Icon(Icons.Rounded.AccountCircle, null, modifier,
            tint = if (LocalFlowDesign.current == FlowDesign.Glass) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onPrimaryContainer)
    } else {
        Avatar(data = portrait, contentDescription = null, modifier = modifier)
    }
}
