package com.lck.gametool.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lck.gametool.data.AppDatabase
import com.lck.gametool.data.LotteryDao
import com.lck.gametool.data.LotteryRecord
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LotteryViewModel(application: Application) : AndroidViewModel(application) {
    private val dao: LotteryDao = AppDatabase.getDatabase(application).lotteryDao()

    val totalDraws: StateFlow<Int> = dao.getTotalDrawCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val typeStats = dao.getTypeStatistics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val itemStats = dao.getItemStatistics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val positionStats = dao.getPositionStatistics()
        .map { list -> list.associate { it.position to it.totalCount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val recentRecords = dao.getRecentRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 添加抽奖记录
    fun recordReward(position: Int, rewardType: String, itemName: String, count: Int = 1) {
        viewModelScope.launch {
            dao.insertRecord(
                LotteryRecord(
                    position = position,
                    rewardType = rewardType,
                    itemName = itemName.trim(),
                    count = count
                )
            )
        }
    }

    // 删除单条记录
    fun deleteRecord(record: LotteryRecord) {
        viewModelScope.launch {
            dao.deleteRecord(record)
        }
    }
}