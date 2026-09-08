package com.lck.gametool.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// 1. 类型概率统计结果 (绿钞 vs 道具)
data class TypeStat(
    val rewardType: String,
    val totalCount: Int,
    val percentage: Float
)

// 2. 具体道具/绿钞掉落排行榜
data class ItemStat(
    val itemName: String,
    val rewardType: String,
    val totalCount: Int,
    val percentage: Float
)

// 3. 3x3 位置爆率统计 (位置 0~8 的抽中频次)
data class PositionStat(
    val position: Int,
    val totalCount: Int
)

@Dao
interface LotteryDao {
    @Insert
    suspend fun insertRecord(record: LotteryRecord)

    @Delete
    suspend fun deleteRecord(record: LotteryRecord)

    // 查询总抽奖次数
    @Query("SELECT COUNT(*) FROM lottery_records")
    fun getTotalDrawCount(): Flow<Int>

    // 统计绿钞与道具的各自占比
    @Query("""
        SELECT 
            rewardType,
            COUNT(*) as totalCount,
            (CAST(COUNT(*) AS FLOAT) * 100 / (SELECT MAX(1, COUNT(*)) FROM lottery_records)) as percentage
        FROM lottery_records
        GROUP BY rewardType
    """)
    fun getTypeStatistics(): Flow<List<TypeStat>>

    // 统计各具体道具/绿钞项的概率分布
    @Query("""
        SELECT 
            itemName,
            rewardType,
            COUNT(*) as totalCount,
            (CAST(COUNT(*) AS FLOAT) * 100 / (SELECT MAX(1, COUNT(*)) FROM lottery_records)) as percentage
        FROM lottery_records
        GROUP BY itemName, rewardType
        ORDER BY totalCount DESC
    """)
    fun getItemStatistics(): Flow<List<ItemStat>>

    // 统计 3x3 每个格子的被抽中次数
    @Query("""
        SELECT position, COUNT(*) as totalCount 
        FROM lottery_records 
        GROUP BY position
    """)
    fun getPositionStatistics(): Flow<List<PositionStat>>

    // 获取最近 20 条抽奖记录
    @Query("SELECT * FROM lottery_records ORDER BY timestamp DESC LIMIT 20")
    fun getRecentRecords(): Flow<List<LotteryRecord>>
}