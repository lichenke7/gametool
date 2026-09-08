package com.lck.gametool.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lottery_records")
data class LotteryRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val position: Int,          // 3x3 位置 (0~8)
    val rewardType: String,     // 奖励类型："绿钞" 或 "道具"
    val itemName: String,       // 如果是绿钞，填金额/数量(如"50")；如果是道具，填名称
    val count: Int = 1          // 获得的数量/金额
)