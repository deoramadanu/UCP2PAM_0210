package com.ternakku.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ternakku.app.ui.screens.DetailScreen
import com.ternakku.app.ui.screens.FormScreen
import com.ternakku.app.ui.screens.HomeScreen
import com.ternakku.app.ui.screens.LoginScreen
import com.ternakku.app.ui.screens.RegisterScreen
import com.ternakku.app.ui.viewmodel.AuthViewModel
import com.ternakku.app.ui.viewmodel.HewanViewModel

@Composable
fun TernakNavGraph(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    navController: NavHostController = rememberNavController()
) {
    val authState by authViewModel.uiState.collectAsState()
    val listState by hewanViewModel.listState.collectAsState()
    val detailState by hewanViewModel.detailState.collectAsState()
    val formState by hewanViewModel.formState.collectAsState()

    val expiredMsg = listState.sessionExpiredMessage
        ?: detailState.sessionExpiredMessage
        ?: formState.sessionExpiredMessage

    LaunchedEffect(expiredMsg) {
        if (expiredMsg != null) {
            hewanViewModel.clearSessionExpired()
            authViewModel.logout(expiredMsg)
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val startDestination = if (authState.isLoggedIn) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onBackToLogin = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onAddClick = {
                    navController.navigate(Screen.Form.createRoute(-1))
                },
                onItemClick = { hewanId ->
                    navController.navigate(Screen.Detail.createRoute(hewanId))
                },
                onEditClick = { hewanId ->
                    navController.navigate(Screen.Form.createRoute(hewanId))
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            DetailScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onBack = { navController.popBackStack() },
                onEditClick = { id ->
                    navController.navigate(Screen.Form.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.Form.route,
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            FormScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
