package `in`.satishyadav.vatavaranam.data.remote

import `in`.satishyadav.vatavaranam.domain.model.AqiCategory
import `in`.satishyadav.vatavaranam.domain.model.WeatherCondition
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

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
    fun `forecast API injects exact User-Agent header and parses Open-Meteo payload`() = runTest {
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
                        "precipitation": 0.0,
                        "rain": 0.0,
                        "showers": 0.0,
                        "snowfall": 0.0,
                        "weather_code": 2,
                        "cloud_cover": 25,
                        "pressure_msl": 1016.1,
                        "surface_pressure": 992.4,
                        "wind_speed_10m": 8.4,
                        "wind_direction_10m": 290,
                        "wind_gusts_10m": 14.2
                      },
                      "hourly": {
                        "time": ["2026-12-06T14:00", "2026-12-06T15:00"],
                        "temperature_2m": [24.6, 25.1],
                        "apparent_temperature": [23.9, 24.4],
                        "precipitation_probability": [5, 0],
                        "precipitation": [0.0, 0.0],
                        "weather_code": [2, 1],
                        "visibility": [10000.0, 12000.0],
                        "uv_index": [4.2, 3.1],
                        "is_day": [1, 1]
                      },
                      "daily": {
                        "time": ["2026-12-06"],
                        "weather_code": [2],
                        "temperature_2m_max": [26.0],
                        "temperature_2m_min": [13.5],
                        "apparent_temperature_max": [25.5],
                        "apparent_temperature_min": [12.0],
                        "sunrise": ["2026-12-06T07:01"],
                        "sunset": ["2026-12-06T17:25"],
                        "uv_index_max": [5.4],
                        "precipitation_sum": [0.0],
                        "precipitation_probability_max": [10],
                        "wind_speed_10m_max": [14.0]
                      }
                    }
                    """.trimIndent()
                )
        )

        val api = NetworkClientFactory.createForecastApi(baseUrl = server.url("/").toString())
        val response = api.getForecast(latitude = 28.6139, longitude = 77.2090)

        val recorded = server.takeRequest()
        assertEquals(NetworkClientFactory.USER_AGENT, recorded.getHeader("User-Agent"))

        assertNotNull(response.current)
        assertEquals(24.6, response.current!!.temperature2m, 0.01)
        assertEquals(1016.1, response.current!!.pressureMsl, 0.01)
        assertEquals(WeatherCondition.PARTLY_CLOUDY, WeatherCondition.fromWmoCode(response.current!!.weatherCode))
        assertEquals(2, response.hourly!!.visibility.size)
        assertEquals(14.0, response.daily!!.windSpeed10mMax.first(), 0.01)
    }

    @Test
    fun `air quality API parses US AQI and pollutants`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "latitude": 28.6,
                      "longitude": 77.2,
                      "timezone": "Asia/Kolkata",
                      "current": {
                        "time": "2026-12-06T14:00",
                        "us_aqi": 118,
                        "european_aqi": 64,
                        "pm10": 68.4,
                        "pm2_5": 42.1,
                        "carbon_monoxide": 540.0,
                        "nitrogen_dioxide": 28.5,
                        "sulphur_dioxide": 9.2,
                        "ozone": 61.0
                      }
                    }
                    """.trimIndent()
                )
        )

        val api = NetworkClientFactory.createAirQualityApi(baseUrl = server.url("/").toString())
        val response = api.getAirQuality(latitude = 28.6139, longitude = 77.2090)

        val recorded = server.takeRequest()
        assertEquals(NetworkClientFactory.USER_AGENT, recorded.getHeader("User-Agent"))
        assertEquals(118, response.current!!.usAqi)
        assertEquals(
            AqiCategory.UNHEALTHY_FOR_SENSITIVE_GROUPS,
            AqiCategory.fromUsAqi(response.current!!.usAqi)
        )
        assertEquals(42.1, response.current!!.pm25, 0.01)
    }

    @Test
    fun `geocoding API parses Open-Meteo city search results with country_code`() = runTest {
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
                          "country_code": "IN",
                          "admin1": "Karnataka"
                        }
                      ]
                    }
                    """.trimIndent()
                )
        )

        val api = NetworkClientFactory.createGeocodingApi(baseUrl = server.url("/").toString())
        val response = api.searchCities(name = "Bengaluru")

        val recorded = server.takeRequest()
        assertEquals(NetworkClientFactory.USER_AGENT, recorded.getHeader("User-Agent"))
        assertEquals(1, response.results.size)
        assertEquals("Bengaluru", response.results.first().name)
        assertEquals("IN", response.results.first().countryCode)
    }

    @Test
    fun `HTTP 500 server error surfaces HttpException cleanly`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500).setBody("""{"error":true,"reason":"Internal error"}"""))

        val api = NetworkClientFactory.createForecastApi(baseUrl = server.url("/").toString())
        val result = runCatching { api.getForecast(latitude = 28.6139, longitude = 77.2090) }

        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull()
        assertTrue(exception is HttpException)
        assertEquals(500, (exception as HttpException).code())
    }

    @Test
    fun `socket timeout is handled gracefully without hanging`() = runTest {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))

        val fastTimeoutClient = OkHttpClient.Builder()
            .connectTimeout(250, TimeUnit.MILLISECONDS)
            .readTimeout(250, TimeUnit.MILLISECONDS)
            .addInterceptor(NetworkClientFactory.createUserAgentInterceptor())
            .build()

        val api = NetworkClientFactory.createForecastApi(
            baseUrl = server.url("/").toString(),
            client = fastTimeoutClient
        )
        val result = runCatching { api.getForecast(latitude = 28.6139, longitude = 77.2090) }

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is SocketTimeoutException)
    }
}
