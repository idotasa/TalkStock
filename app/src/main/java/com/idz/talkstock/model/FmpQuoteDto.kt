package com.idz.talkstock.model

data class FmpQuoteDto(
    val symbol: String?,
    val name: String?,
    val price: Double?,
    val change: Double?,
    val changesPercentage: Double?
)