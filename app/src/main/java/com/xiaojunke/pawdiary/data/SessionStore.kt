package com.xiaojunke.pawdiary.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

/**
 * 当前登录会话（DataStore Preferences）。
 * 只存用户名与登录通道；退出登录清掉这两项即可，各账号的业务数据仍留在 SQLite 里。
 */
class SessionStore(context: Context) {

    data class Session(val username: String, val channel: String)

    private val dataStore = context.applicationContext.sessionDataStore

    val session: Flow<Session?> = dataStore.data.map { prefs ->
        val user = prefs[KEY_USERNAME]
        if (user.isNullOrEmpty()) null else Session(user, prefs[KEY_CHANNEL] ?: CHANNEL_LOCAL)
    }

    suspend fun setSession(username: String, channel: String) {
        dataStore.edit { prefs ->
            prefs[KEY_USERNAME] = username
            prefs[KEY_CHANNEL] = channel
        }
    }

    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_USERNAME)
            prefs.remove(KEY_CHANNEL)
        }
    }

    companion object {
        const val CHANNEL_NETWORK = "network"
        const val CHANNEL_LOCAL = "local"
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_CHANNEL = stringPreferencesKey("channel")
    }
}
