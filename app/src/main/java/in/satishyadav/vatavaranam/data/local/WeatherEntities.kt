package `in`.satishyadav.vatavaranam.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val admin1: String,
    val country: String,
    val countryCode: String,
    val latitude: Double,
    val longitude: Double,
    val isCurrentGps: Boolean,
    val sortOrder: Int,
    val addedAt: Long
) {
    fun toDomain(): SavedLocation = SavedLocation(
        id = id,
        name = name,
        admin1 = admin1,
        country = country,
        countryCode = countryCode,
        latitude = latitude,
        longitude = longitude,
        isCurrentGps = isCurrentGps,
        sortOrder = sortOrder,
        addedAt = addedAt
    )

    companion object {
        fun fromDomain(location: SavedLocation): SavedLocationEntity = SavedLocationEntity(
            id = location.id,
            name = location.name,
            admin1 = location.admin1,
            country = location.country,
            countryCode = location.countryCode,
            latitude = location.latitude,
            longitude = location.longitude,
            isCurrentGps = location.isCurrentGps,
            sortOrder = location.sortOrder,
            addedAt = if (location.addedAt > 0L) location.addedAt else System.currentTimeMillis()
        )
    }
}

@Entity(tableName = "cached_weather")
data class CachedWeatherEntity(
    @PrimaryKey val locationKey: String,
    val forecastJson: String,
    val airQualityJson: String?,
    val updatedAtEpochMillis: Long
)
