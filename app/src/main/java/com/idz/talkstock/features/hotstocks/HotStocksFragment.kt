package com.idz.talkstock.features.hotstocks

import androidx.lifecycle.*
import com.idz.talkstock.data.repository.HotStocksRepository
import com.idz.talkstock.model.HotStockItem
import kotlinx.coroutines.launch

sealed class HotStocksState {
    object Loading : HotStocksState()
    data class Ready(val items: List<HotStockItem>) : HotStocksState()
    data class Error(val message: String) : HotStocksState()
}

class HotStocksViewModel(
    private val repo: HotStocksRepository = HotStocksRepository()
) : ViewModel() {

    private val _state = MutableLiveData<HotStocksState>()
    val state: LiveData<HotStocksState> = _state

    fun load() {
        viewModelScope.launch {
            _state.value = HotStocksState.Loading
            try {
                // קודם cache
                val cached = repo.loadCached()
                if (cached.isNotEmpty()) _state.value = HotStocksState.Ready(cached)

                // ואז רענון
                val fresh = repo.refreshTop10()
                _state.value = HotStocksState.Ready(fresh)
            } catch (e: Exception) {
                _state.value = HotStocksState.Error(e.message ?: "Failed to load stocks")
            }
        }
    }
}