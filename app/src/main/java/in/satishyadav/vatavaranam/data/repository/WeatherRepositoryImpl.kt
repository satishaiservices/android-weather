package `in`.satishyadav.vatavaranam.data.repository

import android.content.Context
import `in`.satishyadav.vatavaranam.data.local.CachedWeatherEntity
import `in`.satishyadav.vatavaranam.data.local.SavedLocationDao
import `in`.satishyadav.vatavaranam.data.local.SavedLocationEntity
import `in`.satishyadav.vatavaranam.data.local.WeatherCacheDao
import `in`.satishyadav.vatavaranam.data.remote.AirQualityApi
import `in`.satishyadav.vatavaranam.data.remote.ForecastApi
import `in`.satishyadav.vatavaranam.data.remote.GeocodingApi
import `in`.satishyadav.vatavaranam.data.remote.NetworkClientFactory
import `in`.satishyadav.vatavaranam.data.remote.dto.AirQualityResponseDto
import `in`.satishyadav.vatavaranam.data.remote.dto.ForecastResponseDto
import `in`.satishyadav.vatavaranam.domain.model.AirQualityInfo
import `in`.satishyadav.vatavaranam.domain.model.CurrentWeather
import `in`.satishyadav.vatavaranam.domain.model.DailyForecast
import `in`.satishyadav.vatavaranam.domain.model.GeocodedCity
import `in`.satishyadav.vatavaranam.domain.model.HourlyForecast
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import `in`.satishyadav.vatavaranam.domain.model.WeatherReport
import `in`.satishyadav.vatavaranam.domain.repository.WeatherRepository
import `in`.satishyadav.vatavaranam.widget.VatavaranamGlanceWidget
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WeatherRepositoryImpl(
    private val context: Context,
    private val forecastApi: ForecastApi,
    private val airQualityApi: AirQualityApi,
    private val geocodingApi: GeocodingApi,
    private val savedLocationDao: SavedLocationDao,
    private val weatherCacheDao: WeatherCacheDao,
    private val json: Json = NetworkClientFactory.json,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : WeatherRepository {

    override fun observeSavedLocations(): Flow<List<SavedLocation>> =
        savedLocationDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeCachedWeather(locationKey: String): Flow<WeatherReport?> =
        combine(
            savedLocationDao.observeAll(),
            weatherCacheDao.observeByLocationKey(locationKey)
        ) { locations, cached ->
            cached ?: return@combine null
            val location = locations.firstOrNull { it.toDomain().locationKey == locationKey }?.toDomain()
                ?: SavedLocation.DEFAULT_NEW_DELHI
            decodeCachedReport(location, cached, isFromCache = false)
        }

    override fun observeLatestCachedWeather(): Flow<WeatherReport?> =
        combine(
            savedLocationDao.observeAll(),
            weatherCacheDao.observeLatest()
        ) { locations, cached ->
            cached ?: return@combine null
            val matchingLocation = locations
                .map { it.toDomain() }
                .firstOrNull { it.locationKey == cached.locationKey }
                ?: locations.firstOrNull()?.toDomain()
                ?: SavedLocation.DEFAULT_NEW_DELHI
            decodeCachedReport(matchingLocation, cached, isFromCache = false)
        }

    override fun observeAllCachedWeather(): Flow<Map<String, WeatherReport>> =
        combine(
            savedLocationDao.observeAll(),
            weatherCacheDao.observeAll()
        ) { locations, cachedList ->
            val domainLocations = locations.map { it.toDomain() }
            buildMap {
                cachedList.forEach { cached ->
                    val location = domainLocations.firstOrNull { it.locationKey == cached.locationKey }
                        ?: return@forEach
                    decodeCachedReport(location, cached, isFromCache = false)?.let { report ->
                        put(location.locationKey, report)
                    }
                }
            }
        }

    override suspend fun ensureSeededOrResolvePrimaryLocation(): SavedLocation =
        withContext(ioDispatcher) {
            savedLocationDao.seedDefaultNewDelhiIfEmpty().toDomain()
        }

    override suspend fun getCachedWeather(location: SavedLocation): WeatherReport? =
        withContext(ioDispatcher) {
            val cached = weatherCacheDao.getByLocationKey(location.locationKey) ?: return@withContext null
            decodeCachedReport(location, cached, isFromCache = true)
        }

    override suspend fun refreshWeather(location: SavedLocation): Result<WeatherReport> =
        withContext(ioDispatcher) {
            try {
                val (forecastDto, airQualityDto) = coroutineScope {
                    val forecastDeferred = async {
                        forecastApi.getForecast(
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                    }
                    val airQualityDeferred = async {
                        runCatching {
                            airQualityApi.getAirQuality(
                                latitude = location.latitude,
                                longitude = location.longitude
                            )
                        }.getOrNull()
                    }
                    forecastDeferred.await() to airQualityDeferred.await()
                }

                val nowMillis = System.currentTimeMillis()
                val entity = CachedWeatherEntity(
                    locationKey = location.locationKey,
                    forecastJson = json.encodeToString(forecastDto),
                    airQualityJson = airQualityDto?.let { json.encodeToString(it) },
                    updatedAtEpochMillis = nowMillis
                )
                weatherCacheDao.upsert(entity)
                runCatching { VatavaranamGlanceWidget.updateAllWidgets(context) }

                val report = mapToWeatherReport(
                    location = location,
                    forecast = forecastDto,
                    airQuality = airQualityDto,
                    updatedAtEpochMillis = nowMillis,
                    isFromCache = false
                )
                Result.success(report)
            } catch (networkError: Throwable) {
                val cached = weatherCacheDao.getByLocationKey(location.locationKey)
                    ?: weatherCacheDao.getLatestOnce()
                val fallbackReport = cached?.let { decodeCachedReport(location, it, isFromCache = true) }
                if (fallbackReport != null) {
                    Result.success(fallbackReport)
                } else {
                    Result.failure(networkError)
                }
            }
        }

    override suspend fun searchCities(query: String): Result<List<GeocodedCity>> =
        withContext(ioDispatcher) {
            runCatching {
                geocodingApi.searchCities(name = query).results.map { dto ->
                    GeocodedCity(
                        id = dto.id,
                        name = dto.name,
                        admin1 = dto.admin1,
                        country = dto.country,
                        countryCode = dto.countryCode,
                        latitude = dto.latitude,
                        longitude = dto.longitude
                    )
                }
            }
        }

    override suspend fun saveCity(city: GeocodedCity, pinToTop: Boolean): SavedLocation =
        withContext(ioDispatcher) {
            savedLocationDao.saveCity(
                entity = SavedLocationEntity.fromDomain(city.toSavedLocation()),
                pinToTop = pinToTop
            ).toDomain()
        }

    override suspend fun saveOrUpdateCurrentGpsLocation(location: SavedLocation): SavedLocation =
        withContext(ioDispatcher) {
            savedLocationDao.upsertCurrentGps(
                SavedLocationEntity.fromDomain(location.copy(isCurrentGps = true))
            ).toDomain()
        }

    override suspend fun pinLocation(id: Long) {
        withContext(ioDispatcher) {
            savedLocationDao.pinLocation(id)
        }
    }

    override suspend fun unpinLocation(id: Long) {
        withContext(ioDispatcher) {
            savedLocationDao.unpinLocation(id)
        }
    }

    override suspend fun reorderLocations(orderedIds: List<Long>) {
        withContext(ioDispatcher) {
            savedLocationDao.reorderLocations(orderedIds)
        }
    }

    override suspend fun deleteSavedLocation(id: Long) {
        withContext(ioDispatcher) {
            savedLocationDao.deleteById(id)
        }
    }

    private fun decodeCachedReport(
        location: SavedLocation,
        cached: CachedWeatherEntity,
        isFromCache: Boolean
    ): WeatherReport? = runCatching {
        val forecast = json.decodeFromString<ForecastResponseDto>(cached.forecastJson)
        val airQuality = cached.airQualityJson?.let {
            runCatching { json.decodeFromString<AirQualityResponseDto>(it) }.getOrNull()
        }
        mapToWeatherReport(
            location = location,
            forecast = forecast,
            airQuality = airQuality,
            updatedAtEpochMillis = cached.updatedAtEpochMillis,
            isFromCache = isFromCache
        )
    }.getOrNull()

    private fun mapToWeatherReport(
        location: SavedLocation,
        forecast: ForecastResponseDto,
        airQuality: AirQualityResponseDto?,
        updatedAtEpochMillis: Long,
        isFromCache: Boolean
    ): WeatherReport {
        val currentDto = forecast.current ?: error("Open-Meteo forecast missing current block")
        val current = CurrentWeather(
            time = currentDto.time,
            temperatureC = currentDto.temperature2m,
            relativeHumidityPercent = currentDto.relativeHumidity2m,
            apparentTemperatureC = currentDto.apparentTemperature,
            isDay = currentDto.isDay == 1,
            precipitationMm = currentDto.precipitation,
            rainMm = currentDto.rain,
            showersMm = currentDto.showers,
            snowfallCm = currentDto.snowfall,
            weatherCode = currentDto.weatherCode,
            cloudCoverPercent = currentDto.cloudCover,
            pressureMslHpa = currentDto.pressureMsl,
            surfacePressureHpa = currentDto.surfacePressure,
            windSpeedKmh = currentDto.windSpeed10m,
            windDirectionDegrees = currentDto.windDirection10m,
            windGustsKmh = currentDto.windGusts10m
        )

        val hourlyDto = forecast.hourly
        val hourlySize = hourlyDto?.time?.size ?: 0
        val hourly = (0 until minOf(hourlySize, 24)).map { i ->
            HourlyForecast(
                time = hourlyDto!!.time[i],
                temperatureC = hourlyDto.temperature2m.getOrElse(i) { current.temperatureC },
                apparentTemperatureC = hourlyDto.apparentTemperature.getOrElse(i) { current.apparentTemperatureC },
                precipitationProbabilityPercent = hourlyDto.precipitationProbability.getOrElse(i) { 0 },
                precipitationMm = hourlyDto.precipitation.getOrElse(i) { 0.0 },
                weatherCode = hourlyDto.weatherCode.getOrElse(i) { current.weatherCode },
                visibilityMeters = hourlyDto.visibility.getOrElse(i) { 10_000.0 },
                uvIndex = hourlyDto.uvIndex.getOrElse(i) { 0.0 },
                isDay = hourlyDto.isDay.getOrElse(i) { if (current.isDay) 1 else 0 } == 1
            )
        }

        val dailyDto = forecast.daily
        val dailySize = dailyDto?.time?.size ?: 0
        val daily = (0 until minOf(dailySize, 7)).map { i ->
            DailyForecast(
                date = dailyDto!!.time[i],
                weatherCode = dailyDto.weatherCode.getOrElse(i) { current.weatherCode },
                tempMaxC = dailyDto.temperature2mMax.getOrElse(i) { current.temperatureC },
                tempMinC = dailyDto.temperature2mMin.getOrElse(i) { current.temperatureC },
                apparentTempMaxC = dailyDto.apparentTemperatureMax.getOrElse(i) { current.apparentTemperatureC },
                apparentTempMinC = dailyDto.apparentTemperatureMin.getOrElse(i) { current.apparentTemperatureC },
                sunrise = dailyDto.sunrise.getOrElse(i) { "" },
                sunset = dailyDto.sunset.getOrElse(i) { "" },
                uvIndexMax = dailyDto.uvIndexMax.getOrElse(i) { 0.0 },
                precipitationSumMm = dailyDto.precipitationSum.getOrElse(i) { 0.0 },
                precipitationProbabilityMaxPercent = dailyDto.precipitationProbabilityMax.getOrElse(i) { 0 },
                windSpeedMaxKmh = dailyDto.windSpeed10mMax.getOrElse(i) { current.windSpeedKmh }
            )
        }

        val aqDto = airQuality?.current
        val aqiInfo = aqDto?.let {
            AirQualityInfo(
                usAqi = it.usAqi,
                europeanAqi = it.europeanAqi,
                pm10 = it.pm10,
                pm25 = it.pm25,
                carbonMonoxide = it.carbonMonoxide,
                nitrogenDioxide = it.nitrogenDioxide,
                sulphurDioxide = it.sulphurDioxide,
                ozone = it.ozone
            )
        }

        return WeatherReport(
            location = location,
            timezone = forecast.timezone,
            current = current,
            hourly = hourly,
            daily = daily,
            airQuality = aqiInfo,
            updatedAtEpochMillis = updatedAtEpochMillis,
            isFromCache = isFromCache
        )
    }
}
