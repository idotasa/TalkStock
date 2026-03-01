package com.idz.talkstock.data.networking

import com.idz.talkstock.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkClient {

    private const val FINNHUB_BASE_URL = "https://finnhub.io/api/v1/"

    //val FINNHUB_API_KEY = BuildConfig.FINNHUB_API_KEY

    // FMP
    val FMP_API_KEY = BuildConfig.FMP_API_KEY
    const val FMP_MARKET_URL =
        "https://financialmodelingprep.com/api/v3/stock_market/actives"

    val stockApiClient: StockApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(FINNHUB_BASE_URL) // נשאר Finnhub
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(StockApiService::class.java)
    }
}