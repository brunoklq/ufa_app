package com.example.ufa.data

// Rooms inserted the first time the app runs, so the feed isn't empty
val seedListings = listOf(
    ListingEntity(title = "Double room · Rathmines", price = 180, roomType = "Bedroom",
        description = "Bright double room in a shared house with 3 other students. Bills included.",
        availableFrom = "1 Jan", latitude = 53.3225, longitude = -6.2650,
        hostName = "Maria R.", hostPhone = "353871234567", hostEmail = "maria@example.com"),
    ListingEntity(title = "Ensuite near Griffith College", price = 220, roomType = "Bedroom",
        description = "Ensuite room, 5 min walk to Griffith College. Quiet house, fast Wi-Fi.",
        availableFrom = "15 Dec", latitude = 53.3318, longitude = -6.2772,
        hostName = "John K.", hostPhone = "353861112223", hostEmail = "john@example.com"),
    ListingEntity(title = "Single room · Portobello", price = 150, roomType = "Bedroom",
        description = "Cosy single room by the canal. Shared kitchen and bathroom.",
        availableFrom = "1 Feb", latitude = 53.3305, longitude = -6.2665,
        hostName = "Aoife M.", hostPhone = "353851234000", hostEmail = "aoife@example.com"),
    ListingEntity(title = "Studio with kitchen · Ranelagh", price = 260, roomType = "Kitchen",
        description = "Self-contained studio with its own kitchenette. Close to the Luas.",
        availableFrom = "10 Jan", latitude = 53.3260, longitude = -6.2560,
        hostName = "Pedro S.", hostPhone = "353877654321", hostEmail = "pedro@example.com"),
    ListingEntity(title = "Shared house · Harold's Cross", price = 190, roomType = "Living room",
        description = "Room in a friendly 4-bed house with a big living room and garden.",
        availableFrom = "1 Jan", latitude = 53.3245, longitude = -6.2800,
        hostName = "Lucy D.", hostPhone = "353831231231", hostEmail = "lucy@example.com"),
    ListingEntity(title = "Large double · Ballsbridge", price = 310, roomType = "Bedroom",
        description = "Large double room in a period house. Parking available.",
        availableFrom = "20 Jan", latitude = 53.3290, longitude = -6.2310,
        hostName = "Tom B.", hostPhone = "353899998888", hostEmail = "tom@example.com")
)