package com.idz.talkstock.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.idz.talkstock.features.watchlist.WatchlistRow
import com.idz.talkstock.model.StockQuoteEntity
import com.idz.talkstock.model.WatchlistItem
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {

    @Query("""
        SELECT w.symbol AS symbol,
               w.companyName AS companyName,
               q.price AS price,
               q.change AS change,
               q.changePercent AS changePercent,
               q.updatedAt AS updatedAt
        FROM WatchlistItem w
        LEFT JOIN stock_quotes q ON q.symbol = w.symbol
        WHERE w.userId = :userId
        ORDER BY w.symbol ASC
    """)
    fun observeWatchlistWithQuotes(userId: String): Flow<List<WatchlistRow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchlistItem(item: WatchlistItem)

    @Query("DELETE FROM WatchlistItem WHERE userId = :userId AND symbol = :symbol")
    suspend fun deleteWatchlistItem(userId: String, symbol: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuotes(quotes: List<StockQuoteEntity>)
}