package com.huanchengfly.tieba.post.ui.page.photoview

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.viewModels
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformLoading
import com.kyant.backdrop.backdrops.layerBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.glassSamplingStrength
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.github.panpf.sketch.compose.rememberAsyncImageState
import com.github.panpf.sketch.request.LoadState
import com.github.panpf.sketch.request.DisplayResult
import com.github.panpf.zoomimage.SketchZoomAsyncImage
import com.stoyanvuchev.systemuibarstweaker.SystemUIBarsTweaker
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorMessage
import com.huanchengfly.tieba.post.arch.BaseComposeActivityWithParcelable
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEventSuspend
import com.huanchengfly.tieba.post.models.PhotoViewData
import com.huanchengfly.tieba.post.repository.MemeRepository
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.ImageUtil
import com.huanchengfly.tieba.post.utils.download
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
private fun ViewPhoto(
    imageUri: String,
    modifier: Modifier = Modifier,
    onTap: (offset: Offset) -> Unit = {},
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val retry = remember(imageUri) { mutableIntStateOf(0) }
        androidx.compose.runtime.key(imageUri, retry.intValue) {
            PhotoRequest(imageUri, onTap) { retry.intValue++ }
        }
    }
}

@Composable
private fun PhotoRequest(imageUri: String, onTap: (Offset) -> Unit, retry: () -> Unit) {
    val state = rememberAsyncImageState()
    val progress by remember {
        derivedStateOf {
            val size = state.progress?.totalLength ?: 0L
            if (size > 0) ((state.progress?.completedLength ?: 0L).toFloat() / size).coerceIn(0f, 1f) else null
        }
    }
    val showProgress by remember {
        derivedStateOf {
            state.loadState is LoadState.Started
        }
    }
    SketchZoomAsyncImage(
        imageUri = imageUri,
        contentDescription = stringResource(id = R.string.desc_image),
        modifier = Modifier.fillMaxSize(),
        onTap = onTap,
        imageState = state,
    )
    if (state.result is DisplayResult.Error) {
        PhotoRetry(retry)
    } else if (showProgress) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PlatformLoading(color = Color.White)
                progress?.let { Text((it * 100).roundToInt().toString() + "%", color = Color.White, fontSize = 12.sp) }
            }
        }
    }
}

class PhotoViewActivity : BaseComposeActivityWithParcelable<PhotoViewData>() {
    private val viewModel: PhotoViewViewModel by viewModels()
    private var systemUIBarsTweaker: SystemUIBarsTweaker? = null

    override val dataExtraKey: String = EXTRA_PHOTO_VIEW_DATA
    override val fixedWindowColor: Color = Color.Black
    override val useDarkStatusBarIcons: Boolean = false
    override val useDarkNavigationBarIcons: Boolean = false

    private val openMotion get() = if (cachedGlass) R.anim.glass_photo_open else R.anim.flow_photo_open
    private val closeMotion get() = if (cachedGlass) R.anim.glass_photo_close else R.anim.flow_photo_close
    private val holdMotion get() = if (cachedGlass) R.anim.glass_photo_hold else R.anim.flow_photo_hold

