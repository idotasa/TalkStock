package com.idz.talkstock.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.idz.talkstock.dao.AppLocalDB
import com.idz.talkstock.features.watchlist.WatchlistRow
import com.idz.talkstock.model.StockQuoteEntity
import com.idz.talkstock.model.WatchlistItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import com.idz.talkstock.data.networking.NetworkClient

class WatchlistRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val userRepo: UserRepository = UserRepository.shared
) {
    private val db = AppLocalDB.db
    private val watchlistDao = db.watchlistDao

    // Firestore: users/{uid}/watchlist/{symbol}
    private fun watchlistCollection(uid: String) =
        firestore.collection("users").document(uid).collection("watchlist")

    fun observeWatchlistWithQuotes(): Flow<List<WatchlistRow>> {
        val uid = userRepo.getCurrentUserId() ?: return kotlinx.coroutines.flow.flowOf(emptyList())
        return watchlistDao.observeWatchlistWithQuotes(uid)
    }

    suspend fun syncFromFirestoreToRoom() {
        val uid = userRepo.getCurrentUserId() ?: return
        try {
            val snap = watchlistCollection(uid).get().await()
            val items = snap.documents.mapNotNull { doc ->
                val symbol = doc.getString("symbol") ?: doc.id
                val companyName = doc.getString("companyName") ?: symbol
                WatchlistItem(symbol = symbol, companyName = companyName, userId = uid)
            }
            items.forEach { watchlistDao.upsertWatchlistItem(it) }
        } catch (e: Exception) {
            Log.e("Watchlist", "syncFromFirestoreToRoom failed", e)
        }
    }

    suspend fun addToWatchlist(symbol: String, companyName: String) {
        val uid = userRepo.getCurrentUserId() ?: return
        watchlistDao.upsertWatchlistItem(WatchlistItem(symbol, companyName, uid))

        // Firestore
        try {
            watchlistCollection(uid).document(symbol).set(
                mapOf(
                    "symbol" to symbol,
                    "companyName" to companyName,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
        } catch (e: Exception) {
            Log.e("Watchlist", "addToWatchlist firestore failed", e)
        }
    }

    suspend fun removeFromWatchlist(symbol: String) {
        val uid = userRepo.getCurrentUserId() ?: return
        // Room first
        watchlistDao.deleteWatchlistItem(uid, symbol)

        // Firestore
        try {
            watchlistCollection(uid).document(symbol).delete().await()
        } catch (e: Exception) {
            Log.e("Watchlist", "removeFromWatchlist firestore failed", e)
        }
    }

    suspend fun refreshQuotes(symbols: List<String>) {
        if (symbols.isEmpty()) return

        val unique = symbols.map { it.trim().uppercase() }.distinct().take(25)
        val now = System.currentTimeMillis()

        try {
            val entities = unique.mapNotNull { sym ->
                try {
                    val q = NetworkClient.finnhubClient.finnhubQuote(sym)
                    val price = q.c ?: return@mapNotNull null
                    val change = q.d ?: 0.0
                    val pct = q.dp ?: 0.0

                    StockQuoteEntity(
                        symbol = sym,
                        price = price,
                        change = change,
                        changePercent = pct,
                        updatedAt = now
                    )
                } catch (_: Exception) {
                    null
                }
            }

            if (entities.isNotEmpty()) watchlistDao.upsertQuotes(entities)
        } catch (e: Exception) {
            Log.e("Watchlist", "refreshQuotes failed (keeping cache)", e)
        }
    }

}