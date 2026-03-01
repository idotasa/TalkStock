/*
package com.idz.talkstock.features.market

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.idz.talkstock.data.repository.StockRepository
import com.idz.talkstock.model.Stock
import com.idz.talkstock.model.StockSymbol
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StockViewModel : ViewModel() {

    private val _stockQuote = MutableLiveData<Stock?>()
    val stockQuote: LiveData<Stock?> = _stockQuote

    private val _searchResults = MutableLiveData<List<StockSymbol>>()
    val searchResults: LiveData<List<StockSymbol>> = _searchResults

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun getQuote(symbol: String) {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val quote = StockRepository.shared.getStockQuote(symbol)
                Log.i("TAG", "Stock Quote: $symbol = ${quote.currentPrice}")

                withContext(Dispatchers.Main) {
                    _stockQuote.value = quote
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _errorMessage.value = "Failed to load stock data"
                    _isLoading.value = false
                }
            }
        }
    }

    fun searchStocks(query: String) {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val result = StockRepository.shared.searchStocks(query)

                withContext(Dispatchers.Main) {
                    _searchResults.value = result.result ?: emptyList()
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _errorMessage.value = "Search failed"
                    _isLoading.value = false
                }
            }
        }
    }
}

*/