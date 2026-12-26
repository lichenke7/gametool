package com.lck.gametool.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "friends")
data class Friend(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val level: Int = 1, // 新增：好友等级，默认 1 级

    // 今日状态
    val sentToday: Boolean = false,
    val receivedToday: Boolean = false,

    // 历史统计
    val totalSent: Int = 0,
    val totalReceived: Int = 0,

    // 最近操作日期
    val lastReceivedDate: String = "",
    val lastSentDate: String = ""
)