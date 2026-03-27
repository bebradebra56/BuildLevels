package com.buildleve.levesobuild.reog.data.utils

import android.util.Log
import com.buildleve.levesobuild.reog.presentation.app.BuildLevelsApplication
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import java.lang.Exception

class BuildLevelsPushToken {

    suspend fun buildLevelsGetToken(
        buildLevelsMaxAttempts: Int = 3,
        buildLevelsDelayMs: Long = 1500
    ): String {

        repeat(buildLevelsMaxAttempts - 1) {
            try {
                val buildLevelsToken = FirebaseMessaging.getInstance().token.await()
                return buildLevelsToken
            } catch (e: Exception) {
                Log.e(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Token error (attempt ${it + 1}): ${e.message}")
                delay(buildLevelsDelayMs)
            }
        }

        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            Log.e(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Token error final: ${e.message}")
            "null"
        }
    }


}