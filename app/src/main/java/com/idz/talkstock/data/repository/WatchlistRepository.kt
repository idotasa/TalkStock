package com.idz.talkstock.data.repository

import androidx.lifecycle.LiveData
import com.idz.talkstock.dao.AppLocalDB
import com.idz.talkstock.dao.AppLocalDbRepository
import com.idz.talkstock.model.WatchlistItem
import java.util.concurrent.Executors

class WatchlistRepository private constructor() {

    private val executor = Executors.newSingleThreadExecutor()
    private val database: AppLocalDbRepository = AppLocalDB.db

    companion object {
        val shared = WatchlistRepository()
    }

    fun getWatchlist(userId: String): LiveData<MutableList<WatchlistItem>> {
        return database.watchlistDao.getWatchlistByUserId(userId)
    }

    fun addToWatchlist(item: WatchlistItem) {
        executor.execute {
            database.watchlistDao.insertItem(item)
        }
    }

    fun removeFromWatchlist(item: WatchlistItem) {
        executor.execute {
            database.watchlistDao.deleteItem(item)
        }
    }
}
