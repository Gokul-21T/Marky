package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. DATABASE ENTITIES
// ==========================================

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val role: String, // "Renter", "Owner", "Admin"
    val rating: Float = 4.8f,
    val imageUrl: String = ""
)

@Entity(tableName = "properties")
data class PropertyEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val monthlyRent: Int,
    val deposit: Int,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val bhkType: String, // "1 BHK", "2 BHK", "3 BHK", "4+ BHK"
    val furnishing: String, // "Furnished", "Semi-Furnished", "Unfurnished"
    val amenities: String, // Comma separated: "Wifi, Parking, Gym"
    val availabilityDate: String,
    val hostName: String,
    val hostPhone: String,
    val hostEmail: String,
    val imageUrl: String,
    val isFeatured: Boolean = false,
    val isVerified: Boolean = true,
    val isFraudFlagged: Boolean = false,
    val sizeSqFt: Int = 850,
    val isPetFriendly: Boolean = true,
    val isBachelorAllowed: Boolean = true,
    val nearbyMetro: String = "Metro Center (0.4 km)",
    val nearbyCollege: String = "State University (1.2 km)"
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val senderRole: String,
    val receiverName: String,
    val propertyId: Int,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSeen: Boolean = false,
    val isOutgoing: Boolean = true, // simulated outgoing from current renter
    val isTyping: Boolean = false
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val propertyId: Int
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: String // "Chat", "System", "Favorite", "Recommendation"
)

// ==========================================
// 2. DATA ACCESS OBJECTS (DAOs)
// ==========================================

@Dao
interface RentMapDao {
    
    // Properties
    @Query("SELECT * FROM properties WHERE isFraudFlagged = 0 ORDER BY id DESC")
    fun getActiveProperties(): Flow<List<PropertyEntity>>
    
    @Query("SELECT * FROM properties ORDER BY id DESC")
    fun getAllPropertiesAdmin(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getPropertyById(id: Int): PropertyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperty(property: PropertyEntity): Long

    @Update
    suspend fun updateProperty(property: PropertyEntity)

    @Delete
    suspend fun deleteProperty(property: PropertyEntity)
    
    @Query("UPDATE properties SET isFraudFlagged = :flagged WHERE id = :id")
    suspend fun updateFraudStatus(id: Int, flagged: Boolean)

    // Favorites
    @Query("SELECT * FROM favorites")
    fun getFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE propertyId = :propertyId")
    suspend fun removeFavorite(propertyId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE propertyId = :propertyId)")
    suspend fun isFavorite(propertyId: Int): Boolean

    // Messages
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getMessageFlow(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE propertyId = :propertyId ORDER BY timestamp ASC")
    fun getMessagesForProperty(propertyId: Int): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity): Long
    
    @Query("UPDATE messages SET isSeen = 1 WHERE propertyId = :propertyId")
    suspend fun markMessagesAsSeen(propertyId: Int)

    // User Session Mocking
    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)
    
    @Query("DELETE FROM notifications")
    suspend fun clearAllNotifications()
}

// ==========================================
// 3. ROOM DATABASE DEF
// ==========================================

@Database(
    entities = [
        UserEntity::class,
        PropertyEntity::class,
        MessageEntity::class,
        FavoriteEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RentMapDatabase : RoomDatabase() {
    abstract fun rentMapDao(): RentMapDao

    companion object {
        @Volatile
        private var INSTANCE: RentMapDatabase? = null

        fun getDatabase(context: Context): RentMapDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RentMapDatabase::class.java,
                    "rentmap_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
