package com.example.farmerdegital.uiscreen.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.farmerdegital.uiscreen.auth.AuthUiState
import com.example.farmerdegital.uiscreen.auth.AuthViewModel
import com.example.farmerdegital.uiscreen.auth.LoginScreen
import com.example.farmerdegital.uiscreen.auth.SignupScreen
import com.example.farmerdegital.uiscreen.homescreen.HomeScreen
import com.example.farmerdegital.uiscreen.welcomescreen.WelcomeScreen

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val HOME = "home"
    const val PRODUCT = "product"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.WELCOME
    ) {
        // 1. Welcome Screen
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onGetStarted = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
                onSkip = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                }
            )
        }

        // 2. Login Screen
        composable(Routes.LOGIN) {
            val authViewModel: AuthViewModel = viewModel()
            val uiState by authViewModel.uiState.collectAsState()

            val isLoading = uiState is AuthUiState.Loading
            val errorMessage = (uiState as? AuthUiState.Error)?.message

            LaunchedEffect(uiState) {
                val current = uiState
                if (current is AuthUiState.Success && !current.isSignup) {
                    authViewModel.resetState()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            }

            LoginScreen(
                isLoading = isLoading,
                errorMessage = errorMessage,
                onClearError = { authViewModel.clearError() },
                onLoginClick = { username, password, _ ->
                    authViewModel.login(username, password)
                },
                onSignupClick = {
                    navController.navigate(Routes.SIGNUP)
                }
            )
        }

        // 3. Signup Screen
        composable(Routes.SIGNUP) {
            val authViewModel: AuthViewModel = viewModel()

            SignupScreen(
                viewModel = authViewModel,
                onLoginClick = {
                    navController.popBackStack()
                },
                onSignupSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SIGNUP) { inclusive = true }
                    }
                }
            )
        }

        // 4. Home Screen
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToProduct = { navController.navigate(Routes.PRODUCT) }
            )
        }

        // 5. Product Screen
        composable(Routes.PRODUCT) {
            // ProductScreen(
            //     onBackClick = { navController.popBackStack() }
            // )
        }
    }
}