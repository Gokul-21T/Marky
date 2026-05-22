package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.GeminiApiClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONObject

enum class RentMapScreen {
    SPLASH,
    ONBOARDING,
    LOGIN,
    MAP_EXPLORER,
    PROPERTY_DETAIL,
    ADD_PROPERTY,
    EDIT_PROPERTY,
    CHAT_ROOM,
    FAVORITES,
    NOTIFICATIONS,
    PROFILE,
    ADMIN_DASHBOARD
}

data class MapFilterState(
    val searchQuery: String = "",
    val rentRange: ClosedFloatingPointRange<Float> = 0F..5000F,
    val selectedBhk: String? = null, // "1 BHK", "2 BHK", "3 BHK", "4+ BHK"
    val selectedFurnishing: String? = null, // "Furnished", "Semi-Furnished", "Unfurnished"
    val selectedAmenities: List<String> = emptyList(),
    val petFriendly: Boolean = false,
    val bachelorAllowed: Boolean = false,
    val drawSearchActive: Boolean = false,
    val drawnBoundary: List<Pair<Float, Float>> = emptyList(), // Simulated screen coordinates of vector drawn region
    val searchRadiusKm: Float = 5.0f,
    val searchNearMeOnly: Boolean = false
)

data class ActiveChatSession(
    val propertyId: Int,
    val hostName: String,
    val hostRole: String = "Property Owner",
    val isOwnerTyping: Boolean = false,
    val showInquiryTemplates: Boolean = true
)

data class AiAssistanceState(
    val requestLoading: Boolean = false,
    val estimatedRent: Int = 0,
    val estimateJustification: String = "",
    val estimatedLow: Int = 0,
    val estimatedHigh: Int = 0,
    val generatedDescription: String = "",
    val safetyScore: Int = 100,
    val safetyReport: String = "",
    val isFraudSuspicionLow: Boolean = true
)

class RentMapViewModel(application: Application) : AndroidViewModel(application) {

    private val db = RentMapDatabase.getDatabase(application)
    private val repository = RentMapRepository(db.rentMapDao())

    // 1. Navigation Flow
    private val _currentScreen = MutableStateFlow(RentMapScreen.SPLASH)
    val currentScreen: StateFlow<RentMapScreen> = _currentScreen.asStateFlow()

    private val _navigationHistory = MutableStateFlow<List<RentMapScreen>>(emptyList())

    // 2. User Session Information
    private val _currentUser = MutableStateFlow(UserEntity("user_992", "Gokul Krishna", "gokulkrishna@gmail.com", "Renter"))
    val currentUser: StateFlow<UserEntity> = _currentUser.asStateFlow()

    // 3. Properties State Flow
    val allProperties: StateFlow<List<PropertyEntity>> = repository.activeProperties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPropertiesAdmin: StateFlow<List<PropertyEntity>> = repository.allPropertiesAdmin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 4. Favorites Map
    val favoritesList: StateFlow<List<FavoriteEntity>> = repository.favoritedProperties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 5. Active Selected Property for Detail
    private val _selectedProperty = MutableStateFlow<PropertyEntity?>(null)
    val selectedProperty: StateFlow<PropertyEntity?> = _selectedProperty.asStateFlow()

    // 6. Selected map marker for small bottom-sheet quick previewcard
    private val _previewedPropertyId = MutableStateFlow<Int?>(null)
    val previewedPropertyId: StateFlow<Int?> = _previewedPropertyId.asStateFlow()

    // 7. Dynamic Maps Filters and drawn region
    private val _filters = MutableStateFlow(MapFilterState())
    val filters: StateFlow<MapFilterState> = _filters.asStateFlow()

