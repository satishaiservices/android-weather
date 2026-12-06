package `in`.satishyadav.vatavaranam.domain.usecase

import `in`.satishyadav.vatavaranam.domain.model.LocationPoint
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import `in`.satishyadav.vatavaranam.domain.model.WeatherSnapshot
import `in`.satishyadav.vatavaranam.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow

class ObserveWeatherUseCase(
    private val repository: WeatherRepository
) {
    operator fun invoke(): Flow<WeatherSnapshot?> = repository.observeCachedWeather()
}

class RefreshWeatherUseCase(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(location: LocationPoint? = null): Result<WeatherSnapshot> {
        val target = location ?: repository.getPrimaryOrFallbackLocation()
        return repository.refreshWeather(target)
    }
}

class SearchLocationsUseCase(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(query: String): Result<List<LocationPoint>> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return Result.success(emptyList())
        return repository.searchLocations(trimmed)
    }
}

class ManageSavedLocationsUseCase(
    private val repository: WeatherRepository
) {
    fun observeAll(): Flow<List<SavedLocation>> = repository.observeSavedLocations()

    suspend fun selectLocation(location: LocationPoint): Result<WeatherSnapshot> {
        repository.selectAndSaveLocation(location)
        return repository.refreshWeather(location)
    }

    suspend fun deleteLocation(id: Long) {
        repository.deleteSavedLocation(id)
    }
}
