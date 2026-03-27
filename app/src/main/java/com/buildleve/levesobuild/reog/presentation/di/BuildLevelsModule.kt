package com.buildleve.levesobuild.reog.presentation.di

import com.buildleve.levesobuild.reog.data.repo.BuildLevelsRepository
import com.buildleve.levesobuild.reog.data.shar.BuildLevelsSharedPreference
import com.buildleve.levesobuild.reog.data.utils.BuildLevelsPushToken
import com.buildleve.levesobuild.reog.data.utils.BuildLevelsSystemService
import com.buildleve.levesobuild.reog.domain.usecases.BuildLevelsGetAllUseCase
import com.buildleve.levesobuild.reog.presentation.pushhandler.BuildLevelsPushHandler
import com.buildleve.levesobuild.reog.presentation.ui.load.BuildLevelsLoadViewModel
import com.buildleve.levesobuild.reog.presentation.ui.view.BuildLevelsViFun
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val buildLevelsModule = module {
    factory {
        BuildLevelsPushHandler()
    }
    single {
        BuildLevelsRepository()
    }
    single {
        BuildLevelsSharedPreference(get())
    }
    factory {
        BuildLevelsPushToken()
    }
    factory {
        BuildLevelsSystemService(get())
    }
    factory {
        BuildLevelsGetAllUseCase(
            get(), get(), get()
        )
    }
    factory {
        BuildLevelsViFun(get())
    }
    viewModel {
        BuildLevelsLoadViewModel(get(), get(), get())
    }
}