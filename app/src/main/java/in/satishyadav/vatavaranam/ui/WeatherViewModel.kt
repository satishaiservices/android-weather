package `in`.satishyadav.vatavaranam.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.satishyadav.vatavaranam.data.local.UnitPreferencesRepository
import `in`.satishyadav.vatavaranam.data.location.DeviceLocationProvider
import `in`.satishyadav.vatavaranam.domain.model.GeocodedCity
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import `in`.satishyadav.vatavaranam.domain.model.WeatherReport
import `in`.satishyadav.vatavaranam.domain.repository.WeatherRepository
import `in`.satishyadav.vatavaranam.domain.usecase.ManageSavedLocationsUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.ObserveWeatherUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.RefreshWeatherUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.SearchCitiesUseCase
import `in`.satishyadav.vatavaranam.domain.util.PressureUnit
import `in`.satishyadav.vatavaranam.domain.util.TemperatureUnit
import `in`.satishyadav.vatavaranam.domain.util.UnitPreferences
import `in`.satishyadav.vatavaranam.domain.util.WindSpeedUnit
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WeatherUiState(
    val savedLocations: List<SavedLocation> = emptyList(),
    val activePageIndex: Int = 0,
    val reportsByLocationKey: Map<String, WeatherReport> = emptyMap(),
    val unitPreferences: UnitPreferences = UnitPreferences(),
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOfflineOrStale: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<GeocodedCity> = emptyList(),
    val isSearching: Boolean = false
) {
    val activeLocation: SavedLocation?
        get() = savedLocations.getOrNull(activePageIndex) ?: savedLocations.firstOrNull()

    val activeReport: WeatherReport?
        get() = activeLocation?.let { reportsByLocationKey[it.locationKey] }
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class WeatherViewModel(
    private val weatherRepository: WeatherRepository,
    observeWeatherUseCase: ObserveWeatherUseCase,
    private val refreshWeatherUseCase: RefreshWeatherUseCase,
    private val searchCitiesUseCase: SearchCitiesUseCase,
    private val manageSavedLocationsUseCase: ManageSavedLocationsUseCase,
    private val unitPreferencesRepository: UnitPreferencesRepository,
    private val locationProvider: DeviceLocationProvider,
    private val nowMillisProvider: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val activePageIndexFlow = MutableStateFlow(0)
    private val isInitialLoadingFlow = MutableStateFlow(true)
    private val isRefreshingFlow = MutableStateFlow(false)
    private val lastNetworkFailedFlow = MutableStateFlow(false)

    private val searchQueryFlow = MutableStateFlow("")
    private val searchResultsFlow = MutableStateFlow<List<GeocodedCity>>(emptyList())
    private val isSearchingFlow = MutableStateFlow(false)

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private data class StatusFlags(
        val pageIndex: Int,
        val isInitialLoading: Boolean,
        val isRefreshing: Boolean,
        val lastNetworkFailed: Boolean
    )

    private val searchStateFlow = combine(
        searchQueryFlow,
        searchResultsFlow,
        isSearchingFlow
    ) { query, results, searching ->
        Triple(query, results, searching)
    }

    private val statusFlagsFlow = combine(
        activePageIndexFlow,
        isInitialLoadingFlow,
        isRefreshingFlow,
        lastNetworkFailedFlow
    ) { pageIndex, initialLoading, refreshing, networkFailed ->
        StatusFlags(
            pageIndex = pageIndex,
            isInitialLoading = initialLoading,
            isRefreshing = refreshing,
            lastNetworkFailed = networkFailed
        )
    }

    val uiState: StateFlow<WeatherUiState> = combine(
        manageSavedLocationsUseCase.observeAll(),
        observeWeatherUseCase.observeAllByLocationKey(),
        unitPreferencesRepository.preferencesFlow,
        statusFlagsFlow,
        searchStateFlow
    ) { locations, reportsMap, units, flags, searchState ->
        val clampedIndex = if (locations.isEmpty()) 0 else flags.pageIndex.coerceIn(0, locations.lastIndex)
        val activeLoc = locations.getOrNull(clampedIndex)
        val activeReport = activeLoc?.let { reportsMap[it.locationKey] }
        val staleAgeMs = 30 * 60_000L
        val isStale = activeReport != null &&
            (activeReport.isFromCache || (nowMillisProvider() - activeReport.updatedAtEpochMillis) > staleAgeMs)

        WeatherUiState(
            savedLocations = locations,
            activePageIndex = clampedIndex,
            reportsByLocationKey = reportsMap,
            unitPreferences = units,
            isInitialLoading = flags.isInitialLoading && activeReport == null,
            isRefreshing = flags.isRefreshing,
            isOfflineOrStale = flags.lastNetworkFailed || isStale,
            searchQuery = searchState.first,
            searchResults = searchState.second,
            isSearching = searchState.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WeatherUiState()
    )

    init {
        setupDebouncedSearch()
        bootstrapInitialLocationAndWeather()
    }

    private fun setupDebouncedSearch() {
        searchQueryFlow
            .debounce(SEARCH_DEBOUNCE_MS)
            .distinctUntilChanged()
            .onEach { query ->
                val trimmed = query.trim()
                if (trimmed.length < 2) {
                    searchResultsFlow.value = emptyList()
                    isSearchingFlow.value = false
                    return@onEach
                }
                isSearchingFlow.value = true
                searchCitiesUseCase(trimmed)
                    .onSuccess { results ->
                        searchResultsFlow.value = results
                    }
                    .onFailure { err ->
                        searchResultsFlow.value = emptyList()
                        _snackbarEvents.tryEmit(
                            err.localizedMessage ?: "City search failed. Check your connection."
                        )
                    }
                isSearchingFlow.value = false
            }
            .launchIn(viewModelScope)
    }

    private fun bootstrapInitialLocationAndWeather() {
        viewModelScope.launch {
            isInitialLoadingFlow.value = true
            val gpsLocation = runCatching { locationProvider.getCurrentLocation() }.getOrNull()
            val primaryLocation = if (gpsLocation != null) {
                weatherRepository.saveOrUpdateCurrentGpsLocation(gpsLocation)
            } else {
                weatherRepository.ensureSeededOrResolvePrimaryLocation()
            }
            activePageIndexFlow.value = 0
            refreshLocationInternal(primaryLocation, emitErrorSnackbar = false)
            isInitialLoadingFlow.value = false
        }
    }

    fun onPageSelected(index: Int) {
        val locations = uiState.value.savedLocations
        if (index !in locations.indices || index == activePageIndexFlow.value) return
        activePageIndexFlow.value = index
        val target = locations[index]
        val cached = uiState.value.reportsByLocationKey[target.locationKey]
        val isMissingOrOld = cached == null ||
            (nowMillisProvider() - cached.updatedAtEpochMillis) > AUTO_REFRESH_AGE_MS
        if (isMissingOrOld) {
            viewModelScope.launch {
                refreshLocationInternal(target, emitErrorSnackbar = false)
            }
        }
    }

    fun refreshActiveLocation(userInitiated: Boolean = true) {
        viewModelScope.launch {
            val target = uiState.value.activeLocation
                ?: weatherRepository.ensureSeededOrResolvePrimaryLocation()
            refreshLocationInternal(target, emitErrorSnackbar = userInitiated)
        }
    }

    private suspend fun refreshLocationInternal(
        location: SavedLocation,
        emitErrorSnackbar: Boolean
    ) {
        isRefreshingFlow.value = true
        val result = refreshWeatherUseCase(location)
        result.onSuccess { report ->
            lastNetworkFailedFlow.value = report.isFromCache
            if (report.isFromCache && emitErrorSnackbar) {
                _snackbarEvents.tryEmit("Offline mode: showing cached weather for ${location.name}.")
            }
        }.onFailure { err ->
            lastNetworkFailedFlow.value = true
            if (emitErrorSnackbar) {
                _snackbarEvents.tryEmit(
                    err.localizedMessage ?: "Unable to reach Open-Meteo right now."
                )
            }
        }
        isRefreshingFlow.value = false
    }

    fun useCurrentGpsLocation() {
        viewModelScope.launch {
            isRefreshingFlow.value = true
            val gpsLocation = runCatching { locationProvider.getCurrentLocation() }.getOrNull()
            if (gpsLocation == null) {
                isRefreshingFlow.value = false
                _snackbarEvents.tryEmit(
                    "GPS location unavailable. Enable location services or search for a city."
                )
                return@launch
            }
            val savedGps = weatherRepository.saveOrUpdateCurrentGpsLocation(gpsLocation)
            activePageIndexFlow.value = 0
            refreshLocationInternal(savedGps, emitErrorSnackbar = true)
        }
    }

    fun onSearchQueryChanged(query: String) {
        searchQueryFlow.value = query
        if (query.trim().length < 2) {
            searchResultsFlow.value = emptyList()
            isSearchingFlow.value = false
        }
    }

    fun clearSearch() {
        searchQueryFlow.value = ""
        searchResultsFlow.value = emptyList()
        isSearchingFlow.value = false
    }

    fun addAndSelectCity(city: GeocodedCity) {
        viewModelScope.launch {
            isRefreshingFlow.value = true
            val saved = weatherRepository.saveCity(city, pinToTop = true)
            activePageIndexFlow.value = 0
            clearSearch()
            refreshLocationInternal(saved, emitErrorSnackbar = true)
        }
    }

    fun selectSavedLocation(location: SavedLocation) {
        val index = uiState.value.savedLocations.indexOfFirst { it.id == location.id }
        if (index >= 0) {
            activePageIndexFlow.value = index
            val cached = uiState.value.reportsByLocationKey[location.locationKey]
            if (cached == null) {
                viewModelScope.launch {
                    refreshLocationInternal(location, emitErrorSnackbar = false)
                }
            }
        }
    }

    fun pinLocation(id: Long) {
        viewModelScope.launch {
            manageSavedLocationsUseCase.pinLocation(id)
            activePageIndexFlow.value = 0
        }
    }

    fun unpinLocation(id: Long) {
        viewModelScope.launch {
            manageSavedLocationsUseCase.unpinLocation(id)
        }
    }

    fun deleteSavedLocation(id: Long) {
        viewModelScope.launch {
            if (uiState.value.savedLocations.size <= 1) {
                _snackbarEvents.tryEmit("Keep at least one location saved.")
                return@launch
            }
            manageSavedLocationsUseCase.deleteLocation(id)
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

    class Factory(
        private val weatherRepository: WeatherRepository,
        private val observeWeatherUseCase: ObserveWeatherUseCase,
        private val refreshWeatherUseCase: RefreshWeatherUseCase,
        private val searchCitiesUseCase: SearchCitiesUseCase,
        private val manageSavedLocationsUseCase: ManageSavedLocationsUseCase,
        private val unitPreferencesRepository: UnitPreferencesRepository,
        private val locationProvider: DeviceLocationProvider
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            WeatherViewModel(
                weatherRepository = weatherRepository,
                observeWeatherUseCase = observeWeatherUseCase,
                refreshWeatherUseCase = refreshWeatherUseCase,
                searchCitiesUseCase = searchCitiesUseCase,
                manageSavedLocationsUseCase = manageSavedLocationsUseCase,
                unitPreferencesRepository = unitPreferencesRepository,
                locationProvider = locationProvider
            ) as T
    }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 350L
        private const val AUTO_REFRESH_AGE_MS = 15 * 60_000L
    }
}
