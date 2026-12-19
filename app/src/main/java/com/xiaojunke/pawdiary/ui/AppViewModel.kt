package com.xiaojunke.pawdiary.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaojunke.pawdiary.PawApplication
import com.xiaojunke.pawdiary.data.SessionStore
import com.xiaojunke.pawdiary.data.SettingsStore
import com.xiaojunke.pawdiary.service.RadioService
import com.xiaojunke.pawdiary.util.ReminderAlarmSync
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 会话加载状态：DataStore 第一次读出来之前显示加载占位，避免登录页闪一下 */
data class SessionUi(val loading: Boolean, val session: SessionStore.Session?)

/**
 * 根级 ViewModel：登录会话（决定显示登录门还是主界面）+ 主题模式。
 * 语言切换需要 recreate Activity，走 SettingsStore 直接写后由页面触发 recreate。
 */
class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as PawApplication).container

    val themeMode: StateFlow<Int> = container.settings.themeMode

    val session: StateFlow<SessionUi> = container.session.session
        .map { SessionUi(loading = false, session = it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionUi(loading = true, session = null))

    init {
        // 提醒闹钟跟着登录态走：退出即全部取消，登录/启动时只挂当前用户启用的提醒
        viewModelScope.launch {
            container.session.session.collect { s ->
                withContext(Dispatchers.IO) {
                    val app = getApplication<Application>()
                    if (s == null) {
                        ReminderAlarmSync.cancelAll(app, container.reminderRepository)
                    } else {
                        ReminderAlarmSync.armForUser(app, container.reminderRepository, s.username)
                    }
                }
            }
        }
    }

    fun setThemeMode(mode: Int) {
        container.settings.setThemeMode(mode)
    }

    fun setLanguage(lang: String) {
        container.settings.setLanguage(lang)
    }

    fun logout() {
        viewModelScope.launch {
            // 退出前停掉上一个账号的安抚电台，避免换号后还在后台响/留通知
            RadioService.stopIfRunning(getApplication())
            container.session.clear()
        }
    }

    companion object {
        const val THEME_SYSTEM = SettingsStore.THEME_SYSTEM
        const val THEME_LIGHT = SettingsStore.THEME_LIGHT
        const val THEME_DARK = SettingsStore.THEME_DARK
    }
}
