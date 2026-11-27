package com.example.ufa

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.ufa.data.UfaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RoomDetailsViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = UfaRepository.getInstance(application)

    // Android gives the ViewModel the Intent's extras automatically through SavedStateHandle
    private val roomId: Int = savedStateHandle[RoomDetailsActivity.EXTRA_ROOM_ID] ?: -1

    val room: StateFlow<RoomListing?> = repository.listing(roomId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun toggleFavourite() {
        val current = room.value ?: return
        viewModelScope.launch { repository.setFavourite(current.id, !current.favourite) }
    }
}