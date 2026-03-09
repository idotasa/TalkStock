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

        UserRepository.shared.getUserById(userId) { user ->
            val post = Post(
                id = UUID.randomUUID().toString(),
                userId = userId,
                userName = user?.displayName ?: "Unknown",
                userAvatarUrl = user?.avatarUrl,
                text = text,
                imageUrl = null,
                stockTicker = stockTicker,
                lastUpdated = null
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

        UserRepository.shared.getUserById(userId) { user ->
            val post = Post(
                id = postId,
                userId = userId,
                userName = user?.displayName ?: "Unknown",
                userAvatarUrl = user?.avatarUrl,
                text = text,
                imageUrl = null,
                stockTicker = stockTicker,
                lastUpdated = null
            )

            PostsRepository.shared.addPost(post, image) {
                _isLoading.postValue(false)
                _postSaved.postValue(true)
            }
        }
    }
}
