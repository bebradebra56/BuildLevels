package com.buildleve.levesobuild.reog.presentation.ui.view

import android.annotation.SuppressLint
import android.widget.FrameLayout
import androidx.lifecycle.ViewModel

class BuildLevelsDataStore : ViewModel(){
    val buildLevelsViList: MutableList<BuildLevelsVi> = mutableListOf()
    var buildLevelsIsFirstCreate = true
    @SuppressLint("StaticFieldLeak")
    lateinit var buildLevelsContainerView: FrameLayout
    @SuppressLint("StaticFieldLeak")
    lateinit var buildLevelsView: BuildLevelsVi

}