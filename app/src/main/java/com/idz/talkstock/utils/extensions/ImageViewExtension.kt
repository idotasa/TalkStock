package com.idz.talkstock.utils.extensions

import android.net.Uri
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.idz.talkstock.data.repository.ImageCacheRepository
import com.squareup.picasso.MemoryPolicy
import com.squareup.picasso.NetworkPolicy
import com.squareup.picasso.Picasso
import com.squareup.picasso.Transformation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

fun ImageView.loadUrl(url: String) {
    loadRemoteImage(url = url)
}

/**
 * @param forceRefresh Clear Picasso + Room entry for this URL, then reload (needed when the file at the same Storage URL is replaced).
 */
fun ImageView.loadRemoteImage(
    url: String?,
    @DrawableRes placeholderRes: Int = android.R.drawable.sym_def_app_icon,
    fitCenterCrop: Boolean = true,
    transformation: Transformation? = null,
    forceRefresh: Boolean = false
) {
    if (url.isNullOrBlank()) {
        setImageResource(placeholderRes)
        return
    }

    val owner = findViewTreeLifecycleOwner()

    fun applyPicasso() {
        if (forceRefresh) {
            runCatching { Picasso.get().invalidate(Uri.parse(url)) }
        }
        val req = Picasso.get().load(url).placeholder(placeholderRes).error(placeholderRes)
        if (forceRefresh) {
            req.memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
                .networkPolicy(NetworkPolicy.NO_CACHE)
        }
        if (fitCenterCrop) req.fit().centerCrop()
        if (transformation != null) req.transform(transformation)
        req.into(this)
    }

    if (owner != null) {
        owner.lifecycleScope.launch {
            if (forceRefresh) {
                withContext(Dispatchers.IO) {
                    ImageCacheRepository.invalidate(url)
                }
            }
            applyPicasso()
            withContext(Dispatchers.IO) {
                try {
                    ImageCacheRepository.getOrDownload(url)
                } catch (_: Exception) {
                }
            }
        }
    } else {
        applyPicasso()
    }
}
