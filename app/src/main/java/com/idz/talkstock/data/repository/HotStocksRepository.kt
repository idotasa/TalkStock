package com.idz.talkstock.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.idz.talkstock.data.networking.NetworkClient
import com.idz.talkstock.model.HotStockItem
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await

class HotStocksRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val collection = firestore.collection("hotstocks_cache")

    private val universe = listOf(
        "AAPL" to "Apple Inc.",
        "NVDA" to "NVIDIA",
        "TSLA" to "Tesla",
        "MSFT" to "Microsoft",
        "AMZN" to "Amazon",
        "META" to "Meta",
        "GOOGL" to "Alphabet",
        "AMD" to "AMD",
        "NFLX" to "Netflix",
        "INTC" to "Intel",
        "AVGO" to "Broadcom",
        "ADBE" to "Adobe",
        "ORCL" to "Oracle",
        "CRM" to "Salesforce",
        "QCOM" to "Qualcomm"
    )

    suspend fun refreshTop10(): List<HotStockItem> = coroutineScope {

        val jobs = universe.map { (symbol, name) ->
            async {
                try {
                    val quote = NetworkClient.stockApiClient.getStockQuote(symbol)
                    val price = quote.currentPrice ?: return@async null
                    val percent = quote.percentChange ?: 0.0
                    HotStockItem(symbol, name, price, percent)
                } catch (_: Exception) {
                    null
                }
            }
        }

        val top10 = jobs.mapNotNull { it.await() }
            .sortedByDescending { it.percentChange }
            .take(10)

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

        collection.document("today").set(payload).await()

        top10
    }

    suspend fun loadCached(): List<HotStockItem> {
        val snap = collection.document("today").get().await()
        val list = snap.get("items") as? List<Map<String, Any>> ?: return emptyList()

        return list.mapNotNull {
            val symbol = it["symbol"] as? String ?: return@mapNotNull null
            val name = it["name"] as? String ?: symbol
            val price = (it["price"] as? Number)?.toDouble() ?: return@mapNotNull null
            val percent = (it["percentChange"] as? Number)?.toDouble() ?: 0.0
            HotStockItem(symbol, name, price, percent)
        }
    }
}