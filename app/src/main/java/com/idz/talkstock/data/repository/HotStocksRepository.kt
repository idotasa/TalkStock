package com.idz.talkstock.data.repository

import com.idz.talkstock.dao.AppLocalDB
import com.idz.talkstock.data.networking.NetworkClient
import com.idz.talkstock.model.HotStockCacheEntity
import com.idz.talkstock.model.HotStockItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

class HotStocksRepository {

    private val db get() = AppLocalDB.db.hotStockCacheDao

    suspend fun refreshTop10(): List<HotStockItem> = withContext(Dispatchers.IO) {
        if (NetworkClient.FMP_API_KEY.isBlank()) {
            throw IllegalStateException("FMP_API_KEY missing in local.properties")
        }

        val list = NetworkClient.fmpClient.getMarketList()

        val top10 = list
            .mapNotNull { g ->
            val symbol = g.symbol ?: return@mapNotNull null
            val name = g.name ?: symbol
            val price = g.price ?: return@mapNotNull null
            val pct = parseChangesPercentage(g.changesPercentage) ?: 0.0
            HotStockItem(symbol, name, price, pct)
            }
            // "Top 10 trending" = biggest movers. Use abs so both gainers and losers can rank.
            .sortedWith(compareByDescending<HotStockItem> { abs(it.percentChange) }.thenBy { it.symbol })
            .take(10)

        val now = System.currentTimeMillis()
        val entities = top10.map {
            HotStockCacheEntity(
                symbol = it.symbol,
                name = it.name,
                price = it.price,
                percentChange = it.percentChange,
                updatedAt = now
            )
        }
        db.clear()
        db.upsertAll(entities)

        top10
    }

    suspend fun loadCached(): List<HotStockItem> = withContext(Dispatchers.IO) {
        db.getAll().map {
            HotStockItem(it.symbol, it.name, it.price, it.percentChange)
        }
    }

    private fun parseChangesPercentage(raw: String?): Double? {
        if (raw.isNullOrBlank()) return null

        val cleaned = raw
            .replace("%", "")
            .replace("(", "")
            .replace(")", "")
            .replace("+", "")
            .trim()

        return cleaned.toDoubleOrNull()
    }
}