    @Suppress("DEPRECATION")
    override fun finish() {
        super.finish()
        if (Build.VERSION.SDK_INT < 34) overridePendingTransition(holdMotion, closeMotion)
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, openMotion, holdMotion)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, holdMotion, closeMotion)
        } else {
            overridePendingTransition(openMotion, holdMotion)
        }
    }

    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    override fun Content(data: PhotoViewData) {
        LazyLoad(loaded = viewModel.initialized) {
            viewModel.send(PhotoViewUiIntent.Init(data))
            viewModel.initialized = true
        }
        val uiState by viewModel.uiState.collectAsState()
        // Show the clicked image immediately, independent of the remote album request.
        val local = remember(data) {
            data.picItems.mapIndexed { index, pic ->
                PhotoViewItem(
                    picId = pic.picId, originUrl = pic.originUrl.ifBlank { pic.url },
                    url = pic.url, overallIndex = index + 1, postId = pic.postId,
                    width = pic.width, height = pic.height,
                )
            }
        }
        val remote = uiState.data.isNotEmpty()
        val items = if (remote) uiState.data else local
        val loaded = items.isNotEmpty()
        val initialIndex = (if (remote) uiState.initialIndex else data.index)
            .coerceIn(0, items.lastIndex.coerceAtLeast(0))
        val totalAmount = if (remote) uiState.totalAmount else local.size
        val hasPrev = remote && uiState.hasPrev
        val hasNext = remote && uiState.hasNext
        val loadPicPageData = uiState.loadPicPageData ?: data.data

        LaunchedEffect(Unit) {
            // Avoid relayout of the underlying window during the opening transition.
            delay(if (cachedGlass) 380L else 240L)
            systemUIBarsTweaker?.apply {
                tweakStatusBarVisibility(false)
                tweakNavigationBarVisibility(false)
            }
        }

        Surface(Modifier.fillMaxSize(), color = Color.Black) {
            if (loaded) {
                val pageCount = items.size

                val pagerState = rememberPagerState(initialPage = initialIndex) { pageCount }

                // Keep the visible image anchored while earlier pages are inserted.
                val pageKeys = remember(items) {
                    val occurrences = mutableMapOf<String, Int>()
                    items.map { photo ->
                        val id = photo.identity()
                        val occurrence = occurrences[id] ?: 0
                        occurrences[id] = occurrence + 1
                        "$occurrence:$id"
                    }
                }

                LaunchedEffect(pagerState.settledPage, pageCount, loadPicPageData, hasPrev, hasNext) {
                    loadPicPageData?.let {
                        val item = items.getOrNull(pagerState.settledPage) ?: return@LaunchedEffect
                        if (pagerState.settledPage == 0 && hasPrev) {
                            viewModel.send(
                                PhotoViewUiIntent.LoadPrev(
                                    item.picId,
                                    item.overallIndex,
                                    it
                                )
                            )
                        } else if (pagerState.settledPage == pageCount - 1 && hasNext) {
                            viewModel.send(
                                PhotoViewUiIntent.LoadMore(
                                    item.picId,
                                    item.overallIndex,
                                    it
                                )
                            )
                        }
                    }
                }
                val glass = LocalFlowDesign.current == FlowDesign.Glass
                val backdrop = if (glassSamplingStrength() > 0f) rememberLayerBackdrop { drawRect(Color.Black); drawContent() } else null
                Box(modifier = Modifier.fillMaxSize()) {
                    HorizontalPager(
                        flingBehavior = com.huanchengfly.tieba.post.ui.theme.flow.platformPagerFling(pagerState),
                        modifier = Modifier.fillMaxSize()
                            .then(if (glass) Modifier else Modifier.navigationBarsPadding()
                                .padding(bottom = com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing.navBar))
                            .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier),
                        state = pagerState,
                        key = { pageKeys[it] }
                    ) {
                        val item = items[it]
                        ViewPhoto(
                            imageUri = item.originUrl.ifBlank { item.url.orEmpty() },
                            modifier = Modifier.fillMaxSize(),
                            onTap = {
                                finish()
                            },
                        )
                    }
                    val currentItem = items.getOrNull(pagerState.currentPage) ?: return@Box
                    val threadId = loadPicPageData?.threadId
                    val postId = currentItem.postId?.takeIf { it != 0L } ?: loadPicPageData?.takeIf { it.picId == currentItem.picId }?.postId
                    val jump: (() -> Unit)? = if (loadPicPageData?.objType == "pb" &&
                        threadId != null && postId != null && postId != 0L
                    ) {
                        {
                            lifecycleScope.launch {
                                emitGlobalEventSuspend(GlobalEvent.ScrollToPost(threadId = threadId, postId = postId))
                                finish()
                            }
                            Unit
                        }
                    } else null
                    val actions = PhotoActions(
                        close = { finish() },
                        floor = jump,
                        meme = {
                            val uid = AccountUtil.getUid()
                            if (uid == null) {
                                toastShort(R.string.tip_login_first)
                            } else {
                                val item = currentItem
                                lifecycleScope.launch {
                                    MemeRepository.addMeme(
                                        uid = uid,
                                        picUrl = item.originUrl.ifBlank { item.url.orEmpty() },
                                        thumbnail = null,
                                        width = item.width,
                                        height = item.height,
                                    ).onSuccess {
                                        toastShort(R.string.toast_add_meme_success)
                                    }.onFailure {
                                        toastShort(
                                            getString(
                                                R.string.toast_add_meme_failed,
                                                it.getErrorMessage()
                                            )
                                        )
                                    }
                                }
                            }
                        },
                        share = {
                            toastShort(R.string.toast_preparing_share_pic)
                            ImageUtil.download(
                                this@PhotoViewActivity,
                                currentItem.originUrl.ifBlank { currentItem.url.orEmpty() },
                                true
                            ) { uri: Uri ->
                                val chooser = Intent(Intent.ACTION_SEND).apply {
                                    type = Intent.normalizeMimeType("image/jpeg")
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    } else {
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                    }
                                }.let {
                                    Intent.createChooser(
                                        it,
                                        getString(R.string.title_share_pic)
                                    )
                                }
                                runCatching {
                                    startActivity(chooser)
                                }
                            }
                        },
                        save = {
                            ImageUtil.download(
                                this@PhotoViewActivity,
                                currentItem.originUrl.takeIf { it.isNotBlank() } ?: currentItem.url
                            )
                        },
                    )
                    val counter = if (totalAmount > 1) currentItem.overallIndex.toString() + " / " + totalAmount else null
                    if (glass) GlassPhotoControls(counter, actions, backdrop)
                    else PixelPhotoControls(counter, actions)
                }
            } else {
                Box(Modifier.fillMaxSize().clickable { finish() }, contentAlignment = Alignment.Center) {
                    PlatformLoading(color = Color.White)
                }
            }
        }
    }

    override fun onCreateContent(systemUIBarsTweaker: SystemUIBarsTweaker) {
        // 此处不立即隐藏系统栏：本 Activity 为半透明窗口，
        // 淡入过渡期间隐藏会触发下层窗口 insets 重排造成跳动，
        // 故仅保存引用，由 Content 在淡入完成后延迟隐藏（见 Content 中的 LaunchedEffect）
        this.systemUIBarsTweaker = systemUIBarsTweaker
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        return try {
            super.dispatchTouchEvent(ev)
        } catch (e: RuntimeException) {
            e.printStackTrace()
            true
        }
    }

    companion object {
        const val EXTRA_PHOTO_VIEW_DATA = "photo_view_data"
    }
}