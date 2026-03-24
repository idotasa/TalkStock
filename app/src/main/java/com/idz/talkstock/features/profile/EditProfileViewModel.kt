package com.idz.talkstock.features.profile

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.idz.talkstock.data.repository.UserRepository
import com.idz.talkstock.model.User

class EditProfileViewModel : ViewModel() {

    private val _me = MutableLiveData<User?>()
    val me: LiveData<User?> = _me

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _saved = MutableLiveData(false)
    val saved: LiveData<Boolean> = _saved

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadMe() {
        val uid = UserRepository.shared.getCurrentUserId()
        if (uid == null) {
            _error.value = "Not logged in"
            return
        }

        _isLoading.value = true
        UserRepository.shared.getUserById(uid) { user ->
            _me.postValue(user)
            _isLoading.postValue(false)
        }
    }

    fun save(displayName: String, avatarBitmap: Bitmap?) {
        if (displayName.isBlank()) {
            _error.value = "Display name cannot be empty"
            return
        }

        _isLoading.value = true
        UserRepository.shared.updateProfile(displayName.trim(), avatarBitmap) { ok ->
            _isLoading.postValue(false)
            if (ok) {
                loadMe()
                _saved.postValue(true)
            } else {
                _error.postValue("Failed to save profile")
            }
        }
    }
}