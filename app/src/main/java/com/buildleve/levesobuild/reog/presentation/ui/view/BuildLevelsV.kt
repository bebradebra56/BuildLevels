package com.buildleve.levesobuild.reog.presentation.ui.view

import android.content.DialogInterface
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.buildleve.levesobuild.reog.presentation.app.BuildLevelsApplication
import com.buildleve.levesobuild.reog.presentation.ui.load.BuildLevelsLoadFragment
import org.koin.android.ext.android.inject

class BuildLevelsV : Fragment(){

    private lateinit var buildLevelsPhoto: Uri
    private var buildLevelsFilePathFromChrome: ValueCallback<Array<Uri>>? = null

    private val buildLevelsTakeFile: ActivityResultLauncher<PickVisualMediaRequest> = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        buildLevelsFilePathFromChrome?.onReceiveValue(arrayOf(it ?: Uri.EMPTY))
        buildLevelsFilePathFromChrome = null
    }

    private val buildLevelsTakePhoto: ActivityResultLauncher<Uri> = registerForActivityResult(ActivityResultContracts.TakePicture()) {
        if (it) {
            buildLevelsFilePathFromChrome?.onReceiveValue(arrayOf(buildLevelsPhoto))
            buildLevelsFilePathFromChrome = null
        } else {
            buildLevelsFilePathFromChrome?.onReceiveValue(null)
            buildLevelsFilePathFromChrome = null
        }
    }

    private val buildLevelsDataStore by activityViewModels<BuildLevelsDataStore>()


    private val buildLevelsViFun by inject<BuildLevelsViFun>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Fragment onCreate")
        CookieManager.getInstance().setAcceptCookie(true)
        requireActivity().onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (buildLevelsDataStore.buildLevelsView.canGoBack()) {
                        buildLevelsDataStore.buildLevelsView.goBack()
                        Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "WebView can go back")
                    } else if (buildLevelsDataStore.buildLevelsViList.size > 1) {
                        Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "WebView can`t go back")
                        buildLevelsDataStore.buildLevelsViList.removeAt(buildLevelsDataStore.buildLevelsViList.lastIndex)
                        Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "WebView list size ${buildLevelsDataStore.buildLevelsViList.size}")
                        buildLevelsDataStore.buildLevelsView.destroy()
                        val previousWebView = buildLevelsDataStore.buildLevelsViList.last()
                        buildLevelsAttachWebViewToContainer(previousWebView)
                        buildLevelsDataStore.buildLevelsView = previousWebView
                    }
                }

            })
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        if (buildLevelsDataStore.buildLevelsIsFirstCreate) {
            buildLevelsDataStore.buildLevelsIsFirstCreate = false
            buildLevelsDataStore.buildLevelsContainerView = FrameLayout(requireContext()).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                id = View.generateViewId()
            }
            return buildLevelsDataStore.buildLevelsContainerView
        } else {
            return buildLevelsDataStore.buildLevelsContainerView
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "onViewCreated")
        if (buildLevelsDataStore.buildLevelsViList.isEmpty()) {
            buildLevelsDataStore.buildLevelsView = BuildLevelsVi(requireContext(), object :
                BuildLevelsCallBack {
                override fun buildLevelsHandleCreateWebWindowRequest(buildLevelsVi: BuildLevelsVi) {
                    buildLevelsDataStore.buildLevelsViList.add(buildLevelsVi)
                    Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "WebView list size = ${buildLevelsDataStore.buildLevelsViList.size}")
                    Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "CreateWebWindowRequest")
                    buildLevelsDataStore.buildLevelsView = buildLevelsVi
                    buildLevelsVi.buildLevelsSetFileChooserHandler { callback ->
                        buildLevelsHandleFileChooser(callback)
                    }
                    buildLevelsAttachWebViewToContainer(buildLevelsVi)
                }

            }, buildLevelsWindow = requireActivity().window).apply {
                buildLevelsSetFileChooserHandler { callback ->
                    buildLevelsHandleFileChooser(callback)
                }
            }
            buildLevelsDataStore.buildLevelsView.buildLevelsFLoad(arguments?.getString(
                BuildLevelsLoadFragment.BUILD_LEVELS_D) ?: "")
//            ejvview.fLoad("www.google.com")
            buildLevelsDataStore.buildLevelsViList.add(buildLevelsDataStore.buildLevelsView)
            buildLevelsAttachWebViewToContainer(buildLevelsDataStore.buildLevelsView)
        } else {
            buildLevelsDataStore.buildLevelsViList.forEach { webView ->
                webView.buildLevelsSetFileChooserHandler { callback ->
                    buildLevelsHandleFileChooser(callback)
                }
            }
            buildLevelsDataStore.buildLevelsView = buildLevelsDataStore.buildLevelsViList.last()

            buildLevelsAttachWebViewToContainer(buildLevelsDataStore.buildLevelsView)
        }
        Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "WebView list size = ${buildLevelsDataStore.buildLevelsViList.size}")
    }

    private fun buildLevelsHandleFileChooser(callback: ValueCallback<Array<Uri>>?) {
        Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "handleFileChooser called, callback: ${callback != null}")

        buildLevelsFilePathFromChrome = callback

        val listItems: Array<out String> = arrayOf("Select from file", "To make a photo")
        val listener = DialogInterface.OnClickListener { _, which ->
            when (which) {
                0 -> {
                    Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Launching file picker")
                    buildLevelsTakeFile.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                1 -> {
                    Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Launching camera")
                    buildLevelsPhoto = buildLevelsViFun.buildLevelsSavePhoto()
                    buildLevelsTakePhoto.launch(buildLevelsPhoto)
                }
            }
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Choose a method")
            .setItems(listItems, listener)
            .setCancelable(true)
            .setOnCancelListener {
                Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "File chooser canceled")
                callback?.onReceiveValue(null)
                buildLevelsFilePathFromChrome = null
            }
            .create()
            .show()
    }

    private fun buildLevelsAttachWebViewToContainer(w: BuildLevelsVi) {
        buildLevelsDataStore.buildLevelsContainerView.post {
            (w.parent as? ViewGroup)?.removeView(w)
            buildLevelsDataStore.buildLevelsContainerView.removeAllViews()
            buildLevelsDataStore.buildLevelsContainerView.addView(w)
        }
    }


}