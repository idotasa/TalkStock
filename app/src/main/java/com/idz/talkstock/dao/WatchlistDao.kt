package com.idz.talkstock.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.idz.talkstock.model.WatchlistItem

@Dao
interface WatchlistDao {

    @Query("SELECT * FROM WatchlistItem WHERE userId = :userId")
    fun getWatchlistByUserId(userId: String): LiveData<MutableList<WatchlistItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertItem(item: WatchlistItem)

    @Delete
    fun deleteItem(item: WatchlistItem)
}
