package com.huanchengfly.tieba.post.ui.page.main.explore

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import com.huanchengfly.tieba.post.collectPreferenceAsState
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.designsystem.glass.GlassLayer
import com.huanchengfly.tieba.post.ui.designsystem.glass.glassMaterial
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Add
import com.huanchengfly.tieba.post.ui.page.destinations.SearchPageDestination
import androidx.compose.ui.unit.Velocity
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.pixelHeader
import com.huanchengfly.tieba.post.ui.common.anim.MotionTokens
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme as M3
import androidx.compose.material3.Text as Label
import com.huanchengfly.tieba.post.ui.widgets.compose.AccountNavIcon
import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalDiscoveryStream
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegmentedPill
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegment
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.huanchengfly.tieba.post.ui.theme.flow.FlowPagerMotion
import com.huanchengfly.tieba.post.ui.theme.flow.rememberFlowPagerMotion
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.huanchengfly.tieba.post.ui.page.main.MainTabUiState
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEachIndexed
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.main.LocalTabReselect
import com.huanchengfly.tieba.post.ui.page.main.explore.concern.ConcernPage
import com.huanchengfly.tieba.post.ui.page.main.explore.hot.HotPage
import com.huanchengfly.tieba.post.ui.page.main.explore.personalized.PersonalizedPage
import com.huanchengfly.tieba.post.ui.page.main.home.SearchBox
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoadHorizontalPager
import com.huanchengfly.tieba.post.ui.widgets.compose.Toolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.accountNavIconIfCompact
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.compose.calcStatusBarColor
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min


@Immutable
data class ExplorePageItem(
    val id: String,
    val icon: ImageVector,
    val content: @Composable () -> Unit,
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExplorePageTab(
    pagerState: PagerState,
    pages: ImmutableList<ExplorePageItem>,
    pagerMotion: FlowPagerMotion,
) {
    val coroutineScope = rememberCoroutineScope()
    fun select(index: Int) {
        coroutineScope.launch {
            if (!pagerMotion.isSwitching && !pagerState.isScrollInProgress && pagerState.settledPage == index) emitGlobalEvent(GlobalEvent.Refresh(pages[index].id))
            else pagerMotion.select(pagerState, index)
        }
    }
    val labels = pages.map { page ->
        stringResource(when (page.id) {
            "personalized" -> R.string.title_personalized
            "hot" -> R.string.title_hot
            else -> R.string.title_concern
        })
    }
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        FlowSegmentedPill(
            segments = labels.map { FlowSegment(it) },
            selectedIndex = pagerState.currentPage,
            onSelect = ::select,
            modifier = Modifier.fillMaxWidth(),
            verticalInset = (FlowSpacing.touch - FlowSpacing.segmentHeight) / 2,
            pagerPosition = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
        )
    } else {
        FlowSegmentedPill(
            segments = pages.mapIndexed { index, page -> FlowSegment(labels[index], page.icon) },
            selectedIndex = pagerState.currentPage, onSelect = ::select,
            modifier = Modifier.fillMaxWidth().padding(horizontal = FlowSpacing.postPadding)
                .wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = 420.dp).fillMaxWidth(),
            verticalInset = FlowSpacing.small,
            pagerPosition = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
        )
    }
}

