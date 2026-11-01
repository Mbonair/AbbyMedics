package com.abbymedics.app

import android.content.Context

internal object ScreenCaptureProtectionPreferences {
    private const val PREFS_NAME = "abby_medics_settings"
    private const val SCREEN_CAPTURE_PROTECTION_KEY = "screen_capture_protection_enabled"

    fun load(context: Context): Boolean =
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(SCREEN_CAPTURE_PROTECTION_KEY, false)

    fun save(context: Context, enabled: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(SCREEN_CAPTURE_PROTECTION_KEY, enabled)
            .apply()
    }
}