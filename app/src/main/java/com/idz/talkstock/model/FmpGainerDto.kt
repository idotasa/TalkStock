package com.idz.talkstock.model

import com.google.gson.annotations.SerializedName

data class FmpGainerDto(
    @SerializedName("symbol") val symbol: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("price") val price: Double?,
    @SerializedName("changesPercentage") val changesPercentage: String?
)