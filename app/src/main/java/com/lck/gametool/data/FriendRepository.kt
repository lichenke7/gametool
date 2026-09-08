package com.lck.gametool.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class FriendRepository(private val friendDao: FriendDao) {

    fun getAllFriends(): Flow<List<Friend>> = friendDao.getAllFriends()

    suspend fun insertFriend(friend: Friend) {
        friendDao.insertFriend(friend)
    }

    suspend fun deleteFriend(friend: Friend) {
        friendDao.deleteFriend(friend)
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    // 切换“赠送”状态
    suspend fun toggleSentStatus(friend: Friend) {
        val today = getTodayDateString()
        val isNowSent = !friend.sentToday

        val updatedFriend = friend.copy(
            sentToday = isNowSent,
            totalSent = if (isNowSent) friend.totalSent + 1 else (friend.totalSent - 1).coerceAtLeast(0),
            // 如果切为已赠送，更新赠送日期为今天；如果反选，保持原日期不变或可自行调整
            lastSentDate = if (isNowSent) today else friend.lastSentDate
        )
        friendDao.updateFriend(updatedFriend)
    }

    // 切换“收到”状态
    suspend fun toggleReceivedStatus(friend: Friend) {
        val today = getTodayDateString()
        val isNowReceived = !friend.receivedToday

        val updatedFriend = friend.copy(
            receivedToday = isNowReceived,
            totalReceived = if (isNowReceived) friend.totalReceived + 1 else (friend.totalReceived - 1).coerceAtLeast(0),
            // 如果切为已收到，更新收到日期为今天
            lastReceivedDate = if (isNowReceived) today else friend.lastReceivedDate
        )
        friendDao.updateFriend(updatedFriend)
    }

    suspend fun resetDailyStatus() {
        friendDao.resetDailyStatus()
    }
}