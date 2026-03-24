package com.idz.talkstock.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.idz.talkstock.model.StockQuoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockQuoteDao {

    @Query("SELECT * FROM stock_quotes WHERE symbol = :symbol")
    fun getStockQuote(symbol: String): Flow<StockQuoteEntity?>

    @Query("SELECT * FROM stock_quotes WHERE symbol = :symbol")
    suspend fun getStockQuoteSync(symbol: String): StockQuoteEntity?

    @Query("SELECT * FROM stock_quotes")
    fun getAllStockQuotesFlow(): Flow<List<StockQuoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockQuote(stockQuote: StockQuoteEntity)

    @Query("DELETE FROM stock_quotes")
    suspend fun deleteAll()
}
