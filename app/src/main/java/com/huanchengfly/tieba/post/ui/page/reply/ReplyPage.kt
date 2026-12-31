package com.huanchengfly.tieba.post.ui.page.reply

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.view.View
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.InsertPhoto
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.core.net.toUri
import androidx.core.widget.addTextChangedListener
import com.github.panpf.sketch.compose.AsyncImage
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.hiltViewModel
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.models.database.MemeEmoticon
import com.huanchengfly.tieba.post.pxToDpFloat
import com.huanchengfly.tieba.post.repository.MemeRepository
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.destinations.ReplyPageDestination
import com.huanchengfly.tieba.post.ui.page.reply.ReplyPanelType.EMOJI
import com.huanchengfly.tieba.post.ui.page.reply.ReplyPanelType.IMAGE
import com.huanchengfly.tieba.post.ui.page.reply.ReplyPanelType.NONE
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.platformFling
import com.huanchengfly.tieba.post.ui.utils.imeNestedScroll
import com.huanchengfly.tieba.post.ui.widgets.compose.BaseDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.BaseTextField
import com.huanchengfly.tieba.post.ui.widgets.compose.Dialog
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogNegativeButton
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogPositiveButton
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegment
import com.huanchengfly.tieba.post.ui.widgets.compose.FlowSegmentedPill
import com.huanchengfly.tieba.post.ui.widgets.compose.MyBackHandler
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformChoice
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformLoading
import com.huanchengfly.tieba.post.ui.widgets.compose.Switch
import com.huanchengfly.tieba.post.ui.widgets.compose.VerticalDivider
import com.huanchengfly.tieba.post.ui.widgets.compose.platformSheet
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.edittext.widget.UndoableEditText
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.Emoticon
import com.huanchengfly.tieba.post.utils.EmoticonManager
import com.huanchengfly.tieba.post.utils.PickMediasRequest
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.huanchengfly.tieba.post.utils.hideKeyboard
import com.huanchengfly.tieba.post.utils.showKeyboard
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.spec.DestinationStyleBottomSheet
import java.util.UUID
import kotlin.math.max
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

@Composable
fun ReplyDialog(
    args: ReplyArgs,
    state: DialogState = rememberDialogState(),
) {
    BaseDialog(
        dialogState = state,
        imePadding = false,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = platformSheet().shape,
            color = platformSheet().surface,
            shadowElevation = 0.dp,
        ) {
            ReplyPageContent(args = args, onBack = { dismiss() }, isDialog = true)
        }
    }
}

/** 官方贴吧客户端包名（普通版 / 极速版），「使用官方客户端回贴」跳转时优先匹配。 */
private val OFFICIAL_TIEBA_PACKAGES = setOf("com.baidu.tieba", "com.baidu.tieba_mini")

