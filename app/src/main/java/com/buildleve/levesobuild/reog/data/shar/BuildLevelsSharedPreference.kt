package com.buildleve.levesobuild.reog.data.shar

import android.content.Context
import androidx.core.content.edit

class BuildLevelsSharedPreference(context: Context) {
    private val buildLevelsPrefs = context.getSharedPreferences("buildLevelsSharedPrefsAb", Context.MODE_PRIVATE)

    var buildLevelsSavedUrl: String
        get() = buildLevelsPrefs.getString(BUILD_LEVELS_SAVED_URL, "") ?: ""
        set(value) = buildLevelsPrefs.edit { putString(BUILD_LEVELS_SAVED_URL, value) }

    var buildLevelsExpired : Long
        get() = buildLevelsPrefs.getLong(BUILD_LEVELS_EXPIRED, 0L)
        set(value) = buildLevelsPrefs.edit { putLong(BUILD_LEVELS_EXPIRED, value) }

    var buildLevelsAppState: Int
        get() = buildLevelsPrefs.getInt(BUILD_LEVELS_APPLICATION_STATE, 0)
        set(value) = buildLevelsPrefs.edit { putInt(BUILD_LEVELS_APPLICATION_STATE, value) }

    var buildLevelsNotificationRequest: Long
        get() = buildLevelsPrefs.getLong(BUILD_LEVELS_NOTIFICAITON_REQUEST, 0L)
        set(value) = buildLevelsPrefs.edit { putLong(BUILD_LEVELS_NOTIFICAITON_REQUEST, value) }


    var buildLevelsNotificationState:Int
        get() = buildLevelsPrefs.getInt(BUILD_LEVELS_NOTIFICATION_STATE, 0)
        set(value) = buildLevelsPrefs.edit { putInt(BUILD_LEVELS_NOTIFICATION_STATE, value) }

    companion object {
        private const val BUILD_LEVELS_NOTIFICATION_STATE = "buildLevelsNotificationState"
        private const val BUILD_LEVELS_SAVED_URL = "buildLevelsSavedUrl"
        private const val BUILD_LEVELS_EXPIRED = "buildLevelsExpired"
        private const val BUILD_LEVELS_APPLICATION_STATE = "buildLevelsApplicationState"
        private const val BUILD_LEVELS_NOTIFICAITON_REQUEST = "buildLevelsNotificationRequest"
    }
}