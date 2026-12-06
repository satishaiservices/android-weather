package `in`.satishyadav.vatavaranam.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WeatherCacheEntity::class,
        SavedLocationEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class VatavaranamDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao
    abstract fun savedLocationDao(): SavedLocationDao

    companion object {
        fun build(context: Context): VatavaranamDatabase = Room.databaseBuilder(
            context.applicationContext,
            VatavaranamDatabase::class.java,
            "vatavaranam.db"
        ).build()
    }
}
