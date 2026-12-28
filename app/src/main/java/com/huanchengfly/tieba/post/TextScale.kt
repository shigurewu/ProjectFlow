package com.huanchengfly.tieba.post

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import kotlinx.coroutines.flow.map

internal fun safeTextScale(value: Float): Float =
    if (value.isFinite() && value in 0.7f..2f) value else 1f

private val textScaleKey = floatPreferencesKey("fontScale")
private val systemTextScaleKey = booleanPreferencesKey("flow_system_scale")

internal data class TextScaleSettings(val scale: Float = 1f, val followSystem: Boolean = true)

@Composable
internal fun Context.textScaleSettingsAsState(): androidx.compose.runtime.State<TextScaleSettings> {
    val store = dataStore
    val settings = remember(store) {
        store.readablePreferences().map { preferences ->
            val scale = safeTextScale(preferences.valueOrDefault(textScaleKey, 1f))
            TextScaleSettings(scale, preferences.valueOrDefault(systemTextScaleKey, scale == 1f))
        }
    }
    return settings.collectAsState(TextScaleSettings())
}

internal suspend fun Context.setTextScaleMode(followSystem: Boolean) =
    editTextScale { it[systemTextScaleKey] = followSystem }

internal suspend fun Context.setCustomTextScale(scale: Float) = editTextScale {
    it[textScaleKey] = safeTextScale(scale)
    it[systemTextScaleKey] = false
}

private suspend fun Context.editTextScale(
    transform: suspend (androidx.datastore.preferences.core.MutablePreferences) -> Unit,
): Boolean = try {
    dataStore.edit(transform)
    true
} catch (error: java.io.IOException) {
    android.util.Log.w("AppPreferences", "Could not save text scale", error)
    android.widget.Toast.makeText(this, R.string.flow_text_scale_save_error, android.widget.Toast.LENGTH_SHORT).show()
    false
}