package com.rezzalab.demodata.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.rezzalab.demodata.DemoDataApp
import com.rezzalab.demodata.ui.screens.AudioScreen
import com.rezzalab.demodata.ui.screens.GpsScreen
import com.rezzalab.demodata.ui.screens.LoginScreen
import com.rezzalab.demodata.ui.screens.MediaScreen
import com.rezzalab.demodata.ui.screens.ProfileScreen
import com.rezzalab.demodata.ui.screens.RegisterScreen
import com.rezzalab.demodata.ui.viewmodel.AudioViewModel
import com.rezzalab.demodata.ui.viewmodel.GpsViewModel
import com.rezzalab.demodata.ui.viewmodel.MediaViewModel
import com.rezzalab.demodata.ui.viewmodel.SessionViewModel
import com.rezzalab.demodata.ui.viewmodel.SyncViewModel

private const val AUTH_GRAPH = "auth"
private const val MAIN_GRAPH = "main"
private const val LOGIN_ROUTE = "login"
private const val REGISTER_ROUTE = "register"

private data class Tab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun AppNavigation(sessionViewModel: SessionViewModel) {
    val rootNavController = rememberNavController()
    val loggedIn by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle()

    LaunchedEffect(loggedIn) {
        if (loggedIn) {
            rootNavController.navigate(MAIN_GRAPH) {
                popUpTo(AUTH_GRAPH) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            rootNavController.navigate(AUTH_GRAPH) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = rootNavController,
        startDestination = AUTH_GRAPH
    ) {
        navigation(
            startDestination = LOGIN_ROUTE,
            route = AUTH_GRAPH
        ) {
            composable(LOGIN_ROUTE) {
                LoginScreen(
                    onSubmit = sessionViewModel::login,
                    onRegisterNavigate = { rootNavController.navigate(REGISTER_ROUTE) },
                    onGoogleLogin = sessionViewModel::loginWithGoogle
                )
            }

            composable(REGISTER_ROUTE) {
                RegisterScreen(
                    onRegister = sessionViewModel::register,
                    onBack = { rootNavController.popBackStack() }
                )
            }
        }

        composable(MAIN_GRAPH) {
            MainScaffold(sessionViewModel)
        }
    }
}

@Composable
private fun MainScaffold(sessionViewModel: SessionViewModel) {
    val app = LocalContext.current.applicationContext as DemoDataApp
    val gpsViewModel = viewModel<GpsViewModel>(factory = GpsViewModel.Factory(app.gpsRepository))
    val mediaViewModel = viewModel<MediaViewModel>(factory = MediaViewModel.Factory(app.mediaRepository))
    val audioViewModel = viewModel<AudioViewModel>(factory = AudioViewModel.Factory(app.audioRepository))
    val syncViewModel = viewModel<SyncViewModel>(
        factory = SyncViewModel.Factory(app.gpsRepository, app.mediaRepository, app.audioRepository)
    )

    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val tabs = listOf(
        Tab("gps", "GNSS", Icons.Default.Place),
        Tab("media", "Media", Icons.Default.PhotoCamera),
        Tab("audio", "Audio", Icons.Default.GraphicEq),
        Tab("profile", "Perfil", Icons.Default.Person)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    val selected = entry?.destination
                        ?.hierarchy
                        ?.any { it.route == tab.route } == true

                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(navController, "gps", Modifier.padding(padding)) {
            composable("gps") { GpsScreen(gpsViewModel) }
            composable("media") { MediaScreen(mediaViewModel) }
            composable("audio") { AudioScreen(audioViewModel) }
            composable("profile") {
                ProfileScreen(
                    sessionVm = sessionViewModel,
                    syncViewModel = syncViewModel,
                    onLogout = sessionViewModel::logout
                )
            }
        }
    }
}
