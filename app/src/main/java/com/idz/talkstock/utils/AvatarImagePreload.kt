package com.idz.talkstock.utils

import android.content.Context
import com.bumptech.glide.Glide
import com.bumptech.glide.Priority
import com.bumptech.glide.load.engine.DiskCacheStrategy

/**
 * Decodes avatar into Glide's disk/memory cache before the ImageView binds, so open Profile feels instant on return visits.
 */
object AvatarImagePreload {

    private const val PRELOAD_SIZE = 384

    fun preload(context: Context, url: String?) {
        val u = url?.trim().orEmpty()
        if (u.isEmpty()) return
        Glide.with(context.applicationContext)
            .load(u)
            .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
            .priority(Priority.HIGH)
            .preload(PRELOAD_SIZE, PRELOAD_SIZE)
    }
}
