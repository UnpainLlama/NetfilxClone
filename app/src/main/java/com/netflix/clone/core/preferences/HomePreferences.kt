package com.netflix.clone.core.preferences

import android.content.Context

class HomePreferences(
    context: Context,
) {
    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun isAutoplayPreviewsEnabled(): Boolean =
        preferences.getBoolean(KEY_AUTOPLAY_PREVIEWS, true)

    fun setAutoplayPreviewsEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_AUTOPLAY_PREVIEWS, enabled).apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "home_preferences"
        const val KEY_AUTOPLAY_PREVIEWS = "autoplay_previews_enabled"
    }
}
