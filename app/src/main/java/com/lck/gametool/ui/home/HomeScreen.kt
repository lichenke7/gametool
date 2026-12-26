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
    onFriendClick: (Long) -> Unit = {}, // 新增跳转回调
    viewModel: HomeViewModel = hiltViewModel()
) {
    val friends by viewModel.friends.collectAsState()

    var isEditMode by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingLevelFriend by remember { mutableStateOf<Friend?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("好友礼物") },
                actions = {
                    IconButton(onClick = { isEditMode = !isEditMode }) {
                        Icon(
                            imageVector = if (isEditMode) Icons.Default.Done else Icons.Default.Edit,
                            contentDescription = if (isEditMode) "完成" else "编辑"
                        )
                    }
                    IconButton(onClick = { viewModel.resetDaily() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "重置今日")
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
                .padding(paddingValues)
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

    // 添加好友弹窗（支持输入等级）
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

    // 编辑等级弹窗（仅在编辑模式下点击等级徽章触发）
    editingLevelFriend?.let { friend ->
        var newLevelText by remember { mutableStateOf(friend.level.toString()) }
        AlertDialog(
            onDismissRequest = { editingLevelFriend = null },
            title = { Text("修改 ${friend.name} 的等级") },
            text = {
                OutlinedTextField(
                    value = newLevelText,
                    onValueChange = { newLevelText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("新等级") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val lv = newLevelText.toIntOrNull()?.coerceAtLeast(1) ?: friend.level
                        viewModel.updateLevel(friend, lv)
                        editingLevelFriend = null
                    }
                ) {
                    Text("保存")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingLevelFriend = null }) {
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
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (friend.sentToday) {
                        SuggestionChip(
                            onClick = { },
                            label = {
                                Text(
                                    "今日已送",
                                    fontSize = MaterialTheme.typography.labelSmall.fontSize
                                )
                            }
                        )
                    }
                    if (friend.receivedToday) {
                        SuggestionChip(
                            onClick = { },
                            label = {
                                Text(
                                    "今日已收",
                                    fontSize = MaterialTheme.typography.labelSmall.fontSize
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}