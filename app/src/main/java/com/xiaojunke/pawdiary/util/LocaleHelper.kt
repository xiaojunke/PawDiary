package com.xiaojunke.pawdiary.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * 应用内语言切换：把指定语言的 Configuration 包进 Context，
 * MainActivity 在 attachBaseContext 里调用；切换语言后调用 activity.recreate() 生效。
 */
object LocaleHelper {

    fun wrap(context: Context, lang: String): Context {
        val locale = if (lang == "en") Locale.ENGLISH else Locale.SIMPLIFIED_CHINESE
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    /**
     * 服务 / 广播 / 通知拿不到 Activity 的 Context，按设置里的应用语言包一层，
     * 保证通知栏文案和界面语言一致（否则会跟随系统语言）。
     */
    fun wrapForApp(context: Context): Context {
        val prefs = context.getSharedPreferences(
            com.xiaojunke.pawdiary.data.SettingsStore.PREFS_NAME,
            Context.MODE_PRIVATE
        )
        val lang = prefs.getString(com.xiaojunke.pawdiary.data.SettingsStore.KEY_LANG, "zh") ?: "zh"
        return wrap(context, lang)
    }
}
