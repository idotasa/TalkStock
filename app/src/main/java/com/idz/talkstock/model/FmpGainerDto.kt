package com.idz.talkstock.model

import com.google.gson.JsonElement

data class FmpGainerDto(
    val symbol: String?,
    val name: String?,
    val price: Double?,
    val changesPercentage: JsonElement?
)