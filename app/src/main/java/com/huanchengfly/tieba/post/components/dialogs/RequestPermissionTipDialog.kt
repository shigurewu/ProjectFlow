package com.huanchengfly.tieba.post.components.dialogs

import android.content.Context
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.utils.PermissionUtils
import com.huanchengfly.tieba.post.ui.widgets.compose.showActivityPrompt

class RequestPermissionTipDialog(
    private val context: Context,
    private val permission: PermissionUtils.PermissionData,
) {
    var onConfirm: (() -> Unit)? = null
    var onCancel: (() -> Unit)? = null
    private var close: (() -> Unit)? = null

    fun show() {
        dismiss()
        val name = PermissionUtils.transformText(context, permission.permissions).first()
        close = context.showActivityPrompt(
            context.getString(R.string.title_request_permission_tip_dialog, name),
            context.getString(R.string.message_request_permission_tip_dialog, permission.desc),
            R.string.button_request_grant, R.string.button_cancel,
            onCancel = { onCancel?.invoke() },
            onConfirm = { onConfirm?.invoke() }
        )
    }

    fun dismiss() {
        close?.invoke()
        close = null
    }
}
