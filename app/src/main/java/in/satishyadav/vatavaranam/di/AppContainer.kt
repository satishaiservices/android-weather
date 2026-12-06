package `in`.satishyadav.vatavaranam.di

import android.content.Context
import `in`.satishyadav.vatavaranam.data.local.VatavaranamDatabase
import `in`.satishyadav.vatavaranam.data.location.AndroidLocationProvider
import `in`.satishyadav.vatavaranam.data.remote.NetworkClientFactory
import `in`.satishyadav.vatavaranam.data.repository.WeatherRepositoryImpl
import `in`.satishyadav.vatavaranam.domain.repository.WeatherRepository
import `in`.satishyadav.vatavaranam.domain.usecase.ManageSavedLocationsUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.ObserveWeatherUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.RefreshWeatherUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.SearchLocationsUseCase
import `in`.satishyadav.vatavaranam.ui.theme.DayNightScheduler
import `in`.satishyadav.vatavaranam.ui.theme.ThemePreferencesRepository

/**
 * Lightweight standalone dependency container requiring zero external DI codegen servers.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val themePreferencesRepository: ThemePreferencesRepository by lazy {
        ThemePreferencesRepository(appContext)
    }

    val dayNightScheduler: DayNightScheduler by lazy {
        DayNightScheduler(appContext)
    }

    val database: VatavaranamDatabase by lazy {
        VatavaranamDatabase.build(appContext)
    }

    val locationProvider: AndroidLocationProvider by lazy {
        AndroidLocationProvider(appContext)
    }

    private val forecastApi by lazy { NetworkClientFactory.createForecastApi() }
    private val geocodingApi by lazy { NetworkClientFactory.createGeocodingApi() }

    val weatherRepository: WeatherRepository by lazy {
        WeatherRepositoryImpl(
            context = appContext,
            forecastApi = forecastApi,
            geocodingApi = geocodingApi,
            weatherDao = database.weatherDao(),
            savedLocationDao = database.savedLocationDao()
        )
    }

    val observeWeatherUseCase: ObserveWeatherUseCase by lazy {
        ObserveWeatherUseCase(weatherRepository)
    }

    val refreshWeatherUseCase: RefreshWeatherUseCase by lazy {
        RefreshWeatherUseCase(weatherRepository)
    }

    val searchLocationsUseCase: SearchLocationsUseCase by lazy {
        SearchLocationsUseCase(weatherRepository)
    }

    val manageSavedLocationsUseCase: ManageSavedLocationsUseCase by lazy {
        ManageSavedLocationsUseCase(weatherRepository)
    }
}
