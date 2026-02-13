package com.idz.talkstock.features.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.idz.talkstock.data.repository.UserRepository
import com.idz.talkstock.model.User

class ProfileViewModel : ViewModel() {

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    fun loadCurrentUser() {
        val userId = UserRepository.shared.getCurrentUserId() ?: return
        UserRepository.shared.getUserById(userId) { user ->
            _user.postValue(user)
        }
    }
}
