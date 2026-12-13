package com.example.ufa.data

// ---------------------------------------------------------------
// Sample data (fictional rooms, hosts and contacts)
// Phone numbers use the UK Ofcom range reserved for fiction (07700 900xxx),
// so tapping "Contact" never messages a real person.
// Inserted on the first launch so the feed is never empty.
// Photos are illustrations stored in app/src/main/assets/seed_photos/
// and copied into app storage by UfaRepository.seedIfEmpty().
// ---------------------------------------------------------------

// Increase this number whenever the sample data below changes:
// the app then replaces the old sample rooms (users' own rooms are kept).
const val SEED_VERSION = 2

// One sample photo: the file name inside assets/seed_photos and its room type
data class SeedPhoto(val asset: String, val roomType: String)

// One sample room: the database row + its photos
data class SeedRoom(val listing: ListingEntity, val photos: List<SeedPhoto>)

val seedRooms = listOf(
    SeedRoom(
        ListingEntity(title = "Double room · Rathmines", price = 180, roomType = "Bedroom",
            description = "Bright double room in a shared house with 3 other students. Bills and Wi-Fi included. 10 min walk to Griffith College.",
            availableFrom = "1 Jan", latitude = 53.3225, longitude = -6.265,
            hostName = "Maria Ryan", hostPhone = "447700900101", hostEmail = "maria.ryan@example.com"),
        listOf(SeedPhoto("seed_bedroom_1.jpg", "Bedroom"), SeedPhoto("seed_kitchen_1.jpg", "Kitchen"), SeedPhoto("seed_bathroom_1.jpg", "Bathroom"))
    ),
    SeedRoom(
        ListingEntity(title = "Ensuite near Griffith College", price = 230, roomType = "Bedroom",
            description = "Ensuite room on South Circular Road, a 3 min walk to campus. Quiet house, fast Wi-Fi, shared kitchen.",
            availableFrom = "15 Dec", latitude = 53.3318, longitude = -6.2772,
            hostName = "John Kelly", hostPhone = "447700900102", hostEmail = "john.kelly@example.com"),
        listOf(SeedPhoto("seed_bedroom_3.jpg", "Bedroom"), SeedPhoto("seed_bathroom_3.jpg", "Bathroom"), SeedPhoto("seed_kitchen_3.jpg", "Kitchen"))
    ),
    SeedRoom(
        ListingEntity(title = "Single room · Portobello", price = 150, roomType = "Bedroom",
            description = "Cosy single room by the Grand Canal. Shared kitchen and bathroom with two postgrad students.",
            availableFrom = "1 Feb", latitude = 53.3305, longitude = -6.2665,
            hostName = "Aoife Murphy", hostPhone = "447700900103", hostEmail = "aoife.murphy@example.com"),
        listOf(SeedPhoto("seed_bedroom_2.jpg", "Bedroom"), SeedPhoto("seed_kitchen_2.jpg", "Kitchen"))
    ),
    SeedRoom(
        ListingEntity(title = "Studio with kitchenette · Ranelagh", price = 280, roomType = "Kitchen",
            description = "Self-contained studio with its own kitchenette and shower room. Two minutes from the Luas green line.",
            availableFrom = "10 Jan", latitude = 53.326, longitude = -6.256,
            hostName = "Pedro Santos", hostPhone = "447700900104", hostEmail = "pedro.santos@example.com"),
        listOf(SeedPhoto("seed_kitchen_4.jpg", "Kitchen"), SeedPhoto("seed_bedroom_4.jpg", "Bedroom"), SeedPhoto("seed_bathroom_4.jpg", "Bathroom"))
    ),
    SeedRoom(
        ListingEntity(title = "Room in shared house · Harold's Cross", price = 190, roomType = "Living room",
            description = "Friendly 4-bed house with a big living room and a small garden. Housemates are students from Griffith and DCU.",
            availableFrom = "1 Jan", latitude = 53.3245, longitude = -6.28,
            hostName = "Lucy Doyle", hostPhone = "447700900105", hostEmail = "lucy.doyle@example.com"),
        listOf(SeedPhoto("seed_living_2.jpg", "Living room"), SeedPhoto("seed_bedroom_1.jpg", "Bedroom"), SeedPhoto("seed_kitchen_2.jpg", "Kitchen"))
    ),
    SeedRoom(
        ListingEntity(title = "Large double · Ballsbridge", price = 320, roomType = "Bedroom",
            description = "Large double room in a period house, high ceilings and lots of light. Parking available.",
            availableFrom = "20 Jan", latitude = 53.329, longitude = -6.231,
            hostName = "Tom Byrne", hostPhone = "447700900106", hostEmail = "tom.byrne@example.com"),
        listOf(SeedPhoto("seed_bedroom_4.jpg", "Bedroom"), SeedPhoto("seed_living_4.jpg", "Living room"), SeedPhoto("seed_bathroom_2.jpg", "Bathroom"))
    ),
    SeedRoom(
        ListingEntity(title = "Twin room for two friends · Dolphin's Barn", price = 140, roomType = "Bedroom",
            description = "Twin room, price is per person. Ideal for two friends studying together. Bus 150 to the city centre.",
            availableFrom = "5 Jan", latitude = 53.332, longitude = -6.292,
            hostName = "Ciara Walsh", hostPhone = "447700900107", hostEmail = "ciara.walsh@example.com"),
        listOf(SeedPhoto("seed_bedroom_2.jpg", "Bedroom"), SeedPhoto("seed_bathroom_1.jpg", "Bathroom"))
    ),
    SeedRoom(
        ListingEntity(title = "Modern room · Kilmainham", price = 210, roomType = "Bedroom",
            description = "New apartment with a balcony, next to the Royal Hospital Kilmainham. Shared with one young professional.",
            availableFrom = "12 Jan", latitude = 53.3418, longitude = -6.3095,
            hostName = "Seán O'Brien", hostPhone = "447700900108", hostEmail = "sean.obrien@example.com"),
        listOf(SeedPhoto("seed_bedroom_3.jpg", "Bedroom"), SeedPhoto("seed_living_3.jpg", "Living room"), SeedPhoto("seed_kitchen_3.jpg", "Kitchen"))
    ),
    SeedRoom(
        ListingEntity(title = "Attic room · The Liberties", price = 165, roomType = "Bedroom",
            description = "Quirky attic room with a skylight in a red-brick house. 10 min walk to Griffith and to Christchurch.",
            availableFrom = "1 Feb", latitude = 53.3395, longitude = -6.278,
            hostName = "Niamh Byrne", hostPhone = "447700900109", hostEmail = "niamh.byrne@example.com"),
        listOf(SeedPhoto("seed_bedroom_1.jpg", "Bedroom"), SeedPhoto("seed_bathroom_3.jpg", "Bathroom"))
    ),
    SeedRoom(
        ListingEntity(title = "Garden flat room · Stoneybatter", price = 200, roomType = "Living room",
            description = "Room in a garden flat with a shared living room and a sunny patio. Lots of cafés nearby.",
            availableFrom = "8 Jan", latitude = 53.353, longitude = -6.283,
            hostName = "Daniel Costa", hostPhone = "447700900110", hostEmail = "daniel.costa@example.com"),
        listOf(SeedPhoto("seed_living_1.jpg", "Living room"), SeedPhoto("seed_bedroom_2.jpg", "Bedroom"), SeedPhoto("seed_kitchen_1.jpg", "Kitchen"))
    ),
    SeedRoom(
        ListingEntity(title = "Bright single · Phibsborough", price = 155, roomType = "Bedroom",
            description = "Single room close to the Mater hospital and Dalymount Park. Luas Broombridge line at the door.",
            availableFrom = "15 Jan", latitude = 53.36, longitude = -6.273,
            hostName = "Emma Nolan", hostPhone = "447700900111", hostEmail = "emma.nolan@example.com"),
        listOf(SeedPhoto("seed_bedroom_4.jpg", "Bedroom"), SeedPhoto("seed_kitchen_4.jpg", "Kitchen"))
    ),
    SeedRoom(
        ListingEntity(title = "Ensuite in student house · Drumcondra", price = 215, roomType = "Bedroom",
            description = "Ensuite room in a 5-bed student house near DCU St Patrick's. Cleaner every two weeks.",
            availableFrom = "1 Jan", latitude = 53.37, longitude = -6.255,
            hostName = "Liam Kavanagh", hostPhone = "447700900112", hostEmail = "liam.kavanagh@example.com"),
        listOf(SeedPhoto("seed_bedroom_3.jpg", "Bedroom"), SeedPhoto("seed_bathroom_2.jpg", "Bathroom"), SeedPhoto("seed_living_3.jpg", "Living room"))
    ),
    SeedRoom(
        ListingEntity(title = "City apartment room · Smithfield", price = 250, roomType = "Living room",
            description = "Room in a modern apartment beside the Luas red line. Gym and laundry in the building.",
            availableFrom = "20 Dec", latitude = 53.348, longitude = -6.278,
            hostName = "Ana Ferreira", hostPhone = "447700900113", hostEmail = "ana.ferreira@example.com"),
        listOf(SeedPhoto("seed_living_4.jpg", "Living room"), SeedPhoto("seed_bedroom_4.jpg", "Bedroom"), SeedPhoto("seed_kitchen_4.jpg", "Kitchen"))
    ),
    SeedRoom(
        ListingEntity(title = "Short stay room · Temple Bar", price = 290, roomType = "Bedroom",
            description = "Central room for a short stay (1–3 months). Everything within walking distance. Furnished with bedding.",
            availableFrom = "10 Dec", latitude = 53.3455, longitude = -6.264,
            hostName = "Mark Gallagher", hostPhone = "447700900114", hostEmail = "mark.gallagher@example.com"),
        listOf(SeedPhoto("seed_bedroom_2.jpg", "Bedroom"), SeedPhoto("seed_bathroom_4.jpg", "Bathroom"))
    ),
    SeedRoom(
        ListingEntity(title = "Docklands studio · Grand Canal Dock", price = 360, roomType = "Kitchen",
            description = "Private studio with a full kitchen near Google and Bord Gáis Theatre. DART and Luas both nearby.",
            availableFrom = "1 Feb", latitude = 53.339, longitude = -6.238,
            hostName = "Sophie Lynch", hostPhone = "447700900115", hostEmail = "sophie.lynch@example.com"),
        listOf(SeedPhoto("seed_kitchen_1.jpg", "Kitchen"), SeedPhoto("seed_living_1.jpg", "Living room"), SeedPhoto("seed_bathroom_1.jpg", "Bathroom"))
    ),
    SeedRoom(
        ListingEntity(title = "Quiet double · Donnybrook", price = 270, roomType = "Bedroom",
            description = "Quiet double room in a family home near UCD. Breakfast included on weekdays.",
            availableFrom = "5 Jan", latitude = 53.321, longitude = -6.237,
            hostName = "Grace Fitzgerald", hostPhone = "447700900116", hostEmail = "grace.fitzgerald@example.com"),
        listOf(SeedPhoto("seed_bedroom_1.jpg", "Bedroom"), SeedPhoto("seed_living_2.jpg", "Living room"))
    ),
    SeedRoom(
        ListingEntity(title = "Room with desk · Terenure", price = 175, roomType = "Bedroom",
            description = "Room with a large study desk and fast fibre Wi-Fi. Buses 15 and 16 to town.",
            availableFrom = "18 Jan", latitude = 53.31, longitude = -6.285,
            hostName = "Rui Almeida", hostPhone = "447700900117", hostEmail = "rui.almeida@example.com"),
        listOf(SeedPhoto("seed_bedroom_4.jpg", "Bedroom"), SeedPhoto("seed_kitchen_2.jpg", "Kitchen"), SeedPhoto("seed_bathroom_3.jpg", "Bathroom"))
    ),
    SeedRoom(
        ListingEntity(title = "Budget single · Crumlin", price = 135, roomType = "Bedroom",
            description = "Budget single room in a shared house. Bills included. Perfect for students on a tight budget.",
            availableFrom = "1 Jan", latitude = 53.323, longitude = -6.31,
            hostName = "Kevin Brennan", hostPhone = "447700900118", hostEmail = "kevin.brennan@example.com"),
        listOf(SeedPhoto("seed_bedroom_2.jpg", "Bedroom"), SeedPhoto("seed_kitchen_3.jpg", "Kitchen"))
    ),
    SeedRoom(
        ListingEntity(title = "Shared house with living room · Inchicore", price = 185, roomType = "Living room",
            description = "Large living room with a smart TV and a garden. Close to the Luas and the Grand Canal Way.",
            availableFrom = "25 Jan", latitude = 53.339, longitude = -6.324,
            hostName = "Laura Quinn", hostPhone = "447700900119", hostEmail = "laura.quinn@example.com"),
        listOf(SeedPhoto("seed_living_3.jpg", "Living room"), SeedPhoto("seed_bedroom_3.jpg", "Bedroom"), SeedPhoto("seed_bathroom_2.jpg", "Bathroom"))
    ),
    SeedRoom(
        ListingEntity(title = "Sea view room · Clontarf", price = 240, roomType = "Bedroom",
            description = "Double room a few minutes from the seafront and Bull Island. Peaceful area, buses to the city.",
            availableFrom = "3 Feb", latitude = 53.364, longitude = -6.215,
            hostName = "Jack Ryan", hostPhone = "447700900120", hostEmail = "jack.ryan@example.com"),
        listOf(SeedPhoto("seed_bedroom_1.jpg", "Bedroom"), SeedPhoto("seed_living_1.jpg", "Living room"), SeedPhoto("seed_kitchen_1.jpg", "Kitchen"))
    )
)