package `in`.satishyadav.vatavaranam.domain.usecase

import `in`.satishyadav.vatavaranam.domain.model.GeocodedCity
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import `in`.satishyadav.vatavaranam.domain.model.WeatherReport
import `in`.satishyadav.vatavaranam.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow

class ObserveWeatherUseCase(
    private val repository: WeatherRepository
) {
    fun observeLatest(): Flow<WeatherReport?> = repository.observeLatestCachedWeather()

    fun observeForLocation(locationKey: String): Flow<WeatherReport?> =
        repository.observeCachedWeather(locationKey)

    fun observeAllByLocationKey(): Flow<Map<String, WeatherReport>> =
        repository.observeAllCachedWeather()
}

class RefreshWeatherUseCase(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(location: SavedLocation? = null): Result<WeatherReport> {
        val target = location ?: repository.ensureSeededOrResolvePrimaryLocation()
        return repository.refreshWeather(target)
    }
}

class SearchCitiesUseCase(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(query: String): Result<List<GeocodedCity>> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return Result.success(emptyList())
        return repository.searchCities(trimmed)
    }
}

class ManageSavedLocationsUseCase(
    private val repository: WeatherRepository
) {
    fun observeAll(): Flow<List<SavedLocation>> = repository.observeSavedLocations()

    suspend fun addAndRefreshCity(city: GeocodedCity): Result<WeatherReport> {
        val saved = repository.saveCity(city, pinToTop = true)
        return repository.refreshWeather(saved)
    }

    suspend fun selectSavedLocation(location: SavedLocation): Result<WeatherReport> {
        repository.pinLocation(location.id)
        return repository.refreshWeather(location)
    }

    suspend fun updateCurrentGpsLocation(location: SavedLocation): Result<WeatherReport> {
        val saved = repository.saveOrUpdateCurrentGpsLocation(location)
        return repository.refreshWeather(saved)
    }

    suspend fun pinLocation(id: Long) = repository.pinLocation(id)

    suspend fun unpinLocation(id: Long) = repository.unpinLocation(id)

    suspend fun reorderLocations(orderedIds: List<Long>) = repository.reorderLocations(orderedIds)

    suspend fun deleteLocation(id: Long) = repository.deleteSavedLocation(id)
}
