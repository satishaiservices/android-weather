package `in`.satishyadav.vatavaranam.domain.model

import java.util.Locale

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

enum class AqiCategory(val label: String) {
    GOOD("Good"),
    MODERATE("Moderate"),
    UNHEALTHY_FOR_SENSITIVE_GROUPS("Unhealthy for Sensitive Groups"),
    UNHEALTHY("Unhealthy"),
    VERY_UNHEALTHY("Very Unhealthy"),
    HAZARDOUS("Hazardous");

    companion object {
        fun fromUsAqi(usAqi: Int): AqiCategory = when {
            usAqi <= 50 -> GOOD
            usAqi <= 100 -> MODERATE
            usAqi <= 150 -> UNHEALTHY_FOR_SENSITIVE_GROUPS
            usAqi <= 200 -> UNHEALTHY
            usAqi <= 300 -> VERY_UNHEALTHY
            else -> HAZARDOUS
        }
    }
}

data class AirQualityInfo(
    val usAqi: Int,
    val europeanAqi: Int,
    val pm10: Double,
    val pm25: Double,
    val carbonMonoxide: Double,
    val nitrogenDioxide: Double,
    val sulphurDioxide: Double,
    val ozone: Double
) {
    val category: AqiCategory
        get() = AqiCategory.fromUsAqi(usAqi)
}

data class CurrentWeather(
    val time: String,
    val temperatureC: Double,
    val relativeHumidityPercent: Int,
    val apparentTemperatureC: Double,
    val isDay: Boolean,
    val precipitationMm: Double,
    val rainMm: Double,
    val showersMm: Double,
    val snowfallCm: Double,
    val weatherCode: Int,
    val cloudCoverPercent: Int,
    val pressureMslHpa: Double,
    val surfacePressureHpa: Double,
    val windSpeedKmh: Double,
    val windDirectionDegrees: Int,
    val windGustsKmh: Double
) {
    val condition: WeatherCondition
        get() = WeatherCondition.fromWmoCode(weatherCode)
}

data class HourlyForecast(
    val time: String,
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val precipitationProbabilityPercent: Int,
    val precipitationMm: Double,
    val weatherCode: Int,
    val visibilityMeters: Double,
    val uvIndex: Double,
    val isDay: Boolean
)

data class DailyForecast(
    val date: String,
    val weatherCode: Int,
    val tempMaxC: Double,
    val tempMinC: Double,
    val apparentTempMaxC: Double,
    val apparentTempMinC: Double,
    val sunrise: String,
    val sunset: String,
    val uvIndexMax: Double,
    val precipitationSumMm: Double,
    val precipitationProbabilityMaxPercent: Int,
    val windSpeedMaxKmh: Double
)

data class SavedLocation(
    val id: Long = 0,
    val name: String,
    val admin1: String = "",
    val country: String = "",
    val countryCode: String = "",
    val latitude: Double,
    val longitude: Double,
    val isCurrentGps: Boolean = false,
    val sortOrder: Int = 0,
    val addedAt: Long = 0L
) {
    val locationKey: String
        get() = buildLocationKey(latitude, longitude)

    val subtitle: String
        get() = listOf(admin1, country).filter { it.isNotBlank() }.joinToString(", ")

    val flagEmoji: String
        get() = GeocodedCity.countryCodeToFlagEmoji(countryCode)

    companion object {
        fun buildLocationKey(latitude: Double, longitude: Double): String =
            String.format(Locale.US, "%.4f,%.4f", latitude, longitude)

        val DEFAULT_NEW_DELHI = SavedLocation(
            id = 0,
            name = "New Delhi",
            admin1 = "Delhi",
            country = "India",
            countryCode = "IN",
            latitude = 28.6139,
            longitude = 77.2090,
            isCurrentGps = false,
            sortOrder = 0,
            addedAt = 0L
        )
    }
}

data class GeocodedCity(
    val id: Long,
    val name: String,
    val admin1: String = "",
    val country: String = "",
    val countryCode: String = "",
    val latitude: Double,
    val longitude: Double
) {
    val subtitle: String
        get() = listOf(admin1, country).filter { it.isNotBlank() }.joinToString(", ")

    val flagEmoji: String
        get() = countryCodeToFlagEmoji(countryCode)

    fun toSavedLocation(sortOrder: Int = 0, addedAt: Long = System.currentTimeMillis()): SavedLocation =
        SavedLocation(
            name = name,
            admin1 = admin1,
            country = country,
            countryCode = countryCode,
            latitude = latitude,
            longitude = longitude,
            isCurrentGps = false,
            sortOrder = sortOrder,
            addedAt = addedAt
        )

    companion object {
        fun countryCodeToFlagEmoji(countryCode: String): String {
            val normalized = countryCode.trim().uppercase(Locale.US)
            if (normalized.length != 2 || normalized.any { it !in 'A'..'Z' }) {
                return ""
            }
            val first = Character.codePointAt(normalized, 0) - 'A'.code + 0x1F1E6
            val second = Character.codePointAt(normalized, 1) - 'A'.code + 0x1F1E6
            return String(Character.toChars(first)) + String(Character.toChars(second))
        }
    }
}

data class WeatherReport(
    val location: SavedLocation,
    val timezone: String,
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val airQuality: AirQualityInfo?,
    val updatedAtEpochMillis: Long,
    val isFromCache: Boolean = false
)
