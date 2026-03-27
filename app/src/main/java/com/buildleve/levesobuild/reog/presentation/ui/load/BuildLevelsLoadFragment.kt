package com.buildleve.levesobuild.reog.presentation.ui.load

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.buildleve.levesobuild.MainActivity
import com.buildleve.levesobuild.R
import com.buildleve.levesobuild.databinding.FragmentLoadBuildLevelsBinding
import com.buildleve.levesobuild.reog.data.shar.BuildLevelsSharedPreference
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel


class BuildLevelsLoadFragment : Fragment(R.layout.fragment_load_build_levels) {
    private lateinit var buildLevelsLoadBinding: FragmentLoadBuildLevelsBinding

    private val buildLevelsLoadViewModel by viewModel<BuildLevelsLoadViewModel>()

    private val buildLevelsSharedPreference by inject<BuildLevelsSharedPreference>()

    private var buildLevelsUrl = ""

    private val buildLevelsRequestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        buildLevelsSharedPreference.buildLevelsNotificationState = 2
        buildLevelsNavigateToSuccess(buildLevelsUrl)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        buildLevelsLoadBinding = FragmentLoadBuildLevelsBinding.bind(view)

        buildLevelsLoadBinding.buildLevelsGrandButton.setOnClickListener {
            val buildLevelsPermission = Manifest.permission.POST_NOTIFICATIONS
            buildLevelsRequestNotificationPermission.launch(buildLevelsPermission)
        }

        buildLevelsLoadBinding.buildLevelsSkipButton.setOnClickListener {
            buildLevelsSharedPreference.buildLevelsNotificationState = 1
            buildLevelsSharedPreference.buildLevelsNotificationRequest =
                (System.currentTimeMillis() / 1000) + 259200
            buildLevelsNavigateToSuccess(buildLevelsUrl)
        }

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                buildLevelsLoadViewModel.buildLevelsHomeScreenState.collect {
                    when (it) {
                        is BuildLevelsLoadViewModel.BuildLevelsHomeScreenState.BuildLevelsLoading -> {

                        }

                        is BuildLevelsLoadViewModel.BuildLevelsHomeScreenState.BuildLevelsError -> {
                            requireActivity().startActivity(
                                Intent(
                                    requireContext(),
                                    MainActivity::class.java
                                )
                            )
                            requireActivity().finish()
                        }

                        is BuildLevelsLoadViewModel.BuildLevelsHomeScreenState.BuildLevelsSuccess -> {
                            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.S_V2) {
                                val buildLevelsNotificationState = buildLevelsSharedPreference.buildLevelsNotificationState
                                when (buildLevelsNotificationState) {
                                    0 -> {
                                        buildLevelsLoadBinding.buildLevelsNotiGroup.visibility = View.VISIBLE
                                        buildLevelsLoadBinding.buildLevelsLoadingGroup.visibility = View.GONE
                                        buildLevelsUrl = it.data
                                    }
                                    1 -> {
                                        if (System.currentTimeMillis() / 1000 > buildLevelsSharedPreference.buildLevelsNotificationRequest) {
                                            buildLevelsLoadBinding.buildLevelsNotiGroup.visibility = View.VISIBLE
                                            buildLevelsLoadBinding.buildLevelsLoadingGroup.visibility = View.GONE
                                            buildLevelsUrl = it.data
                                        } else {
                                            buildLevelsNavigateToSuccess(it.data)
                                        }
                                    }
                                    2 -> {
                                        buildLevelsNavigateToSuccess(it.data)
                                    }
                                }
                            } else {
                                buildLevelsNavigateToSuccess(it.data)
                            }
                        }

                        BuildLevelsLoadViewModel.BuildLevelsHomeScreenState.BuildLevelsNotInternet -> {
                            buildLevelsLoadBinding.buildLevelsStateGroup.visibility = View.VISIBLE
                            buildLevelsLoadBinding.buildLevelsLoadingGroup.visibility = View.GONE
                        }
                    }
                }
            }
        }
    }


    private fun buildLevelsNavigateToSuccess(data: String) {
        findNavController().navigate(
            R.id.action_buildLevelsLoadFragment_to_buildLevelsV,
            bundleOf(BUILD_LEVELS_D to data)
        )
    }

    companion object {
        const val BUILD_LEVELS_D = "buildLevelsData"
    }
}