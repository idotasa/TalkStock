package com.idz.talkstock.data.repository

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import com.idz.talkstock.base.Completion
import com.idz.talkstock.dao.AppLocalDB
import com.idz.talkstock.dao.AppLocalDbRepository
import com.idz.talkstock.data.models.FirebaseModel
import com.idz.talkstock.data.models.FirebaseStorageModel
import com.idz.talkstock.model.Post
import java.util.concurrent.Executors

class PostsRepository private constructor() {

    private val firebaseModel = FirebaseModel()
    private val firebaseStorage = FirebaseStorageModel()

    private val executor = Executors.newSingleThreadExecutor()
    private val database: AppLocalDbRepository = AppLocalDB.db

    companion object {
        val shared = PostsRepository()
    }

    fun getAllPosts(): LiveData<MutableList<Post>> {
        return database.postDao.getAllPosts()
    }

    fun refreshPosts() {
        val lastUpdated = Post.lastUpdated

        firebaseModel.getAllPosts(lastUpdated) { posts ->
            executor.execute {
                var time = lastUpdated
                for (post in posts) {
                    database.postDao.insertPosts(post)
                    post.lastUpdated?.let { postLastUpdated ->
                        if (time < postLastUpdated) {
                            time = postLastUpdated
                        }
                    }
                    Post.lastUpdated = time
                }
            }
        }
    }

    fun addPost(post: Post, image: Bitmap?, completion: Completion) {
        if (image != null) {
            firebaseStorage.uploadImage(image, "posts/${post.id}.jpg") { imageUri ->
                val postWithImage = post.copy(imageUrl = imageUri)
                firebaseModel.addPost(postWithImage, completion)
            }
        } else {
            firebaseModel.addPost(post, completion)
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
