package com.example.ufa

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ufa.data.DEFAULT_LAT
import com.example.ufa.data.DEFAULT_LNG
import com.example.ufa.data.ListingEntity
import com.example.ufa.data.LocationTracker
import com.example.ufa.data.PhotoEntity
import com.example.ufa.data.UfaRepository
import kotlinx.coroutines.launch
import  com.example.ufa.data.Session
import java.io.File

val ROOM_TYPES = listOf("Bedroom", "Kitchen", "Bathroom", "Living room")

// A photo taken but not saved yet
data class PhotoDraft(val filePath: String, val roomType: String = "Bedroom")

class PostRoomViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UfaRepository.getInstance(application)

    private val session = Session(application)

    init {
        viewModelScope.launch {
            val user = session.userId?.let { repository.user(it) } ?: return@launch
            if (hostName.isBlank()) hostName = user.name
            if(hostPhone.isBlank()) hostPhone = user.phone
            if(hostEmail.isBlank()) hostEmail = user.email
        }
    }

    // ---- Form state (survives rotation because it lives in the ViewModel) ----
    val photos = mutableStateListOf<PhotoDraft>()
    var title by mutableStateOf("")
    var price by mutableStateOf("")
    var availableFrom by mutableStateOf("")
    var description by mutableStateOf("")
    var hostName by mutableStateOf("")
    var hostPhone by mutableStateOf("")
    var hostEmail by mutableStateOf("")

    var error by mutableStateOf<String?>(null)
        private set
    var isSaving by mutableStateOf(false)
        private set
    var published by mutableStateOf(false)
        private set

    fun addPhoto(path: String) {
        photos.add(PhotoDraft(path))
    }

    fun setPhotoType(index: Int, type: String) {
        photos[index] = photos[index].copy(roomType = type)
    }

    fun removePhoto(index: Int) {
        File(photos[index].filePath).delete()
        photos.removeAt(index)
    }

    fun publish() {
        val priceValue = price.toIntOrNull()
        error = when {
            photos.isEmpty() -> "Add at least one photo"
            title.isBlank() -> "Add a title"
            priceValue == null || priceValue <= 0 -> "Enter a valid price per week"
            hostName.isBlank() -> "Add your name"
            hostPhone.isBlank() -> "Add your WhatsApp number"
            else -> null
        }
        if (error != null || priceValue == null) return

        isSaving = true
        viewModelScope.launch {
            val here = LocationTracker.location.value
            val listing = ListingEntity(
                title = title.trim(),
                price = priceValue,
                description = description.trim(),
                roomType = photos.first().roomType,     // first photo = main type
                availableFrom = availableFrom.ifBlank { "Now" },
                latitude = here?.latitude?: DEFAULT_LAT,                 // real GPS in Step 9
                longitude = here?.longitude?: DEFAULT_LNG,
                hostName = hostName.trim(),
                hostPhone = hostPhone.filter { it.isDigit() },  // "+353 87…" → "35387…"
                hostEmail = hostEmail.trim(),
                ownerId = session.userId
            )
            val photoRows = photos.map { PhotoEntity(listingId = 0, filePath = it.filePath, roomType = it.roomType) }
            repository.postListing(listing, photoRows)
            isSaving = false
            published = true
        }
    }

    // User left without publishing → delete the photo files so they don't waste space
    override fun onCleared() {
        if (!published) photos.forEach { File(it.filePath).delete() }
    }
}