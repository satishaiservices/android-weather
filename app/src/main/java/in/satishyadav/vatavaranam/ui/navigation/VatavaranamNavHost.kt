package `in`.satishyadav.vatavaranam.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import `in`.satishyadav.vatavaranam.di.AppContainer
import `in`.satishyadav.vatavaranam.ui.screens.home.WeatherHomeScreen
import `in`.satishyadav.vatavaranam.ui.screens.home.WeatherHomeViewModel
import `in`.satishyadav.vatavaranam.ui.screens.search.LocationSearchScreen
import `in`.satishyadav.vatavaranam.ui.screens.search.LocationSearchViewModel
import `in`.satishyadav.vatavaranam.ui.theme.ThemeFamily
import `in`.satishyadav.vatavaranam.ui.theme.ThemeMode
import kotlinx.serialization.Serializable

@Serializable
object WeatherHomeRoute

@Serializable
object LocationSearchRoute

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
            val homeViewModel: WeatherHomeViewModel = viewModel(
                factory = WeatherHomeViewModel.Factory(
                    observeWeatherUseCase = container.observeWeatherUseCase,
                    refreshWeatherUseCase = container.refreshWeatherUseCase,
                    manageSavedLocationsUseCase = container.manageSavedLocationsUseCase,
                    unitPreferencesRepository = container.unitPreferencesRepository,
                    locationProvider = container.locationProvider
                )
            )
            WeatherHomeScreen(
                viewModel = homeViewModel,
                scheduledIsNight = scheduledIsNight,
                onSelectThemeFamily = onSelectThemeFamily,
                onSelectThemeMode = onSelectThemeMode,
                onOpenSearch = { navController.navigate(LocationSearchRoute) }
            )
        }

        composable<LocationSearchRoute> {
            val searchViewModel: LocationSearchViewModel = viewModel(
                factory = LocationSearchViewModel.Factory(
                    searchCitiesUseCase = container.searchCitiesUseCase,
                    manageSavedLocationsUseCase = container.manageSavedLocationsUseCase
                )
            )
            LocationSearchScreen(
                viewModel = searchViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
