package com.buildleve.levesobuild.reog

import android.app.Activity
import android.graphics.Rect
import android.view.View
import android.widget.FrameLayout
import com.buildleve.levesobuild.reog.presentation.app.BuildLevelsApplication

class BuildLevelsGlobalLayoutUtil {

    private var buildLevelsMChildOfContent: View? = null
    private var buildLevelsUsableHeightPrevious = 0

    fun buildLevelsAssistActivity(activity: Activity) {
        val content = activity.findViewById<FrameLayout>(android.R.id.content)
        buildLevelsMChildOfContent = content.getChildAt(0)

        buildLevelsMChildOfContent?.viewTreeObserver?.addOnGlobalLayoutListener {
            possiblyResizeChildOfContent(activity)
        }
    }

    private fun possiblyResizeChildOfContent(activity: Activity) {
        val buildLevelsUsableHeightNow = buildLevelsComputeUsableHeight()
        if (buildLevelsUsableHeightNow != buildLevelsUsableHeightPrevious) {
            val buildLevelsUsableHeightSansKeyboard = buildLevelsMChildOfContent?.rootView?.height ?: 0
            val buildLevelsHeightDifference = buildLevelsUsableHeightSansKeyboard - buildLevelsUsableHeightNow

            if (buildLevelsHeightDifference > (buildLevelsUsableHeightSansKeyboard / 4)) {
                activity.window.setSoftInputMode(BuildLevelsApplication.buildLevelsInputMode)
            } else {
                activity.window.setSoftInputMode(BuildLevelsApplication.buildLevelsInputMode)
            }
//            mChildOfContent?.requestLayout()
            buildLevelsUsableHeightPrevious = buildLevelsUsableHeightNow
        }
    }

    private fun buildLevelsComputeUsableHeight(): Int {
        val r = Rect()
        buildLevelsMChildOfContent?.getWindowVisibleDisplayFrame(r)
        return r.bottom - r.top  // Visible height без status bar
    }
}