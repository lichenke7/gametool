package com.lck.gametool.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lck.gametool.data.AppDatabase
import com.lck.gametool.data.Friend
import com.lck.gametool.data.FriendRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FriendViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FriendRepository

    // 好友列表 Flow，按“优先需回赠”排序：已收到但未赠送的排在最前
    val friendsList: StateFlow<List<Friend>>

    // 今日已赠送的好友数量
    val todaySentCount: StateFlow<Int>

    init {
        val friendDao = AppDatabase.getDatabase(application).friendDao()
        repository = FriendRepository(friendDao)

        // 订阅所有好友数据，并进行自动排序处理
        friendsList = repository.getAllFriends()
            .map { list ->
                list.sortedWith(
                    compareByDescending<Friend> { it.receivedToday && !it.sentToday } // 需回赠的排最前
                        .thenByDescending { it.receivedToday }                        // 已收到的次之
                        .thenBy { it.id }                                            // 其余按 ID 排序
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // 计算今日已赠送数量
        todaySentCount = repository.getAllFriends()
            .map { list -> list.count { it.sentToday } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )
    }

    fun addFriend(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.insertFriend(Friend(name = name.trim()))
        }
    }

    fun toggleSentStatus(friend: Friend) {
        viewModelScope.launch {
            repository.toggleSentStatus(friend)
        }
    }

    fun toggleReceivedStatus(friend: Friend) {
        viewModelScope.launch {
            repository.toggleReceivedStatus(friend)
        }
    }

    fun deleteFriend(friend: Friend) {
        viewModelScope.launch {
            repository.deleteFriend(friend)
        }
    }

    fun manualResetDaily() {
        viewModelScope.launch {
            repository.resetDailyStatus()
        }
    }
}