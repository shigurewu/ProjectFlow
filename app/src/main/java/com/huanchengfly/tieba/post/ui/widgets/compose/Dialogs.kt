package com.huanchengfly.tieba.post.ui.widgets.compose

import com.huanchengfly.tieba.post.ui.theme.flow.platformFling

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.FlowGlassShapes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.constraintlayout.compose.Visibility
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.BaseComposeActivity.Companion.LocalWindowSizeClass
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.WindowWidthSizeClass
import com.huanchengfly.tieba.post.ui.widgets.compose.dialogs.AnyPopDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.dialogs.AnyPopDialogProperties
import com.huanchengfly.tieba.post.ui.widgets.compose.dialogs.DirectionState
import com.huanchengfly.tieba.post.ui.widgets.compose.picker.TimePicker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DialogScope.DialogPositiveButton(
    text: String,
    dismissOnClick: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit = {}
) {
    PlatformDialogAction(text, primary = true, enabled = enabled) {
        onClick()
        if (dismissOnClick) dismiss()
    }
}

@Composable
fun DialogScope.DialogNegativeButton(
    text: String,
    onClick: (() -> Unit)? = null
) {
    PlatformDialogAction(text, primary = false) {
        dismiss()
        onClick?.invoke()
    }
}

@Composable
fun TimePickerDialog(
    title: @Composable (DialogScope.() -> Unit),
    currentTime: String,
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier,
    dialogState: DialogState = rememberDialogState(),
    onValueChange: ((String) -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    is24TimeFormat: Boolean = true,
    confirmText: String = stringResource(id = R.string.button_sure_default),
    cancelText: String = stringResource(id = R.string.button_cancel),
    content: @Composable (DialogScope.() -> Unit) = {},
) {
    var timeVal by remember(currentTime, dialogState.show) { mutableStateOf(currentTime) }
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    Dialog(
        modifier = modifier,
        dialogState = dialogState,
        onDismiss = onCancel,
        title = title,
        buttons = {
            DialogPositiveButton(text = confirmText, onClick = { onConfirm.invoke(timeVal) })
            DialogNegativeButton(text = cancelText, onClick = onCancel)
        },
    ) {
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            ProvideTextStyle(value = MaterialTheme.typography.body1) {
                ProvideContentColor(color = ExtendedTheme.colors.text) {
                    content()
                }
            }
            TimePicker(
                currentTime = timeVal,
                onTimeChanged = {
                    if (timeVal != it) {
                        timeVal = it
                        onValueChange?.invoke(it)
                    }
                },
                is24TimeFormat = is24TimeFormat,
                glass = glass
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AlertDialog(
    dialogState: DialogState,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
    confirmText: String = stringResource(id = R.string.button_ok),
    title: @Composable (DialogScope.() -> Unit) = {},
    content: @Composable (DialogScope.() -> Unit) = {},
) {
    Dialog(
        modifier = modifier,
        dialogState = dialogState,
        onDismiss = onDismiss,
        title = title,
        buttons = {
            DialogPositiveButton(text = confirmText)
        },
    ) {
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            ProvideTextStyle(value = MaterialTheme.typography.body1) {
                ProvideContentColor(color = ExtendedTheme.colors.text) {
                    content()
                }
            }
        }
    }
}

@Composable
fun AlertDialog(
    dialogState: DialogState,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
    title: @Composable (DialogScope.() -> Unit) = {},
    content: @Composable (DialogScope.() -> Unit) = {},
    buttons: @Composable (DialogScope.() -> Unit) = {},
) {
    Dialog(
        modifier = modifier,
        dialogState = dialogState,
        onDismiss = onDismiss,
        title = title,
        buttons = buttons,
    ) {
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            ProvideTextStyle(value = MaterialTheme.typography.body1) {
                ProvideContentColor(color = ExtendedTheme.colors.text) {
                    content()
                }
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    dialogState: DialogState,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    onCancel: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    confirmText: String = stringResource(id = R.string.button_sure_default),
    cancelText: String = stringResource(id = R.string.button_cancel),
    title: @Composable (DialogScope.() -> Unit)? = null,
    content: @Composable (DialogScope.() -> Unit) = {},
) {
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        BaseDialog(dialogState = dialogState, onDismiss = onDismiss, direction = DirectionState.CENTER) {
            val scope = this
            Column(
                modifier.padding(horizontal = 24.dp).widthIn(max = 324.dp).fillMaxWidth()
                    .background(ExtendedTheme.colors.card, FlowGlassShapes.panel)
                    .border(0.5.dp, ExtendedTheme.colors.divider, FlowGlassShapes.panel)
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (title != null) {
                    ProvideTextStyle(MaterialTheme.typography.subtitle1.copy(
                        textAlign = TextAlign.Center, fontWeight = FontWeight.Bold
                    )) { title(scope) }
                }
                Box(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState(), flingBehavior = platformFling())) {
                    ProvideTextStyle(MaterialTheme.typography.body2.copy(textAlign = TextAlign.Center)) {
                        content(scope)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) { scope.DialogNegativeButton(cancelText, onCancel) }
                    Box(Modifier.weight(1f)) { scope.DialogPositiveButton(confirmText, onClick = onConfirm) }
                }
            }
        }
    } else if (dialogState.show) {
        val scope = DialogScope {
            dialogState.show = false
            onDismiss?.invoke()
        }
            androidx.compose.material3.AlertDialog(
                modifier = modifier,
                onDismissRequest = { scope.dismiss() },
                title = title?.let { label -> { label(scope) } },
                text = { content(scope) },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = { onConfirm(); scope.dismiss() }) {
                        androidx.compose.material3.Text(confirmText)
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { scope.dismiss(); onCancel?.invoke() }) {
                        androidx.compose.material3.Text(cancelText)
                    }
                }
            )
    }
}

/**
 * 带输入框的对话框
 *
 * @param onValueChange 输入框内容变化时的回调，返回true表示允许变化，false表示不允许变化
 */
@Composable
fun PromptDialog(
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier,
    dialogState: DialogState = rememberDialogState(),
    initialValue: String = "",
    canConfirm: (String) -> Boolean = { true },
    keyboardType: androidx.compose.ui.text.input.KeyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
    onValueChange: (newVal: String, oldVal: String) -> Boolean = { _, _ -> true },
    onCancel: (() -> Unit)? = null,
    confirmText: String = stringResource(id = R.string.button_sure_default),
    cancelText: String = stringResource(id = R.string.button_cancel),
    title: @Composable (DialogScope.() -> Unit)? = null,
    content: @Composable (DialogScope.() -> Unit) = {},
) {
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    var committed by remember { mutableStateOf(false) }
    var textVal by remember { mutableStateOf(initialValue) }
    // 每次显示时重置输入框内容
    LaunchedEffect(dialogState.show) {
        if (dialogState.show) {
            committed = false
            textVal = initialValue
        }
    }
    Dialog(
        modifier = modifier,
        dialogState = dialogState,
        onDismiss = { if (!committed) onCancel?.invoke() },
        title = title,
        buttons = {
            val scope = this
            val submit = {
                if (canConfirm(textVal) && !committed) {
                    committed = true
                    onConfirm(textVal)
                }
            }
            if (glass) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) { scope.DialogNegativeButton(cancelText) }
                    Box(Modifier.weight(1f)) {
                        scope.DialogPositiveButton(confirmText, enabled = canConfirm(textVal), onClick = submit)
                    }
                }
            } else {
                DialogPositiveButton(confirmText, enabled = canConfirm(textVal), onClick = submit)
                DialogNegativeButton(cancelText)
            }
        },
    ) {
        val focusRequester = remember { FocusRequester() }
        val softwareKeyboardController = LocalSoftwareKeyboardController.current
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ProvideTextStyle(value = MaterialTheme.typography.body1) {
                ProvideContentColor(color = ExtendedTheme.colors.text) {
                    content()
                }
            }
            if (glass) {
                val palette = androidx.compose.material3.MaterialTheme.colorScheme
                val clear = androidx.compose.ui.graphics.Color.Transparent
                androidx.compose.material3.TextField(
                    value = textVal,
                    onValueChange = { if (onValueChange(it, textVal)) textVal = it },
                    singleLine = true,
                    modifier = Modifier.focusRequester(focusRequester).fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = keyboardType),
                    keyboardActions = KeyboardActions(onDone = { softwareKeyboardController?.hide() }),
                    colors = androidx.compose.material3.TextFieldDefaults.colors(
                        focusedContainerColor = palette.surfaceContainerHighest,
                        unfocusedContainerColor = palette.surfaceContainerHighest,
                        focusedIndicatorColor = clear, unfocusedIndicatorColor = clear,
                        focusedTextColor = palette.onSurface, unfocusedTextColor = palette.onSurface
                    )
                )
            } else androidx.compose.material3.OutlinedTextField(
                value = textVal,
                onValueChange = {
                    if (onValueChange.invoke(it, textVal)) textVal = it
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = keyboardType),
                keyboardActions = KeyboardActions(
                    onDone = { softwareKeyboardController?.hide() }
                ),
                modifier = Modifier
                    .focusRequester(focusRequester)
                    .fillMaxWidth(),
                shape = com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes.item
            )
            LaunchedEffect(focusRequester) {
                focusRequester.requestFocus()
                launch {
                    delay(300)
                    softwareKeyboardController?.show()
                }
            }
        }
    }
}

