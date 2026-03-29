package com.idz.talkstock.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.idz.talkstock.model.AppMetadataEntity

@Dao
interface AppMetadataDao {

    @Query("SELECT longValue FROM app_metadata WHERE key = :key LIMIT 1")
    suspend fun getLong(key: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AppMetadataEntity)
}
