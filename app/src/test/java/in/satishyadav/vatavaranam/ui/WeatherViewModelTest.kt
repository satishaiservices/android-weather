package `in`.satishyadav.vatavaranam.ui

import android.content.Context
import androidx.room.Room
import `in`.satishyadav.vatavaranam.data.local.UnitPreferencesRepository
import `in`.satishyadav.vatavaranam.data.local.VatavaranamDatabase
import `in`.satishyadav.vatavaranam.data.location.DeviceLocationProvider
import `in`.satishyadav.vatavaranam.data.remote.NetworkClientFactory
import `in`.satishyadav.vatavaranam.data.repository.WeatherRepositoryImpl
import `in`.satishyadav.vatavaranam.domain.usecase.ManageSavedLocationsUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.ObserveWeatherUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.RefreshWeatherUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.SearchCitiesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class WeatherViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var context: Context
    private lateinit var database: VatavaranamDatabase
    private lateinit var forecastServer: MockWebServer
    private lateinit var airQualityServer: MockWebServer
    private lateinit var geocodingServer: MockWebServer
    private lateinit var viewModel: WeatherViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        context = RuntimeEnvironment.getApplication()
        database = Room.inMemoryDatabaseBuilder(context, VatavaranamDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        forecastServer = MockWebServer().apply { start() }
        airQualityServer = MockWebServer().apply { start() }
        geocodingServer = MockWebServer().apply { start() }

        forecastServer.enqueue(MockResponse().setResponseCode(503))
        airQualityServer.enqueue(MockResponse().setResponseCode(503))

        val repo = WeatherRepositoryImpl(
            context = context,
            forecastApi = NetworkClientFactory.createForecastApi(forecastServer.url("/").toString()),
            airQualityApi = NetworkClientFactory.createAirQualityApi(airQualityServer.url("/").toString()),
            geocodingApi = NetworkClientFactory.createGeocodingApi(geocodingServer.url("/").toString()),
            savedLocationDao = database.savedLocationDao(),
            weatherCacheDao = database.weatherCacheDao(),
            ioDispatcher = testDispatcher
        )

        viewModel = WeatherViewModel(
            weatherRepository = repo,
            observeWeatherUseCase = ObserveWeatherUseCase(repo),
            refreshWeatherUseCase = RefreshWeatherUseCase(repo),
            searchCitiesUseCase = SearchCitiesUseCase(repo),
            manageSavedLocationsUseCase = ManageSavedLocationsUseCase(repo),
            unitPreferencesRepository = UnitPreferencesRepository(context),
            locationProvider = DeviceLocationProvider(context)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        database.close()
        forecastServer.shutdown()
        airQualityServer.shutdown()
        geocodingServer.shutdown()
    }

    @Test
    fun `debounces geocoding search queries by 350ms and populates results`() = runTest(testDispatcher) {
        val collectJob = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        geocodingServer.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "results": [
                    {
                      "id": 1275339,
                      "name": "Mumbai",
                      "latitude": 19.07283,
                      "longitude": 72.88261,
                      "country": "India",
                      "country_code": "IN",
                      "admin1": "Maharashtra"
                    }
                  ]
                }
                """.trimIndent()
            )
        )

        viewModel.onSearchQueryChanged("Mu")
        advanceTimeBy(150)
        viewModel.onSearchQueryChanged("Mumbai")
        advanceTimeBy(400)
        advanceUntilIdle()

        assertEquals(1, geocodingServer.requestCount)
        assertEquals("Mumbai", viewModel.uiState.value.searchResults.first().name)
        collectJob.cancel()
    }

    @Test
    fun `emits snackbar event when GPS location is unavailable without crashing`() = runTest(testDispatcher) {
        val collectJob = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        var emittedMessage: String? = null
        val snackbarJob = backgroundScope.launch {
            emittedMessage = viewModel.snackbarEvents.first()
        }

        viewModel.useCurrentGpsLocation()
        advanceUntilIdle()

        assertTrue(emittedMessage?.contains("GPS location unavailable") == true)
        snackbarJob.cancel()
        collectJob.cancel()
    }
}
