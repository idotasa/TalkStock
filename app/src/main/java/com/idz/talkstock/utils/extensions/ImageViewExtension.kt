package com.idz.talkstock.utils.extensions

import android.widget.ImageView
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.idz.talkstock.data.repository.ImageCacheRepository
import com.squareup.picasso.Picasso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

fun ImageView.loadUrl(url: String) {
    val owner = findViewTreeLifecycleOwner()
    if (owner != null) {
        owner.lifecycleScope.launch {
            try {
                val file = ImageCacheRepository.getOrDownload(url)
                withContext(Dispatchers.Main) {
                    Picasso.get().load(file).into(this@loadUrl)
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    Picasso.get().load(url).into(this@loadUrl)
                }
            }
        }
    } else {
        Picasso.get().load(url).into(this)
    }
}
