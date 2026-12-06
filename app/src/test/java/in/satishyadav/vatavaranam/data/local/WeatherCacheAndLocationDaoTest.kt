package `in`.satishyadav.vatavaranam.data.local

import android.content.Context
import androidx.room.Room
import `in`.satishyadav.vatavaranam.domain.model.SavedLocation
import `in`.satishyadav.vatavaranam.domain.util.PressureUnit
import `in`.satishyadav.vatavaranam.domain.util.TemperatureUnit
import `in`.satishyadav.vatavaranam.domain.util.WindSpeedUnit
import `in`.satishyadav.vatavaranam.ui.theme.ThemeFamily
import `in`.satishyadav.vatavaranam.ui.theme.ThemeMode
import `in`.satishyadav.vatavaranam.ui.theme.ThemePreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class WeatherCacheAndLocationDaoTest {

    private lateinit var context: Context
    private lateinit var database: VatavaranamDatabase
    private lateinit var locationDao: SavedLocationDao
    private lateinit var cacheDao: WeatherCacheDao

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        database = Room.inMemoryDatabaseBuilder(context, VatavaranamDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        locationDao = database.savedLocationDao()
        cacheDao = database.weatherCacheDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `saved location DAO seeds New Delhi and supports saving, pinning, and deleting`() = runTest {
        val seeded = locationDao.seedDefaultNewDelhiIfEmpty()
        assertEquals("New Delhi", seeded.name)
        assertEquals("IN", seeded.countryCode)

        val bengaluru = locationDao.saveCity(
            SavedLocationEntity(
                name = "Bengaluru",
                admin1 = "Karnataka",
                country = "India",
                countryCode = "IN",
                latitude = 12.9719,
                longitude = 77.5937,
                isCurrentGps = false,
                sortOrder = 1,
                addedAt = 1_000L
            ),
            pinToTop = true
        )

        var all = locationDao.observeAll().first()
        assertEquals(listOf("Bengaluru", "New Delhi"), all.map { it.name })

        locationDao.pinLocation(seeded.id)
        all = locationDao.observeAll().first()
        assertEquals(listOf("New Delhi", "Bengaluru"), all.map { it.name })

        locationDao.deleteById(bengaluru.id)
        all = locationDao.observeAll().first()
        assertEquals(listOf("New Delhi"), all.map { it.name })
    }

    @Test
    fun `weather cache DAO reads and writes offline forecast and AQI snapshots`() = runTest {
        val key = SavedLocation.DEFAULT_NEW_DELHI.locationKey
        assertNull(cacheDao.getByLocationKey(key))

        val entity = CachedWeatherEntity(
            locationKey = key,
            forecastJson = """{"latitude":28.6139,"longitude":77.2090}""",
            airQualityJson = """{"current":{"us_aqi":85}}""",
            updatedAtEpochMillis = 123_456_789L
        )
        cacheDao.upsert(entity)

        val loaded = cacheDao.observeByLocationKey(key).first()
        assertNotNull(loaded)
        assertEquals(123_456_789L, loaded!!.updatedAtEpochMillis)
        assertEquals("""{"current":{"us_aqi":85}}""", loaded.airQualityJson)

        cacheDao.deleteByLocationKey(key)
        assertNull(cacheDao.getByLocationKey(key))
    }

    @Test
    fun `DataStore repositories persist unit and theme preferences`() = runTest {
        val unitRepo = UnitPreferencesRepository(context)
        unitRepo.setTemperatureUnit(TemperatureUnit.FAHRENHEIT)
        unitRepo.setWindSpeedUnit(WindSpeedUnit.MPH)
        unitRepo.setPressureUnit(PressureUnit.INHG)

        val units = unitRepo.preferencesFlow.first()
        assertEquals(TemperatureUnit.FAHRENHEIT, units.temperatureUnit)
        assertEquals(WindSpeedUnit.MPH, units.windSpeedUnit)
        assertEquals(PressureUnit.INHG, units.pressureUnit)

        val themeRepo = ThemePreferencesRepository(context)
        themeRepo.setThemeFamily(ThemeFamily.AQUATIC_BLUE)
        themeRepo.setThemeMode(ThemeMode.NIGHT)

        val theme = themeRepo.preferencesFlow.first()
        assertEquals(ThemeFamily.AQUATIC_BLUE, theme.family)
        assertEquals(ThemeMode.NIGHT, theme.mode)
    }
}
