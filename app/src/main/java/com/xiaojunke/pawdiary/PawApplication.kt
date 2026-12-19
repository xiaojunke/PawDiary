package com.xiaojunke.pawdiary

import android.app.Application
import com.xiaojunke.pawdiary.util.NotificationHelper

/**
 * 应用入口：初始化依赖容器、通知渠道，并在后台线程预热食物百科种子数据。
 */
class PawApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannels(this)
        // 首次启动把 assets/foods.json 导入 food 表；放子线程避免拖慢冷启动
        Thread { container.foodRepository.ensureSeeded() }.start()
    }
}
