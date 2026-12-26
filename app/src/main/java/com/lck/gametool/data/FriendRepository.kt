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
        val newSentToday = !friend.sentToday
        val updated = friend.copy(
            sentToday = newSentToday,
            totalSent = if (newSentToday) friend.totalSent + 1 else (friend.totalSent - 1).coerceAtLeast(0),
            lastSentDate = if (newSentToday) today else friend.lastSentDate
        )
        friendDao.updateFriend(updated)
    }

    // 切换收礼状态
    suspend fun toggleReceived(friend: Friend) {
        val today = getTodayDateString()
        val newReceivedToday = !friend.receivedToday
        val updated = friend.copy(
            receivedToday = newReceivedToday,
            totalReceived = if (newReceivedToday) friend.totalReceived + 1 else (friend.totalReceived - 1).coerceAtLeast(0),
            lastReceivedDate = if (newReceivedToday) today else friend.lastReceivedDate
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
}