@Composable
internal fun ReplyPageContent(
    args: ReplyArgs,
    onBack: () -> Unit,
    isDialog: Boolean = false,
) {
    val activeUid = LocalAccount.current?.uid
    val ownerUid = remember { activeUid }
    if (ownerUid != activeUid) {
        LaunchedEffect(activeUid) { onBack() }
        return
    }
    val draftKey = args.draftKey(ownerUid)
    key(draftKey) {
        ReplyEditor(
            args, ownerUid, draftKey, onBack, isDialog,
            viewModel = hiltViewModel(key = draftKey)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReplyEditor(
    args: ReplyArgs,
    ownerUid: String?,
    draftKey: String,
    onBack: () -> Unit,
    isDialog: Boolean,
    viewModel: ReplyViewModel,
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val editorId = rememberSaveable { UUID.randomUUID().toString() }
    val isReplying = viewModel.sending
    val draft = viewModel.draft
    val isTopicThread = args.isTopicThread
    val textLength = draft.text.length
    val topTitle = stringResource(if (isTopicThread) R.string.title_thread else R.string.title_reply)
    val editorHint = when {
        isTopicThread -> stringResource(R.string.tip_thread_content)
        args.subPostId != null && args.subPostId != 0L && args.replyUserName != null ->
            stringResource(R.string.hint_reply, args.replyUserName)
        else -> stringResource(R.string.tip_reply)
    }
    var curKeyboardType by remember { mutableStateOf(NONE) }
    var editTextView by remember { mutableStateOf<UndoableEditText?>(null) }
    LaunchedEffect(viewModel) { viewModel.restore(draftKey) }
    LaunchedEffect(viewModel.result) {
        val result = viewModel.result ?: return@LaunchedEffect
        viewModel.consumeResult()
        context.toastShort(result.message)
        if (result.closeEditor == editorId && !viewModel.draft.hasContent) onBack()
    }

    fun insertEmoticon(text: String) {
        editTextView?.apply {
            val start = selectionStart.coerceIn(0, length())
            this.text?.insert(start, text)
            this.setText(StringUtil.getEmoticonContent(this, this.text))
            setSelection(start + text.length)
        }
    }

    var closingPanel by remember { mutableStateOf(false) }
    var startClosingAnimation by remember { mutableStateOf(false) }

    fun showKeyboard() {
        val editor = editTextView ?: return
        editor.post {
            if (editTextView === editor && editor.isAttachedToWindow && editor.isShown) {
                editor.requestFocus()
                showKeyboard(context, editor)
            }
        }
    }

    fun hideKeyboard() {
        editTextView?.apply {
            hideKeyboard(context, this)
            clearFocus()
        }
        keyboardController?.hide()
    }

    fun switchToPanel(type: ReplyPanelType) {
        if (curKeyboardType == type || type == NONE) {
            if (curKeyboardType != NONE) {
                showKeyboard()
                closingPanel = true
                startClosingAnimation = false
            }
            curKeyboardType = NONE
        } else {
            hideKeyboard()
            curKeyboardType = type
        }
    }

    val density = LocalDensity.current
    val imeInset = WindowInsets.ime
    val imeAnimationTargetInset = WindowInsets.imeAnimationTarget

    val imeCurrentHeight by produceState(initialValue = 0, imeInset, density) {
        snapshotFlow { imeInset.getBottom(density) }
            .distinctUntilChanged()
            .collect { value = it }
    }
    val imeAnimationTargetHeight by produceState(
        initialValue = 0,
        imeAnimationTargetInset,
        density
    ) {
        snapshotFlow { imeAnimationTargetInset.getBottom(density) }
            .distinctUntilChanged()
            .collect { value = it }
    }
    MyBackHandler(
        enabled = curKeyboardType != NONE && imeCurrentHeight == 0,
        currentScreen = ReplyPageDestination.takeUnless { isDialog }
    ) {
        switchToPanel(NONE)
    }

    val imeAnimationEnd by remember { derivedStateOf { imeCurrentHeight == imeAnimationTargetHeight } }
    val imeVisibleHeightPx by produceState(
        initialValue = remember { context.appPreferences.imeHeight },
        imeAnimationTargetInset,
        density
    ) {
        snapshotFlow { imeAnimationTargetInset.getBottom(density) }
            .filter { it > 0 }
            .distinctUntilChanged()
            .collect {
                context.appPreferences.imeHeight = it
                value = it
            }
    }

    val panelHeight by remember {
        derivedStateOf { max(imeVisibleHeightPx.pxToDpFloat(), 150f).dp }
    }

    val textMeasurer = rememberTextMeasurer()

    val minResult = textMeasurer.measure(
        AnnotatedString("\n\n"),
        style = LocalTextStyle.current
    ).size.height.pxToDpFloat().dp

    val maxResult = textMeasurer.measure(
        AnnotatedString("\n\n\n\n\n"),
        style = LocalTextStyle.current
    ).size.height.pxToDpFloat().dp

    LaunchedEffect(closingPanel, imeAnimationEnd) {
        if (closingPanel) {
            if (!startClosingAnimation && !imeAnimationEnd) {
                startClosingAnimation = true
            } else if (startClosingAnimation && imeAnimationEnd) {
                closingPanel = false
                startClosingAnimation = false
            }
        }
    }

    val canSend = draft.canSend && !isReplying
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val submit: () -> Unit = { viewModel.submit(ownerUid, args, editorId) }

    var didAutoShowKeyboard by remember { mutableStateOf(false) }
    val textFieldScrollState = rememberScrollState()

    val composerColors = MaterialTheme.colorScheme
    val editorShape = if (glass) com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes.group else FlowShapes.item
    val editorSurface = if (glass) composerColors.surfaceContainerLow else composerColors.surfaceContainerHighest
    val parentModifier = Modifier.fillMaxWidth()
        .background(if (glass) composerColors.surface else composerColors.surfaceContainer)
        .navigationBarsPadding().imePadding()

    Column(
        modifier = parentModifier
            .onVisibilityChanged { visibility ->
                if (!didAutoShowKeyboard && editTextView != null && curKeyboardType == NONE && visibility) {
                    didAutoShowKeyboard = true
                    showKeyboard()
                }
                if (imeAnimationEnd && (!visibility && imeAnimationTargetHeight > 10)) {
                    hideKeyboard()
                }
            },
        verticalArrangement = Arrangement.Bottom
    ) {
        if (glass) {
            GlassComposeHeader(topTitle, isReplying, canSend, onBack, submit)
        } else {
            Row(
                Modifier.fillMaxWidth().padding(start = 6.dp, end = 16.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, enabled = !isReplying) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.btn_close), tint = composerColors.onSurfaceVariant)
                }
                Text(topTitle, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge,
                    color = composerColors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (draft.hasContent || isTopicThread) Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            if (draft.hasContent) {
                Text(
                    text = stringResource(R.string.button_clear_draft),
                    color = ExtendedTheme.colors.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable {
                        viewModel.edit(draftKey) { ReplyDraft() }
                    }.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            if (isTopicThread) {
                Text(
                    text = stringResource(id = R.string.title_only_self_visible),
                    style = MaterialTheme.typography.bodySmall,
                    color = ExtendedTheme.colors.textSecondary
                )
                Switch(
                    checked = draft.privateThread,
                    onCheckedChange = { onlyMe -> viewModel.edit(draftKey) { copy(privateThread = onlyMe) } },
                    modifier = Modifier
                        .padding(start = 4.dp, end = 8.dp)
                        .scale(0.8f)
                )
            }
            Text(
                text = "$textLength",
                style = MaterialTheme.typography.bodySmall,
                color = ExtendedTheme.colors.textSecondary
            )
        }
        if (isTopicThread) {
            BaseTextField(
                value = draft.title,
                onValueChange = { title -> if (title.length <= 31) viewModel.edit(draftKey) { copy(title = title) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                ),
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.hint_thread_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        color = ExtendedTheme.colors.textSecondary,
                    )
                },
            )
            VerticalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }
        Box(
            modifier = Modifier
                .wrapContentHeight()
                .fillMaxWidth()
                .imeNestedScroll(textFieldScrollState),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp)
                    .clip(editorShape)
                    .background(editorSurface)
                    .padding(horizontal = 13.dp, vertical = 9.dp)
                    .requiredHeightIn(min = minResult, max = maxResult)
                    .verticalScroll(textFieldScrollState, flingBehavior = platformFling())
            ) {
                val editorTextColor = ExtendedTheme.colors.text.toArgb()
                val editorHintColor = ExtendedTheme.colors.textSecondary.toArgb()
                val editorLinkColor = ExtendedTheme.colors.accent.toArgb()
                AndroidView(
                    update = { view ->
                        view.setTextColor(editorTextColor)
                        view.setHintTextColor(editorHintColor)
                        view.setLinkTextColor(editorLinkColor)
                        view.hint = editorHint
                        val text = viewModel.draft.text
                        if (view.text?.toString() != text) {
                            view.setText(StringUtil.getEmoticonContent(view, text))
                            view.setSelection(view.length())
                        }
                    },
                    factory = { ctx ->
                        (View.inflate(
                            ctx,
                            R.layout.layout_reply_edit_text,
                            null
                        ) as UndoableEditText).apply {
                            editTextView = this
                            // Room owns draft restoration. A saved AndroidView must not overwrite it.
                            isSaveEnabled = false
                            setOnFocusChangeListener { _, hasFocus ->
                                if (hasFocus) {
                                    switchToPanel(NONE)
                                }
                            }
                            addTextChangedListener(afterTextChanged = {
                                val text = it?.toString().orEmpty()
                                viewModel.edit(draftKey) { copy(text = text) }
                            })
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(align = Alignment.Top)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ComposerTool(
                glass, curKeyboardType == EMOJI, !isReplying, true, 0
            ) { switchToPanel(EMOJI) }
            ComposerTool(
                glass, curKeyboardType == IMAGE, !isReplying, false, draft.imageUris.size
            ) { switchToPanel(IMAGE) }
            Spacer(modifier = Modifier.weight(1f))
            if (!glass && isReplying) {
                PlatformLoading(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                    color = ExtendedTheme.colors.primary
                )
            } else if (!glass) {
                androidx.compose.material3.Button(
                    onClick = submit,
                    enabled = canSend,
                    shape = com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.pill
                ) {
                    Text(stringResource(R.string.send_reply))
                }
            }
        }
        if (curKeyboardType != NONE) {
            Column(modifier = Modifier.height(panelHeight)) {
                when (curKeyboardType) {
                    EMOJI -> {
                        EmoticonPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            onEmoticonClick = { emoticon ->
                                insertEmoticon("#(${emoticon.name})")
                            },
                            onMemeClick = { meme ->
                                insertEmoticon(MemeRepository.buildSharpText(meme))
                            }
                        )
                    }

                    IMAGE -> {
                        ImagePanel(
                            selectedImages = draft.imageUris,
                            onNewImageSelected = { uris ->
                                viewModel.edit(draftKey) {
                                    copy(imageUris = appendReplyImages(imageUris, uris.map { it.toString() }))
                                }
                            },
                            onRemoveImage = { index ->
                                viewModel.edit(draftKey) { copy(imageUris = removeReplyImage(imageUris, index)) }
                            },
                            isOriginImage = draft.originalImages,
                            onIsOriginImageChange = { original ->
                                viewModel.edit(draftKey) { copy(originalImages = original) }
                            },
                            modifier = Modifier
                                .padding(16.dp, 8.dp)
                                .fillMaxSize(),
                        )
                    }

                    else -> {}
                }
            }
        } else if (closingPanel) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(panelHeight)
            )
        }
    }

    fun getDispatchUri(): Uri {
        val postId = args.postId
        val threadId = args.threadId
        return if (postId != null) {
            "com.baidu.tieba://unidispatch/pb?obj_locate=comment_lzl_cut_guide&obj_source=wise&obj_name=index&obj_param2=chrome&has_token=0&qd=scheme&refer=tieba.baidu.com&wise_sample_id=3000232_2&hightlight_anchor_pid=${postId}&is_anchor_to_comment=1&comment_sort_type=0&fr=bpush&tid=${threadId}".toUri()
        } else {
            "com.baidu.tieba://unidispatch/pb?obj_locate=pb_reply&obj_source=wise&obj_name=index&obj_param2=chrome&has_token=0&qd=scheme&refer=tieba.baidu.com&wise_sample_id=3000232_2-99999_9&fr=bpush&tid=${threadId}".toUri()
        }
    }

    fun launchOfficialApp() {
        val intent = Intent(Intent.ACTION_VIEW).setData(getDispatchUri())
        val resolveInfos =
            context.packageManager.queryIntentActivities(
                intent,
                PackageManager.MATCH_DEFAULT_ONLY
            ).filter { it.activityInfo.packageName != context.packageName }
        // 必须显式限定包名：本 app 自己也声明了 com.baidu.tieba://unidispatch，
        // 只 startActivity 原始隐式 intent 会被系统再次解析，很可能又落回自己（issue #30）
        val targetPackage = resolveInfos
            .firstOrNull { it.activityInfo.packageName in OFFICIAL_TIEBA_PACKAGES }
            ?.activityInfo?.packageName
            ?: resolveInfos.firstOrNull()?.activityInfo?.packageName
        if (targetPackage == null) {
            context.toastShort(R.string.toast_official_client_not_install)
            return
        }
        try {
            context.startActivity(Intent(intent).setPackage(targetPackage))
        } catch (e: ActivityNotFoundException) {
            context.toastShort(R.string.toast_official_client_not_install)
        }
    }

    val warningDialogState = rememberDialogState()
    Dialog(
        dialogState = warningDialogState,
        title = { Text(text = stringResource(id = R.string.title_dialog_reply_warning)) },
        buttons = {
            DialogPositiveButton(
                text = stringResource(id = R.string.button_official_client_reply),
                onClick = { launchOfficialApp() }
            )
            DialogNegativeButton(text = stringResource(id = R.string.btn_continue_reply))
            DialogNegativeButton(
                text = stringResource(id = R.string.btn_cancel_reply),
                onClick = { onBack() }
            )
        },
    ) {
        Text(
            text = stringResource(id = R.string.message_dialog_reply_warning),
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }

    LaunchedEffect(Unit) {
        if (context.appPreferences.postOrReplyWarning) {
            warningDialogState.show()
        }
    }
}

@Destination(style = DestinationStyleBottomSheet::class)
@Composable
fun ReplyPage(
    navigator: DestinationsNavigator,
    forumId: Long,
    forumName: String,
    threadId: Long,
    postId: Long? = null,
    subPostId: Long? = null,
    replyUserId: Long? = null,
    replyUserName: String? = null,
    replyUserPortrait: String? = null,
    tbs: String? = null,
) {
    ReplyPageContent(
        args = ReplyArgs(
            forumId, forumName, threadId, postId, subPostId,
            replyUserId, replyUserName, replyUserPortrait, tbs
        ),
        onBack = { navigator.navigateUp() },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EmoticonPanel(
    modifier: Modifier = Modifier,
    onEmoticonClick: (Emoticon) -> Unit,
    onMemeClick: (MemeEmoticon) -> Unit,
) {
    val uid = remember { AccountUtil.getUid() }
    val memes by produceState(initialValue = emptyList<MemeEmoticon>(), uid) {
        if (uid != null) {
            MemeRepository.memeFlow(uid).collect { value = it }
        }
    }
    val collectList = remember(memes) {
        memes.filter { it.type == MemeEmoticon.TYPE_COLLECT }
    }
    val diyList = remember(memes) {
        memes.filter { it.type == MemeEmoticon.TYPE_DIY }
    }

    Column(
        modifier = modifier.fillMaxHeight()
    ) {
        if (uid == null) {
            ClassicEmoticonGrid(onEmoticonClick = onEmoticonClick)
        } else {
            val coroutineScope = rememberCoroutineScope()
            val pagerMotion = com.huanchengfly.tieba.post.ui.theme.flow.rememberFlowPagerMotion()
            val pagerState = rememberPagerState { 3 }
            FlowSegmentedPill(
                segments = listOf(
                    FlowSegment(stringResource(R.string.title_meme_classic)),
                    FlowSegment(stringResource(R.string.title_meme_collect)),
                    FlowSegment(stringResource(R.string.title_meme_diy)),
                ),
                selectedIndex = pagerState.currentPage,
                onSelect = { index -> coroutineScope.launch { pagerMotion.select(pagerState, index) } },
                modifier = Modifier.fillMaxWidth().padding(horizontal = FlowSpacing.gutter),
                verticalInset = FlowSpacing.small,
                pagerPosition = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
            )
            HorizontalPager(
                state = pagerState,
                flingBehavior = com.huanchengfly.tieba.post.ui.theme.flow.platformPagerFling(pagerState),
                modifier = Modifier.weight(1f).graphicsLayer { alpha = pagerMotion.alpha },
                key = { it },
            ) { page ->
                when (page) {
                    1 -> MemeEmoticonGrid(memes = collectList, onClick = onMemeClick)
                    2 -> MemeEmoticonGrid(memes = diyList, onClick = onMemeClick)
                    else -> ClassicEmoticonGrid(onEmoticonClick = onEmoticonClick)
                }
            }
        }
    }
}

@Composable
internal fun ClassicEmoticonGrid(
    onEmoticonClick: (Emoticon) -> Unit,
) {
    // mappingRevision 为 key：服务端覆盖同名表情 id 时（issue #36），格子列表立即重组，
    // 保证「格子显示的图片」与「点击后按名字解析出的 id」始终一致。
    val mappingRevision = EmoticonManager.mappingRevision
    val emoticons = remember(mappingRevision) {
        EmoticonManager.getAllEmoticon()
            .filter { it.name.isNotEmpty() }
    }
    val hapticFeedback = LocalHapticFeedback.current
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    LazyVerticalGrid(
        flingBehavior = platformFling(),
        columns = GridCells.Adaptive(FlowSpacing.touch),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    ) {
        items(emoticons) { emoticon ->
            Image(
                painter = rememberDrawablePainter(
                    drawable = EmoticonManager.getEmoticonDrawable(
                        LocalContext.current,
                        emoticon.id
                    )
                ),
                contentDescription = stringResource(
                    id = R.string.emoticon,
                    emoticon.name
                ),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(FlowSpacing.touch)
                    .clip(if (glass) FlowGlassShapes.control else CircleShape)
                    .clickable {
                        // 与全站触感口径一致：插入表情轻震一下
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onEmoticonClick(emoticon)
                    }.padding(FlowSpacing.medium),
            )
        }
    }
}

private data class MemePreviewState(
    val meme: MemeEmoticon,
    /** 按压点（窗口坐标，px） */
    val pressPosition: IntOffset,
)

@Composable
private fun MemeEmoticonGrid(
    memes: List<MemeEmoticon>,
    onClick: (MemeEmoticon) -> Unit,
) {
    if (memes.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(id = R.string.tip_meme_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = ExtendedTheme.colors.textSecondary
            )
        }
    } else {
        val hapticFeedback = LocalHapticFeedback.current
        var preview by remember { mutableStateOf<MemePreviewState?>(null) }

        Box(modifier = Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                flingBehavior = platformFling(),
                columns = GridCells.Adaptive(48.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                items(memes, key = { it.id }) { meme ->
                    var positionInWindow by remember { mutableStateOf(IntOffset.Zero) }
                    AsyncImage(
                        imageUri = meme.thumbnail?.takeIf { it.isNotEmpty() } ?: meme.picUrl,
                        contentDescription = stringResource(id = R.string.emoticon, ""),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(48.dp)
                            .onGloballyPositioned { coordinates ->
                                val position = coordinates.positionInWindow()
                                positionInWindow =
                                    IntOffset(position.x.toInt(), position.y.toInt())
                            }
                            .pointerInput(meme.id) {
                                detectTapGestures(
                                    onTap = {
                                        // 与经典表情网格同口径：插入轻震
                                        hapticFeedback.performHapticFeedback(
                                            HapticFeedbackType.TextHandleMove
                                        )
                                        onClick(meme)
                                    },
                                    onLongPress = { offset ->
                                        hapticFeedback.performHapticFeedback(
                                            HapticFeedbackType.LongPress
                                        )
                                        preview = MemePreviewState(
                                            meme = meme,
                                            pressPosition = positionInWindow + IntOffset(
                                                offset.x.toInt(),
                                                offset.y.toInt()
                                            )
                                        )
                                    },
                                    onPress = {
                                        tryAwaitRelease()
                                        preview = null
                                    }
                                )
                            }
                            .padding(8.dp),
                    )
                }
            }
            preview?.let { state ->
                MemePreviewPopup(state = state, onDismiss = { preview = null })
            }
        }
    }
}

@Composable
private fun MemePreviewPopup(
    state: MemePreviewState,
    onDismiss: () -> Unit,
) {
    val gapPx = with(LocalDensity.current) { 12.dp.toPx().toInt() }
    Popup(
        popupPositionProvider = remember(state.pressPosition, gapPx) {
            MemePreviewPositionProvider(state.pressPosition, gapPx)
        },
        properties = PopupProperties(focusable = false),
        onDismissRequest = onDismiss,
    ) {
        Surface(
            shape = com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.panel,
            color = ExtendedTheme.colors.windowBackground,
            shadowElevation = 8.dp,
        ) {
            AsyncImage(
                imageUri = state.meme.thumbnail?.takeIf { it.isNotEmpty() } ?: state.meme.picUrl,
                contentDescription = stringResource(id = R.string.emoticon, ""),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(140.dp)
                    .padding(8.dp),
            )
        }
    }
}

/**
 * 预览浮层定位：水平居中对准按压点，垂直置于按压点上方（避免被手指遮挡），
 * 并按窗口边缘钳制。
 */
private class MemePreviewPositionProvider(
    private val pressPosition: IntOffset,
    private val verticalGap: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = (pressPosition.x - popupContentSize.width / 2)
            .coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
        val y = (pressPosition.y - popupContentSize.height - verticalGap)
            .coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0))
        return IntOffset(x, y)
    }
}

@Composable
private fun ImagePanel(
    selectedImages: List<String>,
    onNewImageSelected: (List<Uri>) -> Unit,
    onRemoveImage: (Int) -> Unit,
    isOriginImage: Boolean,
    onIsOriginImageChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val id = rememberSaveable { UUID.randomUUID().toString() }
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val shape = if (glass) FlowGlassShapes.control else FlowShapes.item
    val colors = MaterialTheme.colorScheme
    val coroutineScope = rememberCoroutineScope()
    onGlobalEvent<GlobalEvent.SelectedImages>(
        coroutineScope,
        filter = { it.id == id }
    ) {
        onNewImageSelected(it.images)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Top
    ) {
        LazyRow(
            flingBehavior = platformFling(),
            modifier = Modifier
                .fillMaxHeight(0.5f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(selectedImages) { index, imageUri ->
                Box(Modifier.clip(shape)) {
                    AsyncImage(
                        imageUri = imageUri,
                        contentDescription = stringResource(id = R.string.desc_image),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(1f)
                    )
                    IconButton(
                        onClick = { onRemoveImage(index) },
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(id = R.string.desc_remove_image),
                            tint = Color.White,
                            modifier = Modifier.size(FlowSpacing.navHeight).background(Color.Black.copy(alpha = .68f), CircleShape).padding(FlowSpacing.small)
                        )
                    }
                }
            }
            if (selectedImages.size < ReplyImageLimit) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(1f)
                            .clip(shape)
                            .background(if (glass) colors.surfaceContainerHighest else colors.primaryContainer)
                            .clickable {
                                coroutineScope.emitGlobalEvent(
                                    GlobalEvent.StartSelectImages(
                                        id,
                                        ReplyImageLimit - selectedImages.size,
                                        PickMediasRequest.ImageOnly
                                    )
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(id = R.string.desc_add_image),
                            tint = if (glass) colors.primary else colors.onPrimaryContainer,
                            modifier = Modifier.size(if (glass) FlowSpacing.navHeight else FlowSpacing.control)
                        )
                    }
                }
            }
        }
        PlatformChoice(stringResource(R.string.origin_image), isOriginImage, onIsOriginImageChange)
    }
}

