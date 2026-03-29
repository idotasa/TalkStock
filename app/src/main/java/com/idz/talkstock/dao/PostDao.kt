package com.idz.talkstock.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.idz.talkstock.model.Post
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {

    @Query("SELECT * FROM posts ORDER BY timestamp DESC")
    fun getAllPostsFlow(): Flow<List<Post>>

    @Query("SELECT * FROM posts ORDER BY timestamp DESC LIMIT :limit")
    fun getAllPostsFlow(limit: Int): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE id = :id")
    suspend fun getPostById(id: String): Post?

    @Query("SELECT * FROM posts WHERE ownerId = :userId ORDER BY timestamp DESC")
    fun getPostsByUserId(userId: String): LiveData<MutableList<Post>>

    @Query("SELECT * FROM posts WHERE ownerId IN (:ownerIds) ORDER BY timestamp DESC")
    fun getPostsByOwners(ownerIds: List<String>): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE ownerId IN (:ownerIds) ORDER BY timestamp DESC LIMIT :limit")
    fun getPostsByOwners(ownerIds: List<String>, limit: Int): Flow<List<Post>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(vararg posts: Post)

    @Update
    suspend fun updatePost(post: Post)

    @Delete
    suspend fun deletePost(post: Post)

    @Query("DELETE FROM posts WHERE id IN (:ids)")
    suspend fun deletePostsByIds(ids: List<String>)

    @Transaction
    suspend fun syncPosts(toUpsert: List<Post>, toDelete: List<String>) {
        if (toUpsert.isNotEmpty()) insertPosts(*toUpsert.toTypedArray())
        if (toDelete.isNotEmpty()) deletePostsByIds(toDelete)
    }
    
    @Query("DELETE FROM posts")
    suspend fun deleteAll()
}
