package com.lck.gametool.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FriendDao {

    // 获取所有好友列表（按 ID 倒序，新添加的在前面）
    @Query("SELECT * FROM friends ORDER BY id DESC")
    fun getAllFriends(): Flow<List<Friend>>

    // 插入新好友
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriend(friend: Friend)

    // 更新好友状态信息（包括收发状态、次数和最后操作时间）
    @Update
    suspend fun updateFriend(friend: Friend)

    // 删除好友
    @Delete
    suspend fun deleteFriend(friend: Friend)

    // 重置今日收发状态（保留历史总数和最近操作日期）
    @Query("UPDATE friends SET sentToday = 0, receivedToday = 0")
    suspend fun resetDailyStatus()
}