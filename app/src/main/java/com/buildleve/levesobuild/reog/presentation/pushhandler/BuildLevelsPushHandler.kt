package com.buildleve.levesobuild.reog.presentation.pushhandler

import android.os.Bundle
import android.util.Log
import com.buildleve.levesobuild.reog.presentation.app.BuildLevelsApplication

class BuildLevelsPushHandler {
    fun buildLevelsHandlePush(extras: Bundle?) {
        Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Extras from Push = ${extras?.keySet()}")
        if (extras != null) {
            val map = buildLevelsBundleToMap(extras)
            Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Map from Push = $map")
            map?.let {
                if (map.containsKey("url")) {
                    BuildLevelsApplication.BUILD_LEVELS_FB_LI = map["url"]
                    Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "UrlFromActivity = $map")
                }
            }
        } else {
            Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Push data no!")
        }
    }

    private fun buildLevelsBundleToMap(extras: Bundle): Map<String, String?>? {
        val map: MutableMap<String, String?> = HashMap()
        val ks = extras.keySet()
        val iterator: Iterator<String> = ks.iterator()
        while (iterator.hasNext()) {
            val key = iterator.next()
            map[key] = extras.getString(key)
        }
        return map
    }

}