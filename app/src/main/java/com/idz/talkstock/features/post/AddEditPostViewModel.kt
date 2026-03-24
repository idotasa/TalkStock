package com.idz.talkstock.features.post

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.idz.talkstock.data.repository.PostsRepository
import com.idz.talkstock.data.repository.UserRepository
import com.idz.talkstock.model.Post
import com.idz.talkstock.model.User
import java.util.UUID

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AddEditPostViewModel : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _postSaved = MutableLiveData<Boolean>()
    val postSaved: LiveData<Boolean> = _postSaved

    private val _userProfile = MutableLiveData<User?>()
    val userProfile: LiveData<User?> = _userProfile

    init {
        val userId = UserRepository.shared.getCurrentUserId()
        if (userId != null) {
            UserRepository.shared.getUserById(userId) { user ->
                _userProfile.postValue(user)
            }
        }
    }

    fun savePost(text: String, stockTicker: String?, image: Bitmap?) {
        _isLoading.value = true
        val userId = UserRepository.shared.getCurrentUserId() ?: return

        viewModelScope.launch {
            val user = suspendCancellableCoroutine { cont ->
                UserRepository.shared.getUserById(userId) { user -> cont.resume(user) }
            }

            val priceAtCreation = if (stockTicker != null) {
                PostsRepository.shared.getStockData(stockTicker)?.price
            } else null

            val post = Post(
                id = UUID.randomUUID().toString(),
                ownerId = userId,
                userName = user?.displayName ?: "Unknown",
                userProfileImage = user?.avatarUrl,
                content = text,
                imageUrl = null,
                stockSymbol = stockTicker,
                timestamp = System.currentTimeMillis(),
                priceAtCreation = priceAtCreation
            )

            PostsRepository.shared.addPost(post, image) {
                _isLoading.postValue(false)
                _postSaved.postValue(true)
            }
        }
    }

    fun updatePost(postId: String, text: String, stockTicker: String?, image: Bitmap?) {
        _isLoading.value = true
        val userId = UserRepository.shared.getCurrentUserId() ?: return

        viewModelScope.launch {
            val user = suspendCancellableCoroutine { cont ->
                UserRepository.shared.getUserById(userId) { user -> cont.resume(user) }
            }

            val existingPost = com.idz.talkstock.dao.AppLocalDB.db.postDao.getPostById(postId)
            val post = Post(
                id = postId,
                ownerId = userId,
                userName = user?.displayName ?: "Unknown",
                userProfileImage = user?.avatarUrl,
                content = text,
                imageUrl = existingPost?.imageUrl,
                stockSymbol = stockTicker,
                timestamp = existingPost?.timestamp ?: System.currentTimeMillis(),
                likedBy = existingPost?.likedBy ?: emptyList(),
                comments = existingPost?.comments ?: emptyList(),
                priceAtCreation = existingPost?.priceAtCreation
            )

            PostsRepository.shared.addPost(post, image) {
                _isLoading.postValue(false)
                _postSaved.postValue(true)
            }
        }
    }
}
