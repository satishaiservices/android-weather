package `in`.satishyadav.vatavaranam.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import `in`.satishyadav.vatavaranam.domain.util.PressureUnit
import `in`.satishyadav.vatavaranam.domain.util.TemperatureUnit
import `in`.satishyadav.vatavaranam.domain.util.UnitPreferences
import `in`.satishyadav.vatavaranam.domain.util.WindSpeedUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.unitDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vatavaranam_unit_prefs"
)

class UnitPreferencesRepository(private val context: Context) {

    private object Keys {
        val TEMPERATURE_UNIT = stringPreferencesKey("temperature_unit")
        val WIND_SPEED_UNIT = stringPreferencesKey("wind_speed_unit")
        val PRESSURE_UNIT = stringPreferencesKey("pressure_unit")
    }

    val preferencesFlow: Flow<UnitPreferences> = context.unitDataStore.data.map { prefs ->
        UnitPreferences(
            temperatureUnit = TemperatureUnit.fromStoredName(prefs[Keys.TEMPERATURE_UNIT]),
            windSpeedUnit = WindSpeedUnit.fromStoredName(prefs[Keys.WIND_SPEED_UNIT]),
            pressureUnit = PressureUnit.fromStoredName(prefs[Keys.PRESSURE_UNIT])
        )
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.unitDataStore.edit { prefs ->
            prefs[Keys.TEMPERATURE_UNIT] = unit.name
        }
    }

    suspend fun setWindSpeedUnit(unit: WindSpeedUnit) {
        context.unitDataStore.edit { prefs ->
            prefs[Keys.WIND_SPEED_UNIT] = unit.name
        }
    }

    suspend fun setPressureUnit(unit: PressureUnit) {
        context.unitDataStore.edit { prefs ->
            prefs[Keys.PRESSURE_UNIT] = unit.name
        }
    }
}
