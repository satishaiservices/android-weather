package `in`.satishyadav.vatavaranam.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedLocationDao {
    @Query("SELECT * FROM saved_locations ORDER BY sortOrder ASC, addedAt ASC")
    fun observeAll(): Flow<List<SavedLocationEntity>>

    @Query("SELECT * FROM saved_locations ORDER BY sortOrder ASC, addedAt ASC")
    suspend fun getAllOnce(): List<SavedLocationEntity>

    @Query("SELECT * FROM saved_locations WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SavedLocationEntity?

    @Query("SELECT * FROM saved_locations WHERE isCurrentGps = 1 LIMIT 1")
    suspend fun getCurrentGps(): SavedLocationEntity?

    @Query(
        "SELECT * FROM saved_locations WHERE isCurrentGps = 0 AND ABS(latitude - :lat) < 0.01 AND ABS(longitude - :lon) < 0.01 LIMIT 1"
    )
    suspend fun findMatchingCity(lat: Double, lon: Double): SavedLocationEntity?

    @Query("SELECT COUNT(*) FROM saved_locations")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SavedLocationEntity): Long

    @Update
    suspend fun update(entity: SavedLocationEntity)

    @Query("UPDATE saved_locations SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateSortOrder(id: Long, sortOrder: Int)

    @Query("DELETE FROM saved_locations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Transaction
    suspend fun seedDefaultNewDelhiIfEmpty(): SavedLocationEntity {
        val current = getAllOnce()
        if (current.isNotEmpty()) return current.first()
        val now = System.currentTimeMillis()
        val seed = SavedLocationEntity.fromDomain(
            SavedLocation.DEFAULT_NEW_DELHI.copy(addedAt = now)
        )
        val generatedId = insert(seed)
        return seed.copy(id = generatedId)
    }

    @Transaction
    suspend fun saveCity(entity: SavedLocationEntity, pinToTop: Boolean): SavedLocationEntity {
        val existing = findMatchingCity(entity.latitude, entity.longitude)
        val all = getAllOnce()
        return if (existing != null) {
            val updated = existing.copy(
                name = entity.name,
                admin1 = entity.admin1,
                country = entity.country,
                countryCode = entity.countryCode
            )
            update(updated)
            if (pinToTop) {
                pinLocation(updated.id)
                getById(updated.id) ?: updated
            } else {
                updated
            }
        } else {
            val nextOrder = (all.maxOfOrNull { it.sortOrder } ?: -1) + 1
            val insertedId = insert(entity.copy(sortOrder = nextOrder))
            if (pinToTop) {
                pinLocation(insertedId)
                getById(insertedId) ?: entity.copy(id = insertedId, sortOrder = 0)
            } else {
                entity.copy(id = insertedId, sortOrder = nextOrder)
            }
        }
    }

    @Transaction
    suspend fun upsertCurrentGps(entity: SavedLocationEntity): SavedLocationEntity {
        val existingGps = getCurrentGps()
        return if (existingGps != null) {
            val updated = existingGps.copy(
                name = entity.name,
                admin1 = entity.admin1,
                country = entity.country,
                countryCode = entity.countryCode,
                latitude = entity.latitude,
                longitude = entity.longitude,
                isCurrentGps = true,
                sortOrder = 0
            )
            update(updated)
            pinLocation(updated.id)
            getById(updated.id) ?: updated
        } else {
            val insertedId = insert(entity.copy(isCurrentGps = true, sortOrder = 0))
            pinLocation(insertedId)
            getById(insertedId) ?: entity.copy(id = insertedId, isCurrentGps = true, sortOrder = 0)
        }
    }

    @Transaction
    suspend fun pinLocation(id: Long) {
        val all = getAllOnce()
        val target = all.firstOrNull { it.id == id } ?: return
        val reordered = listOf(target) + all.filter { it.id != id }
        reordered.forEachIndexed { index, item ->
            updateSortOrder(item.id, index)
        }
    }

    @Transaction
    suspend fun unpinLocation(id: Long) {
        val all = getAllOnce()
        val target = all.firstOrNull { it.id == id } ?: return
        val reordered = all.filter { it.id != id } + target
        reordered.forEachIndexed { index, item ->
            updateSortOrder(item.id, index)
        }
    }

    @Transaction
    suspend fun reorderLocations(orderedIds: List<Long>) {
        orderedIds.forEachIndexed { index, id ->
            updateSortOrder(id, index)
        }
    }
}

@Dao
interface WeatherCacheDao {
    @Query("SELECT * FROM cached_weather WHERE locationKey = :locationKey LIMIT 1")
    fun observeByLocationKey(locationKey: String): Flow<CachedWeatherEntity?>

    @Query("SELECT * FROM cached_weather ORDER BY updatedAtEpochMillis DESC LIMIT 1")
    fun observeLatest(): Flow<CachedWeatherEntity?>

    @Query("SELECT * FROM cached_weather")
    fun observeAll(): Flow<List<CachedWeatherEntity>>

    @Query("SELECT * FROM cached_weather WHERE locationKey = :locationKey LIMIT 1")
    suspend fun getByLocationKey(locationKey: String): CachedWeatherEntity?

    @Query("SELECT * FROM cached_weather ORDER BY updatedAtEpochMillis DESC LIMIT 1")
    suspend fun getLatestOnce(): CachedWeatherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CachedWeatherEntity)

    @Query("DELETE FROM cached_weather WHERE locationKey = :locationKey")
    suspend fun deleteByLocationKey(locationKey: String)
}
