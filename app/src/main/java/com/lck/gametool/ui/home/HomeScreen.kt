package com.lck.gametool.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lck.gametool.data.Friend

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onFriendClick: (Long) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val friends by viewModel.friends.collectAsState()
    val sentTodayCount by viewModel.todaySentCount.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    // 在 HomeScreen 内部新增一个控制重置确认弹窗的状态
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    // 监听超限提示
    LaunchedEffect(Unit) {
        viewModel.messageEvent.collect { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
        }
    }

    var isEditMode by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingLevelFriend by remember { mutableStateOf<Friend?>(null) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    if (isEditMode) {
                        Text("编辑模式 (已送 $sentTodayCount/${HomeViewModel.MAX_DAILY_SEND})")
                    } else {
                        Text("好友礼物")
                    }
                },
                actions = {
                    // 只有处于编辑状态时，才显示重置/刷新按钮
                    if (isEditMode) {
                        IconButton(onClick = { showResetConfirmDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "重置今日"
                            )
                        }
                    }

                    // 编辑模式开关
                    IconButton(onClick = { isEditMode = !isEditMode }) {
                        Icon(
                            imageVector = if (isEditMode) Icons.Default.Done else Icons.Default.Edit,
                            contentDescription = if (isEditMode) "完成" else "编辑"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.PersonAdd, contentDescription = "添加好友")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // <-- 确保加上这一行！
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(friends, key = { it.id }) { friend ->
                FriendRowItem(
                    friend = friend,
                    isEditMode = isEditMode,
                    onClick = { if (!isEditMode) onFriendClick(friend.id) },
                    onToggleSent = { viewModel.toggleSent(friend) },
                    onToggleReceived = { viewModel.toggleReceived(friend) },
                    onDelete = { viewModel.deleteFriend(friend) },
                    onEditLevelClick = { editingLevelFriend = friend }
                )
            }
        }
    }

    // 注意：if (showAddDialog) 必须放在 Scaffold 大括号外面，确保任何模式下都能弹出
    if (showAddDialog) {
        var inputName by remember { mutableStateOf("") }
        var inputLevel by remember { mutableStateOf("1") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("添加好友") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        label = { Text("好友昵称 / ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = inputLevel,
                        onValueChange = { inputLevel = it.filter { ch -> ch.isDigit() } },
                        label = { Text("好友等级") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val levelInt = inputLevel.toIntOrNull()?.coerceAtLeast(1) ?: 1
                        viewModel.addFriend(inputName, levelInt)
                        showAddDialog = false
                    },
                    enabled = inputName.isNotBlank()
                ) {
                    Text("添加")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    // 重置二次确认弹窗（放在 Scaffold 外面）
    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("确认重置今日状态？") },
            text = { Text("将所有好友的「今日已送」和「今日已收」重置为未完成，历史累计次数和最近日期会保留。") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetDaily()
                        showResetConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("确认重置")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendRowItem(
    friend: Friend,
    isEditMode: Boolean,
    onToggleSent: () -> Unit,
    onToggleReceived: () -> Unit,
    onDelete: () -> Unit,
    onEditLevelClick: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isEditMode, onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = friend.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    // 等级徽章：编辑模式下可点击修改
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = if (isEditMode) Modifier.clickable { onEditLevelClick() } else Modifier
                    ) {
                        Text(
                            text = "Lv.${friend.level}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                // 展示累计次数与最近送/收日期（具体到天）
                Text(
                    text = "已送: ${friend.totalSent} (${friend.lastSentDate.ifBlank { "无记录" }})",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Text(
                    text = "已收: ${friend.totalReceived} (${friend.lastReceivedDate.ifBlank { "无记录" }})",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            if (isEditMode) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = friend.sentToday,
                        onClick = onToggleSent,
                        label = { Text(if (friend.sentToday) "已送" else "未送") }
                    )

                    FilterChip(
                        selected = friend.receivedToday,
                        onClick = onToggleReceived,
                        label = { Text(if (friend.receivedToday) "已收" else "未收") }
                    )

                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "删除好友",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else {
                // 非编辑模式：固定展示「今日已送/未送」和「今日已收/未收」两个不可点击的标识
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SuggestionChip(
                        onClick = {},
                        enabled = false, // 不可点击，仅在编辑模式下可操作
                        label = {
                            Text(
                                text = if (friend.sentToday) "今日已送" else "今日未送",
                                fontSize = MaterialTheme.typography.labelSmall.fontSize
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            disabledContainerColor = if (friend.sentToday) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                Color.Transparent
                            },
                            disabledLabelColor = if (friend.sentToday) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                Color.Gray
                            }
                        )
                    )

                    SuggestionChip(
                        onClick = {},
                        enabled = false,
                        label = {
                            Text(
                                text = if (friend.receivedToday) "今日已收" else "今日未收",
                                fontSize = MaterialTheme.typography.labelSmall.fontSize
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            disabledContainerColor = if (friend.receivedToday) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                Color.Transparent
                            },
                            disabledLabelColor = if (friend.receivedToday) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                Color.Gray
                            }
                        )
                    )
                }
            }
        }
    }
}