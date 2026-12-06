package `in`.satishyadav.vatavaranam.domain.util

import java.util.Locale
import kotlin.math.roundToInt

enum class TemperatureUnit(val symbol: String, val label: String) {
    CELSIUS("°C", "Celsius (°C)"),
    FAHRENHEIT("°F", "Fahrenheit (°F)");

    companion object {
        fun fromStoredName(name: String?): TemperatureUnit =
            entries.firstOrNull { it.name == name } ?: CELSIUS
    }
}

enum class WindSpeedUnit(val symbol: String, val label: String) {
    KMH("km/h", "Kilometers/hour (km/h)"),
    MPH("mph", "Miles/hour (mph)");

    companion object {
        fun fromStoredName(name: String?): WindSpeedUnit =
            entries.firstOrNull { it.name == name } ?: KMH
    }
}

enum class PressureUnit(val symbol: String, val label: String) {
    HPA("hPa", "Hectopascals (hPa)"),
    INHG("inHg", "Inches of mercury (inHg)");

    companion object {
        fun fromStoredName(name: String?): PressureUnit =
            entries.firstOrNull { it.name == name } ?: HPA
    }
}

data class UnitPreferences(
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val windSpeedUnit: WindSpeedUnit = WindSpeedUnit.KMH,
    val pressureUnit: PressureUnit = PressureUnit.HPA
)

/**
 * Pure unit conversion and formatting helpers for temperature, wind speed, and barometric pressure.
 */
object UnitConverter {

    private const val KMH_TO_MPH_FACTOR = 0.621371
    private const val HPA_TO_INHG_FACTOR = 0.02953

    fun celsiusToFahrenheit(celsius: Double): Double = (celsius * 9.0 / 5.0) + 32.0

    fun fahrenheitToCelsius(fahrenheit: Double): Double = (fahrenheit - 32.0) * 5.0 / 9.0

    fun convertTemperature(celsius: Double, unit: TemperatureUnit): Double = when (unit) {
        TemperatureUnit.CELSIUS -> celsius
        TemperatureUnit.FAHRENHEIT -> celsiusToFahrenheit(celsius)
    }

    fun formatTemperature(celsius: Double, unit: TemperatureUnit, includeSymbol: Boolean = true): String {
        val value = convertTemperature(celsius, unit).roundToInt()
        return if (includeSymbol) "$value${unit.symbol}" else "$value°"
    }

    fun kmhToMph(kmh: Double): Double = kmh * KMH_TO_MPH_FACTOR

    fun mphToKmh(mph: Double): Double = mph / KMH_TO_MPH_FACTOR

    fun convertWindSpeed(kmh: Double, unit: WindSpeedUnit): Double = when (unit) {
        WindSpeedUnit.KMH -> kmh
        WindSpeedUnit.MPH -> kmhToMph(kmh)
    }

    fun formatWindSpeed(kmh: Double, unit: WindSpeedUnit): String {
        val value = convertWindSpeed(kmh, unit).roundToInt()
        return "$value ${unit.symbol}"
    }

    fun hpaToInHg(hpa: Double): Double = hpa * HPA_TO_INHG_FACTOR

    fun inHgToHpa(inHg: Double): Double = inHg / HPA_TO_INHG_FACTOR

    fun convertPressure(hpa: Double, unit: PressureUnit): Double = when (unit) {
        PressureUnit.HPA -> hpa
        PressureUnit.INHG -> hpaToInHg(hpa)
    }

    fun formatPressure(hpa: Double, unit: PressureUnit): String = when (unit) {
        PressureUnit.HPA -> "${hpa.roundToInt()} ${unit.symbol}"
        PressureUnit.INHG -> String.format(Locale.US, "%.2f %s", hpaToInHg(hpa), unit.symbol)
    }
}
