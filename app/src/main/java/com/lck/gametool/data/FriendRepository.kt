package com.lck.gametool.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FriendRepository @Inject constructor(
    private val friendDao: FriendDao
) {
    fun getAllFriends(): Flow<List<Friend>> = friendDao.getAllFriends()

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    // 新增 level 参数
    suspend fun addFriend(name: String, level: Int = 1) {
        if (name.isNotBlank()) {
            friendDao.insertFriend(Friend(name = name.trim(), level = level))
        }
    }

    // 切换送礼状态
    suspend fun toggleSent(friend: Friend) {
        val today = getTodayDateString()
        val currentlySentToday = friend.lastSentDate == today
        val newSentToday = !currentlySentToday
        val updated = friend.copy(
            sentToday = newSentToday,
            totalSent = if (newSentToday) friend.totalSent + 1 else (friend.totalSent - 1).coerceAtLeast(0),
            lastSentDate = if (newSentToday) today else "" // 取消时清空今天日期
        )
        friendDao.updateFriend(updated)
    }

    suspend fun toggleReceived(friend: Friend) {
        val today = getTodayDateString()
        val currentlyReceivedToday = friend.lastReceivedDate == today
        val newReceivedToday = !currentlyReceivedToday
        val updated = friend.copy(
            receivedToday = newReceivedToday,
            totalReceived = if (newReceivedToday) friend.totalReceived + 1 else (friend.totalReceived - 1).coerceAtLeast(0),
            lastReceivedDate = if (newReceivedToday) today else "" // 取消时清空今天日期
        )
        friendDao.updateFriend(updated)
    }

    suspend fun sendAll() = friendDao.sendAllGifts(getTodayDateString())

    suspend fun receiveAll() = friendDao.receiveAllGifts(getTodayDateString())

    suspend fun resetDaily() = friendDao.resetDailyStatus()

    suspend fun deleteFriend(friend: Friend) = friendDao.deleteFriend(friend)

    // 新增：更新好友等级
    suspend fun updateLevel(friend: Friend, newLevel: Int) {
        if (newLevel >= 1) {
            friendDao.updateFriend(friend.copy(level = newLevel))
        }
    }

    fun getFriendById(friendId: Long): Flow<Friend?> = friendDao.getFriendById(friendId)
}