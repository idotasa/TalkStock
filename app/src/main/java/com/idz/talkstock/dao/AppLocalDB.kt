package com.idz.talkstock.dao

import androidx.room.Room
import com.idz.talkstock.base.MyApplication

object AppLocalDB {

    val db: AppLocalDbRepository by lazy {

        val context = MyApplication.appContext
            ?: throw IllegalStateException("Context is null")

        Room.databaseBuilder(
            context = context,
            klass = AppLocalDbRepository::class.java,
            name = "talkstock.db"
        )
            .fallbackToDestructiveMigration(true)
            .build()
    }
}
