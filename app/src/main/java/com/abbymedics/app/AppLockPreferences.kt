package com.abbymedics.app

import android.content.Context

internal object AppLockPreferences {
    private const val PREFS_NAME = "abby_medics_settings"
    private const val APP_LOCK_KEY = "app_lock_enabled"

    fun load(context: Context): Boolean =
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(APP_LOCK_KEY, false)

    fun save(context: Context, enabled: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(APP_LOCK_KEY, enabled)
            .apply()
    }
}