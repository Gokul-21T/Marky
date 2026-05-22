package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class RentMapRepository(private val dao: RentMapDao) {

    val activeProperties: Flow<List<PropertyEntity>> = dao.getActiveProperties()
    val allPropertiesAdmin: Flow<List<PropertyEntity>> = dao.getAllPropertiesAdmin()
    val favoritedProperties: Flow<List<FavoriteEntity>> = dao.getFavorites()
    val messageHistory: Flow<List<MessageEntity>> = dao.getMessageFlow()
    val notifications: Flow<List<NotificationEntity>> = dao.getAllNotifications()

    suspend fun getPropertyById(id: Int): PropertyEntity? {
        return dao.getPropertyById(id)
    }

    suspend fun createProperty(property: PropertyEntity): Long {
        return dao.insertProperty(property)
    }

    suspend fun updateProperty(property: PropertyEntity) {
        dao.updateProperty(property)
    }

    suspend fun deleteProperty(property: PropertyEntity) {
        dao.deleteProperty(property)
    }

    suspend fun updateFraudStatus(id: Int, isFraud: Boolean) {
        dao.updateFraudStatus(id, isFraud)
    }

    // Favorites
    suspend fun toggleFavorite(propertyId: Int) {
        if (dao.isFavorite(propertyId)) {
            dao.removeFavorite(propertyId)
        } else {
            dao.addFavorite(FavoriteEntity(propertyId))
        }
    }

    suspend fun isFavorite(propertyId: Int): Boolean {
        return dao.isFavorite(propertyId)
    }

    // Chat
    fun getMessagesForProperty(propertyId: Int): Flow<List<MessageEntity>> {
        return dao.getMessagesForProperty(propertyId)
    }

    suspend fun sendMessage(message: MessageEntity): Long {
        return dao.insertMessage(message)
    }

    suspend fun markMessagesAsRead(propertyId: Int) {
        dao.markMessagesAsSeen(propertyId)
    }

    // Sessions and Notifications
    suspend fun saveUserProfile(user: UserEntity) {
        dao.insertUser(user)
    }

    suspend fun getUserProfile(userId: String): UserEntity? {
        return dao.getUserById(userId)
    }

    suspend fun createNotification(title: String, message: String, type: String) {
        dao.insertNotification(NotificationEntity(title = title, message = message, type = type))
    }

    suspend fun clearNotifications() {
        dao.clearAllNotifications()
    }

    // Prepopulate if database is fresh
    suspend fun prepopulateIfEmpty() {
        // Check if properties exist
        val current = activeProperties.first()
        if (current.isEmpty()) {
            val defaults = listOf(
                PropertyEntity(
                    title = "The Obsidian Penthouse",
                    description = "Luxury glass-framed penthouse overlooking the downtown skyline. High ceilings, custom brass finishes, premium kitchen appliances, and private sky deck lounge.",
                    monthlyRent = 3600,
                    deposit = 5000,
                    latitude = 37.7793,
                    longitude = -122.4190,
                    address = "950 Market St, San Francisco, CA",
                    bhkType = "3 BHK",
                    furnishing = "Furnished",
                    amenities = "Elevator, Gym, Sky Lounge, Pool, 24/7 Security, Private Access",
                    availabilityDate = "Available Now",
                    hostName = "Julian Vance",
                    hostPhone = "+1 (555) 019-2834",
                    hostEmail = "julian@luxuryhomes.com",
                    imageUrl = "obsidian_theme",
                    isFeatured = true,
                    nearbyMetro = "Civic Center Metro (0.2 km)",
                    nearbyCollege = "Academy of Art University (0.8 km)"
                ),
                PropertyEntity(
                    title = "Moderne Eco Loft",
                    description = "Charming, sun-drenched industrial loft made with sustainable warm timber and recycled materials. Features floor-to-ceiling windows, smart home controls, and organic air filters.",
                    monthlyRent = 1850,
                    deposit = 2000,
                    latitude = 37.7830,
                    longitude = -122.4110,
                    address = "240 Brannan St, San Francisco, CA",
                    bhkType = "1 BHK",
                    furnishing = "Semi-Furnished",
                    amenities = "EV Charging, Bike Room, Community Garden, Smart Key, Superfast Wifi",
                    availabilityDate = "June 1, 2026",
                    hostName = "Evelyn Reed",
                    hostPhone = "+1 (555) 014-9842",
                    hostEmail = "evelyn.r@ecoliving.org",
                    imageUrl = "eco_theme",
                    isFeatured = false,
                    nearbyMetro = "SOMA Center Metro (0.5 km)",
                    nearbyCollege = "UC San Francisco Campus (1.4 km)"
                ),
                PropertyEntity(
                    title = "Amber Heights Residence",
                    description = "Incredible modern apartment with sunset viewpoints and polished gold-oak details. Super quiet family-friendly community with spacious yards and localized dog park.",
                    monthlyRent = 2400,
                    deposit = 3000,
                    address = "12 Amber Rd, East Coast, Singapore",
                    bhkType = "2 BHK",
                    furnishing = "Furnished",
                    amenities = "Dog Park, Parking Garage, Children Play Zone, Gym, Heated Pool",
                    availabilityDate = "Available Now",
                    hostName = "Marcus Tan",
                    hostPhone = "+65 8291 0394",
                    hostEmail = "marcus.tan@rentalsg.com",
                    imageUrl = "amber_theme",
                    isFeatured = true,
                    latitude = 37.7690, // SOMA SF coordinates to show in primary group
                    longitude = -122.4290,
                    nearbyMetro = "Mission St Station (0.3 km)",
                    nearbyCollege = "City College of SF (1.1 km)"
                ),
                PropertyEntity(
                    title = "Oakwood Craftsman Villa",
                    description = "Stately classic double-decker villa nestled inside dense oak pines. Features brick fireplace, deep garden, solar electricity, and a standalone private garage.",
                    monthlyRent = 4200,
                    deposit = 6000,
                    latitude = 37.7550,
                    longitude = -122.4180,
                    address = "402 Liberty St, San Francisco, CA",
                    bhkType = "4+ BHK",
                    furnishing = "Unfurnished",
                    amenities = "Private Yard, Fireplace, Standalone Garage, Pet Spa, Solar Powered",
                    availabilityDate = "June 15, 2026",
                    hostName = "Clara Dupont",
                    hostPhone = "+1 (555) 012-7491",
                    hostEmail = "clara@craftsmanvillas.net",
                    imageUrl = "villa_theme",
                    isFeatured = false,
                    nearbyMetro = "24th St Mission Metro (0.6 km)",
                    nearbyCollege = "Biotech Research Institute (1.8 km)"
                ),
                PropertyEntity(
                    title = "Gilded Gateway Studio",
                    description = "Highly economical studio high-rise with gold metallic accents and compact smart styling. Perfect for young professionals seeking zero-commute city center living.",
                    monthlyRent = 1400,
                    deposit = 1500,
                    latitude = 37.7950,
                    longitude = -122.4020,
                    address = "1 Transamerica Pyramid Plaza, San Francisco, CA",
                    bhkType = "1 BHK",
                    furnishing = "Unfurnished",
                    amenities = "Concierge, Gym, In-unit Laundry, Sky Lounge access, Central A/C",
                    availabilityDate = "June 10, 2026",
                    hostName = "Vance Sterling",
                    hostPhone = "+1 (555) 018-4822",
                    hostEmail = "vance@sterlingleasing.com",
                    imageUrl = "studio_theme",
                    isFeatured = false,
                    nearbyMetro = "Montgomery St Metro (0.4 km)",
                    nearbyCollege = "State Law School (0.5 km)"
                )
            )
            for (p in defaults) {
                dao.insertProperty(p)
            }
            
            // Add a friendly default notification
            dao.insertNotification(NotificationEntity(
                title = "Welcome to RentMap!",
                message = "Explore properties directly on the live map canvas. Tapping markers opens a bottom preview block.",
                type = "System"
            ))
        }
    }
}
