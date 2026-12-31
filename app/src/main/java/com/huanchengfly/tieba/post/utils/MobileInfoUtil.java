package com.huanchengfly.tieba.post.utils;

import android.content.Context;

public class MobileInfoUtil {
    public static final String DEFAULT_IMEI = "000000000000000";

    // Keep the API field stable without requesting a hardware identifier.
    public static String getIMEI(Context context) {
        return DEFAULT_IMEI;
    }
}
