package com.idz.talkstock.data.repository

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import com.idz.talkstock.base.Completion
import com.idz.talkstock.dao.AppLocalDB
import com.idz.talkstock.dao.AppLocalDbRepository
import com.google.firebase.firestore.ListenerRegistration
import com.idz.talkstock.data.models.FirebaseModel
import com.idz.talkstock.data.models.FirebaseStorageModel
import com.idz.talkstock.data.networking.NetworkClient
import com.idz.talkstock.model.AppMetadataEntity
import com.idz.talkstock.model.Post
import com.idz.talkstock.model.StockQuoteEntity
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlin.coroutines.resume

class PostsRepository private constructor() {

    private val firebaseModel = FirebaseModel()
    private val firebaseStorage = FirebaseStorageModel()
    private val stockApiService = NetworkClient.finnhubClient

    private val database: AppLocalDbRepository = AppLocalDB.db
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var postsListener: ListenerRegistration? = null

    private val activeFetches = java.util.concurrent.ConcurrentHashMap<String, kotlinx.coroutines.Deferred<StockQuoteEntity?>>()

    companion object {
        const val KEY_POSTS_LAST_SYNC_MS = "posts_last_sync_ms"
        const val STOCK_QUOTE_STALE_MS = 300000L // 5 minutes

        val shared = PostsRepository()
    }

    // Single source of truth for posts
    fun getAllPosts(limit: Int): Flow<List<Post>> = database.postDao.getAllPostsFlow(limit)

    fun getPostsByUserId(userId: String): LiveData<MutableList<Post>> =
        database.postDao.getPostsByUserId(userId)

    fun getPostsByOwners(ownerIds: List<String>, limit: Int): Flow<List<Post>> =
        database.postDao.getPostsByOwners(ownerIds, limit)

    private suspend fun getLastSyncMs(): Long {
        return database.appMetadataDao.getLong(KEY_POSTS_LAST_SYNC_MS) ?: 0L
    }

    private fun setLastSyncMs(value: Long) {
        scope.launch {
            database.appMetadataDao.upsert(AppMetadataEntity(KEY_POSTS_LAST_SYNC_MS, value))
        }
    }

    suspend fun refreshPostsFromRemote() = withContext(Dispatchers.IO) {
        startPostsSync()
    }

    suspend fun startPostsSync() = withContext(Dispatchers.IO) {
        if (postsListener != null) return@withContext // Already listening

        val lastSync = getLastSyncMs()
        
        // Firestore addSnapshotListener must be called from Main thread if we want it to report 
        // back on Main by default, but since we launch a scope inside the listener anyway,
        // it doesn't matter too much. 
        withContext(Dispatchers.Main) {
            if (postsListener != null) return@withContext
            postsListener = firebaseModel.listenToPosts(lastSync) { toUpsert, toDelete ->
                scope.launch {
                    if (toUpsert.isNotEmpty() || toDelete.isNotEmpty()) {
                        var latestUpdate = lastSync
                        
                        // Room Transaction Logic
                        database.postDao.syncPosts(toUpsert, toDelete)

                        if (toUpsert.isNotEmpty()) {
                            val maxUpdated = toUpsert.mapNotNull { it.lastUpdated }.maxOrNull()
                            if (maxUpdated != null && maxUpdated > latestUpdate) {
                                latestUpdate = maxUpdated
                            }
                        }
                        
                        if (latestUpdate > lastSync) {
                            setLastSyncMs(latestUpdate)
                        }
                    }
                }
            }
        }
    }

    fun clearListeners() {
        postsListener?.remove()
        postsListener = null
    }

    // Logic: Check Room -> If stale/missing -> Fetch from API (with de-duplication) -> Update Room
    suspend fun getStockData(symbol: String): StockQuoteEntity? = withContext(Dispatchers.IO) {
        val cached = database.stockQuoteDao.getStockQuoteSync(symbol)
        val now = System.currentTimeMillis()

        if (cached != null && (now - cached.updatedAt < STOCK_QUOTE_STALE_MS)) {
            return@withContext cached
        }

        // De-duplication: If there's already an active fetch for this symbol, wait for it
        val deferred = activeFetches.getOrPut(symbol) {
            async {
                try {
                    val quote = stockApiService.finnhubQuote(symbol)
                    if (quote.c != null) {
                        val entity = StockQuoteEntity(
                            symbol = symbol,
                            price = quote.c,
                            change = quote.d ?: 0.0,
                            changePercent = quote.dp ?: 0.0,
                            updatedAt = System.currentTimeMillis()
                        )
                        database.stockQuoteDao.insertStockQuote(entity)
                        return@async entity
                    }
                } catch (e: Exception) {
                    // Graceful fallback: catch 429, network errors, etc.
                } finally {
                    activeFetches.remove(symbol)
                }
                null
            }
        }

        val newResult = deferred.await()
        return@withContext newResult ?: cached // Return new one or last known good
    }

