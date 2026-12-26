//package com.lck.gametool.ui
//
//import androidx.compose.animation.animateColorAsState
//import androidx.compose.foundation.ExperimentalFoundationApi
//import androidx.compose.foundation.combinedClickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.grid.GridCells
//import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Add
//import androidx.compose.material.icons.filled.CardGiftcard
//import androidx.compose.material.icons.filled.Casino
//import androidx.compose.material.icons.filled.Delete
//import androidx.compose.material.icons.filled.Edit
//import androidx.compose.material.icons.filled.EditOff
//import androidx.compose.material.icons.filled.Lock
//import androidx.compose.material.icons.filled.LockOpen
//import androidx.compose.material.icons.filled.Refresh
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import com.lck.gametool.data.Friend
//import com.lck.gametool.data.LotteryRecord
//import com.lck.gametool.ui.home.HomeViewModel
//import java.text.SimpleDateFormat
//import java.util.*
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun MainScreen(viewModel: HomeViewModel) {
//    var selectedTab by remember { mutableIntStateOf(0) }
//    var showAddDialog by remember { mutableStateOf(false) }
//
//    // 防误触：编辑模式开关 (默认关闭)
//    var isEditMode by remember { mutableStateOf(false) }
//
//    val todaySentCount by viewModel.todaySentCount.collectAsState()
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = {
//                    Text(if (selectedTab == 0) "好友礼物 (${todaySentCount}/5)" else "幸运屋抽奖")
//                },
//                actions = {
//                    if (selectedTab == 0) {
//                        // 防误触开关：解锁/锁定修改权限
//                        IconButton(onClick = { isEditMode = !isEditMode }) {
//                            Icon(
//                                imageVector = if (isEditMode) Icons.Default.LockOpen else Icons.Default.Lock,
//                                contentDescription = if (isEditMode) "退出编辑模式" else "进入编辑模式",
//                                tint = if (isEditMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
//                            )
//                        }
//
//                        // 刷新/重置今日
//                        IconButton(
//                            onClick = { viewModel.resetDaily() },
//                            enabled = isEditMode // 仅在编辑模式下允许重置，防止误清空
//                        ) {
//                            Icon(Icons.Default.Refresh, contentDescription = "重置今日")
//                        }
//                    }
//                }
//            )
//        },
//        bottomBar = {
//            NavigationBar {
//                NavigationBarItem(
//                    selected = selectedTab == 0,
//                    onClick = { selectedTab = 0 },
//                    icon = { Icon(Icons.Default.CardGiftcard, contentDescription = "好友礼物") },
//                    label = { Text("好友礼物") }
//                )
//                NavigationBarItem(
//                    selected = selectedTab == 1,
//                    onClick = { selectedTab = 1 },
//                    icon = { Icon(Icons.Default.Casino, contentDescription = "幸运屋") },
//                    label = { Text("幸运屋") }
//                )
//            }
//        },
//        floatingActionButton = {
//            if (selectedTab == 0 && isEditMode) {
//                FloatingActionButton(onClick = { showAddDialog = true }) {
//                    Icon(Icons.Default.Add, contentDescription = "添加好友")
//                }
//            }
//        }
//    ) { innerPadding ->
//        Surface(modifier = Modifier.padding(innerPadding)) {
//            when (selectedTab) {
//                0 -> FriendListTab(viewModel = viewModel, isEditMode = isEditMode)
////                1 -> LuckyHouseTab()
//            }
//        }
//
//        if (showAddDialog) {
//            AddFriendDialog(
//                onDismiss = { showAddDialog = false },
//                onConfirm = { name ->
//                    viewModel.addFriend(name)
//                    showAddDialog = false
//                }
//            )
//        }
//    }
//}
//
//@Composable
//fun FriendListTab(
//    viewModel: HomeViewModel,
//    isEditMode: Boolean
//) {
//    val friends by viewModel.friendsList.collectAsState()
//    val todaySentCount by viewModel.todaySentCount.collectAsState()
//
//    Column(modifier = Modifier.fillMaxSize()) {
//        // 模式提示栏
//        Surface(
//            color = if (isEditMode) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
//            else MaterialTheme.colorScheme.secondaryContainer,
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Text(
//                text = if (isEditMode) "【编辑模式中】可更新收发状态、加好友或长按删除。"
//                else "【浏览防误触模式】点击右上角 🔓 锁图标开启编辑。",
//                style = MaterialTheme.typography.bodySmall,
//                color = if (isEditMode) MaterialTheme.colorScheme.onErrorContainer
//                else MaterialTheme.colorScheme.onSecondaryContainer,
//                modifier = Modifier.padding(8.dp)
//            )
//        }
//
//        LazyColumn(
//            modifier = Modifier.fillMaxSize(),
//            contentPadding = PaddingValues(bottom = 16.dp)
//        ) {
//            items(friends, key = { it.id }) { friend ->
//                FriendCard(
//                    friend = friend,
//                    isEditMode = isEditMode,
//                    canSendMore = todaySentCount < 5,
//                    onToggleSent = { viewModel.toggleSent(friend) },
//                    onToggleReceived = { viewModel.toggleReceived(friend) },
//                    onDelete = { viewModel.deleteFriend(friend) }
//                )
//            }
//        }
//    }
//}
//
////@OptIn(ExperimentalFoundationApi::class)
////@Composable
////fun FriendCard(
////    friend: Friend,
////    isEditMode: Boolean,
////    canSendMore: Boolean,
////    onToggleSent: () -> Unit,
////    onToggleReceived: () -> Unit,
////    onDelete: () -> Unit
////) {
////    var showDeleteConfirm by remember { mutableStateOf(false) }
////
////    val isNeedReturn = friend.receivedToday && !friend.sentToday
////    val cardBgColor by animateColorAsState(
////        targetValue = if (isNeedReturn) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
////        else MaterialTheme.colorScheme.surfaceVariant,
////        label = "bgColor"
////    )
////
////    Card(
////        colors = CardDefaults.cardColors(containerColor = cardBgColor),
////        modifier = Modifier
////            .fillMaxWidth()
////            .padding(horizontal = 12.dp, vertical = 6.dp)
////            .combinedClickable(
////                onClick = {},
////                onLongClick = {
////                    if (isEditMode) showDeleteConfirm = true
////                }
////            )
////    ) {
////        Row(
////            modifier = Modifier
////                .padding(16.dp)
////                .fillMaxWidth(),
////            verticalAlignment = Alignment.CenterVertically,
////            horizontalArrangement = Arrangement.SpaceBetween
////        ) {
////            Column(modifier = Modifier.weight(1f)) {
////                Text(text = friend.name, style = MaterialTheme.typography.titleMedium)
////                Text(
////                    text = "历史: 送 ${friend.totalSent} | 收 ${friend.totalReceived}",
////                    style = MaterialTheme.typography.bodySmall,
////                    color = Color.Gray
////                )
////            }
////
////            Row(verticalAlignment = Alignment.CenterVertically) {
////                // 收到按钮（防误触：非编辑模式下拦截点击）
////                FilterChip(
////                    selected = friend.receivedToday,
////                    onClick = { if (isEditMode) onToggleReceived() },
////                    enabled = isEditMode,
////                    label = { Text(if (friend.receivedToday) "已收到" else "未收到") }
////                )
////
////                Spacer(modifier = Modifier.width(8.dp))
////
////                // 赠送按钮（防误触：非编辑模式下拦截点击）
////                Button(
////                    onClick = { if (isEditMode) onToggleSent() },
////                    enabled = isEditMode && (friend.sentToday || canSendMore)
////                ) {
////                    Text(if (friend.sentToday) "已赠送" else "赠送")
////                }
////            }
////        }
////    }
////
////    if (showDeleteConfirm) {
////        AlertDialog(
////            onDismissRequest = { showDeleteConfirm = false },
////            title = { Text("删除好友") },
////            text = { Text("确定要删除 ${friend.name} 吗？") },
////            confirmButton = {
////                TextButton(onClick = {
////                    onDelete()
////                    showDeleteConfirm = false
////                }) { Text("删除", color = Color.Red) }
////            },
////            dismissButton = {
////                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消") }
////            }
////        )
////    }
////}
//
//@OptIn(ExperimentalFoundationApi::class)
//@Composable
//fun FriendCard(
//    friend: Friend,
//    isEditMode: Boolean,
//    canSendMore: Boolean,
//    onToggleSent: () -> Unit,
//    onToggleReceived: () -> Unit,
//    onDelete: () -> Unit
//) {
//    var showDeleteConfirm by remember { mutableStateOf(false) }
//
//    val isNeedReturn = friend.receivedToday && !friend.sentToday
//    val cardBgColor by animateColorAsState(
//        targetValue = if (isNeedReturn) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
//        else MaterialTheme.colorScheme.surfaceVariant,
//        label = "bgColor"
//    )
//
//    Card(
//        colors = CardDefaults.cardColors(containerColor = cardBgColor),
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(horizontal = 12.dp, vertical = 6.dp)
//            .combinedClickable(
//                onClick = {},
//                onLongClick = {
//                    if (isEditMode) showDeleteConfirm = true
//                }
//            )
//    ) {
//        Row(
//            modifier = Modifier
//                .padding(16.dp)
//                .fillMaxWidth(),
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            Column(modifier = Modifier.weight(1f)) {
//                Text(text = friend.name, style = MaterialTheme.typography.titleMedium)
//
//                Spacer(modifier = Modifier.height(4.dp))
//
//                // 显示累积统计
//                Text(
//                    text = "历史: 送 ${friend.totalSent} | 收 ${friend.totalReceived}",
//                    style = MaterialTheme.typography.bodySmall,
//                    color = Color.Gray
//                )
//
//                // 新增：显示最近赠送与接收的具体时间（精确到天）
//                Text(
//                    text = "最近收到: ${if (friend.lastReceivedDate.isBlank()) "无记录" else friend.lastReceivedDate}",
//                    style = MaterialTheme.typography.labelSmall,
//                    color = MaterialTheme.colorScheme.outline
//                )
//                Text(
//                    text = "最近回赠: ${if (friend.lastSentDate.isBlank()) "无记录" else friend.lastSentDate}",
//                    style = MaterialTheme.typography.labelSmall,
//                    color = MaterialTheme.colorScheme.outline
//                )
//            }
//
//            Row(verticalAlignment = Alignment.CenterVertically) {
//                // 收到按钮
//                FilterChip(
//                    selected = friend.receivedToday,
//                    onClick = { if (isEditMode) onToggleReceived() },
//                    enabled = isEditMode,
//                    label = { Text(if (friend.receivedToday) "已收到" else "未收到") }
//                )
//
//                Spacer(modifier = Modifier.width(8.dp))
//
//                // 赠送按钮
//                Button(
//                    onClick = { if (isEditMode) onToggleSent() },
//                    enabled = isEditMode && (friend.sentToday || canSendMore)
//                ) {
//                    Text(if (friend.sentToday) "已赠送" else "赠送")
//                }
//            }
//        }
//    }
//
//    if (showDeleteConfirm) {
//        AlertDialog(
//            onDismissRequest = { showDeleteConfirm = false },
//            title = { Text("删除好友") },
//            text = { Text("确定要删除 ${friend.name} 吗？") },
//            confirmButton = {
//                TextButton(onClick = {
//                    onDelete()
//                    showDeleteConfirm = false
//                }) { Text("删除", color = Color.Red) }
//            },
//            dismissButton = {
//                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消") }
//            }
//        )
//    }
//}
//
//@Composable
//fun AddFriendDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
//    var nameText by remember { mutableStateOf("") }
//
//    AlertDialog(
//        onDismissRequest = onDismiss,
//        title = { Text("添加好友") },
//        text = {
//            OutlinedTextField(
//                value = nameText,
//                onValueChange = { nameText = it },
//                label = { Text("好友 ID / 昵称") },
//                singleLine = true
//            )
//        },
//        confirmButton = {
//            Button(
//                onClick = { onConfirm(nameText) },
//                enabled = nameText.isNotBlank()
//            ) { Text("添加") }
//        },
//        dismissButton = {
//            TextButton(onClick = onDismiss) { Text("取消") }
//        }
//    )
//}
//
////// 幸运屋 3x3 模块界面（保持不变）
////@Composable
////fun LuckyHouseTab(viewModel: LotteryViewModel = viewModel()) {
////    val totalDraws by viewModel.totalDraws.collectAsState()
////    val typeStats by viewModel.typeStats.collectAsState()
////    val itemStats by viewModel.itemStats.collectAsState()
////    val positionStats by viewModel.positionStats.collectAsState()
////    val recentRecords by viewModel.recentRecords.collectAsState()
////
////    var selectedPosition by remember { mutableStateOf<Int?>(null) }
////
////    LazyColumn(
////        modifier = Modifier.fillMaxSize(),
////        contentPadding = PaddingValues(16.dp),
////        verticalArrangement = Arrangement.spacedBy(16.dp)
////    ) {
////        item {
////            Card(
////                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
////                modifier = Modifier.fillMaxWidth()
////            ) {
////                Column(modifier = Modifier.padding(16.dp)) {
////                    Text(text = "幸运屋抽奖统计", style = MaterialTheme.typography.titleLarge)
////                    Text(
////                        text = "累计记录抽奖次数：$totalDraws 次",
////                        style = MaterialTheme.typography.bodyMedium,
////                        color = MaterialTheme.colorScheme.onPrimaryContainer
////                    )
////                }
////            }
////        }
////
////        item {
////            Text(text = "点击 3x3 格子录入奖励：", style = MaterialTheme.typography.titleMedium)
////            Spacer(modifier = Modifier.height(8.dp))
////
////            LazyVerticalGrid(
////                columns = GridCells.Fixed(3),
////                horizontalArrangement = Arrangement.spacedBy(8.dp),
////                verticalArrangement = Arrangement.spacedBy(8.dp),
////                modifier = Modifier
////                    .fillMaxWidth()
////                    .height(280.dp),
////                userScrollEnabled = false
////            ) {
////                items(9) { index ->
////                    val hitCount = positionStats[index] ?: 0
////                    Card(
////                        colors = CardDefaults.cardColors(
////                            containerColor = MaterialTheme.colorScheme.surfaceVariant
////                        ),
////                        modifier = Modifier
////                            .aspectRatio(1f)
////                            .clickable { selectedPosition = index }
////                    ) {
////                        Box(
////                            contentAlignment = Alignment.Center,
////                            modifier = Modifier.fillMaxSize()
////                        ) {
////                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
////                                Text(text = "位置 ${index + 1}", style = MaterialTheme.typography.bodyMedium)
////                                Text(
////                                    text = "$hitCount 次",
////                                    style = MaterialTheme.typography.labelSmall,
////                                    color = MaterialTheme.colorScheme.primary
////                                )
////                            }
////                        }
////                    }
////                }
////            }
////        }
////
////        item {
////            Text(text = "大类出货率：", style = MaterialTheme.typography.titleMedium)
////            Spacer(modifier = Modifier.height(8.dp))
////            Row(
////                modifier = Modifier.fillMaxWidth(),
////                horizontalArrangement = Arrangement.spacedBy(8.dp)
////            ) {
////                typeStats.forEach { stat ->
////                    Card(
////                        modifier = Modifier.weight(1f)
////                    ) {
////                        Column(modifier = Modifier.padding(12.dp)) {
////                            Text(text = stat.rewardType, style = MaterialTheme.typography.titleSmall)
////                            Text(
////                                text = "%.1f%%".format(stat.percentage),
////                                style = MaterialTheme.typography.headlineMedium,
////                                color = MaterialTheme.colorScheme.primary
////                            )
////                            Text(text = "共 ${stat.totalCount} 次", style = MaterialTheme.typography.bodySmall)
////                        }
////                    }
////                }
////            }
////        }
////
////        item {
////            Text(text = "各物品详细掉落概率：", style = MaterialTheme.typography.titleMedium)
////        }
////
////        items(itemStats) { stat ->
////            Card(
////                modifier = Modifier.fillMaxWidth()
////            ) {
////                Row(
////                    modifier = Modifier
////                        .fillMaxWidth()
////                        .padding(12.dp),
////                    horizontalArrangement = Arrangement.SpaceBetween,
////                    verticalAlignment = Alignment.CenterVertically
////                ) {
////                    Column {
////                        Text(text = stat.itemName, style = MaterialTheme.typography.titleMedium)
////                        Text(text = "类型: ${stat.rewardType} | 次数: ${stat.totalCount}", style = MaterialTheme.typography.bodySmall)
////                    }
////                    Text(
////                        text = "%.1f%%".format(stat.percentage),
////                        style = MaterialTheme.typography.titleLarge,
////                        color = MaterialTheme.colorScheme.secondary
////                    )
////                }
////            }
////        }
////
////        item {
////            Spacer(modifier = Modifier.height(8.dp))
////            Text(text = "最近抽奖明细 (点击垃圾桶删除)：", style = MaterialTheme.typography.titleMedium)
////        }
////
////        items(recentRecords, key = { it.id }) { record ->
////            Card(
////                modifier = Modifier.fillMaxWidth(),
////                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
////            ) {
////                Row(
////                    modifier = Modifier
////                        .fillMaxWidth()
////                        .padding(12.dp),
////                    horizontalArrangement = Arrangement.SpaceBetween,
////                    verticalAlignment = Alignment.CenterVertically
////                ) {
////                    Column {
////                        Text(
////                            text = "[位置${record.position + 1}] ${record.rewardType}: ${record.itemName}",
////                            style = MaterialTheme.typography.bodyMedium
////                        )
////                        Text(
////                            text = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(record.timestamp)),
////                            style = MaterialTheme.typography.bodySmall,
////                            color = Color.Gray
////                        )
////                    }
////                    IconButton(onClick = { viewModel.deleteRecord(record) }) {
////                        Icon(Icons.Default.Delete, contentDescription = "删除记录", tint = Color.Gray)
////                    }
////                }
////            }
////        }
////    }
////
////    selectedPosition?.let { pos ->
////        RewardInputDialog(
////            position = pos,
////            onDismiss = { selectedPosition = null },
////            onConfirm = { type, name, count ->
////                viewModel.recordReward(pos, type, name, count)
////                selectedPosition = null
////            }
////        )
////    }
////}
//
////@Composable
////fun RewardInputDialog(
////    position: Int,
////    onDismiss: () -> Unit,
////    onConfirm: (rewardType: String, itemName: String, count: Int) -> Unit
////) {
////    var rewardType by remember { mutableStateOf("绿钞") }
////    var itemName by remember { mutableStateOf("") }
////    var countText by remember { mutableStateOf("1") }
////
////    AlertDialog(
////        onDismissRequest = onDismiss,
////        title = { Text("录入位置 ${position + 1} 抽奖结果") },
////        text = {
////            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
////                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
////                    FilterChip(
////                        selected = rewardType == "绿钞",
////                        onClick = {
////                            rewardType = "绿钞"
////                            if (itemName.isBlank()) itemName = "绿钞"
////                        },
////                        label = { Text("绿钞") }
////                    )
////                    FilterChip(
////                        selected = rewardType == "道具",
////                        onClick = {
////                            rewardType = "道具"
////                            if (itemName == "绿钞") itemName = ""
////                        },
////                        label = { Text("道具") }
////                    )
////                }
////
////                OutlinedTextField(
////                    value = itemName,
////                    onValueChange = { itemName = it },
////                    label = { Text(if (rewardType == "绿钞") "标注/面额 (如: 50绿钞)" else "道具名称 (如: 强化石)") },
////                    singleLine = true,
////                    modifier = Modifier.fillMaxWidth()
////                )
////
////                OutlinedTextField(
////                    value = countText,
////                    onValueChange = { countText = it },
////                    label = { Text("获得数量/次数") },
////                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
////                    singleLine = true,
////                    modifier = Modifier.fillMaxWidth()
////                )
////            }
////        },
////        confirmButton = {
////            Button(
////                onClick = {
////                    val count = countText.toIntOrNull() ?: 1
////                    val finalName = if (itemName.isBlank()) rewardType else itemName
////                    onConfirm(rewardType, finalName, count)
////                },
////                enabled = itemName.isNotBlank() || rewardType == "绿钞"
////            ) {
////                Text("保存")
////            }
////        },
////        dismissButton = {
////            TextButton(onClick = onDismiss) {
////                Text("取消")
////            }
////        }
////    )
////}