package com.e22.locker.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.e22.locker.components.applayout.AppLayout
import com.e22.locker.components.extra.JwtManager
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.components.home.HomeContent
import com.e22.locker.domain.model.EnableDeviceViewModel
import com.e22.locker.presentation.AppViewModel
import com.e22.locker.presentation.AuthViewModel
import com.e22.locker.presentation.PaymentsViewModel
import com.e22.locker.screens.information.PaymentCompletedScreen
import com.e22.locker.screens.password.CreatePasswordScreen
import com.e22.locker.screens.payment.FillOxxoDetails
import com.e22.locker.screens.payment.OxxoPaymentDetails
import com.e22.locker.screens.payment.PaymentsListScreen
import com.e22.locker.screens.payment.SelectPaymentMethodScreen
import com.e22.locker.ui.theme.mainBackground
import com.e22.locker.utils.helpers.SecureStorage


@Composable
fun HomeScreen(
    appViewModel: AppViewModel,
    paymentsViewModel: PaymentsViewModel,
    sharedPreferencesManager: SharedPreferencesManager,
    snackbarHostState: SnackbarHostState,
    authViewModel: AuthViewModel = hiltViewModel(),
    jwtManager: JwtManager,
    enableDeviceViewModel: EnableDeviceViewModel = hiltViewModel(),
    secureStorage: SecureStorage
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home_content"
    ) {
        // LOGIN (fuera del AppLayout)
        composable("login") {
            LoginScreen(
                navController = navController,
                authViewModel = authViewModel,
                appViewModel = appViewModel,
                jwtManager = jwtManager,
                sharedPreferencesManager = sharedPreferencesManager,
                secureStorage = secureStorage
            )
        }

        composable("home_content") {
            AppLayout(
                navController = navController,
                viewModel = appViewModel,
                content = { navCon, viewModel ->
                    HomeScreenContent(
                        navCon = navCon,
                        viewModel = viewModel,
                        paymentsViewModel = paymentsViewModel,
                        sharedPreferencesManager = sharedPreferencesManager,
                        snackbarHostState = snackbarHostState
                    )
                },
                sharedPreferencesManager = sharedPreferencesManager,
                snackbarHostState = snackbarHostState
            )
        }

        composable("list_payments") {
            AppLayout(
                navController = navController,
                viewModel = appViewModel,
                content = { navCon, _ ->
                    PaymentsListScreen(
                        navController = navCon,
                        sharedPreferencesManager = sharedPreferencesManager,
                        snackbarHostState = snackbarHostState
                    )
                },
                sharedPreferencesManager = sharedPreferencesManager,
                snackbarHostState = snackbarHostState
            )
        }

        composable("speed") {
            AppLayout(
                navController = navController,
                viewModel = appViewModel,
                content = { _, _ ->
                    SpeedScreen()
                },
                sharedPreferencesManager = sharedPreferencesManager,
                snackbarHostState = snackbarHostState
            )
        }

        composable("settings") {
            AppLayout(
                navController = navController,
                viewModel = appViewModel,
                content = { _, _ ->
                    SettingsScreen()
                },
                sharedPreferencesManager = sharedPreferencesManager,
                snackbarHostState = snackbarHostState
            )
        }

        composable("home") {
            HomeScreen(
                appViewModel = appViewModel,
                paymentsViewModel = paymentsViewModel,
                sharedPreferencesManager = sharedPreferencesManager,
                snackbarHostState = snackbarHostState,
                authViewModel = authViewModel,
                jwtManager = jwtManager,
                secureStorage = secureStorage
            )
        }

        composable(
            "select_payment_method?payment={payment}",
            arguments = listOf(
                navArgument("payment") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val json = backStackEntry.arguments?.getString("payment")

            SelectPaymentMethodScreen(
                navController = navController,
                sharedPreferencesManager = sharedPreferencesManager,
                snackbarHostState = snackbarHostState,
                paymentJson = json
            )
        }

        composable(
            "fill_oxxo_details?payment={payment}",
            arguments = listOf(
                navArgument("payment") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val json = backStackEntry.arguments?.getString("payment")
            FillOxxoDetails(
                navController = navController,
                sharedPreferencesManager = sharedPreferencesManager,
                snackbarHostState = snackbarHostState,
                paymentJson = json
            )
        }

        composable(
            "oxxo_payments_details?payment={payment}",
            arguments = listOf(
                navArgument("payment") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val json = backStackEntry.arguments?.getString("payment")
            OxxoPaymentDetails(
                navController = navController,
                sharedPreferencesManager = sharedPreferencesManager,
                snackbarHostState = snackbarHostState,
                paymentJson = json
            )
        }

        composable("register_device") {
            RegisterDeviceScreen(
                navController = navController,
                appViewModel = appViewModel,
                sharedPreferencesManager = sharedPreferencesManager,
                enableDeviceViewModel = enableDeviceViewModel
            )
        }

        composable("completed_payments") {
            PaymentCompletedScreen(
                navController = navController
            )
        }

        composable("create_password") {
            CreatePasswordScreen(
                navController = navController,
                appViewModel = appViewModel,
                snackbarHostState = snackbarHostState,
                sharedPreferencesManager = sharedPreferencesManager
            )
        }


    }
}


@Composable
fun HomeScreenContent(
    navCon: NavController,
    viewModel: AppViewModel,
    paymentsViewModel: PaymentsViewModel,
    sharedPreferencesManager: SharedPreferencesManager,
    snackbarHostState: SnackbarHostState
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mainBackground)
    ) {
        HomeContent(
            navController = navCon,
            appViewModel = viewModel,
            paymentsViewModel = paymentsViewModel,
            sharedPreferencesManager = sharedPreferencesManager,
            snackBarHostState = snackbarHostState
        )
    }
}


@Composable
fun SpeedScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mainBackground)
    ) {
        Text("Speed")
    }
}

@Composable
fun SettingsScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mainBackground)
    ) {
        Text("Settings")
    }
}
