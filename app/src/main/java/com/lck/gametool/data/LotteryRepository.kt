package com.lck.gametool.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LotteryRepository(private val lotteryDao: LotteryDao) {

    fun getTotalDrawsCount(): Flow<Int> = lotteryDao.getTotalDrawsCount()

    suspend fun insertRecord(record: LotteryRecord) {
        lotteryDao.insertRecord(record)
    }

    suspend fun deleteRecord(record: LotteryRecord) {
        lotteryDao.deleteRecord(record)
    }

    suspend fun clearAllRecords() {
        lotteryDao.clearAllRecords()
    }

    fun getRecentRecords(limit: Int): Flow<List<LotteryRecord>> =
        lotteryDao.getRecentRecords(limit)

    // 计算 0~8 各个位置的点击出货频次
    fun getPositionStats(): Flow<Map<Int, Int>> {
        return lotteryDao.getAllRecords().map { records ->
            val statsMap = (0..8).associateWith { 0 }.toMutableMap()
            records.forEach { record ->
                if (record.position in 0..8) {
                    statsMap[record.position] = (statsMap[record.position] ?: 0) + 1
                }
            }
            statsMap
        }
    }

    // 按奖励类型统计概率
    fun getTypeStats(): Flow<List<TypeStat>> {
        return lotteryDao.getAllRecords().map { records ->
            val total = records.size
            if (total == 0) return@map emptyList()

            records.groupBy { it.rewardType }
                .map { (type, list) ->
                    val count = list.size
                    TypeStat(
                        rewardType = type,
                        totalCount = count,
                        percentage = (count.toFloat() / total) * 100
                    )
                }
                .sortedByDescending { it.totalCount }
        }
    }

    // 按具体物品统计概率
    fun getItemStats(): Flow<List<ItemStat>> {
        return lotteryDao.getAllRecords().map { records ->
            val total = records.size
            if (total == 0) return@map emptyList()

            records.groupBy { it.itemName }
                .map { (name, list) ->
                    val count = list.size
                    val rewardType = list.firstOrNull()?.rewardType ?: "未知"
                    ItemStat(
                        itemName = name,
                        rewardType = rewardType,
                        totalCount = count,
                        percentage = (count.toFloat() / total) * 100
                    )
                }
                .sortedByDescending { it.totalCount }
        }
    }
}