@Composable
private fun PixelExploreHeader(progress: () -> Float, onCompose: (() -> Unit)?, search: () -> Unit, channels: @Composable () -> Unit) {
    val colors = M3.colorScheme
    val fraction = progress()
    val toolbar = ExtendedTheme.colors
    Column(Modifier.fillMaxWidth().background(colors.pixelHeader(fraction, toolbar.topBar))) {
        Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
        Row(Modifier.fillMaxWidth().height(FlowSpacing.toolbar * (1f - fraction)).clipToBounds()
            .wrapContentHeight(Alignment.Bottom, unbounded = true).height(FlowSpacing.toolbar)
            .graphicsLayer { alpha = 1f - fraction }.padding(horizontal = FlowSpacing.gutter),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding)) {
            Label(stringResource(R.string.flow_discover), style = M3.typography.headlineSmall,
                color = toolbar.onTopBar, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Row(Modifier.weight(1f).height(FlowSpacing.touch).clip(FlowShapes.pill)
                .background(colors.surfaceContainerHighest).clickable(onClick = search)
                .padding(horizontal = FlowSpacing.gutter), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
                androidx.compose.material3.Icon(Icons.Rounded.Search, stringResource(R.string.title_search), tint = colors.onSurfaceVariant)
                Label(stringResource(R.string.hint_search), style = M3.typography.bodyMedium,
                    color = colors.onSurfaceVariant, maxLines = 1)
            }
            if (onCompose != null) androidx.compose.material3.FilledIconButton(
                onClick = onCompose,
                colors = androidx.compose.material3.IconButtonDefaults.filledIconButtonColors(
                    containerColor = colors.primaryContainer, contentColor = colors.onPrimaryContainer
                )
            ) {
                androidx.compose.material3.Icon(Icons.Rounded.Add, stringResource(R.string.btn_post))
            }
            AccountNavIcon(spacer = false, size = FlowSpacing.postAvatar)
        }
        channels()
    }
}

