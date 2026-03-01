package com.idz.talkstock.features.hotstocks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.idz.talkstock.data.repository.HotStocksRepository

class HotStocksVmFactory(
    private val repo: HotStocksRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HotStocksViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HotStocksViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}