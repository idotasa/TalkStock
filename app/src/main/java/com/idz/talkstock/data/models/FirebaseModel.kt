package com.idz.talkstock.data.models

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.firestore
import com.idz.talkstock.base.Completion
import com.idz.talkstock.base.PostCompletion
import com.idz.talkstock.base.PostsCompletion
import com.idz.talkstock.model.Post

class FirebaseModel {

    private val db = Firebase.firestore

    private companion object COLLECTIONS {
        const val TAG = "FirebaseModel"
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

    fun addPost(post: Post, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(POSTS)
            .document(post.id)
            .set(post.toJson)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }



    fun deletePost(post: Post, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(POSTS)
            .document(post.id)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e) }
    }



    fun toggleLike(postId: String, currentUserId: String, isLiked: Boolean, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val operation = if (isLiked) {
            com.google.firebase.firestore.FieldValue.arrayUnion(currentUserId)
        } else {
            com.google.firebase.firestore.FieldValue.arrayRemove(currentUserId)
        }
        db.collection(POSTS).document(postId)
            .update(Post.LIKED_BY_KEY, operation)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun addComment(postId: String, comment: com.idz.talkstock.model.Comment, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(POSTS).document(postId)
            .update(Post.COMMENTS_KEY, com.google.firebase.firestore.FieldValue.arrayUnion(comment.toJson))
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun listenAllPosts(
        onSnapshot: (QuerySnapshot) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return db.collection(POSTS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }
                snapshot?.let(onSnapshot)
            }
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
