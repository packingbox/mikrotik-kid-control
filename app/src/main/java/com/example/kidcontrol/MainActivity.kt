package com.example.kidcontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kidcontrol.ui.home.HomeScreen
import com.example.kidcontrol.ui.home.HomeViewModel
import com.example.kidcontrol.ui.schedule.ScheduleEditScreen
import com.example.kidcontrol.ui.schedule.ScheduleEditViewModel
import com.example.kidcontrol.ui.settings.SettingsScreen
import com.example.kidcontrol.ui.settings.SettingsViewModel
import com.example.kidcontrol.ui.theme.KidControlTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as KidControlApp
        setContent {
            KidControlTheme {
                KidControlNavHost(app = app)
            }
        }
    }
}

@Composable
private fun KidControlNavHost(app: KidControlApp) {
    val navController = rememberNavController()
    val startDestination = remember {
        if (app.configStore.isConfigured()) "home" else "settings"
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable("home") {
            val vm: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(app.repository)
            )
            HomeScreen(
                viewModel = vm,
                onOpenSettings = { navController.navigate("settings") },
                onEditSchedule = { userId -> navController.navigate("schedule/$userId") }
            )
        }

        composable(
            route = "schedule/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId").orEmpty()
            val vm: ScheduleEditViewModel = viewModel(
                factory = ScheduleEditViewModel.factory(app.repository, userId)
            )
            ScheduleEditScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable("settings") {
            val vm: SettingsViewModel = viewModel(
                factory = SettingsViewModel.factory(app.configStore, app.repository)
            )
            SettingsScreen(
                viewModel = vm,
                canNavigateBack = navController.previousBackStackEntry != null,
                onBack = { navController.popBackStack() },
                onSavedSuccess = {
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
