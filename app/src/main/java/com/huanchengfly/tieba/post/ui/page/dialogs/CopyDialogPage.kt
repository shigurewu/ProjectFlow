package com.huanchengfly.tieba.post.ui.page.dialogs

import com.huanchengfly.tieba.post.ui.theme.flow.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformDialogAction
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.spec.DestinationStyle

object CopyTextDialogStyle : DestinationStyle.Dialog {
    override val properties: DialogProperties
        get() = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
}

@Destination(
    style = CopyTextDialogStyle::class
)
@Composable
fun CopyTextDialogPage(
    text: String,
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current

    val close: () -> Unit = { navigator.navigateUp() }
    val copy = {
        TiebaUtil.copyText(context, text)
        close()
    }
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        GlassCopyPanel(text, copy, close)
    } else {
        PixelCopyPage(text, copy, close)
    }
}

@Composable
private fun PixelCopyPage(text: String, copy: () -> Unit, close: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(c.surface).systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().heightIn(min = FlowSpacing.toolbar),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = close) {
                Icon(Icons.Rounded.Close, stringResource(R.string.btn_close), tint = c.onSurface)
            }
            Text(stringResource(R.string.title_copy), style = MaterialTheme.typography.titleLarge,
                color = c.onSurface)
        }
        Column(Modifier.widthIn(max = 680.dp).fillMaxWidth().weight(1f)
            .padding(FlowSpacing.gutter), verticalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding)) {
            Text(stringResource(R.string.tip_copy_text), style = MaterialTheme.typography.labelLarge,
                color = c.primary)
            SelectableCopyBody(text, Modifier.weight(1f).clip(FlowShapes.group)
                .background(c.surfaceContainer))
            Row(horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
                Box(Modifier.weight(1f)) { PlatformDialogAction(stringResource(R.string.btn_close), false, onClick = close) }
                Box(Modifier.weight(2f)) { PlatformDialogAction(stringResource(R.string.btn_copy_all), true, onClick = copy) }
            }
        }
    }
}

@Composable
private fun GlassCopyPanel(text: String, copy: () -> Unit, close: () -> Unit) {
    val c = MaterialTheme.colorScheme
    // A separate dialog window has no access to the screen's backdrop layer.
    Box(Modifier.fillMaxSize().systemBarsPadding().padding(FlowSpacing.postPadding),
        contentAlignment = Alignment.BottomCenter) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth()
            .clip(FlowGlassShapes.panel).background(c.surfaceContainer.copy(alpha = .97f))
            .border(1.dp, c.outlineVariant, FlowGlassShapes.panel).padding(FlowSpacing.gutter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
            Text(stringResource(R.string.title_copy), style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold, color = c.onSurface)
            Text(stringResource(R.string.tip_copy_text), style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center, color = c.onSurfaceVariant)
            SelectableCopyBody(text, Modifier.weight(1f, fill = false).clip(FlowGlassShapes.item).background(c.surface))
            PlatformDialogAction(stringResource(R.string.btn_copy_all), true, onClick = copy)
            PlatformDialogAction(stringResource(R.string.btn_close), false, onClick = close)
        }
    }
}

@Composable
private fun SelectableCopyBody(text: String, modifier: Modifier) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState(), flingBehavior = platformFling())
        .padding(FlowSpacing.gutter)) {
        SelectionContainer {
            Text(text, Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge)
        }
    }
}
