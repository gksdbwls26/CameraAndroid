package com.example.seniorguard.ui.navigation

import android.util.Log
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.compose.runtime.Composable
import androidx.navigation.compose.composable
import com.example.seniorguard.ui.guardian.GuardianScreen
import com.example.seniorguard.ui.mode.ModeSelectScreen
import com.example.seniorguard.ui.monitoring.MonitoringScreen


@Composable
fun NavGraph (
    navController: NavHostController,
    startDestination: String = Screen.ModeSelect.route
){
    NavHost(navController, startDestination) {
        composable(Screen.ModeSelect.route) {
            Log.d("NavGraph", "startDestination = $startDestination")
            ModeSelectScreen(
                onSelectGuardian = { navController.navigate(Screen.Guardian.route) },
                onSelectMonitoring = { navController.navigate(Screen.Monitoring.route) }
            )
        }

        composable(Screen.Guardian.route) {
            GuardianScreen(navController = navController)
        }
        /*
        composable(Screen.NotificationDetail.route) {
            NotificationDetailScreen(navController)
        }
         */
        composable(Screen.Monitoring.route) {
            MonitoringScreen()//viewModel은 자동으로 Hilt를 통해 주입되는 ViewModel이라 파라미터 필요없음
        }
        /*
        composable(Screen.CameraSetup.route) {
            CameraSetupScreen(navController)
        }

         */
    }
}