package com.lck.gametool.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel // 注意引入这个方法
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lck.gametool.ui.home.FriendDetailScreen
import com.lck.gametool.ui.home.HomeScreen
import com.lck.gametool.ui.lottery.LotteryScreen
import com.lck.gametool.ui.lottery.LotteryViewModel
import com.lck.gametool.ui.navigation.Screen

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // 仅在 Home 和 Lottery 两个主 Tab 页面显示底部导航栏
    val showBottomBar = currentRoute == Screen.Home.route || currentRoute == Screen.Lottery.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    listOf(Screen.Home, Screen.Lottery).forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route)
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onFriendClick = { friendId ->
                        navController.navigate(Screen.FriendDetail.createRoute(friendId))
                    }
                )
            }

            composable(Screen.Lottery.route) {
                val lotteryViewModel: LotteryViewModel = hiltViewModel()
                LotteryScreen(viewModel = lotteryViewModel)
            }

            // 新增：好友详情页路由
            composable(
                route = Screen.FriendDetail.route,
                arguments = listOf(navArgument("friendId") { type = NavType.LongType })
            ) {
                FriendDetailScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}