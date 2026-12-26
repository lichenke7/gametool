package com.lck.gametool.ui.lottery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.lck.gametool.data.LotteryRepository

class LotteryViewModelFactory(
    private val repository: LotteryRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LotteryViewModel::class.java)) {
            return LotteryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}