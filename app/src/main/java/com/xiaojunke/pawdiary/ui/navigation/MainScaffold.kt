package com.xiaojunke.pawdiary.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.ui.health.HealthScreen
import com.xiaojunke.pawdiary.ui.home.HomeScreen
import com.xiaojunke.pawdiary.ui.login.LoginScreen
import com.xiaojunke.pawdiary.ui.mine.MineScreen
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
 * 目前只有 4 个 Tab 页和登录占位页；P1 各自补上 petEdit、reminderEdit、foods、foodDetail、radio。
 */
@Composable
fun MainScaffold(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        // 切 Tab 时保留各 Tab 自己的状态，返回键回到首页
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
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
            composable(Routes.HOME) { HomeScreen() }
            composable(Routes.HEALTH) { HealthScreen() }
            composable(Routes.TOOLS) { ToolsScreen() }
            composable(Routes.MINE) {
                MineScreen(onOpenLogin = { navController.navigate(Routes.LOGIN) })
            }
            composable(Routes.LOGIN) {
                LoginScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
