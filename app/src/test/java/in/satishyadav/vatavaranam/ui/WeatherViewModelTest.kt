package `in`.satishyadav.vatavaranam.ui

import android.content.Context
import androidx.room.Room
import `in`.satishyadav.vatavaranam.data.local.UnitPreferencesRepository
import `in`.satishyadav.vatavaranam.data.local.VatavaranamDatabase
import `in`.satishyadav.vatavaranam.data.location.DeviceLocationProvider
import `in`.satishyadav.vatavaranam.data.remote.AirQualityApi
import `in`.satishyadav.vatavaranam.data.remote.ForecastApi
import `in`.satishyadav.vatavaranam.data.remote.GeocodingApi
import `in`.satishyadav.vatavaranam.data.remote.dto.AirQualityResponseDto
import `in`.satishyadav.vatavaranam.data.remote.dto.CurrentAirQualityDto
import `in`.satishyadav.vatavaranam.data.remote.dto.CurrentWeatherDto
import `in`.satishyadav.vatavaranam.data.remote.dto.ForecastResponseDto
import `in`.satishyadav.vatavaranam.data.remote.dto.GeocodingResponseDto
import `in`.satishyadav.vatavaranam.data.remote.dto.GeocodingResultDto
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
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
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
    private var geocodingCallCount = 0
    private lateinit var viewModel: WeatherViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        context = RuntimeEnvironment.getApplication()
        database = Room.inMemoryDatabaseBuilder(context, VatavaranamDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        geocodingCallCount = 0

        val fakeForecastApi = object : ForecastApi {
            override suspend fun getForecast(
                latitude: Double,
                longitude: Double,
                current: String,
                hourly: String,
                daily: String,
                timezone: String,
                forecastDays: Int
            ): ForecastResponseDto = ForecastResponseDto(
                latitude = latitude,
                longitude = longitude,
                current = CurrentWeatherDto(
                    time = "2026-12-06T15:00",
                    temperature2m = 25.0
                )
            )
        }

        val fakeAirQualityApi = object : AirQualityApi {
            override suspend fun getAirQuality(
                latitude: Double,
                longitude: Double,
                current: String,
                timezone: String
            ): AirQualityResponseDto = AirQualityResponseDto(
                latitude = latitude,
                longitude = longitude,
                current = CurrentAirQualityDto(usAqi = 75)
            )
        }

        val fakeGeocodingApi = object : GeocodingApi {
            override suspend fun searchCities(
                name: String,
                count: Int,
                language: String,
                format: String
            ): GeocodingResponseDto {
                geocodingCallCount++
                return GeocodingResponseDto(
                    results = listOf(
                        GeocodingResultDto(
                            id = 1275339,
                            name = name,
                            latitude = 19.07283,
                            longitude = 72.88261,
                            country = "India",
                            countryCode = "IN",
                            admin1 = "Maharashtra"
                        )
                    )
                )
            }
        }

        val repo = WeatherRepositoryImpl(
            context = context,
            forecastApi = fakeForecastApi,
            airQualityApi = fakeAirQualityApi,
            geocodingApi = fakeGeocodingApi,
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
    }

    @Test
    fun `debounces geocoding search queries by 350ms and populates results`() = runTest(testDispatcher) {
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        viewModel.onSearchQueryChanged("Mu")
        runCurrent()
        advanceTimeBy(150)
        runCurrent()
        assertEquals(0, geocodingCallCount)

        viewModel.onSearchQueryChanged("Mumbai")
        runCurrent()
        advanceTimeBy(400)
        advanceUntilIdle()

        assertEquals(1, geocodingCallCount)
        assertEquals("Mumbai", viewModel.uiState.value.searchResults.first().name)
        collectJob.cancel()
    }

    @Test
    fun `emits snackbar event when GPS location is unavailable without crashing`() = runTest(testDispatcher) {
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        var emittedMessage: String? = null
        val snackbarJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            emittedMessage = viewModel.snackbarEvents.first()
        }

        viewModel.useCurrentGpsLocation()
        advanceUntilIdle()

        assertTrue(
            "Expected GPS unavailable snackbar, got: $emittedMessage",
            emittedMessage?.contains("GPS location unavailable") == true
        )
        snackbarJob.cancel()
        collectJob.cancel()
    }
}
