package com.example.ufa

// One room posted by a landlord (becomes a database table in Step 7)
data class RoomListing(
    val id: Int,
    val price: Int,              // € per week
    val title: String,
    val distanceKm: Double,
    val roomType: String,
    val favourite: Boolean = false,
    val description: String = "Bright room in a shared student house. Bills included, shared kitchen and bathroom.",
    val availableFrom: String = "1 Jan",
    val hostName: String = "Maria R.",
    val hostPhone: String = "353871234567",   // international format, no "+" or spaces (needed by WhatsApp)
    val hostEmail: String = "maria@example.com",
    val latitude: Double = 53.3302,
    val longitude: Double = -6.2780,
    val photos: List<RoomPhoto> = emptyList(),
    val status: String = "available"
)

//show the first photo
{
    val coverPhoto: String? get() = photos.firstOrNull()?.filePath
    val isRented: Boolean get() = status == "rented"
}

data class RoomPhoto(val filePath: String, val roomType: String)

val sampleListings = listOf(
    RoomListing(1, 180, "Double room · Rathmines", 0.4, "Bedroom", true, latitude = 53.3225, longitude = -6.2650),
    RoomListing(2, 220, "Ensuite near Griffith College", 0.9, "Bedroom", latitude = 53.3310, longitude = -6.2790),
    RoomListing(3, 150, "Single room · Portobello", 1.6, "Bedroom", latitude = 53.3305, longitude = -6.2665),
    RoomListing(4, 260, "Studio with kitchen · Ranelagh", 2.3, "Kitchen", latitude = 53.3260, longitude = -6.2560),
    RoomListing(5, 190, "Shared house · Harold's Cross", 2.8, "Living room", latitude = 53.3245, longitude = -6.2800),
    RoomListing(6, 310, "Large double · Ballsbridge", 3.5, "Bedroom", latitude = 53.3290, longitude = -6.2310)
)