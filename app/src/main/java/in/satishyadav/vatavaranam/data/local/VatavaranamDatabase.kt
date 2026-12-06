package `in`.satishyadav.vatavaranam.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SavedLocationEntity::class,
        CachedWeatherEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class VatavaranamDatabase : RoomDatabase() {
    abstract fun savedLocationDao(): SavedLocationDao
    abstract fun weatherCacheDao(): WeatherCacheDao

    companion object {
        fun build(context: Context): VatavaranamDatabase = Room.databaseBuilder(
            context.applicationContext,
            VatavaranamDatabase::class.java,
            "vatavaranam.db"
        )
            .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
            .build()
    }
}
