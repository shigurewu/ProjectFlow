package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.NavigationEventTransitionState
import kotlinx.coroutines.flow.collectLatest
import com.huanchengfly.tieba.post.LocalNavController
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalPageFade
import com.huanchengfly.tieba.post.ui.theme.flow.elementArrival
import com.huanchengfly.tieba.post.ui.theme.flow.elementFrame
import com.huanchengfly.tieba.post.ui.theme.flow.inlineHandoff
import com.huanchengfly.tieba.post.ui.theme.flow.threadBodyAlpha
import com.huanchengfly.tieba.post.ui.theme.flow.threadContentAlpha
import com.huanchengfly.tieba.post.ui.theme.flow.threadFrame
import com.huanchengfly.tieba.post.ui.theme.flow.threadSurfaceAlpha
import com.huanchengfly.tieba.post.ui.theme.flow.threadTransform

internal val LocalThreadTransition = compositionLocalOf<ThreadOrigins?> { null }
internal val LocalThreadVisibility = compositionLocalOf<AnimatedVisibilityScope?> { null }

internal enum class ThreadPart { Card, Title, Photo }

/** Positions stay local to the live list. Only normalized rectangles survive navigation. */
internal class ThreadOrigins {
    class Anchor(val id: Long, val part: ThreadPart, val gutter: Float) {
        var coordinates: LayoutCoordinates? = null

        fun fraction(): Rect? {
            val position = coordinates?.takeIf { it.isAttached } ?: return null
            val root = position.findRootCoordinates()
            if (root.size.width <= 0 || root.size.height <= 0) return null
            val visible = position.boundsInRoot()
            if (visible.isEmpty) return null
            // Keep a partially visible image's true crop; the window clips it at the list edge.
            val rect = if (part == ThreadPart.Card) visible else root.localBoundingBoxOf(position, false)
            if (rect.width <= 2 * gutter || rect.height <= 0f) return null
            return Rect(
                (rect.left + gutter) / root.size.width, rect.top / root.size.height,
                (rect.right - gutter) / root.size.width, rect.bottom / root.size.height,
            )
        }
    }

    val anchors = mutableSetOf<Anchor>()

    fun capture(id: Long): FloatArray {
        fun find(part: ThreadPart, card: Rect? = null) = anchors.asSequence()
            .filter { it.id == id && it.part == part }.mapNotNull { it.fraction() }
            .filter { card == null || it.overlaps(card) }.maxByOrNull { it.width * it.height }
        val card = find(ThreadPart.Card) ?: return floatArrayOf()
        val saved = FloatArray(ThreadPart.entries.size * 4)
        for (part in ThreadPart.entries) {
            val rect = if (part == ThreadPart.Card) card else find(part, card) ?: continue
            val index = part.ordinal * 4
            saved[index] = rect.left
            saved[index + 1] = rect.top
            saved[index + 2] = rect.right
            saved[index + 3] = rect.bottom
        }
        return saved
    }
}

@Composable
internal fun Modifier.sharedThreadBounds(threadId: Long, part: ThreadPart = ThreadPart.Card): Modifier {
    val origins = LocalThreadTransition.current ?: return this
    if (threadId == 0L || LocalThreadVisibility.current == null) return this
    val gutter = if (part == ThreadPart.Card && LocalDiscoveryStream.current)
        with(LocalDensity.current) { FlowSpacing.medium.toPx() } else 0f
    val anchor = remember(threadId, part, gutter) { ThreadOrigins.Anchor(threadId, part, gutter) }
    DisposableEffect(origins, anchor) {
        origins.anchors.add(anchor)
        onDispose { origins.anchors.remove(anchor) }
    }
    return onPlaced { anchor.coordinates = it }
}

private class ThreadWindow(val rect: Rect, val radius: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
        Outline.Rounded(RoundRect(rect, CornerRadius(radius)))
}

internal val LocalThreadMotion = compositionLocalOf<ThreadMotion?> { null }

