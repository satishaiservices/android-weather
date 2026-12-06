package `in`.satishyadav.vatavaranam.ui.components.weather_icons

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WmoWeatherMapperTest {

    @Test
    fun `clear and partly cloudy codes switch visual type between day and night`() {
        assertEquals(WeatherVisualType.CLEAR_DAY, WmoWeatherMapper.map(0, isDay = true).visualType)
        assertEquals(WeatherVisualType.CLEAR_NIGHT, WmoWeatherMapper.map(0, isDay = false).visualType)

        assertEquals(WeatherVisualType.CLEAR_DAY, WmoWeatherMapper.map(1, isDay = true).visualType)
        assertEquals(WeatherVisualType.CLEAR_NIGHT, WmoWeatherMapper.map(1, isDay = false).visualType)

        assertEquals(WeatherVisualType.PARTLY_CLOUDY_DAY, WmoWeatherMapper.map(2, isDay = true).visualType)
        assertEquals(WeatherVisualType.PARTLY_CLOUDY_NIGHT, WmoWeatherMapper.map(2, isDay = false).visualType)
    }

    @Test
    fun `all specified WMO groups map to expected WeatherVisualType and labels`() {
        assertEquals(WeatherVisualType.OVERCAST, WmoWeatherMapper.map(3, isDay = true).visualType)
        assertEquals("Overcast", WmoWeatherMapper.map(3, isDay = true).label)

        listOf(45, 48).forEach { code ->
            assertEquals(WeatherVisualType.FOG, WmoWeatherMapper.map(code, isDay = true).visualType)
        }
        assertEquals("Dense Fog", WmoWeatherMapper.map(48, isDay = false).label)

        listOf(51, 53, 55, 56, 57).forEach { code ->
            assertEquals(WeatherVisualType.DRIZZLE, WmoWeatherMapper.map(code, isDay = true).visualType)
        }

        listOf(61, 63, 80, 81).forEach { code ->
            assertEquals(WeatherVisualType.RAIN_LIGHT_MODERATE, WmoWeatherMapper.map(code, isDay = true).visualType)
        }

        listOf(65, 66, 67, 82).forEach { code ->
            assertEquals(WeatherVisualType.RAIN_HEAVY, WmoWeatherMapper.map(code, isDay = false).visualType)
        }

        listOf(71, 73, 75, 77, 85, 86).forEach { code ->
            assertEquals(WeatherVisualType.SNOW, WmoWeatherMapper.map(code, isDay = true).visualType)
        }

        listOf(95, 96, 99).forEach { code ->
            assertEquals(WeatherVisualType.THUNDERSTORM, WmoWeatherMapper.map(code, isDay = false).visualType)
        }
        assertEquals("Thunderstorm with Hail", WmoWeatherMapper.map(99, isDay = true).label)
    }

    @Test
    fun `every WMO weather code from 0 to 99 returns a non-blank label`() {
        for (code in 0..99) {
            val dayResult = WmoWeatherMapper.map(code, isDay = true)
            val nightResult = WmoWeatherMapper.map(code, isDay = false)
            assertTrue("Blank label for code $code (day)", dayResult.label.isNotBlank())
            assertTrue("Blank label for code $code (night)", nightResult.label.isNotBlank())
        }
    }
}
