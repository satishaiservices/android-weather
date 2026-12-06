package `in`.satishyadav.vatavaranam.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Query("SELECT * FROM weather_cache WHERE cacheKey = :key LIMIT 1")
    fun observeCache(key: String = WeatherCacheEntity.ACTIVE_KEY): Flow<WeatherCacheEntity?>

    @Query("SELECT * FROM weather_cache WHERE cacheKey = :key LIMIT 1")
    suspend fun getCacheOnce(key: String = WeatherCacheEntity.ACTIVE_KEY): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCache(entity: WeatherCacheEntity)
}

@Dao
interface SavedLocationDao {
    @Query("SELECT * FROM saved_locations ORDER BY isPrimary DESC, createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<SavedLocationEntity>>

    @Query("SELECT * FROM saved_locations WHERE isPrimary = 1 LIMIT 1")
    suspend fun getPrimary(): SavedLocationEntity?

    @Query("UPDATE saved_locations SET isPrimary = 0")
    suspend fun clearPrimary()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SavedLocationEntity): Long

    @Query("DELETE FROM saved_locations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query(
        "SELECT * FROM saved_locations WHERE ABS(latitude - :lat) < 0.01 AND ABS(longitude - :lon) < 0.01 LIMIT 1"
    )
    suspend fun findNearby(lat: Double, lon: Double): SavedLocationEntity?

    @Transaction
    suspend fun saveAndMarkPrimary(entity: SavedLocationEntity) {
        clearPrimary()
        val existing = findNearby(entity.latitude, entity.longitude)
        if (existing != null) {
            insert(existing.copy(isPrimary = true, name = entity.name, region = entity.region, country = entity.country))
        } else {
            insert(entity.copy(isPrimary = true))
        }
    }
}
