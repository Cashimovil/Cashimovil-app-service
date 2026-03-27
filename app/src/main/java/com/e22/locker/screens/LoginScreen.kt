package com.e22.locker.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.e22.locker.R
import com.e22.locker.components.extra.JwtManager
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.components.login.LoginContent
import com.e22.locker.presentation.AppViewModel
import com.e22.locker.presentation.AuthViewModel
import com.e22.locker.ui.theme.whiteColor
import com.e22.locker.utils.helpers.SecureStorage

@Composable
fun LoginScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    appViewModel: AppViewModel,
    jwtManager: JwtManager,
    sharedPreferencesManager: SharedPreferencesManager,
    secureStorage: SecureStorage
) {

    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(whiteColor)
        ) {


            Image(
                painter = painterResource(id = R.drawable.back),
                contentDescription = "Background Image",
                contentScale = _root_ide_package_.androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .padding(it)
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LoginContent(
                    navController = navController,
                    authViewModel = authViewModel,
                    appViewModel = appViewModel,
                    sharedPreferencesManager = sharedPreferencesManager,
                    jwtManager = jwtManager,
                    snackbarHostState = snackbarHostState,
                    secureStorage = secureStorage
                )
            }
        }
    }
}