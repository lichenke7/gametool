package com.lck.gametool.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lottery_records")
data class LotteryRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val itemName: String,      // 物品名称（如：幸运金币、高阶装备、绿钞等）
    val rewardType: String,    // 奖励类型（如：道具、货币、装备）
    val position: Int,         // 点击或出货位置 (0..8 九宫格)
    val timestamp: Long = System.currentTimeMillis() // 记录时间
)

// 统计数据模型
data class TypeStat(
    val rewardType: String,
    val totalCount: Int,
    val percentage: Float
)

data class ItemStat(
    val itemName: String,
    val rewardType: String,
    val totalCount: Int,
    val percentage: Float
)