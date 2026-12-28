package com.huanchengfly.tieba.post.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.huanchengfly.tieba.post.App
import kotlinx.collections.immutable.persistentListOf


object LauncherIcons {
    const val NEW_ICON = "com.huanchengfly.tieba.post.MainActivityV2"
    const val DEFAULT_LAUNCHER_ALIAS = "com.huanchengfly.tieba.post.MainActivityIconDefault"
    const val NEW_ICON_THEMED = "com.huanchengfly.tieba.post.MainActivityIconThemed"
    const val NEW_ICON_INVERT = "com.huanchengfly.tieba.post.MainActivityIconInvert"
    const val OLD_ICON = "com.huanchengfly.tieba.post.MainActivityIconOld"

    const val DEFAULT_ICON = NEW_ICON

    val ICONS = persistentListOf(NEW_ICON, NEW_ICON_THEMED, NEW_ICON_INVERT, OLD_ICON)


    const val OLD_LAUNCHER_ICON = "com.huanchengfly.tieba.post.activities.MainActivity"
}

object AppIconUtil {
    const val PREF_KEY_APP_ICON = "app_icon"

    private val context: Context
        get() = App.INSTANCE

    private val appPreferences: AppPreferencesUtils
        get() = context.appPreferences

    @Synchronized
    fun setIcon(
        icon: String = appPreferences.appIcon ?: LauncherIcons.NEW_ICON,
        isThemed: Boolean = appPreferences.useThemedIcon,
    ) {
        val selectedAlias = when {
            icon == LauncherIcons.NEW_ICON_THEMED || (icon == LauncherIcons.NEW_ICON && isThemed) -> LauncherIcons.NEW_ICON_THEMED
            icon == LauncherIcons.NEW_ICON_INVERT -> LauncherIcons.NEW_ICON_INVERT
            icon == LauncherIcons.OLD_ICON -> LauncherIcons.OLD_ICON
            else -> LauncherIcons.DEFAULT_LAUNCHER_ALIAS
        }
        val aliases = listOf(
            LauncherIcons.DEFAULT_LAUNCHER_ALIAS,
            LauncherIcons.NEW_ICON_THEMED,
            LauncherIcons.NEW_ICON_INVERT,
            LauncherIcons.OLD_ICON,
        )
        // Keep the actual activity and legacy pinned shortcuts available during icon changes.
        val enabledComponents = listOf(LauncherIcons.NEW_ICON, LauncherIcons.OLD_LAUNCHER_ICON, selectedAlias)
        val disabledComponents = aliases.filterNot { it == selectedAlias }
        val packageManager = context.packageManager
        val changes = (enabledComponents.map { it to PackageManager.COMPONENT_ENABLED_STATE_ENABLED } +
            disabledComponents.map { it to PackageManager.COMPONENT_ENABLED_STATE_DISABLED })
            .map { (name, state) -> ComponentName(context, name) to state }
            .filter { (component, state) -> packageManager.getComponentEnabledSetting(component) != state }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (changes.isNotEmpty()) {
                packageManager.setComponentEnabledSettings(changes.map { (component, state) ->
                    PackageManager.ComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
                })
            }
        } else {
            changes.forEach { (component, state) ->
                packageManager.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            }
        }
    }
}