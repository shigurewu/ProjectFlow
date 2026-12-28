package com.huanchengfly.tieba.post.components.dialogs;

import android.content.Context;
import androidx.annotation.NonNull;
import com.huanchengfly.tieba.post.R;
import com.huanchengfly.tieba.post.interfaces.OnDeniedCallback;
import com.huanchengfly.tieba.post.interfaces.OnGrantedCallback;
import com.huanchengfly.tieba.post.models.PermissionBean;
import com.huanchengfly.tieba.post.ui.widgets.compose.ActivityPromptKt;
import com.huanchengfly.tieba.post.utils.SharedPreferencesUtil;
import kotlin.Unit;

public class PermissionDialog {
    public static final int STATE_DENIED = 2;
    public static final int STATE_ALLOW = 1;
    public static final int STATE_UNSET = 0;
    private final Context context;
    private final PermissionBean permissionBean;
    private OnGrantedCallback onGrantedCallback;
    private OnDeniedCallback onDeniedCallback;

    public PermissionDialog(@NonNull Context context, @NonNull PermissionBean permissionBean) {
        this.context = context;
        this.permissionBean = permissionBean;
    }

    public PermissionDialog setOnGrantedCallback(OnGrantedCallback callback) {
        onGrantedCallback = callback;
        return this;
    }

    public PermissionDialog setOnDeniedCallback(OnDeniedCallback callback) {
        onDeniedCallback = callback;
        return this;
    }

    private void deliver(int state, boolean remember) {
        if (state == STATE_ALLOW) {
            if (onGrantedCallback != null) onGrantedCallback.onGranted(remember);
        } else if (onDeniedCallback != null) {
            onDeniedCallback.onDenied(remember);
        }
    }

    public void show() {
        String key = permissionBean.getData() + "_" + permissionBean.getId();
        android.content.SharedPreferences prefs =
                SharedPreferencesUtil.get(context, SharedPreferencesUtil.SP_PERMISSION);
        int state = prefs.getInt(key, STATE_UNSET);
        if (state != STATE_UNSET) {
            deliver(state, true);
            return;
        }
        ActivityPromptKt.showActivityPrompt(context, permissionBean.getTitle(), "",
                R.string.button_allow, R.string.button_denied, false, permissionBean.getIcon(),
                remember -> {
                    if (remember) prefs.edit().putInt(key, STATE_DENIED).apply();
                    deliver(STATE_DENIED, remember);
                    return Unit.INSTANCE;
                },
                remember -> {
                    if (remember) prefs.edit().putInt(key, STATE_ALLOW).apply();
                    deliver(STATE_ALLOW, remember);
                    return Unit.INSTANCE;
                });
    }

    public static class CustomPermission {
        public static final int PERMISSION_LOCATION = 0;
        public static final int PERMISSION_START_APP = 1;
        public static final int PERMISSION_CLIPBOARD_COPY = 2;
    }
}