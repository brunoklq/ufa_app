package com.example.ufa

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ufa.data.Session
import com.example.ufa.data.UfaRepository
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UfaRepository.getInstance(application)
    private val session = Session(application)

    var error by mutableStateOf<String?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var loggedIn by mutableStateOf(false)
        private set

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            error = "Enter your email and password"
            return
        }
        error = null
        isLoading = true
        viewModelScope.launch {
            val user = repository.login(email.trim().lowercase(), password)
            isLoading = false
            if (user == null) {
                error = "Wrong email or password"
            } else {
                session.userId = user.id
                loggedIn = true
            }
        }
    }

    fun register(name: String, email: String, phone: String, password: String, isLandlord: Boolean, accepted: Boolean) {
        error = when {
            name.isBlank() -> "Enter your name"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Enter a valid email"
            password.length < 6 -> "Password must have at least 6 characters"
            !accepted -> "Please accept the terms"
            else -> null
        }
        if (error != null) return

        isLoading = true
        viewModelScope.launch {
            val user = repository.register(
                name = name.trim(),
                email = email.trim().lowercase(),
                phone = phone.filter { it.isDigit() },
                password = password,
                isLandlord = isLandlord
            )
            isLoading = false
            if (user == null) {
                error = "An account with this email already exists"
            } else {
                session.userId = user.id
                loggedIn = true
            }
        }
    }
}