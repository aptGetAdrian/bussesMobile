package com.example.busimobile

import android.app.Application
import com.example.busimobile.util.PreferencesManager
import com.example.busimobile.worker.DelayNotificationManager
import com.mapbox.common.MapboxOptions

class BusiMobileApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        MapboxOptions.accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN

        val preferencesManager = PreferencesManager.getInstance(this)
        if (preferencesManager.delayNotificationsEnabled) {
            DelayNotificationManager.startPeriodicDelayNotifications(this)
        }
    }
}
