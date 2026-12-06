package `in`.satishyadav.vatavaranam.data.repository

import android.content.Context
import `in`.satishyadav.vatavaranam.data.local.SavedLocationDao
import `in`.satishyadav.vatavaranam.data.local.SavedLocationEntity
import `in`.satishyadav.vatavaranam.data.local.WeatherCacheEntity
import `in`.satishyadav.vatavaranam.data.local.WeatherDao
import `in`.satishyadav.vatavaranam.data.remote.NetworkClientFactory
import `in`.satishyadav.vatavaranam.data.remote.OpenMeteoApi
import `in`.satishyadav.vatavaranam.data.remote.OpenMeteoGeocodingApi
import `in`.satishyadav.vatavaranam.data.remote.dto.OpenMeteoForecastResponse
import `in`.satishyadav.vatavaranam.domain.model.DailyForecast
import `in`.satishyadav.vatavaranam.domain.model.HourlyForecast
import `in`.satishyadav.vatavaranam.domain.model.LocationPoint
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import `in`.satishyadav.vatavaranam.domain.model.WeatherSnapshot
import `in`.satishyadav.vatavaranam.domain.repository.WeatherRepository
import `in`.satishyadav.vatavaranam.widget.VatavaranamWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WeatherRepositoryImpl(
    private val context: Context,
    private val forecastApi: OpenMeteoApi,
    private val geocodingApi: OpenMeteoGeocodingApi,
    private val weatherDao: WeatherDao,
    private val savedLocationDao: SavedLocationDao,
    private val json: Json = NetworkClientFactory.json
) : WeatherRepository {

    override fun observeCachedWeather(): Flow<WeatherSnapshot?> =
        weatherDao.observeCache().map { entity ->
            entity?.let {
                runCatching { json.decodeFromString<WeatherSnapshot>(it.snapshotJson) }.getOrNull()
            }
        }

    override fun observeSavedLocations(): Flow<List<SavedLocation>> =
        savedLocationDao.observeAll().map { entities ->
            entities.map { entity ->
                SavedLocation(
                    id = entity.id,
                    name = entity.name,
                    region = entity.region,
                    country = entity.country,
                    latitude = entity.latitude,
                    longitude = entity.longitude,
                    isPrimary = entity.isPrimary
                )
            }
        }

    override suspend fun getPrimaryOrFallbackLocation(): LocationPoint =
        withContext(Dispatchers.IO) {
            savedLocationDao.getPrimary()?.let {
                LocationPoint(
                    latitude = it.latitude,
                    longitude = it.longitude,
                    displayName = it.name,
                    region = it.region,
                    country = it.country
                )
            } ?: LocationPoint.DEFAULT_FALLBACK
        }

    override suspend fun refreshWeather(location: LocationPoint): Result<WeatherSnapshot> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = forecastApi.getForecast(
                    latitude = location.latitude,
                    longitude = location.longitude
                )
                val snapshot = mapForecastToSnapshot(location, response)
                val cacheEntity = WeatherCacheEntity(
                    cacheKey = WeatherCacheEntity.ACTIVE_KEY,
                    locationName = snapshot.locationName,
                    regionLabel = snapshot.regionLabel,
                    latitude = snapshot.latitude,
                    longitude = snapshot.longitude,
                    snapshotJson = json.encodeToString(snapshot),
                    updatedAtEpochMillis = snapshot.fetchedAtEpochMillis
                )
                weatherDao.upsertCache(cacheEntity)
                runCatching { VatavaranamWidget.updateAllWidgets(context) }
                snapshot
            }
        }

    override suspend fun searchLocations(query: String): Result<List<LocationPoint>> =
        withContext(Dispatchers.IO) {
            runCatching {
                geocodingApi.searchLocations(query = query).results.map { item ->
                    LocationPoint(
                        latitude = item.latitude,
                        longitude = item.longitude,
                        displayName = item.name,
                        region = item.admin1,
                        country = item.country
                    )
                }
            }
        }

    override suspend fun selectAndSaveLocation(location: LocationPoint) {
        withContext(Dispatchers.IO) {
            savedLocationDao.saveAndMarkPrimary(
                SavedLocationEntity(
                    name = location.displayName,
                    region = location.region,
                    country = location.country,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    isPrimary = true,
                    createdAtEpochMillis = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun deleteSavedLocation(id: Long) {
        withContext(Dispatchers.IO) {
            savedLocationDao.deleteById(id)
        }
    }

    private fun mapForecastToSnapshot(
        location: LocationPoint,
        response: OpenMeteoForecastResponse
    ): WeatherSnapshot {
        val current = response.current ?: error("Open-Meteo returned empty current block")
        val hourlyDto = response.hourly
        val dailyDto = response.daily

        val hourlyCount = hourlyDto?.time?.size ?: 0
        val hourlyList = (0 until minOf(hourlyCount, 24)).map { idx ->
            HourlyForecast(
                isoTime = hourlyDto!!.time[idx],
                temperatureC = hourlyDto.temperature2m.getOrElse(idx) { current.temperature2m },
                weatherCode = hourlyDto.weatherCode.getOrElse(idx) { current.weatherCode },
                precipitationProbability = hourlyDto.precipitationProbability.getOrElse(idx) { 0 },
                windSpeedKmh = hourlyDto.windSpeed10m.getOrElse(idx) { current.windSpeed10m }
            )
        }

        val dailyCount = dailyDto?.time?.size ?: 0
        val dailyList = (0 until minOf(dailyCount, 7)).map { idx ->
            DailyForecast(
                isoDate = dailyDto!!.time[idx],
                weatherCode = dailyDto.weatherCode.getOrElse(idx) { current.weatherCode },
                tempMaxC = dailyDto.temperature2mMax.getOrElse(idx) { current.temperature2m },
                tempMinC = dailyDto.temperature2mMin.getOrElse(idx) { current.temperature2m },
                precipitationProbabilityMax = dailyDto.precipitationProbabilityMax.getOrElse(idx) { 0 },
                uvIndexMax = dailyDto.uvIndexMax.getOrElse(idx) { 0.0 },
                sunriseIso = dailyDto.sunrise.getOrElse(idx) { "" },
                sunsetIso = dailyDto.sunset.getOrElse(idx) { "" }
            )
        }

        val currentUv = hourlyDto?.uvIndex?.firstOrNull()
            ?: dailyList.firstOrNull()?.uvIndexMax
            ?: 0.0

        return WeatherSnapshot(
            locationName = location.displayName,
            regionLabel = location.subtitle,
            latitude = response.latitude,
            longitude = response.longitude,
            currentTempC = current.temperature2m,
            apparentTempC = current.apparentTemperature,
            humidityPercent = current.relativeHumidity2m,
            windSpeedKmh = current.windSpeed10m,
            surfacePressureHpa = current.surfacePressure,
            weatherCode = current.weatherCode,
            isDay = current.isDay == 1,
            uvIndex = currentUv,
            hourly = hourlyList,
            daily = dailyList,
            fetchedAtEpochMillis = System.currentTimeMillis()
        )
    }
}
