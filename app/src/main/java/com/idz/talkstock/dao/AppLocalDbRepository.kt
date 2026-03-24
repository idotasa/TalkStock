package com.idz.talkstock.dao

import androidx.room.Database
import androidx.room.RoomDatabase
import com.idz.talkstock.model.AppMetadataEntity
import com.idz.talkstock.model.CachedImageEntity
import com.idz.talkstock.model.HotStockCacheEntity
import com.idz.talkstock.model.Post
import com.idz.talkstock.model.User
import com.idz.talkstock.model.WatchlistItem
import com.idz.talkstock.model.StockQuoteEntity

import androidx.room.TypeConverters
import com.idz.talkstock.model.PostTypeConverters

@Database(
    entities = [
        Post::class,
        User::class,
        WatchlistItem::class,
        StockQuoteEntity::class,
        AppMetadataEntity::class,
        HotStockCacheEntity::class,
        CachedImageEntity::class
    ],
    version = 6,
    exportSchema = false
)
@TypeConverters(PostTypeConverters::class)
abstract class AppLocalDbRepository : RoomDatabase() {
    abstract val postDao: PostDao
    abstract val userDao: UserDao
    abstract val watchlistDao: WatchlistDao
    abstract val appMetadataDao: AppMetadataDao
    abstract val hotStockCacheDao: HotStockCacheDao
    abstract val cachedImageDao: CachedImageDao
    abstract val stockQuoteDao: StockQuoteDao
}