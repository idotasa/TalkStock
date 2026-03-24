package com.idz.talkstock.utils.extensions

import android.net.Uri
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.Priority
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.signature.ObjectKey
import com.idz.talkstock.data.repository.ImageCacheRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

fun ImageView.loadUrl(url: String) {
    loadRemoteImage(url = url)
}

/**
 * Shows a local image immediately (e.g. after picking an avatar) while remote URL loads in background.
 */
fun ImageView.loadLocalAvatarPreview(uri: Uri) {
    Glide.with(this)
        .load(uri)
        .dontAnimate()
        .apply(RequestOptions().centerCrop())
        .into(this)
}

/**
 * Glide: memory + disk cache, optional placeholder, fast path from Room file when present.
 *
 * @param forceRefresh Same URL with new bytes (e.g. Storage overwrite): bust Glide + Room cache.
 */
fun ImageView.loadRemoteImage(
    url: String?,
    @DrawableRes placeholderRes: Int = android.R.drawable.sym_def_app_icon,
    showPlaceholder: Boolean = true,
    fitCenterCrop: Boolean = true,
    forceRefresh: Boolean = false
) {
    if (url.isNullOrBlank()) {
        setImageResource(placeholderRes)
        return
    }

    val iv = this
    val owner = findViewTreeLifecycleOwner()

    fun baseOptions(): RequestOptions {
        var o = RequestOptions()
            .priority(Priority.HIGH)
            .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
        if (fitCenterCrop) o = o.centerCrop()
        if (showPlaceholder) o = o.placeholder(placeholderRes).error(placeholderRes)
        else o = o.error(placeholderRes)
        if (forceRefresh) {
            o = o.signature(ObjectKey(System.currentTimeMillis()))
                .skipMemoryCache(true)
        }
        return o
    }

    fun loadWithOptionalThumbnail(cachedFile: File?) {
        val main = Glide.with(iv)
            .load(url)
            .dontAnimate()
            .apply(baseOptions())

        when {
            cachedFile != null && cachedFile.exists() -> {
                val thumb = Glide.with(iv)
                    .load(cachedFile)
                    .dontAnimate()
                    .apply(
                        RequestOptions()
                            .priority(Priority.IMMEDIATE)
                            .diskCacheStrategy(DiskCacheStrategy.NONE)
                            .skipMemoryCache(false)
                            .override(128, 128)
                            .centerCrop()
                    )
                main.thumbnail(thumb).into(iv)
            }
            else -> {
                main.thumbnail(0.2f).into(iv)
            }
        }
    }

    if (owner != null) {
        owner.lifecycleScope.launch {
            if (forceRefresh) {
                withContext(Dispatchers.IO) {
                    ImageCacheRepository.invalidate(url)
                }
            }
            val cachedFile = withContext(Dispatchers.IO) {
                ImageCacheRepository.getCachedFileOrNull(url)
            }
            withContext(Dispatchers.Main) {
                loadWithOptionalThumbnail(cachedFile)
            }
            withContext(Dispatchers.IO) {
                try {
                    ImageCacheRepository.getOrDownload(url)
                } catch (_: Exception) {
                }
            }
        }
    } else {
        loadWithOptionalThumbnail(null)
    }
}
