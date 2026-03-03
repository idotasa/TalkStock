package com.idz.talkstock.data.repository

import com.idz.talkstock.data.networking.NetworkClient
import com.idz.talkstock.model.Stock
import com.idz.talkstock.model.StockSearchResult

class StockRepository private constructor() {

    companion object {
        val shared = StockRepository()
    }

    /*
    suspend fun getStockQuote(symbol: String): Stock {
        return NetworkClient.stockApiClient.getStockQuote(
            symbol = symbol,
            token = NetworkClient.FINNHUB_API_KEY
        )
    }

    suspend fun searchStocks(query: String): StockSearchResult {
        return NetworkClient.stockApiClient.searchStocks(
            query = query,
            token = NetworkClient.FINNHUB_API_KEY
        )
    }
     */
}
