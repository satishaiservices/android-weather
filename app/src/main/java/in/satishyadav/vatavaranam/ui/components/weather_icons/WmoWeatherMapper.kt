package `in`.satishyadav.vatavaranam.ui.components.weather_icons

enum class WeatherVisualType {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY_DAY,
    PARTLY_CLOUDY_NIGHT,
    OVERCAST,
    FOG,
    DRIZZLE,
    RAIN_LIGHT_MODERATE,
    RAIN_HEAVY,
    SNOW,
    THUNDERSTORM
}

data class MappedWeatherCondition(
    val label: String,
    val visualType: WeatherVisualType
)

/**
 * Maps every Open-Meteo WMO weather_code (0..99) combined with [isDay] into a
 * human-readable condition label and a [WeatherVisualType].
 */
object WmoWeatherMapper {

    fun map(weatherCode: Int, isDay: Boolean): MappedWeatherCondition = when (weatherCode) {
        0 -> MappedWeatherCondition(
            label = "Clear Sky",
            visualType = if (isDay) WeatherVisualType.CLEAR_DAY else WeatherVisualType.CLEAR_NIGHT
        )
        1 -> MappedWeatherCondition(
            label = "Mainly Clear",
            visualType = if (isDay) WeatherVisualType.CLEAR_DAY else WeatherVisualType.CLEAR_NIGHT
        )
        2 -> MappedWeatherCondition(
            label = "Partly Cloudy",
            visualType = if (isDay) WeatherVisualType.PARTLY_CLOUDY_DAY else WeatherVisualType.PARTLY_CLOUDY_NIGHT
        )
        3 -> MappedWeatherCondition("Overcast", WeatherVisualType.OVERCAST)

        // Atmospheric obscurations & dust/haze (4..49)
        in 4..12 -> MappedWeatherCondition("Haze & Mist", WeatherVisualType.FOG)
        13, 17 -> MappedWeatherCondition("Distant Lightning", WeatherVisualType.THUNDERSTORM)
        in 14..16 -> MappedWeatherCondition("Distant Precipitation", WeatherVisualType.OVERCAST)
        18, 19 -> MappedWeatherCondition("Squalls", WeatherVisualType.OVERCAST)
        20, 21 -> MappedWeatherCondition("Recent Rain", WeatherVisualType.RAIN_LIGHT_MODERATE)
        22, 23, 24, 26 -> MappedWeatherCondition("Recent Snow", WeatherVisualType.SNOW)
        25 -> MappedWeatherCondition("Recent Showers", WeatherVisualType.RAIN_LIGHT_MODERATE)
        27 -> MappedWeatherCondition("Hail Showers", WeatherVisualType.THUNDERSTORM)
        28 -> MappedWeatherCondition("Recent Fog", WeatherVisualType.FOG)
        29 -> MappedWeatherCondition("Recent Thunderstorm", WeatherVisualType.THUNDERSTORM)
        in 30..35 -> MappedWeatherCondition("Duststorm", WeatherVisualType.FOG)
        in 36..39 -> MappedWeatherCondition("Blowing Snow", WeatherVisualType.SNOW)
        in 40..44, 46, 47, 49 -> MappedWeatherCondition("Fog", WeatherVisualType.FOG)
        45 -> MappedWeatherCondition("Foggy", WeatherVisualType.FOG)
        48 -> MappedWeatherCondition("Dense Fog", WeatherVisualType.FOG)

        // Drizzle (50..59)
        50, 51 -> MappedWeatherCondition("Light Drizzle", WeatherVisualType.DRIZZLE)
        52, 53 -> MappedWeatherCondition("Moderate Drizzle", WeatherVisualType.DRIZZLE)
        54, 55 -> MappedWeatherCondition("Dense Drizzle", WeatherVisualType.DRIZZLE)
        56 -> MappedWeatherCondition("Light Freezing Drizzle", WeatherVisualType.DRIZZLE)
        57 -> MappedWeatherCondition("Freezing Drizzle", WeatherVisualType.DRIZZLE)
        58, 59 -> MappedWeatherCondition("Drizzle & Rain", WeatherVisualType.DRIZZLE)

        // Rain (60..69)
        60, 61 -> MappedWeatherCondition("Light Rain", WeatherVisualType.RAIN_LIGHT_MODERATE)
        62, 63 -> MappedWeatherCondition("Moderate Rain", WeatherVisualType.RAIN_LIGHT_MODERATE)
        64, 65 -> MappedWeatherCondition("Heavy Rain", WeatherVisualType.RAIN_HEAVY)
        66 -> MappedWeatherCondition("Light Freezing Rain", WeatherVisualType.RAIN_HEAVY)
        67 -> MappedWeatherCondition("Freezing Rain", WeatherVisualType.RAIN_HEAVY)
        68, 69 -> MappedWeatherCondition("Rain & Snow", WeatherVisualType.RAIN_LIGHT_MODERATE)

        // Snow & ice crystals (70..79)
        70, 71 -> MappedWeatherCondition("Light Snowfall", WeatherVisualType.SNOW)
        72, 73 -> MappedWeatherCondition("Snowfall", WeatherVisualType.SNOW)
        74, 75 -> MappedWeatherCondition("Heavy Snowfall", WeatherVisualType.SNOW)
        76 -> MappedWeatherCondition("Ice Needles", WeatherVisualType.SNOW)
        77 -> MappedWeatherCondition("Snow Grains", WeatherVisualType.SNOW)
        78, 79 -> MappedWeatherCondition("Ice Crystals", WeatherVisualType.SNOW)

        // Showers (80..89)
        80 -> MappedWeatherCondition("Rain Showers", WeatherVisualType.RAIN_LIGHT_MODERATE)
        81 -> MappedWeatherCondition("Moderate Rain Showers", WeatherVisualType.RAIN_LIGHT_MODERATE)
        82 -> MappedWeatherCondition("Heavy Rain Showers", WeatherVisualType.RAIN_HEAVY)
        83, 84 -> MappedWeatherCondition("Sleet Showers", WeatherVisualType.RAIN_LIGHT_MODERATE)
        85 -> MappedWeatherCondition("Snow Showers", WeatherVisualType.SNOW)
        86 -> MappedWeatherCondition("Heavy Snow Showers", WeatherVisualType.SNOW)
        in 87..89 -> MappedWeatherCondition("Hail Showers", WeatherVisualType.RAIN_HEAVY)

        // Thunderstorms (90..99)
        in 90..94 -> MappedWeatherCondition("Thunderstorm", WeatherVisualType.THUNDERSTORM)
        95 -> MappedWeatherCondition("Thunderstorm", WeatherVisualType.THUNDERSTORM)
        96 -> MappedWeatherCondition("Thunderstorm with Light Hail", WeatherVisualType.THUNDERSTORM)
        97, 98 -> MappedWeatherCondition("Heavy Thunderstorm", WeatherVisualType.THUNDERSTORM)
        99 -> MappedWeatherCondition("Thunderstorm with Hail", WeatherVisualType.THUNDERSTORM)

        else -> MappedWeatherCondition(
            label = if (isDay) "Clear Sky" else "Clear Night",
            visualType = if (isDay) WeatherVisualType.CLEAR_DAY else WeatherVisualType.CLEAR_NIGHT
        )
    }
}
