package com.idz.talkstock.model

import com.google.gson.annotations.SerializedName

data class Stock(
    @SerializedName("c") val currentPrice: Double?,
    @SerializedName("d") val change: Double?,
    @SerializedName("dp") val percentChange: Double?,
    @SerializedName("h") val highPrice: Double?,
    @SerializedName("l") val lowPrice: Double?,
    @SerializedName("o") val openPrice: Double?,
    @SerializedName("pc") val previousClose: Double?,
    @SerializedName("t") val timestamp: Long?
)

data class StockSearchResult(
    val count: Int?,
    val result: List<StockSymbol>?
)

data class StockSymbol(
    val description: String?,
    val displaySymbol: String?,
    val symbol: String?,
    val type: String?
)
