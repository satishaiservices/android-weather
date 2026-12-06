package `in`.satishyadav.vatavaranam.data.remote

import `in`.satishyadav.vatavaranam.domain.model.WeatherCondition
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class OpenMeteoApiTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `forecast API parses Open-Meteo response via kotlinx serialization`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "latitude": 28.625,
                      "longitude": 77.25,
                      "timezone": "Asia/Kolkata",
                      "current": {
                        "time": "2026-12-06T14:30",
                        "temperature_2m": 24.6,
                        "relative_humidity_2m": 42,
                        "apparent_temperature": 23.9,
                        "is_day": 1,
                        "weather_code": 2,
                        "surface_pressure": 1015.4,
                        "wind_speed_10m": 8.4
                      },
                      "hourly": {
                        "time": ["2026-12-06T14:00", "2026-12-06T15:00"],
                        "temperature_2m": [24.6, 25.1],
                        "weather_code": [2, 1],
                        "precipitation_probability": [5, 0],
                        "wind_speed_10m": [8.4, 9.0],
                        "uv_index": [4.2, 3.1]
                      },
                      "daily": {
                        "time": ["2026-12-06"],
                        "weather_code": [2],
                        "temperature_2m_max": [26.0],
                        "temperature_2m_min": [13.5],
                        "precipitation_probability_max": [10],
                        "uv_index_max": [5.4],
                        "sunrise": ["2026-12-06T07:01"],
                        "sunset": ["2026-12-06T17:25"]
                      }
                    }
                    """.trimIndent()
                )
        )

        val api = NetworkClientFactory.createForecastApi(
            baseUrl = server.url("/").toString()
        )

        val response = api.getForecast(latitude = 28.6139, longitude = 77.2090)
        assertNotNull(response.current)
        assertEquals(24.6, response.current!!.temperature2m, 0.01)
        assertEquals(42, response.current!!.relativeHumidity2m)
        assertEquals(WeatherCondition.PARTLY_CLOUDY, WeatherCondition.fromWmoCode(response.current!!.weatherCode))
        assertEquals(2, response.hourly!!.time.size)
        assertEquals(26.0, response.daily!!.temperature2mMax.first(), 0.01)
    }

    @Test
    fun `geocoding API parses Open-Meteo location search results`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "results": [
                        {
                          "id": 1277333,
                          "name": "Bengaluru",
                          "latitude": 12.97194,
                          "longitude": 77.59369,
                          "country": "India",
                          "admin1": "Karnataka"
                        }
                      ]
                    }
                    """.trimIndent()
                )
        )

        val api = NetworkClientFactory.createGeocodingApi(
            baseUrl = server.url("/").toString()
        )
        val response = api.searchLocations(query = "Bengaluru")
        assertEquals(1, response.results.size)
        assertEquals("Bengaluru", response.results.first().name)
        assertEquals("Karnataka", response.results.first().admin1)
    }
}