@Composable
private fun GlassExploreHeader(progress: () -> Float, backdrop: com.kyant.backdrop.Backdrop?, strength: Float, onCompose: (() -> Unit)?,
    search: () -> Unit, channels: @Composable () -> Unit) {
    val colors = M3.colorScheme
    val fraction = progress()
    val height = FlowSpacing.toolbar - (FlowSpacing.toolbar - FlowSpacing.touch) * fraction
    Column(Modifier.fillMaxWidth().glassMaterial(GlassLayer.Header, backdrop,
        RoundedCornerShape(0.dp), colors.surface, colors.outlineVariant, strength)) {
        Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
        Row(Modifier.fillMaxWidth().height(height).padding(horizontal = FlowSpacing.postPadding * (1f - fraction) + FlowSpacing.small * fraction),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(FlowSpacing.touch), contentAlignment = Alignment.Center) {
                AccountNavIcon(spacer = false, size = FlowSpacing.navHeight - FlowSpacing.small * fraction)
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Box(Modifier.widthIn(max = 280.dp).fillMaxWidth()) { channels() }
            }
            if (onCompose != null) androidx.compose.material3.IconButton(onClick = onCompose) {
                androidx.compose.material3.Icon(GlassSymbols.compose(), stringResource(R.string.btn_post), tint = colors.onSurface)
            }
            androidx.compose.material3.IconButton(onClick = search) {
                androidx.compose.material3.Icon(GlassSymbols.search(), stringResource(R.string.title_search), tint = colors.onSurface)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExplorePage(onCompose: (() -> Unit)? = null) {
    val account = LocalAccount.current
    val navigator = LocalNavigator.current
    val density = LocalDensity.current
    val glassDesign = LocalFlowDesign.current == FlowDesign.Glass
    val glassStrength = com.huanchengfly.tieba.post.ui.widgets.compose.glassSamplingStrength()
    val blurEnabled = glassDesign && glassStrength > 0f

    val loggedIn = remember(account) { account != null }

    val pages = remember(loggedIn) {
        listOfNotNull(
            if (loggedIn) ExplorePageItem(
                "concern",
                icon = Icons.Rounded.Favorite,
                { ConcernPage() }
            ) else null,
            ExplorePageItem(
                "personalized",
                icon = Icons.Rounded.AutoAwesome,
                { PersonalizedPage() }
            ),
            ExplorePageItem(
                "hot",
                icon = Icons.Rounded.LocalFireDepartment,
                { HotPage() }
            ),
        ).toImmutableList()
    }
    val pagerState = rememberPagerState(initialPage = pages.indexOfFirst { it.id == "personalized" }) { pages.size }
    val pagerMotion = rememberFlowPagerMotion()
    val coroutineScope = rememberCoroutineScope()

    onGlobalEvent<GlobalEvent.Refresh>(
        filter = { it.key == "explore" }
    ) {
        coroutineScope.emitGlobalEvent(GlobalEvent.Refresh(pages[pagerState.currentPage.coerceIn(pages.indices)].id))
    }


    val collapseRange = if (glassDesign) FlowSpacing.toolbar - FlowSpacing.touch else FlowSpacing.toolbar
    val rangePx = with(density) { collapseRange.toPx() }
    var collapse by rememberSaveable(glassDesign) { mutableFloatStateOf(0f) }
    val headerNestedScrollConnection = remember(rangePx, glassDesign) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (kotlin.math.abs(available.x) > kotlin.math.abs(available.y)) return Offset.Zero
                // The header is the outer nested-scroll parent. Give a pending
                // pull first refusal before collapsing the title with the remainder.
                val retracted = if (source == NestedScrollSource.UserInput && available.y < 0f) {
                    MainTabUiState.exploreRefreshState?.cancelDrag(available.y) ?: 0f
                } else 0f
                val before = collapse
                collapse = (before - (available.y - retracted) / rangePx).coerceIn(0f, 1f)
                return Offset(0f, retracted + (before - collapse) * rangePx)
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (collapse > 0f && collapse < 1f) {
                    val target = if (collapse >= 0.5f) 1f else 0f
                    val settle = if (glassDesign) tween<Float>(170, easing = MotionTokens.EasingEnter)
                        else MotionTokens.springSnap<Float>()
                    androidx.compose.animation.core.animate(collapse, target, animationSpec = settle) { value, _ ->
                        collapse = value.coerceIn(0f, 1f)
                    }
                }
                return Velocity.Zero
            }
        }
    }

    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    // Sample the lower half of the toolbar. The same inset is added back by
    // exploreListPadding so the first post stays in place at rest.
    val underlap = remember(blurEnabled) {
        { if (blurEnabled) FlowSpacing.touch / 2 else 0.dp }
    }
    val backdrop = if (blurEnabled) rememberLayerBackdrop { drawRect(colors.background); drawContent() } else null

    Scaffold(
        backgroundColor = Color.Transparent,
        topBar = {
            val search: () -> Unit = { navigator.navigate(SearchPageDestination) }
            if (glassDesign) {
                GlassExploreHeader({ collapse }, backdrop, glassStrength, onCompose, search) { ExplorePageTab(pagerState, pages, pagerMotion) }
            } else {
                PixelExploreHeader({ collapse }, onCompose, search) { ExplorePageTab(pagerState, pages, pagerMotion) }
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        LazyLoadHorizontalPager(
            contentPadding = if (glassDesign) PaddingValues(0.dp) else paddingValues,
            state = pagerState,
            key = { pages[it].id },
            modifier = Modifier
                .fillMaxSize()
                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                .then(if (glassDesign) Modifier.padding(
                    top = (paddingValues.calculateTopPadding() - underlap()).coerceAtLeast(0.dp),
                    bottom = paddingValues.calculateBottomPadding(),
                ) else Modifier)
                .nestedScroll(headerNestedScrollConnection)
                .graphicsLayer { alpha = pagerMotion.alpha },
            verticalAlignment = Alignment.Top,
            userScrollEnabled = true,
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                LocalExploreUnderlap provides underlap,
                LocalDiscoveryStream provides true,
                LocalExploreFeedActive provides (pagerState.currentPage == it && !pagerState.isScrollInProgress)
            ) { pages[it].content() }
        }
    }
}



private val LocalExploreUnderlap = androidx.compose.runtime.compositionLocalOf<() -> Dp> { { 0.dp } }

@Composable
internal fun exploreListPadding(bottom: Dp): PaddingValues {
    val underlap = LocalExploreUnderlap.current
    return remember(bottom, underlap) {
        object : PaddingValues by PaddingValues(bottom = bottom) {
            override fun calculateTopPadding() = 4.dp + underlap()
        }
    }
}
