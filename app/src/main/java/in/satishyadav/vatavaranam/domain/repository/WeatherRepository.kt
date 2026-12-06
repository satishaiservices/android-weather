package `in`.satishyadav.vatavaranam.domain.repository

import `in`.satishyadav.vatavaranam.domain.model.GeocodedCity
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import `in`.satishyadav.vatavaranam.domain.model.WeatherReport
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    fun observeSavedLocations(): Flow<List<SavedLocation>>
    fun observeCachedWeather(locationKey: String): Flow<WeatherReport?>
    fun observeLatestCachedWeather(): Flow<WeatherReport?>
    fun observeAllCachedWeather(): Flow<Map<String, WeatherReport>>

    suspend fun ensureSeededOrResolvePrimaryLocation(): SavedLocation
    suspend fun refreshWeather(location: SavedLocation): Result<WeatherReport>
    suspend fun getCachedWeather(location: SavedLocation): WeatherReport?

    suspend fun searchCities(query: String): Result<List<GeocodedCity>>
    suspend fun saveCity(city: GeocodedCity, pinToTop: Boolean = true): SavedLocation
    suspend fun saveOrUpdateCurrentGpsLocation(location: SavedLocation): SavedLocation
    suspend fun pinLocation(id: Long)
    suspend fun unpinLocation(id: Long)
    suspend fun reorderLocations(orderedIds: List<Long>)
    suspend fun deleteSavedLocation(id: Long)
}
