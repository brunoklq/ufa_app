package com.example.ufa

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.ufa.data.AddressLookup
import com.example.ufa.data.DEFAULT_LAT
import com.example.ufa.data.DEFAULT_LNG
import com.example.ufa.data.ListingEntity
import com.example.ufa.data.LocationTracker
import com.example.ufa.data.PhotoEntity
import com.example.ufa.data.PhotoStorage
import com.example.ufa.data.RoomClassifier
import com.example.ufa.data.Session
import com.example.ufa.data.UfaRepository
import kotlinx.coroutines.launch
import java.io.File

val ROOM_TYPES = listOf("Bedroom", "Kitchen", "Bathroom", "Living room")

// A photo in the form (new, or already saved when editing)
data class PhotoDraft(
    val filePath: String,
    val roomType: String = "Bedroom",
    val isClassifying: Boolean = false,   // ML Kit is still analysing this photo
    val autoDetected: Boolean = false     // true = type chosen by ML Kit, false = chosen by the user
)

class PostRoomViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = UfaRepository.getInstance(application)
    private val session = Session(application)

    // If the Intent carries a listing ID, we are EDITING that room
    private val editingId: Int? = savedStateHandle[PostRoomActivity.EXTRA_LISTING_ID]
    val isEditing: Boolean = editingId != null

    private var original: ListingEntity? = null
    private val originalPaths = mutableSetOf<String>()   // photos already saved in the database

    // ---- Form state ----
    val photos = mutableStateListOf<PhotoDraft>()
    var title by mutableStateOf("")
    var price by mutableStateOf("")
    var availableFrom by mutableStateOf("")
    var description by mutableStateOf("")
    var hostName by mutableStateOf("")
    var hostPhone by mutableStateOf("")
    var hostEmail by mutableStateOf("")
    var address by mutableStateOf("")   // optional: empty = use GPS (or keep the old location when editing)

    var error by mutableStateOf<String?>(null)
        private set
    var isSaving by mutableStateOf(false)
        private set
    var published by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            if (editingId != null) loadForEdit(editingId) else prefillFromUser()
        }
    }

    private suspend fun prefillFromUser() {
        val user = session.userId?.let { repository.user(it) } ?: return
        if (hostName.isBlank()) hostName = user.name
        if (hostPhone.isBlank()) hostPhone = user.phone
        if (hostEmail.isBlank()) hostEmail = user.email
    }

    private suspend fun loadForEdit(id: Int) {
        val listing = repository.listingEntity(id) ?: return
        original = listing
        title = listing.title
        price = listing.price.toString()
        availableFrom = listing.availableFrom
        description = listing.description
        hostName = listing.hostName
        hostPhone = listing.hostPhone
        hostEmail = listing.hostEmail
        repository.photosFor(id).forEach {
            photos.add(PhotoDraft(it.filePath, it.roomType))
            originalPaths.add(it.filePath)
        }
    }

    // New photo from the camera → show it straight away, shrink it, then classify it with ML Kit
    fun addPhoto(path: String) {
        photos.add(PhotoDraft(path, isClassifying = true))
        viewModelScope.launch {
            PhotoStorage.compress(path)   // ~4 MB camera photo → ~300 KB (runs off the main thread)
            val detected = RoomClassifier.classify(getApplication(), path)
            // Find the photo by path (the user may have removed other photos meanwhile)
            val index = photos.indexOfFirst { it.filePath == path }
            if (index == -1) return@launch   // photo was removed while ML Kit was working
            photos[index] = photos[index].copy(
                roomType = detected ?: photos[index].roomType,
                isClassifying = false,
                autoDetected = detected != null
            )
        }
    }

    // The user changed the type by hand → this overrides ML Kit
    fun setPhotoType(index: Int, type: String) {
        photos[index] = photos[index].copy(roomType = type, autoDetected = false)
    }

    fun removePhoto(index: Int) {
        val photo = photos.removeAt(index)
        // New photo → delete the file now. Saved photo → wait until the user saves (they may cancel)
        if (photo.filePath !in originalPaths) File(photo.filePath).delete()
    }

    fun publish() {
        val priceValue = price.toIntOrNull()
        error = when {
            photos.isEmpty() -> "Add at least one photo"
            photos.any { it.isClassifying } -> "Wait a moment, photos are still being analysed"
            title.trim().length < 5 -> "Add a title (at least 5 characters)"
            priceValue == null || priceValue <= 0 -> "Enter a valid price per week"
            (priceValue ?: 0) > 5000 -> "That price looks too high. Check the weekly price"
            hostName.isBlank() -> "Add your name"
            hostPhone.filter { it.isDigit() }.length !in 8..15 -> "Enter a valid WhatsApp number with country code"
            hostEmail.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(hostEmail.trim()).matches() ->
                "Enter a valid email, or leave it empty"
            else -> null
        }
        if (error != null || priceValue == null) return

        isSaving = true
        viewModelScope.launch {
            // If the user typed an address, turn it into coordinates first
            val typed = address.trim()
            val typedLocation = if (typed.isNotEmpty()) AddressLookup.find(getApplication(), typed) else null
            if (typed.isNotEmpty() && typedLocation == null) {
                error = "We couldn't find that address. Check it, or leave it empty to use your current location."
                isSaving = false
                return@launch
            }

            val photoRows = photos.map { PhotoEntity(listingId = 0, filePath = it.filePath, roomType = it.roomType) }
            val base = original

            if (base != null) {
                // ---- UPDATE: keep id, owner and date; change the details ----
                val updated = base.copy(
                    title = title.trim(),
                    price = priceValue,
                    description = description.trim(),
                    roomType = photos.first().roomType,
                    availableFrom = availableFrom.ifBlank { "Now" },
                    hostName = hostName.trim(),
                    hostPhone = hostPhone.filter { it.isDigit() },
                    hostEmail = hostEmail.trim(),
                    // New address typed → move the room there; otherwise keep the old location
                    latitude = typedLocation?.latitude ?: base.latitude,
                    longitude = typedLocation?.longitude ?: base.longitude
                )
                repository.updateListing(updated, photoRows)
                // Saved photos the user removed → now we can delete their files
                val kept = photos.map { it.filePath }.toSet()
                (originalPaths - kept).forEach { File(it).delete() }
            } else {
                // ---- CREATE ----
                val here = LocationTracker.location.value
                val listing = ListingEntity(
                    ownerId = session.userId,
                    title = title.trim(),
                    price = priceValue,
                    description = description.trim(),
                    roomType = photos.first().roomType,
                    availableFrom = availableFrom.ifBlank { "Now" },
                    // Priority: typed address → GPS → Griffith College (default)
                    latitude = typedLocation?.latitude ?: here?.latitude ?: DEFAULT_LAT,
                    longitude = typedLocation?.longitude ?: here?.longitude ?: DEFAULT_LNG,
                    hostName = hostName.trim(),
                    hostPhone = hostPhone.filter { it.isDigit() },
                    hostEmail = hostEmail.trim()
                )
                repository.postListing(listing, photoRows)
            }

            isSaving = false
            published = true
        }
    }

    // Left without saving → delete only the NEW photo files
    override fun onCleared() {
        if (!published) {
            photos.filter { it.filePath !in originalPaths }.forEach { File(it.filePath).delete() }
        }
    }
}