package com.lck.gametool.ui.lottery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lck.gametool.data.ItemStat
import com.lck.gametool.data.LotteryRecord
import com.lck.gametool.data.LotteryRepository
import com.lck.gametool.data.TypeStat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LotteryViewModel @Inject constructor(
    private val repository: LotteryRepository
) : ViewModel() {

    val totalDraws: StateFlow<Int> = repository.getTotalDrawsCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val recentRecords: StateFlow<List<LotteryRecord>> = repository.getRecentRecords(20)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val positionStats: StateFlow<Map<Int, Int>> = repository.getPositionStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val typeStats: StateFlow<List<TypeStat>> = repository.getTypeStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val itemStats: StateFlow<List<ItemStat>> = repository.getItemStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addRecord(itemName: String, rewardType: String, position: Int) {
        viewModelScope.launch {
            val record = LotteryRecord(
                itemName = itemName,
                rewardType = rewardType,
                position = position
            )
            repository.insertRecord(record)
        }
    }

    fun deleteRecord(record: LotteryRecord) {
        viewModelScope.launch {
            repository.deleteRecord(record)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clearAllRecords()
        }
    }
}