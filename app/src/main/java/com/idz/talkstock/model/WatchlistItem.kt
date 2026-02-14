package com.idz.talkstock.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class WatchlistItem(

    @PrimaryKey
    val symbol: String,

    val companyName: String,
    val userId: String
)
