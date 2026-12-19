package com.xiaojunke.pawdiary

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.xiaojunke.pawdiary.data.SettingsStore
import com.xiaojunke.pawdiary.ui.PawDiaryApp
import com.xiaojunke.pawdiary.util.LocaleHelper

/**
 * 唯一的 Activity：
 * - attachBaseContext 按设置里的语言包一层 Configuration，应用内切换语言后 recreate() 生效；
 * - 通知点击带 EXTRA_ROUTE 进来时，启动后自动跳到对应页面（如提醒通知进健康页）。
 */
class MainActivity : ComponentActivity() {

    private val routeExtra = mutableStateOf<String?>(null)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase, SettingsStore.readLanguage(newBase)))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        routeExtra.value = intent?.getStringExtra(EXTRA_ROUTE)
        setContent {
            PawDiaryApp(
                initialRoute = routeExtra.value,
                onRouteConsumed = { routeExtra.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        routeExtra.value = intent.getStringExtra(EXTRA_ROUTE)
    }

    companion object {
        const val EXTRA_ROUTE = "extra_route"
    }
}
