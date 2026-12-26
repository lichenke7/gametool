package com.lck.gametool.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "首页", Icons.Default.Home)
    object Lottery : Screen("lottery", "幸运物", Icons.Default.CardGiftcard)

    // 新增：好友详情页路由（带 friendId 参数）
    object FriendDetail : Screen("friend_detail/{friendId}", "好友详情", Icons.Default.Person) {
        fun createRoute(friendId: Long) = "friend_detail/$friendId"
    }
}

