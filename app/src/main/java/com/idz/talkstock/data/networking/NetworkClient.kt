package com.idz.talkstock.data.networking

import com.idz.talkstock.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkClient {

    // -------- Finnhub --------
    private const val FINNHUB_BASE_URL = "https://finnhub.io/api/v1/"

    // -------- FMP Stable --------
    const val FMP_STABLE_BASE = "https://financialmodelingprep.com/stable/"
    val FMP_API_KEY = BuildConfig.FMP_API_KEY
    const val FMP_MARKET_URL = "https://financialmodelingprep.com/stable/most-actives"

    fun stableSearchNameUrl(query: String) = "${FMP_STABLE_BASE}search-name?query=$query"

    val fmpClient: StockApiService by lazy {
        Retrofit.Builder()
            .baseUrl(FMP_STABLE_BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StockApiService::class.java)
    }

    val finnhubClient: StockApiService by lazy {
        Retrofit.Builder()
            .baseUrl(FINNHUB_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StockApiService::class.java)
    }
}