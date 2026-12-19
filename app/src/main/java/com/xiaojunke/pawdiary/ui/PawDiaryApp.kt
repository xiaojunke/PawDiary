package com.xiaojunke.pawdiary.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaojunke.pawdiary.data.SettingsStore
import com.xiaojunke.pawdiary.ui.login.AuthFlow
import com.xiaojunke.pawdiary.ui.navigation.MainScaffold
import com.xiaojunke.pawdiary.ui.theme.PawDiaryTheme

/**
 * 应用根 Composable：
 * 会话加载中 → 转圈；未登录 → 登录 / 注册流（登录门）；已登录 → 主界面（底部 4 Tab）。
 * 主题跟随设置（跟随系统 / 浅色 / 深色），语言切换后由 Activity recreate 生效。
 */
@Composable
fun PawDiaryApp(
    initialRoute: String? = null,
    onRouteConsumed: () -> Unit = {}
) {
    val vm: AppViewModel = viewModel()
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val sessionUi by vm.session.collectAsStateWithLifecycle()

    val darkTheme = when (themeMode) {
        SettingsStore.THEME_LIGHT -> false
        SettingsStore.THEME_DARK -> true
        else -> isSystemInDarkTheme()
    }

    PawDiaryTheme(darkTheme = darkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val session = sessionUi.session
            when {
                sessionUi.loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                session == null -> AuthFlow()

                else -> MainScaffold(
                    username = session.username,
                    channel = session.channel,
                    initialRoute = initialRoute,
                    onRouteConsumed = onRouteConsumed
                )
            }
        }
    }
}
