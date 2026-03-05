package com.idz.talkstock.data.networking

import com.idz.talkstock.BuildConfig
import com.idz.talkstock.model.FmpGainerDto
import com.idz.talkstock.model.FmpSearchDto
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

data class FinnhubQuoteDto(
    val c: Double?,  // current price
    val d: Double?,  // change
    val dp: Double?  // percent change
)

interface StockApiService {

    // ---------- FMP (Stable) ----------
    @GET
    suspend fun getMarketList(
        @Url url: String = NetworkClient.FMP_MARKET_URL,
        @Query("apikey") apiKey: String = NetworkClient.FMP_API_KEY
    ): List<FmpGainerDto>

    @GET
    suspend fun searchName(
        @Url url: String,
        @Query("apikey") apiKey: String = NetworkClient.FMP_API_KEY
    ): List<FmpSearchDto>

    // ---------- FINNHUB ----------
    @GET("quote")
    suspend fun finnhubQuote(
        @Query("symbol") symbol: String,
        @Query("token") token: String = BuildConfig.FINNHUB_API_KEY
    ): FinnhubQuoteDto
}