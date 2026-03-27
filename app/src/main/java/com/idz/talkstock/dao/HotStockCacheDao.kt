package com.idz.talkstock.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.idz.talkstock.model.HotStockCacheEntity

@Dao
interface HotStockCacheDao {

    @Query("SELECT * FROM hot_stocks_cache ORDER BY abs(percentChange) DESC, symbol ASC")
    suspend fun getAll(): List<HotStockCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<HotStockCacheEntity>)

    @Query("DELETE FROM hot_stocks_cache")
    suspend fun clear()
}
