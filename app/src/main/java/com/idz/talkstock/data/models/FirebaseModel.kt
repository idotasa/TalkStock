package com.idz.talkstock.data.models

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.firestore
import com.idz.talkstock.base.Completion
import com.idz.talkstock.base.PostCompletion
import com.idz.talkstock.base.PostsCompletion
import com.idz.talkstock.model.Post

class FirebaseModel {

    private val db = Firebase.firestore

    private companion object COLLECTIONS {
        const val POSTS = "posts"
    }

    fun getAllPosts(since: Long, completion: PostsCompletion) {
        db.collection(POSTS)
            .whereGreaterThanOrEqualTo(Post.LAST_UPDATED_KEY, Timestamp(since / 1000, 0))
            .get()
            .addOnCompleteListener { result ->
                when (result.isSuccessful) {
                    true -> completion(
                        result.result.mapNotNull { doc ->
                            val data = doc.data ?: return@mapNotNull null
                            Post.fromJsonOrNull(data, doc.id)
                        }
                    )
                    false -> completion(emptyList())
                }
            }
    }

    fun addPost(post: Post, completion: Completion) {
        db.collection(POSTS)
            .document(post.id)
            .set(post.toJson)
            .addOnSuccessListener { completion() }
            .addOnFailureListener { completion() }
    }

    fun deletePost(post: Post, completion: Completion) {
        db.collection(POSTS)
            .document(post.id)
            .delete()
            .addOnSuccessListener { completion() }
            .addOnFailureListener { completion() }
    }

    fun getPostById(id: String, completion: PostCompletion) {
        db.collection(POSTS)
            .document(id)
            .get()
            .addOnSuccessListener { document ->
                document.data?.let { completion(Post.fromJson(it, document.id)) }
            }
    }
}
