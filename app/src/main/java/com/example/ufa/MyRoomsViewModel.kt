package com.example.ufa

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ufa.data.Session
import com.example.ufa.data.UfaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MyRoomsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UfaRepository.getInstance(application)
    private val userId = Session(application).userId ?: -1

    val rooms: StateFlow<List<RoomListing>> = repository.myListings(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggleRented(room: RoomListing) {
        viewModelScope.launch { repository.setRented(room.id, !room.isRented) }
    }

    fun delete(room: RoomListing) {
        viewModelScope.launch { repository.deleteListing(room.id) }
    }
}