@Composable
private fun GlassComposeHeader(
    title: String, busy: Boolean, canSend: Boolean, close: () -> Unit, submit: () -> Unit
) {
    val palette = ExtendedTheme.colors
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = close, enabled = !busy) {
            Icon(Icons.Rounded.Close, stringResource(R.string.btn_close),
                Modifier.size(38.dp).background(palette.chip, CircleShape).padding(8.dp), tint = palette.text)
        }
        Text(title, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
            fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = palette.text,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (busy) {
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                PlatformLoading(Modifier.size(22.dp), color = palette.primary, strokeWidth = 2.dp)
            }
        } else {
            IconButton(onClick = submit, enabled = canSend) {
                Icon(Icons.Rounded.ArrowUpward, stringResource(R.string.send_reply),
                    Modifier.size(38.dp).background(if (canSend) palette.primary else palette.chip, CircleShape)
                        .padding(7.dp), tint = if (canSend) palette.onPrimary else palette.textSecondary)
            }
        }
    }
}
@Composable
private fun ComposerTool(
    glass: Boolean, active: Boolean, enabled: Boolean, emoji: Boolean, count: Int, onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = if (glass) CircleShape else FlowShapes.item
    val background = when {
        active && glass -> colors.primary
        active -> colors.primaryContainer
        glass -> colors.surfaceContainerHighest
        else -> Color.Transparent
    }
    val tint = when {
        !enabled -> colors.onSurfaceVariant.copy(alpha = .38f)
        active && glass -> colors.onPrimary
        active -> colors.onPrimaryContainer
        glass -> colors.primary
        else -> colors.onSurfaceVariant
    }
    val icon = when {
        active -> Icons.Rounded.Keyboard
        emoji && glass -> Icons.Rounded.SentimentSatisfied
        emoji -> Icons.Outlined.EmojiEmotions
        glass -> Icons.Rounded.PhotoLibrary
        else -> Icons.Outlined.InsertPhoto
    }
    val description = when {
        active -> R.string.flow_show_keyboard
        emoji -> R.string.insert_emotions
        else -> R.string.insert_photo
    }
    Box(Modifier.size(FlowSpacing.touch).semantics { selected = active }
        .clip(shape).background(background).clickable(enabled = enabled,
            role = androidx.compose.ui.semantics.Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center) {
        BadgedBox(badge = {
            if (count > 0) Badge(containerColor = colors.primary, contentColor = colors.onPrimary) {
                Text(count.toString(), style = MaterialTheme.typography.bodySmall)
            }
        }) {
            Icon(icon, stringResource(description), tint = tint)
        }
    }
}
