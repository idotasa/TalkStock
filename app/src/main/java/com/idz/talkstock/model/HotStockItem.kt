package com.idz.talkstock.model

data class HotStockItem(
    val symbol: String,
    val name: String,
    val price: Double,
    val percentChange: Double
)