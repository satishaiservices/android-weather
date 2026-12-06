package `in`.satishyadav.vatavaranam.domain.util

import `in`.satishyadav.vatavaranam.domain.model.AqiCategory
import `in`.satishyadav.vatavaranam.domain.model.GeocodedCity
import org.junit.Assert.assertEquals
import org.junit.Test

class UnitConverterAndModelTest {

    @Test
    fun `temperature conversion converts celsius to fahrenheit accurately`() {
        assertEquals(32.0, UnitConverter.celsiusToFahrenheit(0.0), 0.001)
        assertEquals(212.0, UnitConverter.celsiusToFahrenheit(100.0), 0.001)
        assertEquals("77°F", UnitConverter.formatTemperature(25.0, TemperatureUnit.FAHRENHEIT))
        assertEquals("25°C", UnitConverter.formatTemperature(25.0, TemperatureUnit.CELSIUS))
    }

    @Test
    fun `wind speed and pressure conversions produce expected units`() {
        assertEquals(62.1371, UnitConverter.kmhToMph(100.0), 0.001)
        assertEquals("62 mph", UnitConverter.formatWindSpeed(100.0, WindSpeedUnit.MPH))

        assertEquals(29.92, UnitConverter.hpaToInHg(1013.25), 0.01)
        assertEquals("29.92 inHg", UnitConverter.formatPressure(1013.25, PressureUnit.INHG))
        assertEquals("1013 hPa", UnitConverter.formatPressure(1013.25, PressureUnit.HPA))
    }

    @Test
    fun `AQI category classifies all US AQI health brackets`() {
        assertEquals(AqiCategory.GOOD, AqiCategory.fromUsAqi(25))
        assertEquals(AqiCategory.MODERATE, AqiCategory.fromUsAqi(75))
        assertEquals(AqiCategory.UNHEALTHY_FOR_SENSITIVE_GROUPS, AqiCategory.fromUsAqi(125))
        assertEquals(AqiCategory.UNHEALTHY, AqiCategory.fromUsAqi(175))
        assertEquals(AqiCategory.VERY_UNHEALTHY, AqiCategory.fromUsAqi(250))
        assertEquals(AqiCategory.HAZARDOUS, AqiCategory.fromUsAqi(350))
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
