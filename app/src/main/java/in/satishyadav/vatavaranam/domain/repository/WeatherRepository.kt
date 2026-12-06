package `in`.satishyadav.vatavaranam.domain.repository

import `in`.satishyadav.vatavaranam.domain.model.LocationPoint
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import `in`.satishyadav.vatavaranam.domain.model.WeatherSnapshot
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    fun observeCachedWeather(): Flow<WeatherSnapshot?>
    fun observeSavedLocations(): Flow<List<SavedLocation>>
    suspend fun getPrimaryOrFallbackLocation(): LocationPoint
    suspend fun refreshWeather(location: LocationPoint): Result<WeatherSnapshot>
    suspend fun searchLocations(query: String): Result<List<LocationPoint>>
    suspend fun selectAndSaveLocation(location: LocationPoint)
    suspend fun deleteSavedLocation(id: Long)
}
