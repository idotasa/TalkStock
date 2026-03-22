package com.idz.talkstock.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hot_stocks_cache")
data class HotStockCacheEntity(
    @PrimaryKey val symbol: String,
    val name: String,
    val price: Double,
    val percentChange: Double,
    val updatedAt: Long
)
