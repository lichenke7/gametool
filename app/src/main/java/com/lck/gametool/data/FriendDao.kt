package com.lck.gametool.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FriendDao {

    // 按名称首字母升序排列（忽略大小写）
    @Query("SELECT * FROM friends ORDER BY name COLLATE NOCASE ASC")
    fun getAllFriends(): Flow<List<Friend>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriend(friend: Friend)

    @Update
    suspend fun updateFriend(friend: Friend)

    @Delete
    suspend fun deleteFriend(friend: Friend)

    // 一键送礼：更新未赠送的好友
    @Query("UPDATE friends SET sentToday = 1, totalSent = totalSent + 1, lastSentDate = :todayDate WHERE sentToday = 0")
    suspend fun sendAllGifts(todayDate: String)

    // 一键收礼：更新未收取的好友
    @Query("UPDATE friends SET receivedToday = 1, totalReceived = totalReceived + 1, lastReceivedDate = :todayDate WHERE receivedToday = 0")
    suspend fun receiveAllGifts(todayDate: String)

    // 重置今日互送状态
    @Query("UPDATE friends SET sentToday = 0, receivedToday = 0")
    suspend fun resetDailyStatus()

    @Query("SELECT * FROM friends WHERE id = :friendId")
    fun getFriendById(friendId: Long): Flow<Friend?>
}