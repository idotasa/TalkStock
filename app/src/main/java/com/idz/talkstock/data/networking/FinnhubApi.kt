package com.idz.talkstock.data.networking

import retrofit2.http.GET
import retrofit2.http.Query

data class FinnhubQuoteDto(
    val c: Double, // current price
    val d: Double, // change
    val dp: Double, // percent change
    val h: Double,
    val l: Double,
    val o: Double,
    val pc: Double // previous close
)

interface FinnhubApi {
    @GET("api/v1/quote")
    suspend fun getQuote(
        @Query("symbol") symbol: String,
        @Query("token") token: String
    ): FinnhubQuoteDto
}