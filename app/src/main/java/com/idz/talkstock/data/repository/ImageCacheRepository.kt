package com.idz.talkstock.data.repository

import com.idz.talkstock.base.MyApplication
import com.idz.talkstock.dao.AppLocalDB
import com.idz.talkstock.model.CachedImageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Persists remote image bytes locally and records the path in Room (syllabus: image cache via SQLite).
 */
object ImageCacheRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun getCachedFileOrNull(url: String): File? = withContext(Dispatchers.IO) {
        val row = AppLocalDB.db.cachedImageDao.getByUrl(url) ?: return@withContext null
        val f = File(row.localPath)
        if (f.exists()) f else null
    }

    suspend fun invalidate(url: String) = withContext(Dispatchers.IO) {
        val row = AppLocalDB.db.cachedImageDao.getByUrl(url) ?: return@withContext
        runCatching { File(row.localPath).delete() }
        AppLocalDB.db.cachedImageDao.deleteByUrl(url)
    }

    suspend fun getOrDownload(url: String): File = withContext(Dispatchers.IO) {
        getCachedFileOrNull(url)?.let { return@withContext it }

        val ctx = MyApplication.appContext
            ?: throw IllegalStateException("Application context is null")

        val request = Request.Builder().url(url).build()
        val response = client.newCall(request).execute()
        if (!response.isSuccessful) {
            throw IllegalStateException("Image HTTP ${response.code}")
        }
        val body = response.body ?: throw IllegalStateException("Empty response for image")

        body.use { stream ->
            val bytes = stream.bytes()
            val dir = File(ctx.cacheDir, "image_cache").apply { mkdirs() }
            val file = File(dir, "${url.hashCode()}.img")
            file.writeBytes(bytes)
            AppLocalDB.db.cachedImageDao.insert(
                CachedImageEntity(url, file.absolutePath, System.currentTimeMillis())
            )
            file
        }
    }
}
