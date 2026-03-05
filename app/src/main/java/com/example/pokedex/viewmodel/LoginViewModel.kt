package com.example.pokedex.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class LoginViewModel : ViewModel() {

    private val _userId = MutableStateFlow("")
    val userId = _userId.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    fun login(input: String) {
        if (input.isNotBlank()) {
            _userId.value = input.trim()
            _isLoggedIn.value = true
        }
    }

    fun logout() {
        _userId.value = ""
        _isLoggedIn.value = false
    }
}
