package com.idz.talkstock.dao

import androidx.lifecycle.LiveData
import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.idz.talkstock.model.Post

@Dao
interface PostDao {

    @Query("SELECT * FROM Post ORDER BY lastUpdated DESC")
    fun pagingSource(): PagingSource<Int, Post>

    @Query("SELECT * FROM Post WHERE id = :id")
    fun getPostById(id: String): Post

    @Query("SELECT * FROM Post WHERE userId = :userId ORDER BY lastUpdated DESC")
    fun getPostsByUserId(userId: String): LiveData<MutableList<Post>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertPosts(vararg posts: Post)

    @Delete
    fun deletePost(post: Post)
}
