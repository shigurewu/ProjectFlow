package com.huanchengfly.tieba.post.ui.page.chat

import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.designsystem.glass.GlassComposer
import com.huanchengfly.tieba.post.ui.theme.flow.GlassSymbols
import com.huanchengfly.tieba.post.ui.theme.flow.platformFling

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.huanchengfly.tieba.post.ui.page.reply.ClassicEmoticonGrid
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import com.huanchengfly.tieba.post.ui.widgets.compose.PlatformInlineAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberUpdatedState
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.im.ImManager
import com.huanchengfly.tieba.post.im.ImStatus
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.ramcosta.composedestinations.annotation.DeepLink
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

/**
 * 1v1 私信聊天页（一期：文本收发）。
 */
@Destination(
    deepLinks = [
        DeepLink(uriPattern = "tblite://chat/{peerUid}")
    ]
)
@Composable
fun ChatPage(
    navigator: DestinationsNavigator,
    peerUid: Long,
    peerName: String = "",
    peerPortrait: String = "",
    chatViewModel: ChatViewModel = viewModel(),
) {
    if (!com.huanchengfly.tieba.post.im.PrivateMessaging.enabled) {
        Text("私信功能暂未开放", modifier = Modifier.padding(24.dp)); return
    }
    val context = LocalContext.current
    val uid = AccountUtil.LocalAccount.current?.uid.orEmpty()
    val latestUid by rememberUpdatedState(uid)
    val state by chatViewModel.uiState.collectAsState()
    val uiState = if (state.ownerUid == uid) state else ChatUiState(ownerUid = uid)
    val status by ImManager.imStatus.collectAsState()
    var input by rememberSaveable(uid, peerUid) { mutableStateOf("") }
    val listState = rememberLazyListState()
    val hapticFeedback = LocalHapticFeedback.current

    LaunchedEffect(chatViewModel, peerUid, uid) {
        chatViewModel.send(ChatUiIntent.Load(peerUid))
    }
    LaunchedEffect(uid, peerUid, uiState.messages.lastOrNull { it.msgId > 0 }?.msgId) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }
    LaunchedEffect(chatViewModel, uid, peerUid) {
        chatViewModel.uiEventFlow.collect { event ->
            if (event.ownerUid == latestUid) when (event) {
                is ChatUiEvent.Sent -> if (input.trim() == event.content) input = ""
                is ChatUiEvent.SendFailed -> Toast.makeText(context,
                    context.getString(R.string.toast_chat_send_failed, event.message), Toast.LENGTH_LONG).show()
            }
        }
    }

    val displayName = uiState.session?.peerName?.ifEmpty { peerName }
        ?.ifEmpty { "用户$peerUid" } ?: peerName.ifEmpty { "用户$peerUid" }
    val displayPortrait = uiState.session?.peerPortrait?.ifEmpty { peerPortrait } ?: peerPortrait

    MyScaffold(
        backgroundColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
        topBar = {
            TitleCentredToolbar(
                title = {
                    Text(
                        text = displayName,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    BackNavigationIcon {
                        navigator.navigateUp()
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding(),
        ) {
            if (com.huanchengfly.tieba.post.im.PrivateMessaging.historyEnabled) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    PlatformInlineAction(
                        enabled = uid.isNotBlank() && !uiState.syncingHistory && uiState.historyHasMore,
                        onClick = { chatViewModel.send(ChatUiIntent.SyncHistory(peerUid, displayName, displayPortrait)) },
                    ) {
                        if (uiState.syncingHistory) {
                            com.huanchengfly.tieba.post.ui.widgets.compose.PlatformLoading(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(when {
                            uiState.syncingHistory -> "正在同步…"
                            !uiState.historyHasMore -> "暂无更多历史"
                            uiState.historyStarted -> "继续同步更早消息"
                            else -> "同步历史消息（尝试）"
                        }, fontSize = 12.sp)
                    }
                }
                if (uiState.historyFeedback.isNotEmpty()) {
                    ChatNotice(uiState.historyFeedback)
                }
            }
            if (status != ImStatus.Ready || uid.isBlank()) {
                ChatNotice(
                    text = when {
                        uid.isBlank() -> "登录后即可发送私信"
                        status is ImStatus.Error -> "私信暂不可用：" + ((status as ImStatus.Error).throwable.message ?: "正在重连")
                        status is ImStatus.Connecting -> "正在连接私信…"
                        else -> "等待网络连接…"
                    },
                    busy = uid.isNotBlank() && status is ImStatus.Connecting
                )
            }
            if (uiState.messages.isEmpty()) {
                Text("暂无消息，试试发送文字或表情", color = ExtendedTheme.colors.textSecondary,
                    fontSize = 12.sp, modifier = Modifier.padding(16.dp))
            }
            val zone = remember { java.util.TimeZone.getDefault() }
            LazyColumn(
                flingBehavior = platformFling(),
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            ) {
                itemsIndexed(uiState.messages, key = { _, item -> "${item.peerUid}-${item.msgId}" }) { index, message ->
                    ChatMessageItem(
                        layout = messageLayout(uiState.messages, index, zone),
                        message = message,
                        peerName = displayName,
                        peerPortrait = displayPortrait,
                    )
                }
            }
            ChatInputBar(
                value = input,
                draftKey = "$uid:$peerUid",
                onValueChange = { input = it },
                enabled = !uiState.sending,
                canSend = status == ImStatus.Ready && uid.isNotBlank(),
                onSend = {
                    val content = input.trim()
                    if (content.isEmpty() || uiState.sending) return@ChatInputBar
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    chatViewModel.send(ChatUiIntent.Send(peerUid, content, displayName, displayPortrait))
                },
            )
        }
    }
}

@Composable
private fun ChatInputBar(
    value: String,
    draftKey: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    canSend: Boolean,
    onSend: () -> Unit,
) {
    var showEmoticons by remember(draftKey) { mutableStateOf(false) }
    var fieldValue by remember(draftKey) { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember(draftKey) { FocusRequester() }
    LaunchedEffect(value, draftKey) {
        if (fieldValue.text != value) fieldValue = TextFieldValue(value, TextRange(value.length))
    }
    BackHandler(showEmoticons) { showEmoticons = false }
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val barColors = androidx.compose.material3.MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().then(if (glass) Modifier else Modifier.background(barColors.surfaceContainer))
        .navigationBarsPadding()) {
        val editor: @Composable () -> Unit = {
            BasicTextField(
                value = fieldValue,
                enabled = enabled,
                onValueChange = { fieldValue = it; onValueChange(it.text) },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged { if (it.isFocused) showEmoticons = false }
                    .then(if (glass) Modifier else Modifier.clip(RoundedCornerShape(24.dp)).background(barColors.surfaceContainerHighest))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                textStyle = TextStyle(
                    fontSize = if (glass) 17.sp else 15.sp,
                    color = barColors.onSurface,
                ),
                cursorBrush = SolidColor(barColors.primary),
                maxLines = 4,
                decorationBox = { innerTextField ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                text = stringResource(id = R.string.chat_input_hint),
                                fontSize = if (glass) 17.sp else 15.sp,
                                color = barColors.onSurfaceVariant,
                            )
                        }
                        innerTextField()
                    }
                },
            )
        }
        val emoji: @Composable () -> Unit = {
            IconButton(enabled = enabled, onClick = {
                if (showEmoticons) {
                    showEmoticons = false
                    focusRequester.requestFocus()
                    keyboard?.show()
                } else {
                    focusManager.clearFocus()
                    keyboard?.hide()
                    showEmoticons = true
                }
            }) {
                Icon(when {
                    glass && showEmoticons -> GlassSymbols.keyboard()
                    glass -> GlassSymbols.smile()
                    showEmoticons -> Icons.Rounded.Keyboard
                    else -> Icons.Rounded.SentimentSatisfied
                },
                    contentDescription = androidx.compose.ui.res.stringResource(if (showEmoticons)
                        com.huanchengfly.tieba.post.R.string.flow_show_keyboard else com.huanchengfly.tieba.post.R.string.insert_emotions),
                    tint = barColors.onSurfaceVariant)
            }
        }
        if (glass) {
            GlassComposer(
                modifier = Modifier,
                canSend = enabled && canSend && value.isNotBlank(),
                sendLabel = stringResource(R.string.chat_btn_send_desc),
                onSend = onSend, leading = emoji, editor = editor,
            )
        } else {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { editor() }
                emoji()
            androidx.compose.material3.FilledIconButton(onClick = onSend, enabled = enabled && canSend && value.isNotBlank()) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = stringResource(id = R.string.chat_btn_send_desc),
                )
            }
            }
        }
        if (showEmoticons && enabled) {
            val panelShape = if (glass) com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes.group
                else com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.item
            Box(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                    .heightIn(max = 220.dp).clip(panelShape)
                    .background(if (glass) barColors.surface else barColors.surfaceContainerHigh)
                    .padding(horizontal = 8.dp),
            ) {
                ClassicEmoticonGrid { emoticon ->
                    val draft = insertChatEmoticon(fieldValue.text, fieldValue.selection.start, fieldValue.selection.end, emoticon.name)
                    fieldValue = TextFieldValue(draft.text, TextRange(draft.cursor))
                    onValueChange(draft.text)
                }
            }
        }
    }
}
