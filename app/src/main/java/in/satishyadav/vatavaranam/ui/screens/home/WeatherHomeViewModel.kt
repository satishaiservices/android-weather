package `in`.satishyadav.vatavaranam.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.satishyadav.vatavaranam.data.location.AndroidLocationProvider
import `in`.satishyadav.vatavaranam.domain.model.WeatherSnapshot
import `in`.satishyadav.vatavaranam.domain.usecase.ManageSavedLocationsUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.ObserveWeatherUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.RefreshWeatherUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WeatherHomeUiState(
    val snapshot: WeatherSnapshot? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class WeatherHomeViewModel(
    observeWeatherUseCase: ObserveWeatherUseCase,
    private val refreshWeatherUseCase: RefreshWeatherUseCase,
    private val manageSavedLocationsUseCase: ManageSavedLocationsUseCase,
    private val locationProvider: AndroidLocationProvider
) : ViewModel() {

    private val isLoading = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<WeatherHomeUiState> = combine(
        observeWeatherUseCase(),
        isLoading,
        errorMessage
    ) { snapshot, loading, error ->
        WeatherHomeUiState(
            snapshot = snapshot,
            isLoading = loading,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WeatherHomeUiState(isLoading = true)
    )

    init {
        refreshActiveLocation()
    }

    fun refreshActiveLocation() {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            val result = refreshWeatherUseCase()
            result.onFailure { throwable ->
                errorMessage.value = throwable.localizedMessage ?: "Unable to fetch weather right now."
            }
            isLoading.value = false
        }
    }

    fun useCurrentDeviceLocation() {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            val currentPoint = locationProvider.getCurrentLocationPoint()
            if (currentPoint == null) {
                errorMessage.value = "Location unavailable. Grant location permission or search for a city."
                isLoading.value = false
                return@launch
            }
            val result = manageSavedLocationsUseCase.selectLocation(currentPoint)
            result.onFailure { throwable ->
                errorMessage.value = throwable.localizedMessage ?: "Unable to fetch weather for your location."
            }
            isLoading.value = false
        }
    }

    fun dismissError() {
        errorMessage.value = null
    }

    class Factory(
        private val observeWeatherUseCase: ObserveWeatherUseCase,
        private val refreshWeatherUseCase: RefreshWeatherUseCase,
        private val manageSavedLocationsUseCase: ManageSavedLocationsUseCase,
        private val locationProvider: AndroidLocationProvider
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            WeatherHomeViewModel(
                observeWeatherUseCase = observeWeatherUseCase,
                refreshWeatherUseCase = refreshWeatherUseCase,
                manageSavedLocationsUseCase = manageSavedLocationsUseCase,
                locationProvider = locationProvider
            ) as T
    }
}
