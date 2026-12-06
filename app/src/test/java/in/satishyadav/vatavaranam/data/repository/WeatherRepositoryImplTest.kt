package `in`.satishyadav.vatavaranam.data.repository

import android.content.Context
import androidx.room.Room
import `in`.satishyadav.vatavaranam.data.local.VatavaranamDatabase
import `in`.satishyadav.vatavaranam.data.remote.NetworkClientFactory
import `in`.satishyadav.vatavaranam.domain.model.GeocodedCity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class WeatherRepositoryImplTest {

    private lateinit var context: Context
    private lateinit var database: VatavaranamDatabase
    private lateinit var forecastServer: MockWebServer
    private lateinit var airQualityServer: MockWebServer
    private lateinit var geocodingServer: MockWebServer
    private lateinit var repository: WeatherRepositoryImpl

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        database = Room.inMemoryDatabaseBuilder(context, VatavaranamDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        forecastServer = MockWebServer().apply { start() }
        airQualityServer = MockWebServer().apply { start() }
        geocodingServer = MockWebServer().apply { start() }

        repository = WeatherRepositoryImpl(
            context = context,
            forecastApi = NetworkClientFactory.createForecastApi(forecastServer.url("/").toString()),
            airQualityApi = NetworkClientFactory.createAirQualityApi(airQualityServer.url("/").toString()),
            geocodingApi = NetworkClientFactory.createGeocodingApi(geocodingServer.url("/").toString()),
            savedLocationDao = database.savedLocationDao(),
            weatherCacheDao = database.weatherCacheDao()
        )
    }

    @After
    fun tearDown() {
        database.close()
        forecastServer.shutdown()
        airQualityServer.shutdown()
        geocodingServer.shutdown()
    }

    @Test
    fun `seeds New Delhi when database is empty and caches parallel forecast + AQI`() = runTest {
        val seeded = repository.ensureSeededOrResolvePrimaryLocation()
        assertEquals("New Delhi", seeded.name)
        assertEquals("India", seeded.country)
        assertEquals(28.6139, seeded.latitude, 0.0001)
        assertEquals(77.2090, seeded.longitude, 0.0001)

        forecastServer.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "latitude": 28.625,
                  "longitude": 77.25,
                  "timezone": "Asia/Kolkata",
                  "current": {
                    "time": "2026-12-06T14:45",
                    "temperature_2m": 25.0,
                    "relative_humidity_2m": 40,
                    "apparent_temperature": 24.5,
                    "is_day": 1,
                    "weather_code": 0
                  }
                }
                """.trimIndent()
            )
        )
        airQualityServer.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "latitude": 28.6,
                  "longitude": 77.2,
                  "timezone": "Asia/Kolkata",
                  "current": {
                    "us_aqi": 95,
                    "european_aqi": 52,
                    "pm10": 45.0,
                    "pm2_5": 28.0
                  }
                }
                """.trimIndent()
            )
        )

        val liveResult = repository.refreshWeather(seeded)
        assertTrue(liveResult.isSuccess)
        val report = liveResult.getOrThrow()
        assertFalse(report.isFromCache)
        assertEquals(25.0, report.current.temperatureC, 0.01)
        assertNotNull(report.airQuality)
        assertEquals(95, report.airQuality!!.usAqi)

        // Simulate offline failure -> seamless fallback to cached Room entry
        forecastServer.enqueue(MockResponse().setResponseCode(503))
        airQualityServer.enqueue(MockResponse().setResponseCode(503))

        val offlineResult = repository.refreshWeather(seeded)
        assertTrue(offlineResult.isSuccess)
        val cachedReport = offlineResult.getOrThrow()
        assertTrue(cachedReport.isFromCache)
        assertEquals(25.0, cachedReport.current.temperatureC, 0.01)
        assertEquals(95, cachedReport.airQuality!!.usAqi)
    }

    @Test
    fun `saved locations support pinning and reordering`() = runTest {
        val delhi = repository.ensureSeededOrResolvePrimaryLocation()
        val bengaluru = repository.saveCity(
            GeocodedCity(
                id = 1,
                name = "Bengaluru",
                admin1 = "Karnataka",
                country = "India",
                countryCode = "IN",
                latitude = 12.9719,
                longitude = 77.5937
            ),
            pinToTop = true
        )

        val afterPin = repository.observeSavedLocations().first()
        assertEquals(listOf("Bengaluru", "New Delhi"), afterPin.map { it.name })

        repository.pinLocation(delhi.id)
        val afterRepin = repository.observeSavedLocations().first()
        assertEquals(listOf("New Delhi", "Bengaluru"), afterRepin.map { it.name })

        repository.reorderLocations(listOf(bengaluru.id, delhi.id))
        val afterReorder = repository.observeSavedLocations().first()
        assertEquals(listOf("Bengaluru", "New Delhi"), afterReorder.map { it.name })
    }
}
