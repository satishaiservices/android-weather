package `in`.satishyadav.vatavaranam.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import `in`.satishyadav.vatavaranam.di.AppContainer
import `in`.satishyadav.vatavaranam.ui.WeatherScreen
import `in`.satishyadav.vatavaranam.ui.WeatherViewModel
import `in`.satishyadav.vatavaranam.ui.theme.ThemeFamily
import `in`.satishyadav.vatavaranam.ui.theme.ThemeMode
import kotlinx.serialization.Serializable

@Serializable
object WeatherHomeRoute

@Composable
fun VatavaranamNavHost(
    container: AppContainer,
    scheduledIsNight: Boolean,
    onSelectThemeFamily: (ThemeFamily) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = WeatherHomeRoute
    ) {
        composable<WeatherHomeRoute> {
            val weatherViewModel: WeatherViewModel = viewModel(
                factory = WeatherViewModel.Factory(
                    weatherRepository = container.weatherRepository,
                    observeWeatherUseCase = container.observeWeatherUseCase,
                    refreshWeatherUseCase = container.refreshWeatherUseCase,
                    searchCitiesUseCase = container.searchCitiesUseCase,
                    manageSavedLocationsUseCase = container.manageSavedLocationsUseCase,
                    unitPreferencesRepository = container.unitPreferencesRepository,
                    locationProvider = container.locationProvider
                )
            )
            WeatherScreen(
                viewModel = weatherViewModel,
                scheduledIsNight = scheduledIsNight,
                onSelectThemeFamily = onSelectThemeFamily,
                onSelectThemeMode = onSelectThemeMode
            )
        }
    }
}
