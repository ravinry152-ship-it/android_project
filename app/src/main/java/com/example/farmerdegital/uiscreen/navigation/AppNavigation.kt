package com.example.farmerdegital.uiscreen.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.farmerdegital.data.local.TokenManager
import com.example.farmerdegital.data.remote.RetrofitClient
import com.example.farmerdegital.data.repository.AuthRepositoryImpl
import com.example.farmerdegital.uiscreen.auth.AuthUiState
import com.example.farmerdegital.uiscreen.auth.AuthViewModel
import com.example.farmerdegital.uiscreen.auth.LoginScreen
import com.example.farmerdegital.uiscreen.auth.Profile
import com.example.farmerdegital.uiscreen.auth.SignupScreen
import com.example.farmerdegital.uiscreen.detailproduct.ProductDetailRoute
import com.example.farmerdegital.uiscreen.homescreen.HomeScreen
import com.example.farmerdegital.uiscreen.product.MarKetScreen
import com.example.farmerdegital.uiscreen.productlist.ManageProductsScreen
import com.example.farmerdegital.uiscreen.productlist.PostProductScreen
import com.example.farmerdegital.uiscreen.store.StoreName
import com.example.farmerdegital.uiscreen.welcomescreen.WelcomeScreen
import kotlinx.coroutines.launch

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val HOME = "home"
    const val PROFILE = "profile"

    // Category Screens
    const val PRODUCT_ALL = "buy_screen"
    const val SALE = "sale_screen"
    const val COMMODITY_PRICE = "commodity_price_screen"
    const val MY_SHOP = "my_shop_screen"
    const val STORE_NAME = "store_name"
    const val PRODUCT_LIST = "product_list"
    const val POST_PRODUCT = "post_product"

    const val DETAIL_PRODUCT = "detail_product"

    fun detailProduct(productId: Int) = "$DETAIL_PRODUCT/$productId"
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val coroutineScope = rememberCoroutineScope()

    val tokenManager = remember { TokenManager(context) }
    val repository = remember {
        AuthRepositoryImpl(
            authApi = RetrofitClient.authApi,
            tokenManager = tokenManager
        )
    }

    var startDestination by remember { mutableStateOf<String?>(null) }

    // Check Login Session when App starts
    LaunchedEffect(Unit) {
        val refreshToken = tokenManager.getRefreshToken()

        startDestination = if (refreshToken.isNullOrBlank()) {
            // No saved account session
            Routes.WELCOME
        } else {
            // Check and refresh saved session
            val isLoggedIn = repository.restoreSession()
            if (isLoggedIn) {
                Routes.HOME
            } else {
                Routes.LOGIN
            }
        }
    }

    // Loading while checking authentication
    if (startDestination == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = startDestination!!
    ) {
        // 1. Welcome Screen
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onGetStarted = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.WELCOME) {
                            inclusive = true
                        }
                    }
                },
                onSkip = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.WELCOME) {
                            inclusive = true
                        }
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
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            }

            LoginScreen(
                isLoading = isLoading,
                errorMessage = errorMessage,
                onClearError = {
                    authViewModel.clearError()
                },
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
                        popUpTo(Routes.SIGNUP) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // 4. Home Screen
        composable(Routes.HOME) {
            HomeScreen(
                navController = navController,
                onNavigateToProduct = {
                    navController.navigate(Routes.PRODUCT_ALL)
                }
            )
        }

        // 5. Product Screen

        composable(Routes.PRODUCT_ALL) {
            MarKetScreen(
                onBackToHome = {
                    if (!navController.popBackStack(Routes.HOME, inclusive = false)) {
                        navController.navigate(Routes.HOME) {
                            launchSingleTop = true
                        }
                    }
                },
                onItemClick = { item ->
                    val productId = item.id.toIntOrNull()
                    if (productId != null) {
                        navController.navigate(Routes.detailProduct(productId))
                    }
                }
            )
        }


        composable(Routes.STORE_NAME) {
            StoreName (
                onNavigateBack = {
                    if (!navController.popBackStack(Routes.HOME, inclusive = false)) {
                        navController.navigate(Routes.HOME) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }


        composable(
            route = "${Routes.DETAIL_PRODUCT}/{productId}",
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: return@composable
            ProductDetailRoute(
                productId = productId,
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Routes.PRODUCT_ALL) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(Routes.PRODUCT_LIST) {
            ManageProductsScreen(
                onNavigateBack = {
                    if (!navController.popBackStack(Routes.HOME, inclusive = false)) {
                        navController.navigate(Routes.HOME) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }


        composable(Routes.POST_PRODUCT) {
            PostProductScreen(
                onNavigateBack = {
                    if (!navController.popBackStack(Routes.HOME, inclusive = false)) {
                        navController.navigate(Routes.HOME) {
                            launchSingleTop = true
                        }
                    }
                },
                onPostSuccess = {
                    if (!navController.popBackStack(Routes.PRODUCT_LIST, inclusive = false)) {
                        navController.navigate(Routes.PRODUCT_LIST) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
        // 6. Profile Screen
        composable(Routes.PROFILE) {
            Profile(
                onNavigateBack = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Routes.HOME) {
                            launchSingleTop = true
                        }
                    }
                },
                onEditProfile = {
                    // TODO: Navigate to Edit Profile screen if you have one
                },
                onMyFarmsClick = {
                    // TODO: Navigate to My Farms screen
                },
                onOrdersClick = {
                    // TODO: Navigate to Orders screen
                },
                onLanguageClick = {
                    // TODO: Open Language selector
                },
                onHelpClick = {
                    // TODO: Open Help & Support
                },
                onLogout = {
                    coroutineScope.launch {
                        // ប្រសិនបើ TokenManager មាន method clearTokens() ឬ clearSession() សូមហៅវានៅទីនេះ
                        // ឧទាហរណ៍៖ tokenManager.clearTokens()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
    }
}