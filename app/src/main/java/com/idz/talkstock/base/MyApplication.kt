package com.idz.talkstock.base

import android.app.Application
import android.content.Context
import com.idz.talkstock.data.repository.PostsRepository
import com.idz.talkstock.data.repository.UserRepository

class MyApplication: Application() {

    companion object Globals {
        var appContext: Context? = null
    }

    override fun onCreate() {
        super.onCreate()
        appContext = applicationContext
        if (UserRepository.shared.isLoggedIn()) {
            PostsRepository.shared.startRealtimeSync()
        }
    }
}
