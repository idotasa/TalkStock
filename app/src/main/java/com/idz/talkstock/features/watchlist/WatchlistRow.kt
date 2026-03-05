package com.idz.talkstock.features.watchlist

data class WatchlistRow(
    val symbol: String,
    val companyName: String,
    val price: Double?,
    val change: Double?,
    val changePercent: Double?,
    val updatedAt: Long?
)