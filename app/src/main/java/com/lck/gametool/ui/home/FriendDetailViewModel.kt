package com.lck.gametool.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lck.gametool.data.Friend
import com.lck.gametool.data.FriendRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class FriendDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    friendRepository: FriendRepository
) : ViewModel() {

    private val friendId: Long = savedStateHandle.get<Long>("friendId") ?: -1L

    val friend: StateFlow<Friend?> = friendRepository.getFriendById(friendId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}