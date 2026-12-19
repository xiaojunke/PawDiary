package com.xiaojunke.pawdiary.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 应用设置（SharedPreferences）：
 * - 语言（zh / en）：attachBaseContext 要在主线程同步读取，所以放 SharedPreferences；
 * - 主题（跟随系统 / 浅色 / 深色）；
 * - 记住密码（登录页勾选后保存的账号密码）。
 */
class SettingsStore(context: Context) {

    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(sp.getInt(KEY_THEME, THEME_SYSTEM))
    val themeMode: StateFlow<Int> = _themeMode

    fun language(): String = sp.getString(KEY_LANG, LANG_ZH) ?: LANG_ZH

    fun setLanguage(lang: String) {
        sp.edit().putString(KEY_LANG, lang).apply()
    }

    fun setThemeMode(mode: Int) {
        sp.edit().putInt(KEY_THEME, mode).apply()
        _themeMode.value = mode
    }

    // ---------- 记住密码 ----------

    fun isRemember(): Boolean = sp.getBoolean(KEY_REMEMBER, false)

    fun rememberedUsername(): String = sp.getString(KEY_USERNAME, "") ?: ""

    fun rememberedPassword(): String = sp.getString(KEY_PASSWORD, "") ?: ""

    fun saveAccount(username: String, password: String) {
        sp.edit()
            .putBoolean(KEY_REMEMBER, true)
            .putString(KEY_USERNAME, username)
            .putString(KEY_PASSWORD, password)
            .apply()
    }

    fun clearRemembered() {
        sp.edit()
            .putBoolean(KEY_REMEMBER, false)
            .remove(KEY_USERNAME)
            .remove(KEY_PASSWORD)
            .apply()
    }

    companion object {
        const val PREFS_NAME = "settings"
        const val KEY_LANG = "lang"
        const val KEY_THEME = "theme_mode"

        const val LANG_ZH = "zh"
        const val LANG_EN = "en"

        const val THEME_SYSTEM = 0
        const val THEME_LIGHT = 1
        const val THEME_DARK = 2

        private const val KEY_REMEMBER = "remember_password"
        private const val KEY_USERNAME = "remember_username"
        private const val KEY_PASSWORD = "remember_password_value"

        /** 供 attachBaseContext 在 SettingsStore 实例创建之前直接读语言 */
        fun readLanguage(context: Context): String {
            val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return sp.getString(KEY_LANG, LANG_ZH) ?: LANG_ZH
        }
    }
}
