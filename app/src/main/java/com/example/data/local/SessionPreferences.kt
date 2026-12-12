package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.rajPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "raj_ultra_prefs")

data class UserSessionPrefs(
    val loggedInUserId: String? = null,
    val language: AppLanguage = AppLanguage.BENGALI,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val dataSaverEnabled: Boolean = false,
    val calendarCityId: String = "dhaka",
    val use24HourClock: Boolean = false,
    val hijriOffsetDays: Int = 0
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        val DATA_SAVER = booleanPreferencesKey("data_saver_enabled")
        val CALENDAR_CITY_ID = stringPreferencesKey("calendar_city_id")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val HIJRI_OFFSET_DAYS = intPreferencesKey("hijri_offset_days")
    }

    val prefsFlow: Flow<UserSessionPrefs> = context.rajPrefsDataStore.data.map { prefs ->
        UserSessionPrefs(
            loggedInUserId = prefs[Keys.LOGGED_IN_USER_ID],
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]),
            themePreference = ThemePreference.fromKey(prefs[Keys.THEME_PREFERENCE]),
            dataSaverEnabled = prefs[Keys.DATA_SAVER] ?: false,
            calendarCityId = prefs[Keys.CALENDAR_CITY_ID] ?: "dhaka",
            use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: false,
            hijriOffsetDays = (prefs[Keys.HIJRI_OFFSET_DAYS] ?: 0).coerceIn(-2, 2)
        )
    }

    suspend fun setLoggedInUserId(userId: String?) {
        context.rajPrefsDataStore.edit { prefs ->
            if (userId.isNullOrBlank()) {
                prefs.remove(Keys.LOGGED_IN_USER_ID)
            } else {
                prefs[Keys.LOGGED_IN_USER_ID] = userId
            }
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.rajPrefsDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.rajPrefsDataStore.edit { prefs ->
            prefs[Keys.THEME_PREFERENCE] = theme.key
        }
    }

    suspend fun setDataSaverEnabled(enabled: Boolean) {
        context.rajPrefsDataStore.edit { prefs ->
            prefs[Keys.DATA_SAVER] = enabled
        }
    }

    suspend fun setCalendarCityId(cityId: String) {
        context.rajPrefsDataStore.edit { prefs ->
            prefs[Keys.CALENDAR_CITY_ID] = cityId
        }
    }

    suspend fun setUse24HourClock(use24Hour: Boolean) {
        context.rajPrefsDataStore.edit { prefs ->
            prefs[Keys.USE_24H_CLOCK] = use24Hour
        }
    }

    suspend fun setHijriOffsetDays(offset: Int) {
        context.rajPrefsDataStore.edit { prefs ->
            prefs[Keys.HIJRI_OFFSET_DAYS] = offset.coerceIn(-2, 2)
        }
    }
}
