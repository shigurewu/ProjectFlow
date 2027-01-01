package com.huanchengfly.tieba.post.utils

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppPreferencesUtilsTest {
    @Test fun firstHomeAndReplyReadsAndWritesOnlyNeedTheStore() {
        val store = object : DataStore<Preferences> {
            override val data = MutableStateFlow(
                preferencesOf(
                    booleanPreferencesKey("listSingle") to true,
                    booleanPreferencesKey("hideReply") to true,
                    booleanPreferencesKey("liftUpBottomBar") to false,
                )
            )
            override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
                transform(data.value).also { data.value = it }
        }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val preferences = AppPreferencesUtils(store, scope)
            assertTrue(preferences.listSingle)
            assertTrue(preferences.hideReply)
            assertFalse(preferences.liftUpBottomBar)
            preferences.hideReply = false
            assertEquals(false, store.data.value[booleanPreferencesKey("hideReply")])
        } finally {
            scope.cancel()
        }
    }
}
