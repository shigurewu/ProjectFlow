package com.huanchengfly.tieba.post.ui.widgets.compose

import android.content.Context
import android.view.ViewGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.view.doOnDetach
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.findActivity
import com.huanchengfly.tieba.post.ui.common.theme.compose.TiebaLiteTheme

/** A zero-size owner for prompts initiated by non-composable Android callbacks. */
internal fun Context.showActivityPrompt(
    title: String,
    message: String,
    positive: Int,
    negative: Int? = android.R.string.cancel,
    cancelable: Boolean = true,
    permissionIcon: Int? = null,
    onCancel: (Boolean) -> Unit = {},
    onConfirm: (Boolean) -> Unit,
): () -> Unit {
    val activity = findActivity()
    val parent = activity?.findViewById<ViewGroup>(android.R.id.content)
    if (activity == null || activity.isFinishing || activity.isDestroyed || parent == null) {
        onCancel(false)
        return {}
    }
    val host = ComposeView(activity)
    val result = PromptResult({ parent.removeView(host) }, onCancel, onConfirm)
    host.setContent {
        TiebaLiteTheme {
            var persist by remember { mutableStateOf(false) }
            PlatformActionDialog(
                title = title,
                onDismissRequest = { result.cancel(persist) },
                action = stringResource(positive),
                cancelable = cancelable,
                showCancel = negative != null,
                cancelText = negative?.let { stringResource(it) },
                onAction = { result.confirm(persist) }
            ) {
                if (message.isNotEmpty()) Text(message)
                if (permissionIcon != null) {
                    Icon(painterResource(permissionIcon), contentDescription = null)
                    PlatformChoice(stringResource(R.string.title_not_ask), persist, { persist = it })
                }
            }
        }
    }
    parent.addView(host, 0, 0)
    host.doOnDetach { result.detached() }
    return result::dismiss
}