    fun getStockQuoteFlow(symbol: String): Flow<StockQuoteEntity?> {
        return database.stockQuoteDao.getStockQuote(symbol)
    }

    fun getAllQuotesFlow(): Flow<List<StockQuoteEntity>> {
        return database.stockQuoteDao.getAllStockQuotesFlow()
    }

    /**
     * Adds a post using Optimistic Offline-First Strategy:
     * 1. Save to Room immediately.
     * 2. Complete the API callback so UI navigates away.
     * 3. Sync to Firebase in the background.
     * Runs on the repository's persistent scope so it survives ViewModel cancellation.
     */
    fun addPost(post: Post, image: Bitmap?, completion: Completion) {
        scope.launch {
            try {
                // Prepare final post (upload image if needed) — per-user storage path (feature branch)
                val finalPost = if (image != null) {
                    val imagePath = UserRepository.postImagePath(post.ownerId, post.id)
                    val imageUri = suspendCancellableCoroutine { cont ->
                        firebaseStorage.uploadImage(image, imagePath) { uri ->
                            cont.resume(uri)
                        }
                    }
                    if (imageUri != null) post.copy(imageUrl = imageUri) else post
                } else {
                    post
                }

                // 1) Room FIRST — Optimistic Update
                database.postDao.insertPosts(finalPost)

                // Complete the UI callback IMMEDIATELY so the Fragment closes
                withContext(Dispatchers.Main) {
                    completion()
                }

                // 2) Firebase SECOND — Background Sync
                val firebaseOk = kotlin.coroutines.suspendCoroutine<Boolean> { cont ->
                    firebaseModel.addPost(finalPost,
                        onSuccess = {
                            cont.resumeWith(Result.success(true))
                        },
                        onFailure = { e ->
                            cont.resumeWith(Result.success(false))
                        }
                    )
                }



            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    completion()
                }
            }
        }
    }

    fun deletePost(post: Post, completion: Completion) {
        scope.launch {
            try {
                // 1) Optimistic UI Update
                database.postDao.deletePost(post)

                withContext(Dispatchers.Main) {
                    completion()
                }

                // 2) Background Firebase Sync
                val ok = kotlin.coroutines.suspendCoroutine<Boolean> { cont ->
                    firebaseModel.deletePost(post,
                        onSuccess = {
                            cont.resumeWith(Result.success(true))
                        },
                        onFailure = {
                            cont.resumeWith(Result.success(false))
                        }
                    )
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    completion()
                }
            }
        }
    }
    fun toggleLike(post: Post, currentUserId: String) {
        val isLiked = !post.likedBy.contains(currentUserId)
        val newLikedBy = if (isLiked) {
            post.likedBy + currentUserId
        } else {
            post.likedBy - currentUserId
        }
        val updatedPost = post.copy(likedBy = newLikedBy)

        scope.launch {
            try {
                // 1) Optimistic Local Update
                database.postDao.updatePost(updatedPost)

                // 2) Background Firebase Sync
                val ok = kotlin.coroutines.suspendCoroutine<Boolean> { cont ->
                    firebaseModel.toggleLike(post.id, currentUserId, isLiked,
                        onSuccess = { cont.resumeWith(Result.success(true)) },
                        onFailure = { cont.resumeWith(Result.success(false)) }
                    )
                }

                // Rollback if network failed
                if (!ok) {
                    database.postDao.updatePost(post)
                }
            } catch (e: Exception) {
                database.postDao.updatePost(post)
            }
        }
    }

    fun addComment(postId: String, currentUserId: String, content: String) {
        scope.launch {
            try {
                // 1. Build comment
                val user = database.userDao.getUserById(currentUserId)
                val userName = user?.displayName ?: "Anonymous"
                val avatar = user?.avatarUrl
                val comment = com.idz.talkstock.model.Comment(
                    id = java.util.UUID.randomUUID().toString(),
                    ownerId = currentUserId,
                    userName = userName,
                    userProfileImage = avatar,
                    content = content,
                    timestamp = System.currentTimeMillis()
                )

                // 2. Fetch locally and apply optimistic update
                val post = database.postDao.getPostById(postId) ?: return@launch
                val updatedPost = post.copy(comments = post.comments + comment)
                database.postDao.updatePost(updatedPost)

                // 3. Background Sync
                val ok = kotlin.coroutines.suspendCoroutine<Boolean> { cont ->
                    firebaseModel.addComment(postId, comment,
                        onSuccess = { cont.resumeWith(Result.success(true)) },
                        onFailure = { cont.resumeWith(Result.success(false)) }
                    )
                }

                // 4. Rollback
                if (!ok) {
                    database.postDao.updatePost(post)
                }
            } catch (e: Exception) {
                // Ignore rollback fallback in catch context if post fetch failed
            }
        }
    }
}
