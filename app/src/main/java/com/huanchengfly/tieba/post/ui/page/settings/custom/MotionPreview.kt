package com.huanchengfly.tieba.post.ui.page.settings.custom

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import com.huanchengfly.tieba.post.ui.theme.flow.*
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalSnackbarHostState
import kotlinx.coroutines.launch
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.common.anim.MotionTokens
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing

@Composable
internal fun MotionPreview(fadePages: Boolean, fadeTabs: Boolean) {
    val colors = MaterialTheme.colorScheme
    var sample by remember { mutableIntStateOf(0) }
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val shape = if (glass) FlowGlassShapes.group else FlowShapes.item
    val pager = rememberPagerState { 2 }
    val tabs = remember(fadeTabs, glass) { FlowPagerMotion(fadeTabs, glass) }
    val scope = rememberCoroutineScope()
    val host = LocalSnackbarHostState.current
    Column(Modifier.fillMaxWidth().padding(horizontal = FlowSpacing.gutter)) {
        Box(Modifier.fillMaxWidth().height(154.dp).clip(if (glass) FlowGlassShapes.panel else FlowShapes.panel).then(if (glass) Modifier.background(Brush.linearGradient(listOf(
            colors.primaryContainer, colors.surfaceContainerHighest, colors.secondaryContainer
        ))) else Modifier.background(colors.primaryContainer)),
            contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxSize()) {
                Spacer(Modifier.align(Alignment.Center).offset(x = (-44).dp, y = 8.dp)
                    .size(96.dp, 77.dp).background(colors.secondaryContainer, shape))
                Spacer(Modifier.align(Alignment.Center).offset(x = 34.dp, y = (-18).dp)
                    .size(92.dp, 74.dp).background(colors.primary.copy(alpha = 0.5f), shape))
            }
            val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
            HorizontalPager(state = pager, flingBehavior = platformPagerFling(pager),
                modifier = Modifier.size(128.dp, 96.dp).clip(shape).graphicsLayer { alpha = tabs.alpha }) { tab ->
                AnimatedContent(sample, transitionSpec = {
                    mainPageTransform(glass, fadePages, targetState > initialState, rtl)
                }, label = "motionPreview") { page ->
                val frame = tab + page
                val surface = if (glass) colors.surfaceContainer.copy(alpha = .92f) else colors.surfaceContainerLow
                Column(Modifier.size(128.dp, 96.dp).background(surface, shape)
                    .then(if (glass) Modifier.border(1.dp, colors.outlineVariant, shape) else Modifier)
                    .padding(FlowSpacing.postPadding),
                    verticalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
                    Spacer(Modifier.size(16.dp).background(if (frame % 2 == 0) colors.primary else colors.onSurfaceVariant, FlowShapes.pill))
                    Spacer(Modifier.fillMaxWidth().height(9.dp).background(if (glass) colors.onSurface.copy(alpha = .42f) else colors.primaryContainer, FlowShapes.pill))
                    Spacer(Modifier.fillMaxWidth(if (frame % 2 == 0) 0.64f else 0.82f).height(9.dp).background(if (glass) colors.onSurface.copy(alpha = .24f) else colors.secondaryContainer, FlowShapes.pill))
                }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            PlatformPreviewAction("页面转场") { sample = 1 - sample }
            PlatformPreviewAction("标签切换") {
                scope.launch { tabs.select(pager, 1 - pager.currentPage) }
            }
            PlatformPreviewAction("提示条") {
                if (host.currentSnackbarData == null) scope.launch {
                    host.showSnackbar("提示条预览，可左右滑动关闭", "关闭")
                }
            }
        }
    }
}

@Composable
private fun PlatformPreviewAction(label: String, onClick: () -> Unit) {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        Box(Modifier.heightIn(min = FlowSpacing.touch).clip(FlowGlassShapes.control)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = FlowSpacing.medium),
            contentAlignment = Alignment.Center) {
            Text(label, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
    } else androidx.compose.material3.TextButton(onClick = onClick) { Text(label) }
}
