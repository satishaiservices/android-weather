package `in`.satishyadav.vatavaranam.domain.util

import `in`.satishyadav.vatavaranam.domain.model.AqiCategory
import `in`.satishyadav.vatavaranam.domain.model.GeocodedCity
import org.junit.Assert.assertEquals
import org.junit.Test

class UnitConverterTest {

    @Test
    fun `bidirectional celsius and fahrenheit conversions are accurate`() {
        assertEquals(32.0, UnitConverter.celsiusToFahrenheit(0.0), 0.001)
        assertEquals(212.0, UnitConverter.celsiusToFahrenheit(100.0), 0.001)
        assertEquals(0.0, UnitConverter.fahrenheitToCelsius(32.0), 0.001)
        assertEquals(100.0, UnitConverter.fahrenheitToCelsius(212.0), 0.001)
        assertEquals("77°F", UnitConverter.formatTemperature(25.0, TemperatureUnit.FAHRENHEIT))
        assertEquals("25°C", UnitConverter.formatTemperature(25.0, TemperatureUnit.CELSIUS))
    }

    @Test
    fun `bidirectional wind speed and pressure conversions are accurate`() {
        val mph = UnitConverter.kmhToMph(100.0)
        assertEquals(62.1371, mph, 0.001)
        assertEquals(100.0, UnitConverter.mphToKmh(mph), 0.001)
        assertEquals("62 mph", UnitConverter.formatWindSpeed(100.0, WindSpeedUnit.MPH))
        assertEquals("100 km/h", UnitConverter.formatWindSpeed(100.0, WindSpeedUnit.KMH))

        val inHg = UnitConverter.hpaToInHg(1013.25)
        assertEquals(29.92, inHg, 0.01)
        assertEquals(1013.25, UnitConverter.inHgToHpa(inHg), 0.01)
        assertEquals("29.92 inHg", UnitConverter.formatPressure(1013.25, PressureUnit.INHG))
        assertEquals("1013 hPa", UnitConverter.formatPressure(1013.25, PressureUnit.HPA))
    }

    @Test
    fun `AQI category classifies all US AQI health boundary transitions`() {
        assertEquals(AqiCategory.GOOD, AqiCategory.fromUsAqi(0))
        assertEquals(AqiCategory.GOOD, AqiCategory.fromUsAqi(50))
        assertEquals(AqiCategory.MODERATE, AqiCategory.fromUsAqi(51))
        assertEquals(AqiCategory.MODERATE, AqiCategory.fromUsAqi(100))
        assertEquals(AqiCategory.UNHEALTHY_FOR_SENSITIVE_GROUPS, AqiCategory.fromUsAqi(101))
        assertEquals(AqiCategory.UNHEALTHY_FOR_SENSITIVE_GROUPS, AqiCategory.fromUsAqi(150))
        assertEquals(AqiCategory.UNHEALTHY, AqiCategory.fromUsAqi(151))
        assertEquals(AqiCategory.UNHEALTHY, AqiCategory.fromUsAqi(200))
        assertEquals(AqiCategory.VERY_UNHEALTHY, AqiCategory.fromUsAqi(201))
        assertEquals(AqiCategory.VERY_UNHEALTHY, AqiCategory.fromUsAqi(300))
        assertEquals(AqiCategory.HAZARDOUS, AqiCategory.fromUsAqi(301))
        assertEquals(AqiCategory.HAZARDOUS, AqiCategory.fromUsAqi(500))
    }

    @Test
    fun `countryCodeToFlagEmoji converts ISO alpha-2 codes and ignores invalid codes`() {
        assertEquals("🇮🇳", GeocodedCity.countryCodeToFlagEmoji("IN"))
        assertEquals("🇮🇳", GeocodedCity.countryCodeToFlagEmoji("in"))
        assertEquals("🇺🇸", GeocodedCity.countryCodeToFlagEmoji("US"))
        assertEquals("", GeocodedCity.countryCodeToFlagEmoji(""))
        assertEquals("", GeocodedCity.countryCodeToFlagEmoji("IND"))
    }
}
