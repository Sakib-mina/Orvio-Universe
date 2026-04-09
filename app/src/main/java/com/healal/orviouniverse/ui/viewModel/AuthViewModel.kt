package com.healal.orviouniverse.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.healal.orviouniverse.core.Resource
import com.healal.orviouniverse.data.model.UserRegister
import com.healal.orviouniverse.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<Resource<FirebaseUser>>(Resource.Idle)
    val authState: StateFlow<Resource<FirebaseUser>> = _authState.asStateFlow()

    private val _userCoins = MutableStateFlow<Int>(0)
    val userCoins: StateFlow<Int> = _userCoins.asStateFlow()

    init {
        observeUserCoins()
    }

    private fun observeUserCoins() {
        val userId = repository.getCurrentUser()?.uid
        if (userId != null) {
            viewModelScope.launch {
                repository.getUserCoinsFlow(userId).collect { coins ->
                    _userCoins.value = coins
                }
            }
        }
    }

    fun updateCoins(amount: Int) {
        val userId = repository.getCurrentUser()?.uid
        if (userId != null) {
            viewModelScope.launch {
                repository.addCoinsToUser(userId, amount)
            }
        }
    }

    fun registerUser(userReq: UserRegister) {
        viewModelScope.launch {
            _authState.value = Resource.Loading()
            _authState.value = repository.registerUser(userReq)

            observeUserCoins()
        }
    }

    fun loginUser(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = Resource.Loading()
            _authState.value = repository.loginUser(email, password)
            observeUserCoins()
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _authState.value = Resource.Loading()
            _authState.value = repository.signInWithGoogle(idToken)
            observeUserCoins()
        }
    }

    fun loginAsGuest() {
        viewModelScope.launch {
            _authState.value = Resource.Loading()
            _authState.value = repository.loginAsGuest()
            observeUserCoins()
        }
    }

    fun getCurrentUser(): FirebaseUser? = repository.getCurrentUser()

    fun logout() {
        repository.logout()
        _authState.value = Resource.Idle
        _userCoins.value = 0
    }

    fun checkAutoLogin(): Boolean {
        return repository.getCurrentUser() != null
    }

    fun resetState() {
        _authState.value = Resource.Idle
    }
}