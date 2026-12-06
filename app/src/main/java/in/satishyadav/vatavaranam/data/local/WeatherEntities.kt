package `in`.satishyadav.vatavaranam.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val cacheKey: String = ACTIVE_KEY,
    val locationName: String,
    val regionLabel: String,
    val latitude: Double,
    val longitude: Double,
    val snapshotJson: String,
    val updatedAtEpochMillis: Long
) {
    companion object {
        const val ACTIVE_KEY = "active_weather"
    }
}

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val isPrimary: Boolean,
    val createdAtEpochMillis: Long
)
