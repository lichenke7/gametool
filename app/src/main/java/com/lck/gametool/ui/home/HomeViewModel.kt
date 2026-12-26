package com.lck.gametool.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lck.gametool.data.AppDatabase
import com.lck.gametool.data.Friend
import com.lck.gametool.data.FriendRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val friendRepository: FriendRepository
) : ViewModel() {
    val friendsList: StateFlow<List<Friend>>

    // 今日已赠送的好友数量
    val todaySentCount: StateFlow<Int>

    init {

        // 订阅所有好友数据，并进行自动排序处理
        friendsList = friendRepository.getAllFriends()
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
        todaySentCount = friendRepository.getAllFriends()
            .map { list -> list.count { it.sentToday } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )
    }


    val friends: StateFlow<List<Friend>> = friendRepository.getAllFriends()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addFriend(name: String, level: Int = 1) {
        viewModelScope.launch {
            friendRepository.addFriend(name, level)
        }
    }

    fun toggleSent(friend: Friend) {
        viewModelScope.launch {
            friendRepository.toggleSent(friend)
        }
    }

    fun toggleReceived(friend: Friend) {
        viewModelScope.launch {
            friendRepository.toggleReceived(friend)
        }
    }

    fun resetDaily() {
        viewModelScope.launch {
            friendRepository.resetDaily()
        }
    }

    fun deleteFriend(friend: Friend) {
        viewModelScope.launch {
            friendRepository.deleteFriend(friend)
        }
    }

    fun updateLevel(friend: Friend, newLevel: Int) {
        viewModelScope.launch {
            friendRepository.updateLevel(friend, newLevel)
        }
    }
//    fun manualResetDaily() {
//        viewModelScope.launch {
//            friendRepository.resetDaily()
//        }
//    }
}