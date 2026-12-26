package com.lck.gametool.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendDetailScreen(
    onBack: () -> Unit,
    viewModel: FriendDetailViewModel = hiltViewModel()
) {
    val friend by viewModel.friend.collectAsState()
    // 在 FriendDetailScreen 内部，拿到 currentFriend 后：
    val today = remember {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
    }

    val isSentTodayReal = friend?.lastSentDate == today
    val isReceivedTodayReal = friend?.lastReceivedDate == today
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("好友详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        val currentFriend = friend
        if (currentFriend == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. 基本信息卡片
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = currentFriend.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "Lv.${currentFriend.level}",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = "今日状态：${if (isSentTodayReal) "已送出" else "未送出"}  ·  ${if (isReceivedTodayReal) "已收到" else "未收到"}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // 2. 赠送统计卡片
                DetailStatCard(
                    title = "赠送记录（我 → 好友）",
                    icon = Icons.Default.CardGiftcard,
                    totalCount = currentFriend.totalSent,
                    lastDate = currentFriend.lastSentDate
                )

                // 3. 接收统计卡片
                DetailStatCard(
                    title = "接收记录（好友 → 我）",
                    icon = Icons.Default.Download,
                    totalCount = currentFriend.totalReceived,
                    lastDate = currentFriend.lastReceivedDate
                )
            }
        }
    }
}

@Composable
private fun DetailStatCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    totalCount: Int,
    lastDate: String
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("累计次数", color = Color.Gray)
                Text("$totalCount 次", fontWeight = FontWeight.Bold)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("最近日期", color = Color.Gray)
                Text(
                    text = lastDate.ifBlank { "暂无记录" },
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}