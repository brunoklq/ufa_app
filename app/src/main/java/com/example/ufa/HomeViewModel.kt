package com.example.ufa

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ufa.data.UfaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UfaRepository.getInstance(application)

    // The room list the Home screen shows. Updates by itself when the database changes.
    val rooms: StateFlow<List<RoomListing>> = repository.availableListings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        // Moved here from MainActivity
        viewModelScope.launch { repository.seedIfEmpty() }
    }

    fun toggleFavourite(room: RoomListing) {
        viewModelScope.launch { repository.setFavourite(room.id, !room.favourite) }
    }
}