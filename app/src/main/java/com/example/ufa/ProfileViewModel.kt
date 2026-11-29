package com.example.ufa

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ufa.data.Session
import com.example.ufa.data.UfaRepository
import com.example.ufa.data.UserEntity
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UfaRepository.getInstance(application)

    var user by mutableStateOf<UserEntity?>(null)
        private set

    init {
        viewModelScope.launch {
            user = Session(application).userId?.let { repository.user(it) }
        }
    }
}