package com.idz.talkstock.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.idz.talkstock.data.networking.NetworkClient
import com.idz.talkstock.model.HotStockItem
import kotlinx.coroutines.tasks.await
import retrofit2.HttpException

class HotStocksRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val collection = firestore.collection("hotstocks_cache")

    suspend fun refreshTop10(): List<HotStockItem> {
        if (NetworkClient.FMP_API_KEY.isBlank()) {
            throw IllegalStateException("FMP_API_KEY missing in local.properties")
        }

        val gainers = NetworkClient.stockApiClient.getTopGainers()

        val top10 = gainers.mapNotNull { g ->
            try {
                val symbol = g.symbol ?: return@mapNotNull null
                val name = g.name ?: symbol
                val price = g.price ?: return@mapNotNull null
                val pct = parseChangesPercentage(g.changesPercentage as String?) ?: 0.0
                HotStockItem(symbol, name, price, pct)
            } catch (_: Exception) {
                null
            }
        }.take(10)

        val payload = mapOf(
            "items" to top10.map {
                mapOf(
                    "symbol" to it.symbol,
                    "name" to it.name,
                    "price" to it.price,
                    "percentChange" to it.percentChange
                )
            },
            "updatedAt" to System.currentTimeMillis()
        )

        // לא להפיל אם firebase בעייתי
        try {
            collection.document("today").set(payload).await()
        } catch (e: Exception) {
            Log.e("HotStocks", "Cache save failed: ${e.message}", e)
        }

        return top10
    }

    suspend fun loadCached(): List<HotStockItem> {
        return try {
            val snap = collection.document("today").get().await()
            val list = snap.get("items") as? List<Map<String, Any>> ?: return emptyList()

            list.mapNotNull {
                val symbol = it["symbol"] as? String ?: return@mapNotNull null
                val name = it["name"] as? String ?: symbol
                val price = (it["price"] as? Number)?.toDouble() ?: return@mapNotNull null
                val percent = (it["percentChange"] as? Number)?.toDouble() ?: 0.0
                HotStockItem(symbol, name, price, percent)
            }
        } catch (e: Exception) {
            Log.e("HotStocks", "Cache load failed: ${e.message}", e)
            emptyList()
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