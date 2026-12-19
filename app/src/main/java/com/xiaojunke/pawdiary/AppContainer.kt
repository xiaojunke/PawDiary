package com.xiaojunke.pawdiary

import android.content.Context
import com.xiaojunke.pawdiary.data.SessionStore
import com.xiaojunke.pawdiary.data.SettingsStore
import com.xiaojunke.pawdiary.data.local.CareDao
import com.xiaojunke.pawdiary.data.local.DbHelper
import com.xiaojunke.pawdiary.data.local.ExpenseDao
import com.xiaojunke.pawdiary.data.local.FoodDao
import com.xiaojunke.pawdiary.data.local.FoodSeeder
import com.xiaojunke.pawdiary.data.local.PetDao
import com.xiaojunke.pawdiary.data.local.ReminderDao
import com.xiaojunke.pawdiary.data.local.UserDao
import com.xiaojunke.pawdiary.data.local.WeightDao
import com.xiaojunke.pawdiary.data.repo.AuthRepository
import com.xiaojunke.pawdiary.data.repo.FoodRepository
import com.xiaojunke.pawdiary.data.repo.HealthRepository
import com.xiaojunke.pawdiary.data.repo.PetRepository
import com.xiaojunke.pawdiary.data.repo.ReminderRepository

/**
 * 手写的依赖容器：数据库、DAO、仓库、会话与设置都在这里创建一次，
 * 页面通过 AndroidViewModel 从 Application 取，不自己 new 数据库或 Retrofit。
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    // ---------- 本地数据 ----------
    val dbHelper = DbHelper(appContext)
    val userDao = UserDao(dbHelper)
    val petDao = PetDao(dbHelper)
    val careDao = CareDao(dbHelper)
    val reminderDao = ReminderDao(dbHelper)
    val weightDao = WeightDao(dbHelper)
    val expenseDao = ExpenseDao(dbHelper)
    val foodDao = FoodDao(dbHelper)
    val foodSeeder = FoodSeeder(appContext, foodDao)

    // ---------- 设置与会话 ----------
    val settings = SettingsStore(appContext)
    val session = SessionStore(appContext)

    // ---------- 仓库 ----------
    val authRepository = AuthRepository(userDao)
    val petRepository = PetRepository(petDao, careDao, reminderDao, weightDao, expenseDao)
    val reminderRepository = ReminderRepository(reminderDao)
    val healthRepository = HealthRepository(weightDao, expenseDao)
    val foodRepository = FoodRepository(foodDao, foodSeeder)
}
