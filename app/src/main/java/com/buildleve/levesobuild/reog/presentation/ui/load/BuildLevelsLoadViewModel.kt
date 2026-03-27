package com.buildleve.levesobuild.reog.presentation.ui.load

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildleve.levesobuild.reog.data.shar.BuildLevelsSharedPreference
import com.buildleve.levesobuild.reog.data.utils.BuildLevelsSystemService
import com.buildleve.levesobuild.reog.domain.usecases.BuildLevelsGetAllUseCase
import com.buildleve.levesobuild.reog.presentation.app.BuildLevelsAppsFlyerState
import com.buildleve.levesobuild.reog.presentation.app.BuildLevelsApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BuildLevelsLoadViewModel(
    private val buildLevelsGetAllUseCase: BuildLevelsGetAllUseCase,
    private val buildLevelsSharedPreference: BuildLevelsSharedPreference,
    private val buildLevelsSystemService: BuildLevelsSystemService
) : ViewModel() {

    private val _buildLevelsHomeScreenState: MutableStateFlow<BuildLevelsHomeScreenState> =
        MutableStateFlow(BuildLevelsHomeScreenState.BuildLevelsLoading)
    val buildLevelsHomeScreenState = _buildLevelsHomeScreenState.asStateFlow()

    private var buildLevelsGetApps = false


    init {
        viewModelScope.launch {
            when (buildLevelsSharedPreference.buildLevelsAppState) {
                0 -> {
                    if (buildLevelsSystemService.buildLevelsIsOnline()) {
                        BuildLevelsApplication.buildLevelsConversionFlow.collect {
                            when(it) {
                                BuildLevelsAppsFlyerState.BuildLevelsDefault -> {}
                                BuildLevelsAppsFlyerState.BuildLevelsError -> {
                                    buildLevelsSharedPreference.buildLevelsAppState = 2
                                    _buildLevelsHomeScreenState.value =
                                        BuildLevelsHomeScreenState.BuildLevelsError
                                    buildLevelsGetApps = true
                                }
                                is BuildLevelsAppsFlyerState.BuildLevelsSuccess -> {
                                    if (!buildLevelsGetApps) {
                                        buildLevelsGetData(it.buildLevelsData)
                                        buildLevelsGetApps = true
                                    }
                                }
                            }
                        }
                    } else {
                        _buildLevelsHomeScreenState.value =
                            BuildLevelsHomeScreenState.BuildLevelsNotInternet
                    }
                }
                1 -> {
                    if (buildLevelsSystemService.buildLevelsIsOnline()) {
                        if (BuildLevelsApplication.BUILD_LEVELS_FB_LI != null) {
                            _buildLevelsHomeScreenState.value =
                                BuildLevelsHomeScreenState.BuildLevelsSuccess(
                                    BuildLevelsApplication.BUILD_LEVELS_FB_LI.toString()
                                )
                        } else if (System.currentTimeMillis() / 1000 > buildLevelsSharedPreference.buildLevelsExpired) {
                            Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Current time more then expired, repeat request")
                            BuildLevelsApplication.buildLevelsConversionFlow.collect {
                                when(it) {
                                    BuildLevelsAppsFlyerState.BuildLevelsDefault -> {}
                                    BuildLevelsAppsFlyerState.BuildLevelsError -> {
                                        _buildLevelsHomeScreenState.value =
                                            BuildLevelsHomeScreenState.BuildLevelsSuccess(
                                                buildLevelsSharedPreference.buildLevelsSavedUrl
                                            )
                                        buildLevelsGetApps = true
                                    }
                                    is BuildLevelsAppsFlyerState.BuildLevelsSuccess -> {
                                        if (!buildLevelsGetApps) {
                                            buildLevelsGetData(it.buildLevelsData)
                                            buildLevelsGetApps = true
                                        }
                                    }
                                }
                            }
                        } else {
                            Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Current time less then expired, use saved url")
                            _buildLevelsHomeScreenState.value =
                                BuildLevelsHomeScreenState.BuildLevelsSuccess(
                                    buildLevelsSharedPreference.buildLevelsSavedUrl
                                )
                        }
                    } else {
                        _buildLevelsHomeScreenState.value =
                            BuildLevelsHomeScreenState.BuildLevelsNotInternet
                    }
                }
                2 -> {
                    _buildLevelsHomeScreenState.value =
                        BuildLevelsHomeScreenState.BuildLevelsError
                }
            }
        }
    }


    private suspend fun buildLevelsGetData(conversation: MutableMap<String, Any>?) {
        val buildLevelsData = buildLevelsGetAllUseCase.invoke(conversation)
        if (buildLevelsSharedPreference.buildLevelsAppState == 0) {
            if (buildLevelsData == null) {
                buildLevelsSharedPreference.buildLevelsAppState = 2
                _buildLevelsHomeScreenState.value =
                    BuildLevelsHomeScreenState.BuildLevelsError
            } else {
                buildLevelsSharedPreference.buildLevelsAppState = 1
                buildLevelsSharedPreference.apply {
                    buildLevelsExpired = buildLevelsData.buildLevelsExpires
                    buildLevelsSavedUrl = buildLevelsData.buildLevelsUrl
                }
                _buildLevelsHomeScreenState.value =
                    BuildLevelsHomeScreenState.BuildLevelsSuccess(buildLevelsData.buildLevelsUrl)
            }
        } else  {
            if (buildLevelsData == null) {
                _buildLevelsHomeScreenState.value =
                    BuildLevelsHomeScreenState.BuildLevelsSuccess(
                        buildLevelsSharedPreference.buildLevelsSavedUrl
                    )
            } else {
                buildLevelsSharedPreference.apply {
                    buildLevelsExpired = buildLevelsData.buildLevelsExpires
                    buildLevelsSavedUrl = buildLevelsData.buildLevelsUrl
                }
                _buildLevelsHomeScreenState.value =
                    BuildLevelsHomeScreenState.BuildLevelsSuccess(buildLevelsData.buildLevelsUrl)
            }
        }
    }


    sealed class BuildLevelsHomeScreenState {
        data object BuildLevelsLoading : BuildLevelsHomeScreenState()
        data object BuildLevelsError : BuildLevelsHomeScreenState()
        data class BuildLevelsSuccess(val data: String) : BuildLevelsHomeScreenState()
        data object BuildLevelsNotInternet: BuildLevelsHomeScreenState()
    }
}