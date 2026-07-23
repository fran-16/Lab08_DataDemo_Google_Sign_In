package com.rezzalab.demodata

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rezzalab.demodata.ui.navigation.AppNavigation
import com.rezzalab.demodata.ui.theme.AppTheme
import com.rezzalab.demodata.ui.viewmodel.SessionViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as DemoDataApp

        setContent {
            val sessionViewModel: SessionViewModel = viewModel(
                factory = SessionViewModel.Factory(app.sessionManager)
            )
            val isDarkModePref by sessionViewModel.isDarkMode.collectAsStateWithLifecycle()
            val usarModoOscuro = isDarkModePref ?: isSystemInDarkTheme()

            AppTheme(
                darkTheme = usarModoOscuro,
                dynamicColor = false
            ) {
                AppNavigation(sessionViewModel)
            }
        }
    }
}
