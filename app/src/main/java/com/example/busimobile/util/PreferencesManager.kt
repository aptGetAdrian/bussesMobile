package com.example.busimobile.util

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

class PreferencesManager(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var notificationsEnabled: Boolean
        get() = sharedPreferences.getBoolean(KEY_NOTIFICATIONS_ENABLED, true)
        set(value) = sharedPreferences.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, value).apply()

    var delayNotificationsEnabled: Boolean
        get() = sharedPreferences.getBoolean(KEY_DELAY_NOTIFICATIONS_ENABLED, false)
        set(value) = sharedPreferences.edit().putBoolean(KEY_DELAY_NOTIFICATIONS_ENABLED, value).apply()

    var lastSeenDelayIds: Set<Long>
        get() {
            val stringSet = sharedPreferences.getStringSet(KEY_LAST_SEEN_DELAY_IDS, emptySet()) ?: emptySet()
            return stringSet.mapNotNull { it.toLongOrNull() }.toSet()
        }
        set(value) = sharedPreferences.edit()
            .putStringSet(KEY_LAST_SEEN_DELAY_IDS, value.map { it.toString() }.toSet())
            .apply()

    var themeMode: Int
        get() = sharedPreferences.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        set(value) {
            sharedPreferences.edit().putInt(KEY_THEME_MODE, value).apply()
            AppCompatDelegate.setDefaultNightMode(value)
        }

    var language: String
        get() = sharedPreferences.getString(KEY_LANGUAGE, LANGUAGE_SLOVENIAN) ?: LANGUAGE_SLOVENIAN
        set(value) = sharedPreferences.edit().putString(KEY_LANGUAGE, value).apply()

    var authToken: String?
        get() = sharedPreferences.getString(KEY_AUTH_TOKEN, null)
        set(value) = sharedPreferences.edit().putString(KEY_AUTH_TOKEN, value).apply()

    var userId: Long
        get() = sharedPreferences.getLong(KEY_USER_ID, -1L)
        set(value) = sharedPreferences.edit().putLong(KEY_USER_ID, value).apply()

    var userEmail: String?
        get() = sharedPreferences.getString(KEY_USER_EMAIL, null)
        set(value) = sharedPreferences.edit().putString(KEY_USER_EMAIL, value).apply()

    var username: String?
        get() = sharedPreferences.getString(KEY_USERNAME, null)
        set(value) = sharedPreferences.edit().putString(KEY_USERNAME, value).apply()

    val isLoggedIn: Boolean
        get() = authToken != null

    fun saveLoginData(token: String, email: String, username: String) {
        sharedPreferences.edit()
            .putString(KEY_AUTH_TOKEN, token)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USERNAME, username)
            .apply()
    }

    fun logout() {
        sharedPreferences.edit()
            .remove(KEY_AUTH_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USERNAME)
            .apply()
    }

    fun clearAllData() {
        sharedPreferences.edit().clear().apply()
    }

    fun applyTheme() {
        AppCompatDelegate.setDefaultNightMode(themeMode)
    }

    fun getFavoriteStopIds(): Set<Long> {
        val stringSet = sharedPreferences.getStringSet(KEY_FAVORITE_STOPS, emptySet()) ?: emptySet()
        return stringSet.mapNotNull { it.toLongOrNull() }.toSet()
    }

    fun addFavoriteStop(stopId: Long) {
        val currentFavorites = getFavoriteStopIds().toMutableSet()
        currentFavorites.add(stopId)
        sharedPreferences.edit()
            .putStringSet(KEY_FAVORITE_STOPS, currentFavorites.map { it.toString() }.toSet())
            .apply()
    }

    fun removeFavoriteStop(stopId: Long) {
        val currentFavorites = getFavoriteStopIds().toMutableSet()
        currentFavorites.remove(stopId)
        sharedPreferences.edit()
            .putStringSet(KEY_FAVORITE_STOPS, currentFavorites.map { it.toString() }.toSet())
            .apply()
    }

    fun isStopFavorite(stopId: Long): Boolean {
        return getFavoriteStopIds().contains(stopId)
    }

    fun toggleFavoriteStop(stopId: Long): Boolean {
        return if (isStopFavorite(stopId)) {
            removeFavoriteStop(stopId)
            false
        } else {
            addFavoriteStop(stopId)
            true
        }
    }

    companion object {
        private const val PREFS_NAME = "busimobile_prefs"
        private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        private const val KEY_DELAY_NOTIFICATIONS_ENABLED = "delay_notifications_enabled"
        private const val KEY_LAST_SEEN_DELAY_IDS = "last_seen_delay_ids"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USERNAME = "username"
        private const val KEY_FAVORITE_STOPS = "favorite_stops"

        const val LANGUAGE_SLOVENIAN = "sl"
        const val LANGUAGE_ENGLISH = "en"

        @Volatile
        private var INSTANCE: PreferencesManager? = null

        fun getInstance(context: Context): PreferencesManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PreferencesManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
