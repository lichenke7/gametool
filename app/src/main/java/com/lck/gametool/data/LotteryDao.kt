package com.lck.gametool.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LotteryDao {

    @Query("SELECT * FROM lottery_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<LotteryRecord>>

    @Query("SELECT COUNT(*) FROM lottery_records")
    fun getTotalDrawsCount(): Flow<Int>

    @Query("SELECT * FROM lottery_records ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentRecords(limit: Int): Flow<List<LotteryRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: LotteryRecord)

    @Delete
    suspend fun deleteRecord(record: LotteryRecord)

    @Query("DELETE FROM lottery_records")
    suspend fun clearAllRecords()
}