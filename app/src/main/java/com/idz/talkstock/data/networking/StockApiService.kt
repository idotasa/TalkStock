package com.idz.talkstock.data.networking

import com.idz.talkstock.model.Stock
import com.idz.talkstock.model.StockSearchResult
import com.idz.talkstock.model.FmpGainerDto
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface StockApiService {

    // --- FINNHUB (נשאר לפרטים/חיפוש) --
    /*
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

    */

    // --- FMP (רשימת Top Gainers אמיתית) ---
    @GET
    suspend fun getMarketList(
        @Url url: String = NetworkClient.FMP_MARKET_URL,
        @Query("apikey") apiKey: String = NetworkClient.FMP_API_KEY
    ): List<FmpGainerDto>
}