@Composable
fun BaseDialog(
    modifier: Modifier = Modifier,
    dialogState: DialogState = rememberDialogState(),
    onDismiss: (() -> Unit)? = null,
    direction: DirectionState = DirectionState.BOTTOM,
    cancelable: Boolean = true,
    cancelableOnTouchOutside: Boolean = true,
    imePadding: Boolean = true,
    content: @Composable (DialogScope.() -> Unit),
) {
    var showDialog by remember {
        mutableStateOf(false)
    }
    var isActiveClose by remember {
        mutableStateOf(false)
    }
    LaunchedEffect(dialogState.show) {
        if (dialogState.show) {
            showDialog = true
            isActiveClose = false
        } else {
            isActiveClose = true
        }
    }
    if (showDialog) {
        val dialogScope = DialogScope(
            onDismiss = {
                isActiveClose = true
            },
        )
        AnyPopDialog(
            isActiveClose = isActiveClose,
            onDismiss = {
                onDismiss?.invoke()
                dialogState.show = false
                showDialog = false
            },
            properties = AnyPopDialogProperties(
                direction = direction,
                dismissOnBackPress = cancelable,
                dismissOnClickOutside = cancelableOnTouchOutside,
                imePadding = imePadding
            )
        ) {
            ProvideContentColor(color = ExtendedTheme.colors.text) {
                dialogScope.content()
            }
        }
    }
}