internal class ThreadMotion(
    saved: FloatArray,
    val titleLayer: GraphicsLayer,
    val photoLayer: GraphicsLayer,
    val phase: () -> Float,
) {
    private val origins = ThreadPart.entries.associateWith { part ->
        val i = part.ordinal * 4
        if (i + 3 >= saved.size) null
        else Rect(saved[i], saved[i + 1], saved[i + 2], saved[i + 3]).takeUnless { it.isEmpty }
    }
    val card = origins[ThreadPart.Card]
    fun hasVisibleElements() = elements.values.any { it.target(root) != null }
    var root: LayoutCoordinates? = null
    val elements = mutableMapOf<ThreadPart, Element>()
    private val crop = Path()

    class Element(val layer: GraphicsLayer, val source: Rect) {
        var position: LayoutCoordinates? = null
        var lifted = false
        fun target(root: LayoutCoordinates?): Rect? {
            val child = position?.takeIf { it.isAttached } ?: return null
            if (root == null || !root.isAttached) return null
            // Never pull a scrolled-away title or picture back over the replies.
            val rect = root.localBoundingBoxOf(child, false)
            return rect.takeIf { !it.isEmpty && it.top >= 0f && it.top < root.size.height }
        }
    }

    fun source(part: ThreadPart) = origins[part]

    fun DrawScope.drawElements() {
        val t = phase()
        if (t >= inlineHandoff || t <= 0f) return
        for ((part, element) in elements) {
            if (element.layer.size.width == 0) continue
            val end = element.target(root) ?: continue
            val frame = elementFrame(element.source, end, size, t)
            val w = element.layer.size.width.toFloat()
            val h = element.layer.size.height.toFloat()
            val photo = part == ThreadPart.Photo
            val zoom = if (photo) maxOf(frame.width / w, frame.height / h)
                else (frame.width / w).coerceIn(.88f, 1.12f)
            val left = if (photo) frame.center.x - w * zoom / 2 else frame.left
            val top = if (photo) frame.center.y - h * zoom / 2 else frame.top
            val radius = if (photo) FlowShapes.postMedia.topStart.toPx(size, this) *
                (1f - t / elementArrival).coerceAtLeast(0f) else 0f
            crop.reset()
            crop.addRoundRect(RoundRect(frame, CornerRadius(radius)))
            clipPath(crop) {
                translate(left, top) {
                    scale(zoom, zoom, Offset.Zero) { drawLayer(element.layer) }
                }
            }
        }
    }
}

/** Draw the live element either inline or inside its own thread's window, never in both. */
@Composable
internal fun Modifier.threadDetailPart(part: ThreadPart): Modifier {
    val motion = LocalThreadMotion.current ?: return this
    val source = motion.source(part) ?: return this
    // Skeleton and loaded content share the same display list until the replacement draws.
    val layer = if (part == ThreadPart.Title) motion.titleLayer else motion.photoLayer
    val element = remember(motion, layer) { ThreadMotion.Element(layer, source) }
    DisposableEffect(motion, element, part) {
        motion.elements[part] = element
        onDispose { if (motion.elements[part] === element) motion.elements.remove(part) }
    }
    val moving by remember(motion) { derivedStateOf { motion.phase() < inlineHandoff } }
    return onPlaced { element.position = it }.drawWithContent {
        // Cache the inline drawing too. On the first back frame the parent can draw
        // before its child's display list is invalidated, including in a LazyColumn.
        layer.record { this@drawWithContent.drawContent() }
        element.lifted = moving && element.target(motion.root) != null
        if (!element.lifted) drawLayer(layer)
    }
}

