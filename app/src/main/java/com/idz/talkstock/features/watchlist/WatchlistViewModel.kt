package com.idz.talkstock.features.watchlist

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.idz.talkstock.data.repository.UserRepository
import com.idz.talkstock.data.repository.WatchlistRepository
import com.idz.talkstock.model.WatchlistItem

class WatchlistViewModel : ViewModel() {

    private val userId = UserRepository.shared.getCurrentUserId() ?: ""

    val watchlist: LiveData<MutableList<WatchlistItem>> = WatchlistRepository.shared.getWatchlist(userId)

    fun addItem(symbol: String, companyName: String) {
        val item = WatchlistItem(symbol = symbol, companyName = companyName, userId = userId)
        WatchlistRepository.shared.addToWatchlist(item)
    }

    fun removeItem(item: WatchlistItem) {
        WatchlistRepository.shared.removeFromWatchlist(item)
    }
}
