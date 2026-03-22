package com.idz.talkstock.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_images")
data class CachedImageEntity(
    @PrimaryKey val url: String,
    val localPath: String,
    val cachedAt: Long
)
