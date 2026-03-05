package com.idz.talkstock.features.watchlist

import androidx.lifecycle.*
import com.idz.talkstock.data.repository.WatchlistRepository
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class WatchlistViewModel(
    private val repo: WatchlistRepository = WatchlistRepository()
) : ViewModel() {

    val items: LiveData<List<WatchlistUiItem>> =
        repo.observeWatchlistWithQuotes()
            .map { rows ->
                rows.map { r ->
                    WatchlistUiItem(
                        symbol = r.symbol,
                        companyName = r.companyName,
                        priceText = r.price?.let { "$" + String.format("%.2f", it) } ?: "--",
                        changeText = r.change?.let { String.format("%+.2f", it) } ?: "--",
                        percentText = r.changePercent?.let { String.format("%+.2f%%", it) } ?: "",
                        isUp = (r.change ?: 0.0) >= 0
                    )
                }
            }.asLiveData()

    fun initialSync() {
        viewModelScope.launch { repo.syncFromFirestoreToRoom() }
    }

    fun refreshQuotes(currentSymbols: List<String>) {
        viewModelScope.launch { repo.refreshQuotes(currentSymbols) }
    }

    fun add(symbol: String, companyName: String) {
        viewModelScope.launch { repo.addToWatchlist(symbol, companyName) }
    }

    fun remove(symbol: String) {
        viewModelScope.launch { repo.removeFromWatchlist(symbol) }
    }
}

data class WatchlistUiItem(
    val symbol: String,
    val companyName: String,
    val priceText: String,
    val changeText: String,
    val percentText: String,
    val isUp: Boolean
)