@Composable
fun Dialog(
    modifier: Modifier = Modifier,
    dialogState: DialogState = rememberDialogState(),
    onDismiss: (() -> Unit)? = null,
    cancelable: Boolean = true,
    cancelableOnTouchOutside: Boolean = true,
    title: @Composable (DialogScope.() -> Unit)? = null,
    buttons: @Composable (DialogScope.() -> Unit) = {},
    content: @Composable (DialogScope.() -> Unit),
) {
    val windowWidthSizeClass = LocalWindowSizeClass.current.widthSizeClass
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    BaseDialog(
        modifier = modifier,
        dialogState = dialogState,
        onDismiss = onDismiss,
        direction = if (!glass && windowWidthSizeClass == WindowWidthSizeClass.Compact) {
            DirectionState.BOTTOM
        } else {
            DirectionState.CENTER
        },
        cancelable = cancelable,
        cancelableOnTouchOutside = cancelableOnTouchOutside,
    ) {
        val dialogShape = if (glass) FlowGlassShapes.panel else RoundedCornerShape(28.dp)
        ConstraintLayout(
            modifier = modifier
                .wrapContentHeight()
                .animateContentSize()
                .widthIn(max = if (glass) 380.dp else 560.dp)
                .fillMaxWidth()
                .padding(16.dp)
                .background(
                    color = if (glass) ExtendedTheme.colors.card else ExtendedTheme.colors.windowBackground,
                    shape = dialogShape
                )
                .then(
                    if (glass) Modifier.border(
                        0.5.dp, ExtendedTheme.colors.divider, dialogShape
                    ) else Modifier
                )
                .padding(vertical = if (glass) 16.dp else 24.dp),
        ) {
            val (titleRef, contentRef, buttonsRef) = createRefs()
            Column(
                modifier = Modifier
                    .constrainAs(titleRef) {
                        top.linkTo(parent.top)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                        visibility = if (title == null) {
                            Visibility.Gone
                        } else {
                            Visibility.Visible
                        }
                    }
            ) {
                if (title != null) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .align(if (glass) Alignment.CenterHorizontally else Alignment.Start)
                    ) {
                        ProvideTextStyle(value = if (glass) androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold) else androidx.compose.material3.MaterialTheme.typography.headlineSmall) {
                            title()
                        }
                    }
                }
            }
            Column(
                modifier = Modifier
                    .constrainAs(contentRef) {
                        top.linkTo(titleRef.bottom, margin = 16.dp, goneMargin = 0.dp)
                        bottom.linkTo(buttonsRef.top, margin = 16.dp, goneMargin = 0.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        height = Dimension.preferredWrapContent
                    }
            ) {
                content()
            }
            Column(
                modifier = Modifier
                    .constrainAs(buttonsRef) {
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        bottom.linkTo(parent.bottom)
                        width = Dimension.fillToConstraints
                    }
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                buttons()
            }
        }
    }
}

@Composable
fun rememberDialogState(): DialogState {
    return rememberSaveable(saver = DialogState.Saver) {
        DialogState()
    }
}

@Stable
class DialogState private constructor(
    show: Boolean
) {
    constructor() : this(show = false)

    var show by mutableStateOf(show)

    fun show() {
        show = true
    }

    companion object {
        val Saver: Saver<DialogState, *> = listSaver(
            save = {
                listOf<Any>(
                    it.show,
                )
            },
            restore = {
                DialogState(
                    show = it[0] as Boolean
                )
            }
        )
    }
}

class DialogScope(
    private val onDismiss: () -> Unit,
) {
    fun dismiss() {
        onDismiss()
    }
}