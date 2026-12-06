package `in`.satishyadav.vatavaranam.ui.theme

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vatavaranam_theme_prefs"
)

data class ThemePreferences(
    val family: ThemeFamily = ThemeFamily.DEFAULT,
    val mode: ThemeMode = ThemeMode.AUTO
)

/**
 * Persists the user's selected [ThemeFamily] and [ThemeMode] locally using Jetpack DataStore.
 */
class ThemePreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_FAMILY = stringPreferencesKey("theme_family")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val preferencesFlow: Flow<ThemePreferences> = context.themeDataStore.data.map { prefs ->
        ThemePreferences(
            family = ThemeFamily.fromStoredName(prefs[Keys.THEME_FAMILY]),
            mode = ThemeMode.fromStoredName(prefs[Keys.THEME_MODE])
        )
    }

    suspend fun setThemeFamily(family: ThemeFamily) {
        context.themeDataStore.edit { prefs ->
            prefs[Keys.THEME_FAMILY] = family.name
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.themeDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }
}
