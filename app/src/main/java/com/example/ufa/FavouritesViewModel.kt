package com.example.ufa

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ufa.data.UfaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavouritesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UfaRepository.getInstance(application)

    val rooms: StateFlow<List<RoomListing>> = repository.favouriteListings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // DELETE (from favourites)
    fun remove(room: RoomListing) {
        viewModelScope.launch { repository.setFavourite(room.id, false) }
    }
}