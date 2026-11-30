package com.example.koadiaccountingservice.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.koadiaccountingservice.ui.auth.AuthViewModel
import com.example.koadiaccountingservice.ui.auth.LoginScreen
import com.example.koadiaccountingservice.ui.auth.RegisterScreen
import com.example.koadiaccountingservice.ui.home.HomeScreen

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel = viewModel(),
    navController: NavHostController = rememberNavController(),
) {
    val sessionEmail by authViewModel.sessionEmail.collectAsState()
    var showRegisteredMessage by rememberSaveable { mutableStateOf(false) }

    val startDestination = if (sessionEmail != null) Routes.HOME else Routes.LOGIN

    LaunchedEffect(sessionEmail) {
        if (sessionEmail != null) {
            navController.navigate(Routes.HOME) {
                popUpTo(Routes.LOGIN) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            val current = navController.currentBackStackEntry?.destination?.route
            if (current == Routes.HOME) {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.HOME) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                registeredMessage = showRegisteredMessage,
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                onConsumedRegisterMessage = { showRegisteredMessage = false },
                viewModel = authViewModel,
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    showRegisteredMessage = true
                    navController.popBackStack()
                },
                onNavigateLogin = { navController.popBackStack() },
                viewModel = authViewModel,
            )
        }
        composable(Routes.HOME) {
            if (sessionEmail == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            } else {
                HomeScreen(
                    authViewModel = authViewModel,
                    onLogout = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    },
                )
            }
        }
    }
}