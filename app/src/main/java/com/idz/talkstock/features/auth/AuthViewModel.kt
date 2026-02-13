package com.idz.talkstock.features.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.idz.talkstock.data.repository.UserRepository

class AuthViewModel : ViewModel() {

    private val _isLoggedIn = MutableLiveData<Boolean>()
    val isLoggedIn: LiveData<Boolean> = _isLoggedIn

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun checkAutoLogin() {
        _isLoggedIn.value = UserRepository.shared.isLoggedIn()
    }

    fun signIn(email: String, password: String) {
        _isLoading.value = true
        UserRepository.shared.signIn(email, password) { success ->
            _isLoading.postValue(false)
            if (success) {
                _isLoggedIn.postValue(true)
            } else {
                _errorMessage.postValue("Login failed. Please check your credentials.")
            }
        }
    }

    fun signOut() {
        UserRepository.shared.signOut()
        _isLoggedIn.value = false
    }
}
