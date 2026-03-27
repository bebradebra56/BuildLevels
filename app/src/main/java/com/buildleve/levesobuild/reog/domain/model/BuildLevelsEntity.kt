package com.buildleve.levesobuild.reog.domain.model

import com.google.gson.annotations.SerializedName


data class BuildLevelsEntity (
    @SerializedName("ok")
    val buildLevelsOk: String,
    @SerializedName("url")
    val buildLevelsUrl: String,
    @SerializedName("expires")
    val buildLevelsExpires: Long,
)