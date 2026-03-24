package com.idz.talkstock.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.idz.talkstock.model.CachedImageEntity

@Dao
interface CachedImageDao {

    @Query("SELECT * FROM cached_images WHERE url = :url LIMIT 1")
    suspend fun getByUrl(url: String): CachedImageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CachedImageEntity)

    @Query("DELETE FROM cached_images WHERE url = :url")
    suspend fun deleteByUrl(url: String)
}
