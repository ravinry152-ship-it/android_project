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
import com.example.farmerdegital.data.local.LanguageManager
import com.example.farmerdegital.data.local.TokenManager
import com.example.farmerdegital.data.remote.RetrofitClient
import com.example.farmerdegital.data.repository.AuthRepositoryImpl
import com.example.farmerdegital.uiscreen.auth.AuthUiState
import com.example.farmerdegital.uiscreen.auth.AuthViewModel
import com.example.farmerdegital.uiscreen.auth.ForgotPassWordScreen
import com.example.farmerdegital.uiscreen.auth.LoginScreen
import com.example.farmerdegital.uiscreen.auth.Profile
import com.example.farmerdegital.uiscreen.auth.SignupScreen
import com.example.farmerdegital.uiscreen.daily.AddTransaction
import com.example.farmerdegital.uiscreen.daily.DailySummary
import com.example.farmerdegital.uiscreen.detailproduct.ProductDetailRoute
import com.example.farmerdegital.uiscreen.homescreen.HomeScreen
import com.example.farmerdegital.uiscreen.language.LanguageSelectionScreen
import com.example.farmerdegital.uiscreen.notification.NotificationScreen
import com.example.farmerdegital.uiscreen.product.MarKetScreen
import com.example.farmerdegital.uiscreen.productlist.ManageProductsScreen
import com.example.farmerdegital.uiscreen.productlist.PostProductScreen
import com.example.farmerdegital.uiscreen.store.StoreName
import com.example.farmerdegital.uiscreen.welcomescreen.WelcomeScreen
import kotlinx.coroutines.launch

object Routes {
    const val Daily = "daily"

    const val ADD_TRANSACTION = "add_transaction"

    const val LANGUAGE = "language"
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

    const val SEND_OTP = "send_otp"

    const val Notification = "notification"

    fun detailProduct(productId: Int) = "$DETAIL_PRODUCT/$productId"
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val coroutineScope = rememberCoroutineScope()

    val tokenManager = remember { TokenManager(context) }
    val languageManager = remember { LanguageManager(context) }
    val repository = remember {
        AuthRepositoryImpl(
            authApi = RetrofitClient.authApi,
            tokenManager = tokenManager
        )
    }

    var startDestination by remember { mutableStateOf<String?>(null) }
    var initialLanguage by remember { mutableStateOf(LanguageManager.KHMER) }

    // Check Language & Login Session when App starts
    LaunchedEffect(Unit) {
        val savedLanguage = languageManager.getLanguage()
        initialLanguage = savedLanguage ?: if (languageManager.currentLanguage() == LanguageManager.ENGLISH) {
            LanguageManager.ENGLISH
        } else {
            LanguageManager.KHMER
        }

        if (savedLanguage.isNullOrBlank()) {
            startDestination = Routes.LANGUAGE
            return@LaunchedEffect
        }

        val refreshToken = tokenManager.getRefreshToken()

        startDestination = if (refreshToken.isNullOrBlank()) {
            Routes.WELCOME
        } else {
            val isLoggedIn = repository.restoreSession()
            if (isLoggedIn) {
                Routes.HOME
            } else {
                Routes.LOGIN
            }
        }
    }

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
        // 0. Language Selection Screen
        composable(Routes.LANGUAGE) {
            LanguageSelectionScreen(
                initialLanguage = initialLanguage,
                onContinue = { languageCode ->
                    coroutineScope.launch {
                        val localeUnchanged =
                            languageManager.currentLanguage() == languageCode
                        languageManager.setLanguage(languageCode)
                        if (localeUnchanged) {
                            if (!navController.popBackStack()) {
                                val refreshToken = tokenManager.getRefreshToken()
                                val nextDestination = when {
                                    refreshToken.isNullOrBlank() -> Routes.WELCOME
                                    repository.restoreSession() -> Routes.HOME
                                    else -> Routes.LOGIN
                                }
                                navController.navigate(nextDestination) {
                                    popUpTo(Routes.LANGUAGE) {
                                        inclusive = true
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }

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
                },
                onForgotPasswordClick = {
                    navController.navigate(Routes.SEND_OTP) {
                        launchSingleTop = true
                    }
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

        // 4b. Send OTP / Forgot Password Screen
        composable(Routes.SEND_OTP) {
            val authViewModel: AuthViewModel = viewModel()
            val uiState by authViewModel.uiState.collectAsState()

            val isLoading = uiState is AuthUiState.Loading
            val errorMessage = (uiState as? AuthUiState.Error)?.message

            var onOtpSentSuccess by remember { mutableStateOf<(() -> Unit)?>(null) }

            LaunchedEffect(uiState) {
                when (val current = uiState) {
                    is AuthUiState.Success -> {
                        val callback = onOtpSentSuccess
                        onOtpSentSuccess = null
                        authViewModel.resetState()
                        if (callback != null) {
                            // ផ្ញើ OTP ទៅ Email ជោគជ័យ -> ប្ដូរទៅ Form បញ្ចូល OTP ក្នុង ForgotPassWordScreen
                            callback()
                        } else {
                            // Verify OTP ជោគជ័យ -> ចូលទៅ Home Screen និងសម្អាត stack ផ្នែក Auth
                            navController.navigate(Routes.HOME) {
                                popUpTo(0) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    }
                    is AuthUiState.Error -> {
                        onOtpSentSuccess = null
                    }
                    else -> Unit
                }
            }

            ForgotPassWordScreen(
                isLoading = isLoading,
                errorMessage = errorMessage,
                onClearError = {
                    authViewModel.clearError()
                },
                onSendOtpClick = { email, onSuccess ->
                    onOtpSentSuccess = onSuccess
                    authViewModel.sendForgotPasswordOtp(email)
                },
                onVerifyOtpLoginClick = { email, otp ->
                    onOtpSentSuccess = null
                    authViewModel.verifyOtp(email, otp)
                },
                onBackToLoginClick = {
                    authViewModel.resetState()
                    if (!navController.popBackStack()) {
                        navController.navigate(Routes.LOGIN) {
                            launchSingleTop = true
                        }
                    }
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
            StoreName(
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


        composable(Routes.Notification) {
            NotificationScreen(
                onNavigateBack = {
                    if (!navController.popBackStack(Routes.HOME, inclusive = false)) {
                        navController.navigate(Routes.HOME) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(Routes.Daily) {
            DailySummary(
                onNavigateBack = {
                    if (!navController.popBackStack(Routes.HOME, inclusive = false)) {
                        navController.navigate(Routes.HOME) {
                            launchSingleTop = true
                        }
                    }
                },
                onAddTransactionClick = {
                    navController.navigate(Routes.ADD_TRANSACTION)
                }
            )
        }

        composable(Routes.ADD_TRANSACTION) {
            AddTransaction (
                onNavigateBack = {
                    if (!navController.popBackStack(Routes.Daily, inclusive = false)) {
                        navController.navigate(Routes.Daily) {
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
                    // TODO: navController.navigate(Routes.EDIT_PROFILE)
                },
                onMyFarmsClick = {
                    // TODO: navController.navigate(Routes.MY_FARMS)
                },
                onOrdersClick = {
                    // TODO: navController.navigate(Routes.ORDERS)
                },
                onLanguageClick = {
                    navController.navigate(Routes.LANGUAGE)
                },
                onHelpClick = {
                    // Support bottom sheet នឹងបើកស្វ័យប្រវត្តិនៅក្នុង Profile()
                    // ឬអាចបន្ថែម analytics / log ត្រង់នេះបាន
                },
                onLogout = {
                    coroutineScope.launch {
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