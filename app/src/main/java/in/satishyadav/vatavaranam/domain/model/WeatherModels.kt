package `in`.satishyadav.vatavaranam.domain.model

import kotlinx.serialization.Serializable

/**
 * WMO Weather Interpretation Codes (WW) used by Open-Meteo.
 */
enum class WeatherCondition(val label: String) {
    CLEAR_SKY("Clear Sky"),
    MAINLY_CLEAR("Mainly Clear"),
    PARTLY_CLOUDY("Partly Cloudy"),
    OVERCAST("Overcast"),
    FOG("Foggy"),
    DRIZZLE("Drizzle"),
    RAIN("Rain"),
    FREEZING_RAIN("Freezing Rain"),
    SNOW("Snow"),
    RAIN_SHOWERS("Rain Showers"),
    THUNDERSTORM("Thunderstorm"),
    UNKNOWN("Atmospheric");

    companion object {
        fun fromWmoCode(code: Int): WeatherCondition = when (code) {
            0 -> CLEAR_SKY
            1 -> MAINLY_CLEAR
            2 -> PARTLY_CLOUDY
            3 -> OVERCAST
            45, 48 -> FOG
            51, 53, 55, 56, 57 -> DRIZZLE
            61, 63, 65 -> RAIN
            66, 67 -> FREEZING_RAIN
            71, 73, 75, 77, 85, 86 -> SNOW
            80, 81, 82 -> RAIN_SHOWERS
            95, 96, 99 -> THUNDERSTORM
            else -> UNKNOWN
        }
    }
}

@Serializable
data class LocationPoint(
    val latitude: Double,
    val longitude: Double,
    val displayName: String,
    val region: String = "",
    val country: String = ""
) {
    val subtitle: String
        get() = listOf(region, country).filter { it.isNotBlank() }.joinToString(", ")

    companion object {
        val DEFAULT_FALLBACK = LocationPoint(
            latitude = 28.6139,
            longitude = 77.2090,
            displayName = "New Delhi",
            region = "Delhi",
            country = "India"
        )
    }
}

@Serializable
data class HourlyForecast(
    val isoTime: String,
    val temperatureC: Double,
    val weatherCode: Int,
    val precipitationProbability: Int,
    val windSpeedKmh: Double
)

@Serializable
data class DailyForecast(
    val isoDate: String,
    val weatherCode: Int,
    val tempMaxC: Double,
    val tempMinC: Double,
    val precipitationProbabilityMax: Int,
    val uvIndexMax: Double,
    val sunriseIso: String,
    val sunsetIso: String
)

@Serializable
data class WeatherSnapshot(
    val locationName: String,
    val regionLabel: String,
    val latitude: Double,
    val longitude: Double,
    val currentTempC: Double,
    val apparentTempC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val surfacePressureHpa: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val uvIndex: Double,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val fetchedAtEpochMillis: Long
) {
    val condition: WeatherCondition
        get() = WeatherCondition.fromWmoCode(weatherCode)
}

data class SavedLocation(
    val id: Long = 0,
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val isPrimary: Boolean
) {
    fun toLocationPoint(): LocationPoint = LocationPoint(
        latitude = latitude,
        longitude = longitude,
        displayName = name,
        region = region,
        country = country
    )
}
