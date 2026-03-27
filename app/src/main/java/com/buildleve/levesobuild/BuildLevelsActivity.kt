package com.buildleve.levesobuild

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import com.buildleve.levesobuild.reog.BuildLevelsGlobalLayoutUtil
import com.buildleve.levesobuild.reog.presentation.app.BuildLevelsApplication
import com.buildleve.levesobuild.reog.presentation.pushhandler.BuildLevelsPushHandler
import com.buildleve.levesobuild.reog.buildLevelsSetupSystemBars
import org.koin.android.ext.android.inject

class BuildLevelsActivity : AppCompatActivity() {

    private val buildLevelsPushHandler by inject<BuildLevelsPushHandler>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        buildLevelsSetupSystemBars()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContentView(R.layout.activity_build_levels)
        val buildLevelsRootView = findViewById<View>(android.R.id.content)
        BuildLevelsGlobalLayoutUtil().buildLevelsAssistActivity(this)
        ViewCompat.setOnApplyWindowInsetsListener(buildLevelsRootView) { buildLevelsView, buildLevelsInsets ->
            val buildLevelsSystemBars = buildLevelsInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            val buildLevelsDisplayCutout = buildLevelsInsets.getInsets(WindowInsetsCompat.Type.displayCutout())
            val buildLevelsIme = buildLevelsInsets.getInsets(WindowInsetsCompat.Type.ime())


            val buildLevelsTopPadding = maxOf(buildLevelsSystemBars.top, buildLevelsDisplayCutout.top)
            val buildLevelsLeftPadding = maxOf(buildLevelsSystemBars.left, buildLevelsDisplayCutout.left)
            val buildLevelsRightPadding = maxOf(buildLevelsSystemBars.right, buildLevelsDisplayCutout.right)
            window.setSoftInputMode(BuildLevelsApplication.buildLevelsInputMode)

            if (window.attributes.softInputMode == WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN) {
                Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "ADJUST PUN")
                val buildLevelsBottomInset = maxOf(buildLevelsSystemBars.bottom, buildLevelsDisplayCutout.bottom)

                buildLevelsView.setPadding(buildLevelsLeftPadding, buildLevelsTopPadding, buildLevelsRightPadding, 0)

                buildLevelsView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = buildLevelsBottomInset
                }
            } else {
                Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "ADJUST RESIZE")

                val buildLevelsBottomInset = maxOf(buildLevelsSystemBars.bottom, buildLevelsDisplayCutout.bottom, buildLevelsIme.bottom)

                buildLevelsView.setPadding(buildLevelsLeftPadding, buildLevelsTopPadding, buildLevelsRightPadding, 0)

                buildLevelsView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = buildLevelsBottomInset
                }
            }



            WindowInsetsCompat.CONSUMED
        }
        Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Activity onCreate()")
        buildLevelsPushHandler.buildLevelsHandlePush(intent.extras)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            buildLevelsSetupSystemBars()
        }
    }

    override fun onResume() {
        super.onResume()
        buildLevelsSetupSystemBars()
    }
}