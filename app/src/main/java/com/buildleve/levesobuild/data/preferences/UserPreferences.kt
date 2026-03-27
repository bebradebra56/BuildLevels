package com.buildleve.levesobuild.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {

    companion object {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val ACTIVE_PROJECT_ID = longPreferencesKey("active_project_id")
        val THEME = stringPreferencesKey("theme")
        val UNITS = stringPreferencesKey("units")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { it[ONBOARDING_COMPLETED] ?: false }

    val activeProjectId: Flow<Long> = context.dataStore.data
        .map { it[ACTIVE_PROJECT_ID] ?: 0L }

    val theme: Flow<String> = context.dataStore.data
        .map { it[THEME] ?: "SYSTEM" }

    val units: Flow<String> = context.dataStore.data
        .map { it[UNITS] ?: "METRIC" }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[NOTIFICATIONS_ENABLED] ?: true }

    val userName: Flow<String> = context.dataStore.data
        .map { it[USER_NAME] ?: "" }

    val userEmail: Flow<String> = context.dataStore.data
        .map { it[USER_EMAIL] ?: "" }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setActiveProjectId(projectId: Long) {
        context.dataStore.edit { it[ACTIVE_PROJECT_ID] = projectId }
    }

    suspend fun setTheme(theme: String) {
        context.dataStore.edit { it[THEME] = theme }
    }

    suspend fun setUnits(units: String) {
        context.dataStore.edit { it[UNITS] = units }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[USER_NAME] = name }
    }

    suspend fun setUserEmail(email: String) {
        context.dataStore.edit { it[USER_EMAIL] = email }
    }
}
