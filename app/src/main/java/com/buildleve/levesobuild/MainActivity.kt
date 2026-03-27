package com.buildleve.levesobuild

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.buildleve.levesobuild.reog.presentation.app.userPreferences
import com.buildleve.levesobuild.ui.navigation.AppNavGraph
import com.buildleve.levesobuild.ui.theme.BuildLevelsTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val prefs = context.userPreferences
            val themePreference by prefs.theme.collectAsState(initial = "SYSTEM")
            val isSystemDark = isSystemInDarkTheme()

            val darkTheme = when (themePreference) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemDark
            }

            BuildLevelsTheme(darkTheme = darkTheme) {
                AppNavGraph()
            }
        }
    }
}
