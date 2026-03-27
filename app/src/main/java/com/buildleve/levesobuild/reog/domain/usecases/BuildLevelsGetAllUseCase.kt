package com.buildleve.levesobuild.reog.domain.usecases

import android.util.Log
import com.buildleve.levesobuild.reog.data.repo.BuildLevelsRepository
import com.buildleve.levesobuild.reog.data.utils.BuildLevelsPushToken
import com.buildleve.levesobuild.reog.data.utils.BuildLevelsSystemService
import com.buildleve.levesobuild.reog.domain.model.BuildLevelsEntity
import com.buildleve.levesobuild.reog.domain.model.BuildLevelsParam
import com.buildleve.levesobuild.reog.presentation.app.BuildLevelsApplication

class BuildLevelsGetAllUseCase(
    private val buildLevelsRepository: BuildLevelsRepository,
    private val buildLevelsSystemService: BuildLevelsSystemService,
    private val buildLevelsPushToken: BuildLevelsPushToken,
) {
    suspend operator fun invoke(conversion: MutableMap<String, Any>?) : BuildLevelsEntity?{
        val params = BuildLevelsParam(
            buildLevelsLocale = buildLevelsSystemService.buildLevelsGetLocale(),
            buildLevelsPushToken = buildLevelsPushToken.buildLevelsGetToken(),
            buildLevelsAfId = buildLevelsSystemService.buildLevelsGetAppsflyerId()
        )
        Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Params for request: $params")
        return buildLevelsRepository.buildLevelsGetClient(params, conversion)
    }



}