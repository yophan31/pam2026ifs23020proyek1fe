package org.delcom.pam_2026_ifs23020_proyek1_fe.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.*
import androidx.navigation.compose.*
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.CustomSnackbar
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.*
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.auth.AuthLoginScreen
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.auth.AuthRegisterScreen
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.events.*
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.AuthViewModel
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.SportEventViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun UIApp(
    navController: NavHostController = rememberNavController(),
    sportEventViewModel: SportEventViewModel,
    authViewModel: AuthViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                CustomSnackbar(data, onDismiss = { snackbarHostState.currentSnackbarData?.dismiss() })
            }
        }
    ) { _ ->
        NavHost(navController = navController, startDestination = ConstHelper.RouteNames.Home.path,
            modifier = Modifier.fillMaxSize().background(Color(0xFFF7F8FA))) {

            composable(ConstHelper.RouteNames.AuthLogin.path) {
                AuthLoginScreen(navController, snackbarHostState, authViewModel)
            }
            composable(ConstHelper.RouteNames.AuthRegister.path) {
                AuthRegisterScreen(navController, snackbarHostState, authViewModel)
            }
            composable(ConstHelper.RouteNames.Home.path) {
                HomeScreen(navController, authViewModel, sportEventViewModel)
            }
            composable(ConstHelper.RouteNames.Profile.path) {
                ProfileScreen(navController, authViewModel, sportEventViewModel)
            }
            composable(ConstHelper.RouteNames.Events.path) {
                EventsScreen(navController, authViewModel, sportEventViewModel)
            }
            composable(ConstHelper.RouteNames.EventsAdd.path) {
                EventsAddScreen(navController, snackbarHostState, authViewModel, sportEventViewModel)
            }
            composable(
                route = ConstHelper.RouteNames.EventsDetail.path,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { back ->
                EventDetailScreen(navController, snackbarHostState, authViewModel, sportEventViewModel,
                    back.arguments?.getString("eventId") ?: "")
            }
            composable(
                route = ConstHelper.RouteNames.EventsEdit.path,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { back ->
                EventsEditScreen(navController, snackbarHostState, authViewModel, sportEventViewModel,
                    back.arguments?.getString("eventId") ?: "")
            }
        }
    }
}