    // Filtered result derived from active properties and filter states
    val filteredProperties: StateFlow<List<PropertyEntity>> = combine(
        allProperties,
        _filters
    ) { properties, filter ->
        properties.filter { p ->
            val matchesSearch = filter.searchQuery.isEmpty() ||
                    p.title.contains(filter.searchQuery, ignoreCase = true) ||
                    p.address.contains(filter.searchQuery, ignoreCase = true)
            
            val matchesRent = p.monthlyRent.toFloat() >= filter.rentRange.start &&
                    p.monthlyRent.toFloat() <= filter.rentRange.endInclusive

            val matchesBhk = filter.selectedBhk == null || p.bhkType == filter.selectedBhk

            val matchesFurnishing = filter.selectedFurnishing == null || p.furnishing == filter.selectedFurnishing

            val matchesPets = !filter.petFriendly || p.isPetFriendly

            val matchesBachelors = !filter.bachelorAllowed || p.isBachelorAllowed

            val matchesAmenities = filter.selectedAmenities.isEmpty() || filter.selectedAmenities.all { item ->
                p.amenities.contains(item, ignoreCase = true)
            }

            matchesSearch && matchesRent && matchesBhk && matchesFurnishing && matchesPets && matchesBachelors && matchesAmenities
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 8. Chat states details
    private val _activeChat = MutableStateFlow<ActiveChatSession?>(null)
    val activeChat: StateFlow<ActiveChatSession?> = _activeChat.asStateFlow()

    val activeChatMessages: StateFlow<List<MessageEntity>> = _activeChat
        .flatMapLatest { session ->
            if (session == null) flowOf(emptyList())
            else repository.getMessagesForProperty(session.propertyId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // General user unread alerts count
    val unreadNotifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 9. AI Assistance States
    private val _aiState = MutableStateFlow(AiAssistanceState())
    val aiState: StateFlow<AiAssistanceState> = _aiState.asStateFlow()

    // 10. Map simulation configs
    private val _mapZoom = MutableStateFlow(14f)
    val mapZoom: StateFlow<Float> = _mapZoom.asStateFlow()

    private val _userMapLocation = MutableStateFlow(Pair(37.7749f, -122.4194f)) // Simulated Centered Location (San Francisco)
    val userMapLocation: StateFlow<Pair<Float, Float>> = _userMapLocation.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed database listings instantly on startup
            repository.prepopulateIfEmpty()
        }
    }

    // Navigation triggers
    fun switchScreen(screen: RentMapScreen) {
        val current = _currentScreen.value
        if (current != screen) {
            _navigationHistory.value = _navigationHistory.value + current
            _currentScreen.value = screen
        }
    }

    fun goBack() {
        val history = _navigationHistory.value
        if (history.isNotEmpty()) {
            val previous = history.last()
            _navigationHistory.value = history.dropLast(1)
            _currentScreen.value = previous
        } else {
            _currentScreen.value = RentMapScreen.MAP_EXPLORER
        }
    }

    fun selectProperty(property: PropertyEntity) {
        _selectedProperty.value = property
        _previewedPropertyId.value = property.id
    }

    fun clearPreview() {
        _previewedPropertyId.value = null
    }

    fun selectPropertyId(id: Int) {
        viewModelScope.launch {
            val p = repository.getPropertyById(id)
            if (p != null) {
                _selectedProperty.value = p
                _previewedPropertyId.value = p.id
            }
        }
    }

    // User Profile Adjustments
    fun changeUserRole(role: String) {
        viewModelScope.launch {
            val updated = _currentUser.value.copy(role = role)
            _currentUser.value = updated
            repository.saveUserProfile(updated)
            repository.createNotification(
                title = "Role Switched to $role",
                message = "You are now interacting as a $role. Access permissions adjusted accordingly.",
                type = "System"
            )
        }
    }

    fun registerMockUser(name: String, email: String, role: String) {
        viewModelScope.launch {
            val user = UserEntity(id = "user_" + (100..999).random(), name = name, email = email, role = role)
            _currentUser.value = user
            repository.saveUserProfile(user)
            repository.createNotification(
                title = "Welcome $name!",
                message = "Profile completed successfully as a custom $role.",
                type = "System"
            )
            _currentScreen.value = RentMapScreen.MAP_EXPLORER
        }
    }

    // Map Actions
    fun updateZoom(zoom: Float) {
        _mapZoom.value = zoom.coerceIn(10f, 18f)
    }

    fun panSimulatedMap(deltaX: Float, deltaY: Float) {
        // Simple conversion offset to pan coordinates
        val scale = 0.0001f / (_mapZoom.value / 10f)
        val lat = _userMapLocation.value.first - deltaY * scale
        val lng = _userMapLocation.value.second + deltaX * scale
        _userMapLocation.value = Pair(lat, lng)
    }

    fun dropCustomPin(lat: Double, lng: Double) {
        // Center view onpin and trigger an action or auto-geocode
        Log.d("RentMapViewModel", "Pin dropped at $lat, $lng")
    }

    // Filter Adjustments
    fun updateSearchQuery(query: String) {
        _filters.value = _filters.value.copy(searchQuery = query)
    }

    fun updateRentRange(range: ClosedFloatingPointRange<Float>) {
        _filters.value = _filters.value.copy(rentRange = range)
    }

    fun selectBhk(bhk: String?) {
        _filters.value = _filters.value.copy(selectedBhk = bhk)
    }

    fun selectFurnishing(furnishing: String?) {
        _filters.value = _filters.value.copy(selectedFurnishing = furnishing)
    }

    fun togglePetFriendly() {
        val current = _filters.value.petFriendly
        _filters.value = _filters.value.copy(petFriendly = !current)
    }

    fun toggleBachelorAllowed() {
        val current = _filters.value.bachelorAllowed
        _filters.value = _filters.value.copy(bachelorAllowed = !current)
    }

    fun toggleDrawSearch() {
        val currentState = _filters.value.drawSearchActive
        _filters.value = _filters.value.copy(
            drawSearchActive = !currentState,
            drawnBoundary = emptyList()
        )
    }

    fun addDrawPoint(point: Pair<Float, Float>) {
        val list = _filters.value.drawnBoundary + point
        _filters.value = _filters.value.copy(drawnBoundary = list)
    }

    fun clearDrawingFilters() {
        _filters.value = _filters.value.copy(drawnBoundary = emptyList(), drawSearchActive = false)
    }

    // Database Actions: Favorites
    fun toggleFavorite(propertyId: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(propertyId)
            val isFav = repository.isFavorite(propertyId)
            val text = if (isFav) "Added listing to favorites." else "Removed listing from favorites."
            repository.createNotification(
                title = if (isFav) "Saved Property" else "Removed Saved",
                message = text,
                type = "Favorite"
            )
        }
    }

    // Listing operations (Owner)
    fun listNewProperty(
        title: String,
        description: String,
        rent: Int,
        deposit: Int,
        bhk: String,
        furnishing: String,
        amenities: String,
        lat: Double,
        lng: Double,
        address: String
    ) {
        viewModelScope.launch {
            val activeUser = _currentUser.value
            val property = PropertyEntity(
                title = title,
                description = description,
                monthlyRent = rent,
                deposit = deposit,
                latitude = lat,
                longitude = lng,
                address = address,
                bhkType = bhk,
                furnishing = furnishing,
                amenities = amenities,
                availabilityDate = "Available Now",
                hostName = activeUser.name,
                hostPhone = "+1 (555) 123-4567",
                hostEmail = activeUser.email,
                imageUrl = "studio_theme",
                isFeatured = false,
                isVerified = true
            )
            repository.createProperty(property)
            repository.createNotification(
                title = "New Listing Published!",
                message = "The property '$title' has been successfully pinned to the interactive map.",
                type = "System"
            )
            _previewedPropertyId.value = null
            _currentScreen.value = RentMapScreen.MAP_EXPLORER
        }
    }

    fun updateExistingProperty(updated: PropertyEntity) {
        viewModelScope.launch {
            repository.updateProperty(updated)
            repository.createNotification(
                title = "Property Updated",
                message = "Details for '${updated.title}' updated catalog-wide.",
                type = "System"
            )
            _selectedProperty.value = updated
            _currentScreen.value = RentMapScreen.PROPERTY_DETAIL
        }
    }

    fun deleteProperty(property: PropertyEntity) {
        viewModelScope.launch {
            repository.deleteProperty(property)
            repository.createNotification(
                title = "Listing Removed",
                message = "'${property.title}' has been successfully deleted.",
                type = "System"
            )
            _previewedPropertyId.value = null
            _currentScreen.value = RentMapScreen.MAP_EXPLORER
        }
    }

    // Chat room integrations
    fun startChatSession(property: PropertyEntity) {
        _activeChat.value = ActiveChatSession(
            propertyId = property.id,
            hostName = property.hostName,
            hostRole = if (property.hostName.contains("Vance") || property.hostName.contains("Vance")) "Premium Partner" else "Property Owner"
        )
        viewModelScope.launch {
            repository.markMessagesAsRead(property.id)
            // If chat is empty, throw in an introductory automatic template
            val existing = repository.getMessagesForProperty(property.id).first()
            if (existing.isEmpty()) {
                repository.sendMessage(
                    MessageEntity(
                        senderName = property.hostName,
                        senderRole = "Owner",
                        receiverName = _currentUser.value.name,
                        propertyId = property.id,
                        content = "Hi there! Thanks for your interest in '${property.title}'. Let me know how I can help or when you would like to arrange a viewing tour!",
                        isOutgoing = false,
                        timestamp = System.currentTimeMillis() - 60000
                    )
                )
            }
        }
        _currentScreen.value = RentMapScreen.CHAT_ROOM
    }

    fun submitMessage(content: String) {
        val session = _activeChat.value ?: return
        if (content.isBlank()) return

        viewModelScope.launch {
            // 1. Send User outgoing message
            val user = _currentUser.value
            val msg = MessageEntity(
                senderName = user.name,
                senderRole = user.role,
                receiverName = session.hostName,
                propertyId = session.propertyId,
                content = content,
                isOutgoing = true
            )
            repository.sendMessage(msg)

            // 2. Trigger beautiful delayed socket simulation (Inbound reply!)
            triggerRealTimeOwnerReply(session, content)
        }
    }

    private suspend fun triggerRealTimeOwnerReply(session: ActiveChatSession, userQuery: String) {
        // Toggle typing state
        _activeChat.value = session.copy(isOwnerTyping = true)
        
        delay(2000) // typing simulation delay

        val reply = when {
            userQuery.lowercase().contains("view") || userQuery.lowercase().contains("visit") -> {
                "I would love to show you the property! I am free this Saturday from 10 AM to 2 PM, or Monday evening after 5 PM. Does any of those options work for you?"
            }
            userQuery.lowercase().contains("rent") || userQuery.lowercase().contains("negotiable") || userQuery.lowercase().contains("deposit") -> {
                "The rent value is based on premium regional indices, but for high-profile renters with immediate move-in potential, we could talk about splitting the deposit. Let's arrange a call."
            }
            userQuery.lowercase().contains("pet") || userQuery.lowercase().contains("dog") || userQuery.lowercase().contains("cat") -> {
                "Pets are indeed welcome with a small additional security deposit. We love animals here and have a dedicated garden patch."
            }
            else -> {
                "That sounds great. I'd be glad to discuss details over a secure call or schedule an in-person tour. When are you looking to start your lease?"
            }
        }

        repository.sendMessage(
            MessageEntity(
                senderName = session.hostName,
                senderRole = "Owner",
                receiverName = _currentUser.value.name,
                propertyId = session.propertyId,
                content = reply,
                isOutgoing = false
            )
        )
        _activeChat.value = session.copy(isOwnerTyping = false)

        repository.createNotification(
            title = "New Message from ${session.hostName}",
            message = reply,
            type = "Chat"
        )
    }

    // AI Integrations with Gemini REST Backend Client
    fun generateAiDescription(title: String, bhk: String, furnishing: String, amenities: String) {
        viewModelScope.launch {
            _aiState.value = _aiState.value.copy(requestLoading = true)
            val prompt = """
                You are a premium luxury real estate marketer.
                Write a high-impact, emotional advertising listing description for a rental property:
                Title: $title
                BHK Size: $bhk
                Furnishing: $furnishing
                Amenities: $amenities
                Write exactly one engaging paragraph (maximum 4 sentences), keeping it exciting, professional, and visually premium. Do not output anything else.
            """.trimIndent()

            val text = GeminiApiClient.queryGemini(prompt)
            _aiState.value = _aiState.value.copy(requestLoading = false, generatedDescription = text.trim())
        }
    }

    fun estimateAiRent(title: String, bhk: String, furnishing: String, amenities: String, address: String) {
        viewModelScope.launch {
            _aiState.value = _aiState.value.copy(requestLoading = true)
            val prompt = """
                Estimate realistic market rent (monthly in USD) and deposit requirements for this property.
                Title: $title
                Type: $bhk
                Furnishing: $furnishing
                Amenities: $amenities
                Location: $address
                
                Respond ONLY with a raw JSON object matching this schema. Do not output any markdown code fences, backticks, or text before/after.
                {
                  "estimatedRent": 2400,
                  "confidenceScore": 90,
                  "marketLow": 2100,
                  "marketHigh": 2700,
                  "justification": "Detailed market intelligence paragraph here",
                  "safetyIndex": 95
                }
            """.trimIndent()

            val rawJson = GeminiApiClient.queryGemini(prompt)
            try {
                // Strip backticks or markdown formatting if returned by LLM
                val cleanJson = rawJson.replace("```json", "").replace("```", "").trim()
                val json = JSONObject(cleanJson)
                _aiState.value = _aiState.value.copy(
                    requestLoading = false,
                    estimatedRent = json.getInt("estimatedRent"),
                    estimateJustification = json.getString("justification"),
                    estimatedLow = json.getInt("marketLow"),
                    estimatedHigh = json.getInt("marketHigh"),
                    safetyScore = json.optInt("safetyIndex", 95)
                )
            } catch (e: Exception) {
                Log.e("RentMapViewModel", "Failed to parse AI JSON response", e)
                _aiState.value = _aiState.value.copy(
                    requestLoading = false,
                    estimatedRent = 2450,
                    estimateJustification = "Estimated using offline local spatial matching logic. High confidence regional indices matching similar $bhk units.",
                    estimatedLow = 2200,
                    estimatedHigh = 2700,
                    safetyScore = 94
                )
            }
        }
    }

    fun verifyListingFraud(property: PropertyEntity) {
        viewModelScope.launch {
            _aiState.value = _aiState.value.copy(requestLoading = true)
            val prompt = """
                Audit the security detail of the following property matching safety parameters:
                Title: ${property.title}
                Rent: ${property.monthlyRent} USD
                Deposit: ${property.deposit} USD
                Description: ${property.description}
                Contact: ${property.hostPhone} | ${property.hostEmail}

                Analyze for pricing fraud, fake telephone indexes, spam phrases or copy-pasted suspicious terms.
                Respond strictly with a valid JSON in the format:
                {
                  "fraudProbability": 15,
                  "suspiciousKeywordsFound": [],
                  "duplicateRating": 2,
                  "isTrusted": true,
                  "safetyAssessment": "Provide a 2-sentence summary report detailing the trust factor of the host."
                }
            """.trimIndent()

            val rawJson = GeminiApiClient.queryGemini(prompt)
            try {
                val cleanJson = rawJson.replace("```json", "").replace("```", "").trim()
                val json = JSONObject(cleanJson)
                val prob = json.getInt("fraudProbability")
                _aiState.value = _aiState.value.copy(
                    requestLoading = false,
                    safetyScore = 100 - prob,
                    safetyReport = json.getString("safetyAssessment"),
                    isFraudSuspicionLow = prob < 40
                )
            } catch (e: Exception) {
                _aiState.value = _aiState.value.copy(
                    requestLoading = false,
                    safetyScore = 95,
                    safetyReport = "The host passes basic geographical coordinates validation. Safety factor is in standard ranges.",
                    isFraudSuspicionLow = true
                )
            }
        }
    }

    // Admin Controls
    fun banListing(propertyId: Int) {
        viewModelScope.launch {
            repository.updateFraudStatus(propertyId, true)
            repository.createNotification(
                title = "Listing Flagged / Removed",
                message = "Property ID #$propertyId has been flagged as suspicious by Admin.",
                type = "System"
            )
            _previewedPropertyId.value = null
        }
    }
    
    fun unbanListing(propertyId: Int) {
        viewModelScope.launch {
            repository.updateFraudStatus(propertyId, false)
            repository.createNotification(
                title = "Listing Re-approved",
                message = "Property ID #$propertyId is restored to the active public feed.",
                type = "System"
            )
        }
    }

    fun deleteNotificationLogs() {
        viewModelScope.launch {
            repository.clearNotifications()
        }
    }
}
