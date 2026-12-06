package `in`.satishyadav.vatavaranam.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.satishyadav.vatavaranam.data.local.UnitPreferencesRepository
import `in`.satishyadav.vatavaranam.data.location.DeviceLocationProvider
import `in`.satishyadav.vatavaranam.domain.model.WeatherReport
import `in`.satishyadav.vatavaranam.domain.usecase.ManageSavedLocationsUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.ObserveWeatherUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.RefreshWeatherUseCase
import `in`.satishyadav.vatavaranam.domain.util.PressureUnit
import `in`.satishyadav.vatavaranam.domain.util.TemperatureUnit
import `in`.satishyadav.vatavaranam.domain.util.UnitPreferences
import `in`.satishyadav.vatavaranam.domain.util.WindSpeedUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WeatherHomeUiState(
    val report: WeatherReport? = null,
    val unitPreferences: UnitPreferences = UnitPreferences(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class WeatherHomeViewModel(
    observeWeatherUseCase: ObserveWeatherUseCase,
    private val refreshWeatherUseCase: RefreshWeatherUseCase,
    private val manageSavedLocationsUseCase: ManageSavedLocationsUseCase,
    private val unitPreferencesRepository: UnitPreferencesRepository,
    private val locationProvider: DeviceLocationProvider
) : ViewModel() {

    private val isLoading = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<WeatherHomeUiState> = combine(
        observeWeatherUseCase.observeLatest(),
        unitPreferencesRepository.preferencesFlow,
        isLoading,
        errorMessage
    ) { report, units, loading, error ->
        WeatherHomeUiState(
            report = report,
            unitPreferences = units,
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
            val currentPoint = locationProvider.getCurrentLocation()
            if (currentPoint == null) {
                errorMessage.value = "Location unavailable. Grant location permission or search for a city."
                isLoading.value = false
                return@launch
            }
            val result = manageSavedLocationsUseCase.updateCurrentGpsLocation(currentPoint)
            result.onFailure { throwable ->
                errorMessage.value = throwable.localizedMessage ?: "Unable to fetch weather for your location."
            }
            isLoading.value = false
        }
    }

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch { unitPreferencesRepository.setTemperatureUnit(unit) }
    }

    fun setWindSpeedUnit(unit: WindSpeedUnit) {
        viewModelScope.launch { unitPreferencesRepository.setWindSpeedUnit(unit) }
    }

    fun setPressureUnit(unit: PressureUnit) {
        viewModelScope.launch { unitPreferencesRepository.setPressureUnit(unit) }
    }

    fun dismissError() {
        errorMessage.value = null
    }

    class Factory(
        private val observeWeatherUseCase: ObserveWeatherUseCase,
        private val refreshWeatherUseCase: RefreshWeatherUseCase,
        private val manageSavedLocationsUseCase: ManageSavedLocationsUseCase,
        private val unitPreferencesRepository: UnitPreferencesRepository,
        private val locationProvider: DeviceLocationProvider
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            WeatherHomeViewModel(
                observeWeatherUseCase = observeWeatherUseCase,
                refreshWeatherUseCase = refreshWeatherUseCase,
                manageSavedLocationsUseCase = manageSavedLocationsUseCase,
                unitPreferencesRepository = unitPreferencesRepository,
                locationProvider = locationProvider
            ) as T
    }
}
