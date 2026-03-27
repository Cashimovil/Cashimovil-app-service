package com.e22.locker.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.e22.locker.components.extra.JwtManager
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.domain.model.EnableDeviceViewModel
import com.e22.locker.presentation.AppViewModel
import com.e22.locker.presentation.AuthViewModel
import com.e22.locker.presentation.PaymentsViewModel
import com.e22.locker.screens.HomeScreen
import com.e22.locker.screens.LoginScreen
import com.e22.locker.screens.RegisterDeviceScreen
import com.e22.locker.screens.information.PaymentCompletedScreen
import com.e22.locker.screens.password.CreatePasswordScreen
import com.e22.locker.screens.payment.PaymentsListScreen
import com.e22.locker.screens.payment.SelectPaymentMethodScreen
import com.e22.locker.utils.helpers.SecureStorage

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel = hiltViewModel(),
    viewModel: AppViewModel = hiltViewModel(),
    paymentsViewModel: PaymentsViewModel = hiltViewModel(),
    jwtManager: JwtManager,
    sharedPreferencesManager: SharedPreferencesManager,
    startDestination: String,
    enableDeviceViewModel: EnableDeviceViewModel = hiltViewModel(),
    securetStorage: SecureStorage
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    NavHost(navController = navController, startDestination) {
        composable("login") {
            LoginScreen(
                navController = navController,
                authViewModel = authViewModel,
                appViewModel = viewModel,
                jwtManager = jwtManager,
                sharedPreferencesManager,
                securetStorage
            )
        }

        composable("home") {
            HomeScreen(
                appViewModel = viewModel,
                paymentsViewModel = paymentsViewModel,
                sharedPreferencesManager = sharedPreferencesManager,
                snackbarHostState = snackbarHostState,
                authViewModel = authViewModel,
                jwtManager = jwtManager,
                secureStorage = securetStorage
            )
        }

        composable("create_password") {
            CreatePasswordScreen(
                navController = navController,
                appViewModel = viewModel,
                snackbarHostState = snackbarHostState,
                sharedPreferencesManager = sharedPreferencesManager
            )
        }
        //composable("settings") {
        //   snackBarHostState
        //  SettingsScreen(navController = navController, appViewModel = viewModel, snackbarHostState = s)
        //}
        composable("list_payments") {
            PaymentsListScreen(
                navController = navController,
                sharedPreferencesManager = sharedPreferencesManager,
                snackbarHostState = snackbarHostState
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
                paymentJson = json // ⬅️ Aquí sí lo pasas ya como parámetro
            )
        }

        composable("register_device") {
            RegisterDeviceScreen(
                navController = navController,
                appViewModel = viewModel,
                sharedPreferencesManager = sharedPreferencesManager,
                enableDeviceViewModel = enableDeviceViewModel,

                )
        }

        composable("completed_payments") {
            PaymentCompletedScreen(
                navController = navController
            )
        }
    }
}