@Composable
internal fun rememberThreadMotion(
    threadId: Long, entryId: String, scope: AnimatedVisibilityScope,
): ThreadMotion? {
    val origins = LocalThreadTransition.current ?: return null
    val controller = LocalNavController.current
    val parentId = rememberSaveable { controller.previousBackStackEntry?.id.orEmpty() }
    val saved = rememberSaveable(threadId) { origins.capture(threadId) }
    // NavHost seeks by elapsed time. Applying a spring to finger progress would almost
    // finish a pop at half swipe. Keep this path linear through a reversal or cancellation.
    val seeking = remember(scope, scope.transition.targetState) {
        scope.transition.targetState == EnterExitState.PostExit &&
            controller.currentBackStackEntry?.id == entryId
    }
    val followingGesture = rememberUpdatedState(seeking)
    // The parent transition's duration can change when the feed re-enters composition.
    // Observe the dispatcher's fraction directly. NavHost alone still owns popping the entry.
    val events = (LocalOnBackPressedDispatcherOwner.current as? NavigationEventDispatcherOwner)
        ?.navigationEventDispatcher?.transitionState
    val drag = remember(entryId) { Animatable(1f) }
    var tracking by remember(entryId) { mutableStateOf(false) }
    LaunchedEffect(events, entryId) {
        events?.collectLatest { state ->
            if (state is NavigationEventTransitionState.InProgress) {
                if (controller.currentBackStackEntry?.id == entryId) {
                    drag.snapTo(1f - state.latestEvent.progress.coerceIn(0f, 1f))
                    tracking = true
                }
            } else if (tracking) {
                // Wait for the navigation callback to distinguish commit from cancellation.
                withFrameNanos { }
                val cancelled = controller.currentBackStackEntry?.id == entryId
                drag.animateTo(if (cancelled) 1f else 0f, threadTransform())
                tracking = false
            }
        }
    }
    // A cold detail can take most of a frame to compose. Prime the layers during
    // initial placement, before starting the reveal. Never wait on the network.
    var placed by remember(entryId) {
        mutableStateOf(saved.isEmpty() || scope.transition.currentState != EnterExitState.PreEnter)
    }
    if (!placed) LaunchedEffect(entryId) {
        withFrameNanos { }
        placed = true
    }
    val titleLayer = rememberGraphicsLayer()
    val photoLayer = rememberGraphicsLayer()
    val transition = scope.transition
    val visibleEntries by controller.visibleEntries.collectAsState()
    val progress = transition.animateFloat(
        transitionSpec = { if (seeking) tween(420, easing = LinearEasing) else threadTransform() },
        label = "threadWindow",
    ) { if (it == EnterExitState.Visible && placed) 1f else 0f }
    return remember(saved, transition, progress, parentId, titleLayer, photoLayer) {
        ThreadMotion(saved, titleLayer, photoLayer) {
            when {
                // NavHost doesn't publish the previous entry until a seek commits.
                followingGesture.value && tracking -> drag.value
                // A frame can be skipped while the reveal primes. Neither a stale
                // first frame nor a detached feed may keep the settled detail clipped.
                transition.currentState == EnterExitState.Visible &&
                    transition.targetState == EnterExitState.Visible -> 1f
                !followingGesture.value && visibleEntries.none { it.id == parentId } -> 1f
                else -> progress.value
            }
        }
    }
}

@Composable
internal fun Modifier.threadWindow(motion: ThreadMotion?): Modifier {
    if (motion == null) return this
    val source = motion.card
    val surface = androidx.compose.material3.MaterialTheme.colorScheme.surface
    return onPlaced { motion.root = it }.graphicsLayer {
        val t = motion.phase()
        alpha = if (source != null) threadSurfaceAlpha(t).coerceAtLeast(.003f) else 1f
        clip = t < 1f && source != null
        if (source != null && t < 1f) {
            shape = ThreadWindow(threadFrame(source, size, t),
                FlowShapes.discovery.topStart.toPx(size, this) * (1f - t))
        }
    }.background(surface).drawWithContent {
        drawContent()
        with(motion) { drawElements() }
    }.graphicsLayer {
        val t = motion.phase()
        if (t < 1f && motion.hasVisibleElements()) {
            // Keep the rest of the layout still while the title and thumbnail move into it.
            alpha = threadBodyAlpha(t)
        } else {
            alpha = if (source != null) threadContentAlpha(t) else 1f
            val start = if (source == null) .95f else .86f
            scaleX = start + (1f - start) * t
            scaleY = scaleX
            transformOrigin = TransformOrigin(0f, 0f)
            translationX = size.width * ((source?.center?.x ?: .5f) - start / 2f) * (1f - t)
            translationY = size.height * (source?.top ?: ((1f - start) / 2f)) * (1f - t)
        }
    }
}

@Composable
internal fun Modifier.pixelPhotoEdge(shape: Shape): Modifier {
    if (LocalFlowDesign.current != FlowDesign.Pixel ||
        !com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme.colors.isNightMode) return this
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    return background(colors.surfaceContainerLow, shape)
        .border(.5.dp, colors.outlineVariant.copy(alpha = .48f), shape)
}

/** Keep the measured slot stable and seek both halves of the handoff on the navigation clock. */
@Composable
internal fun AnimatedVisibilityScope.bottomBarPlacement(): Modifier {
    // A pure crossfade already animates the entire destination, including its bar.
    if (LocalPageFade.current) return Modifier
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val visibility by transition.animateFloat(
        transitionSpec = { tween(if (glass) 300 else 280, easing = androidx.compose.animation.core.LinearEasing) }, label = "bottomBarHandoff"
    ) { if (it == EnterExitState.Visible) 1f else 0f }
    return Modifier.layout { measurable, constraints ->
        val child = measurable.measure(constraints)
        layout(child.width, child.height) {
            val opacity = (visibility * 2f - 1f).coerceIn(0f, 1f)
            if (opacity > 0f) child.placeWithLayer(0, 0) {
                alpha = opacity
                translationY = child.height * (1f - opacity) * if (glass) .22f else .1f
            }
        }
    }
}
