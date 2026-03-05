package com.idz.talkstock.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_quotes")
data class StockQuoteEntity(
    @PrimaryKey val symbol: String,
    val price: Double,
    val change: Double,
    val changePercent: Double,
    val updatedAt: Long
)