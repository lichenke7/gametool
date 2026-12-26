package com.lck.gametool.ui.lottery

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lck.gametool.data.LotteryRecord

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LotteryScreen(viewModel: LotteryViewModel = hiltViewModel()) {
    val totalDraws by viewModel.totalDraws.collectAsState()
    val positionStats by viewModel.positionStats.collectAsState()
    val typeStats by viewModel.typeStats.collectAsState()
    val recentRecords by viewModel.recentRecords.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedPosition by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("幸运物与抽奖记录") },
                actions = {
                    TextButton(onClick = { viewModel.clearAll() }) {
                        Text("清空数据", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 总抽奖数概览
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("累计记录次数", fontSize = 14.sp, color = Color.Gray)
                        Text("$totalDraws 次", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 九宫格点击记录区域
            item {
                Text("九宫格位置统计（点击位置录入）", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(240.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(9) { pos ->
                        val count = positionStats[pos] ?: 0
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = LocalIndication.current
                                ) {
                                    selectedPosition = pos
                                    showAddDialog = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("位置 ${pos + 1}", fontWeight = FontWeight.SemiBold)
                                Text("$count 次", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }

            // 类型概率统计列表
            item {
                Text("概率统计（大类）", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            items(typeStats) { stat ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stat.rewardType)
                    Text("${stat.totalCount} 次 (${String.format("%.1f", stat.percentage)}%)")
                }
                LinearProgressIndicator(
                    progress = { stat.percentage / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 最近记录
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("最近录入明细", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            items(recentRecords) { record ->
                RecordItem(record = record, onDelete = { viewModel.deleteRecord(record) })
            }
        }
    }

    if (showAddDialog) {
        AddRecordDialog(
            position = selectedPosition,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, type ->
                viewModel.addRecord(name, type, selectedPosition)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun RecordItem(record: LotteryRecord, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(record.itemName, fontWeight = FontWeight.Bold)
                Text(
                    "类型: ${record.rewardType} | 位置: ${record.position + 1}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            IconButton(onClick = onDelete) {
                Text("✕", color = Color.Gray)
            }
        }
    }
}

@Composable
fun AddRecordDialog(
    position: Int,
    onDismiss: () -> Unit,
    onConfirm: (itemName: String, rewardType: String) -> Unit
) {
//    var itemName by remember { mutableStateOf("") }
//    var rewardType by remember { mutableStateOf("道具") }
//
//    AlertDialog(
//        onDismissRequest = onDismiss,
//        title = { Text("记录位置 ${position + 1} 掉落物") },
//        text = {
//            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
//                OutlinedTextField(
//                    value = itemName,
//                    onValueChange = { itemName = it },
//                    label = { Text("物品名称 (如：幸运金币)") }
//                )
//                OutlinedTextField(
//                    value = rewardType,
//                    onValueChange = { rewardType = it },
//                    label = { Text("奖励大类 (如：货币/道具/装备)") }
//                )
//            }
//        },
//        confirmButton = {
//            Button(
//                onClick = { if (itemName.isNotBlank()) onConfirm(itemName, rewardType) }
//            ) {
//                Text("保存")
//            }
//        },
//        dismissButton = {
//            TextButton(onClick = onDismiss) {
//                Text("取消")
//            }
//        }
    var rewardType by remember { mutableStateOf("绿钞") } // "绿钞" 或 "道具"
    var itemName by remember { mutableStateOf("") }
    var countText by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("录入位置 ${position + 1} 抽奖结果") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // 类型选择切换 (绿钞 / 道具)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = rewardType == "绿钞",
                        onClick = {
                            rewardType = "绿钞"
                            if (itemName.isBlank()) itemName = "绿钞"
                        },
                        label = { Text("绿钞") }
                    )
                    FilterChip(
                        selected = rewardType == "道具",
                        onClick = {
                            rewardType = "道具"
                            if (itemName == "绿钞") itemName = ""
                        },
                        label = { Text("道具") }
                    )
                }

                // 名称输入框
                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text(if (rewardType == "绿钞") "标注/面额 (如: 50绿钞)" else "道具名称 (如: 强化石)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = countText.toIntOrNull() ?: 1
                    val finalName = itemName.ifBlank { rewardType }
                    onConfirm(rewardType, finalName)
                },
                enabled = itemName.isNotBlank() || rewardType == "绿钞"
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
//    )
    )


    // 点击 3x3 出现的录入弹窗
    @Composable
    fun RewardInputDialog(
        position: Int,
        onDismiss: () -> Unit,
        onConfirm: (rewardType: String, itemName: String, count: Int) -> Unit
    ) {
        var rewardType by remember { mutableStateOf("绿钞") } // "绿钞" 或 "道具"
        var itemName by remember { mutableStateOf("") }
        var countText by remember { mutableStateOf("1") }

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("录入位置 ${position + 1} 抽奖结果") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // 类型选择切换 (绿钞 / 道具)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = rewardType == "绿钞",
                            onClick = {
                                rewardType = "绿钞"
                                if (itemName.isBlank()) itemName = "绿钞"
                            },
                            label = { Text("绿钞") }
                        )
                        FilterChip(
                            selected = rewardType == "道具",
                            onClick = {
                                rewardType = "道具"
                                if (itemName == "绿钞") itemName = ""
                            },
                            label = { Text("道具") }
                        )
                    }

                    // 名称输入框
                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { itemName = it },
                        label = { Text(if (rewardType == "绿钞") "标注/面额 (如: 50绿钞)" else "道具名称 (如: 强化石)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val count = countText.toIntOrNull() ?: 1
                        val finalName = if (itemName.isBlank()) rewardType else itemName
                        onConfirm(rewardType, finalName, count)
                    },
                    enabled = itemName.isNotBlank() || rewardType == "绿钞"
                ) {
                    Text("保存")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("取消")
                }
            }
        )
    }
}