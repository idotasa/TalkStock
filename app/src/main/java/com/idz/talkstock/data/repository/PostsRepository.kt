package com.idz.talkstock.data.repository

import android.graphics.Bitmap
import com.idz.talkstock.base.Completion
import com.idz.talkstock.dao.AppLocalDB
import com.idz.talkstock.dao.AppLocalDbRepository
import com.idz.talkstock.data.models.FirebaseModel
import com.idz.talkstock.data.models.FirebaseStorageModel
import com.idz.talkstock.model.AppMetadataEntity
import com.idz.talkstock.model.Post
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import kotlin.coroutines.resume

class PostsRepository private constructor() {

    private val firebaseModel = FirebaseModel()
    private val firebaseStorage = FirebaseStorageModel()

    private val executor = Executors.newSingleThreadExecutor()
    private val database: AppLocalDbRepository = AppLocalDB.db

    companion object {
        const val KEY_POSTS_LAST_SYNC_MS = "posts_last_sync_ms"

        val shared = PostsRepository()
    }

    private fun getLastSyncMs(): Long {
        return database.appMetadataDao.getLong(KEY_POSTS_LAST_SYNC_MS) ?: 0L
    }

    private fun setLastSyncMs(value: Long) {
        database.appMetadataDao.upsert(AppMetadataEntity(KEY_POSTS_LAST_SYNC_MS, value))
    }

    suspend fun refreshPostsFromRemote() = withContext(Dispatchers.IO) {
        val lastUpdated = getLastSyncMs()
        val posts = suspendCancellableCoroutine { cont ->
            firebaseModel.getAllPosts(lastUpdated) { list ->
                cont.resume(list)
            }
        }
        var time = lastUpdated
        for (post in posts) {
            database.postDao.insertPosts(post)
            post.lastUpdated?.let { postLastUpdated ->
                if (time < postLastUpdated) {
                    time = postLastUpdated
                }
            }
        }
        setLastSyncMs(time)
    }

    fun addPost(post: Post, image: Bitmap?, completion: Completion) {
        if (image != null) {
            val imagePath = UserRepository.postImagePath(post.userId, post.id)
            firebaseStorage.uploadImage(image, imagePath) { imageUri ->
                val postWithImage = post.copy(imageUrl = imageUri)
                firebaseModel.addPost(postWithImage) {
                    executor.execute {
                        database.postDao.insertPosts(postWithImage)
                    }
                    completion()
                }
            }
        } else {
            firebaseModel.addPost(post) {
                executor.execute {
                    database.postDao.insertPosts(post)
                }
                completion()
            }
        }
    }

    fun deletePost(post: Post, completion: Completion) {
        firebaseModel.deletePost(post) {
            executor.execute {
                database.postDao.deletePost(post)
            }
            completion()
        }
    }
}
