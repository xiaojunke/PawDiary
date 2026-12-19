package com.xiaojunke.pawdiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.xiaojunke.pawdiary.ui.navigation.MainScaffold
import com.xiaojunke.pawdiary.ui.theme.PawDiaryTheme

/**
 * 唯一的 Activity（单 Activity + Compose 路由）。
 * P0：直接进入带底部 4 个 Tab 的主界面；
 * P1 末尾再加登录门：DataStore 里没有当前用户时先显示登录页。
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PawDiaryTheme {
                MainScaffold()
            }
        }
    }
}
