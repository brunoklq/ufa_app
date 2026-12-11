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
        error = when {
            email.isBlank() || password.isBlank() -> "Enter your email and password"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Enter a valid email"
            else -> null
        }
        if (error != null) return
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
        val digits = phone.filter { it.isDigit() }
        error = when {
            name.trim().length < 2 -> "Enter your full name"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Enter a valid email"
            digits.length !in 8..15 -> "Enter a valid WhatsApp number with country code"
            password.length < 8 -> "Password must have at least 8 characters"
            password.none { it.isDigit() } || password.none { it.isLetter() } ->
                "Password must contain letters and numbers"
            !accepted -> "Please accept the terms"
            else -> null
        }
        if (error != null) return

        isLoading = true
        viewModelScope.launch {
            val user = repository.register(
                name = name.trim(),
                email = email.trim().lowercase(),
                phone = digits,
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