package com.idz.talkstock.dao

import androidx.room.Database
import androidx.room.RoomDatabase
import com.idz.talkstock.model.Post
import com.idz.talkstock.model.User
import com.idz.talkstock.model.WatchlistItem

@Database(entities = [Post::class, User::class, WatchlistItem::class], version = 1)
abstract class AppLocalDbRepository : RoomDatabase() {
    abstract val postDao: PostDao
    abstract val userDao: UserDao
    abstract val watchlistDao: WatchlistDao
}
