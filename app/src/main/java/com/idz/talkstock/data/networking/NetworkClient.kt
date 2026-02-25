package com.idz.talkstock.data.networking

import com.idz.talkstock.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkClient {

    private const val FINNHUB_BASE_URL = "https://finnhub.io/api/v1/"

    // Key is now securely injected from local.properties via BuildConfig
    val FINNHUB_API_KEY = BuildConfig.FINNHUB_API_KEY

    val stockApiClient: StockApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(FINNHUB_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(StockApiService::class.java)
    }
}
