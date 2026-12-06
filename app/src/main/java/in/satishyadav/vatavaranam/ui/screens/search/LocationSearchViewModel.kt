package `in`.satishyadav.vatavaranam.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.satishyadav.vatavaranam.domain.model.LocationPoint
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import `in`.satishyadav.vatavaranam.domain.usecase.ManageSavedLocationsUseCase
import `in`.satishyadav.vatavaranam.domain.usecase.SearchLocationsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LocationSearchUiState(
    val query: String = "",
    val searchResults: List<LocationPoint> = emptyList(),
    val savedLocations: List<SavedLocation> = emptyList(),
    val isSearching: Boolean = false,
    val errorMessage: String? = null
)

class LocationSearchViewModel(
    private val searchLocationsUseCase: SearchLocationsUseCase,
    private val manageSavedLocationsUseCase: ManageSavedLocationsUseCase
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val searchResultsFlow = MutableStateFlow<List<LocationPoint>>(emptyList())
    private val isSearchingFlow = MutableStateFlow(false)
    private val errorFlow = MutableStateFlow<String?>(null)
    private var searchJob: Job? = null

    val uiState: StateFlow<LocationSearchUiState> = combine(
        queryFlow,
        searchResultsFlow,
        manageSavedLocationsUseCase.observeAll(),
        isSearchingFlow,
        errorFlow
    ) { query, results, saved, searching, error ->
        LocationSearchUiState(
            query = query,
            searchResults = results,
            savedLocations = saved,
            isSearching = searching,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LocationSearchUiState()
    )

    fun onQueryChanged(newQuery: String) {
        queryFlow.value = newQuery
        searchJob?.cancel()
        if (newQuery.trim().length < 2) {
            searchResultsFlow.value = emptyList()
            isSearchingFlow.value = false
            return
        }
        searchJob = viewModelScope.launch {
            delay(300)
            isSearchingFlow.value = true
            errorFlow.value = null
            searchLocationsUseCase(newQuery)
                .onSuccess { results -> searchResultsFlow.value = results }
                .onFailure { err -> errorFlow.value = err.localizedMessage ?: "Search failed." }
            isSearchingFlow.value = false
        }
    }

    fun selectLocation(location: LocationPoint, onComplete: () -> Unit) {
        viewModelScope.launch {
            manageSavedLocationsUseCase.selectLocation(location)
            onComplete()
        }
    }

    fun deleteSavedLocation(id: Long) {
        viewModelScope.launch {
            manageSavedLocationsUseCase.deleteLocation(id)
        }
    }

    class Factory(
        private val searchLocationsUseCase: SearchLocationsUseCase,
        private val manageSavedLocationsUseCase: ManageSavedLocationsUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LocationSearchViewModel(
                searchLocationsUseCase = searchLocationsUseCase,
                manageSavedLocationsUseCase = manageSavedLocationsUseCase
            ) as T
    }
}
