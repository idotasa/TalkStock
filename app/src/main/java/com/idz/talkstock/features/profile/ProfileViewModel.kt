package com.idz.talkstock.features.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.idz.talkstock.data.repository.UserRepository
import com.idz.talkstock.model.User

class ProfileViewModel : ViewModel() {

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _me = MutableLiveData<User?>()
    val me: LiveData<User?> = _me

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadMyProfile() {
        val uid = UserRepository.shared.getCurrentUserId()
        if (uid == null) {
            _me.value = null
            _error.value = "Not logged in"
            return
        }

        _isLoading.value = true
        UserRepository.shared.getUserById(uid) { user ->
            _me.postValue(user)
            _isLoading.postValue(false)
            if (user == null) _error.postValue("Failed to load profile")
        }
    }

    fun signOut() {
        UserRepository.shared.signOut()
    }
}