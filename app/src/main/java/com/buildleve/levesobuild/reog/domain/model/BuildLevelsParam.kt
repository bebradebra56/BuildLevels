package com.buildleve.levesobuild.reog.domain.model

import com.google.gson.annotations.SerializedName


private const val BUILD_LEVELS_A = "com.buildleve.levesobuild"
private const val BUILD_LEVELS_B = "buildlevels-69a58"
data class BuildLevelsParam (
    @SerializedName("af_id")
    val buildLevelsAfId: String,
    @SerializedName("bundle_id")
    val buildLevelsBundleId: String = BUILD_LEVELS_A,
    @SerializedName("os")
    val buildLevelsOs: String = "Android",
    @SerializedName("store_id")
    val buildLevelsStoreId: String = BUILD_LEVELS_A,
    @SerializedName("locale")
    val buildLevelsLocale: String,
    @SerializedName("push_token")
    val buildLevelsPushToken: String,
    @SerializedName("firebase_project_id")
    val buildLevelsFirebaseProjectId: String = BUILD_LEVELS_B,

    )