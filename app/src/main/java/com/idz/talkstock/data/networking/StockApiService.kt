package com.idz.talkstock.data.networking

import com.idz.talkstock.model.Stock
import com.idz.talkstock.model.StockSearchResult
import retrofit2.http.GET
import retrofit2.http.Query

interface StockApiService {

    @GET("quote")
    suspend fun getStockQuote(
        @Query("symbol") symbol: String,
        @Query("token") token: String = NetworkClient.FINNHUB_API_KEY
    ): Stock

    @GET("search")
    suspend fun searchStocks(
        @Query("q") query: String,
        @Query("token") token: String = NetworkClient.FINNHUB_API_KEY
    ): StockSearchResult
}