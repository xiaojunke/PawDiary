package com.xiaojunke.pawdiary.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.ui.food.FoodDetailScreen
import com.xiaojunke.pawdiary.ui.food.FoodsScreen
import com.xiaojunke.pawdiary.ui.health.HealthScreen
import com.xiaojunke.pawdiary.ui.health.ReminderEditScreen
import com.xiaojunke.pawdiary.ui.home.HomeScreen
import com.xiaojunke.pawdiary.ui.mine.MineScreen
import com.xiaojunke.pawdiary.ui.pet.PetEditScreen
import com.xiaojunke.pawdiary.ui.radio.RadioScreen
import com.xiaojunke.pawdiary.ui.tools.ToolsScreen

/** 底部 4 个 Tab：路由 + 图标 + 文案资源。 */
private data class TabItem(
    val route: String,
    val icon: ImageVector,
    @param:StringRes val labelRes: Int
)

private val tabs = listOf(
    TabItem(Routes.HOME, Icons.Filled.Home, R.string.tab_home),
    TabItem(Routes.HEALTH, Icons.Filled.Favorite, R.string.tab_health),
    TabItem(Routes.TOOLS, Icons.Filled.Build, R.string.tab_tools),
    TabItem(Routes.MINE, Icons.Filled.Person, R.string.tab_mine)
)

/**
 * 主骨架：底部导航 + NavHost。
 * 四个 Tab 显示底栏；二级页（petEdit / reminderEdit / foods / foodDetail / radio）自动收起底栏。
 * 通知点击带路由进来（[initialRoute]）时，首次进入自动跳到对应页面。
 */
@Composable
fun MainScaffold(
    username: String,
    channel: String,
    initialRoute: String? = null,
    onRouteConsumed: () -> Unit = {},
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    // 首页快捷入口跳到健康页指定子页签（0 提醒 / 1 体重 / 2 开销）
    var pendingHealthTab by rememberSaveable { mutableStateOf<Int?>(null) }

    fun switchTab(route: String) {
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    LaunchedEffect(initialRoute) {
        if (!initialRoute.isNullOrEmpty()) {
            navController.navigate(initialRoute) { launchSingleTop = true }
            onRouteConsumed()
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { switchTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                            label = { Text(stringResource(tab.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    username = username,
                    onAddPet = { navController.navigate(Routes.petEdit(0L)) },
                    onEditPet = { petId -> navController.navigate(Routes.petEdit(petId)) },
                    onOpenHealth = { tab ->
                        pendingHealthTab = tab
                        switchTab(Routes.HEALTH)
                    },
                    onOpenFoods = { navController.navigate(Routes.FOODS) },
                    onOpenRadio = { navController.navigate(Routes.RADIO) }
                )
            }
            composable(Routes.HEALTH) {
                HealthScreen(
                    initialTab = pendingHealthTab,
                    onTabConsumed = { pendingHealthTab = null },
                    onAddReminder = { navController.navigate(Routes.reminderEdit(0L)) },
                    onEditReminder = { reminderId -> navController.navigate(Routes.reminderEdit(reminderId)) }
                )
            }
            composable(Routes.TOOLS) {
                ToolsScreen(
                    onOpenFoods = { navController.navigate(Routes.FOODS) },
                    onOpenRadio = { navController.navigate(Routes.RADIO) }
                )
            }
            composable(Routes.MINE) {
                MineScreen(username = username, channel = channel)
            }

            composable(
                route = Routes.PET_EDIT,
                arguments = listOf(navArgument("petId") { type = NavType.LongType; defaultValue = 0L })
            ) { entry ->
                PetEditScreen(
                    petId = entry.arguments?.getLong("petId") ?: 0L,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.REMINDER_EDIT,
                arguments = listOf(navArgument("reminderId") { type = NavType.LongType; defaultValue = 0L })
            ) { entry ->
                ReminderEditScreen(
                    reminderId = entry.arguments?.getLong("reminderId") ?: 0L,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FOODS) {
                FoodsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenDetail = { foodId -> navController.navigate(Routes.foodDetail(foodId)) }
                )
            }

            composable(
                route = Routes.FOOD_DETAIL,
                arguments = listOf(navArgument("foodId") { type = NavType.LongType })
            ) { entry ->
                FoodDetailScreen(
                    foodId = entry.arguments?.getLong("foodId") ?: 0L,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.RADIO) {
                RadioScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
