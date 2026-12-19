package com.xiaojunke.pawdiary

import android.app.Application

/**
 * 应用入口。P0 先留空，P1 接入依赖容器（AppContainer）时在这里初始化：
 * 数据库、网络、DataStore 都从这里取，页面不自己 new。
 */
class PawApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
