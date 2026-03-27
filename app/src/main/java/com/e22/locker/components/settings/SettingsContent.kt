package com.e22.locker.components.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.e22.locker.presentation.AppViewModel

@Composable
fun SettingsContent(navController: NavController, appViewModel: AppViewModel) {
    var dispatch by remember {
        mutableStateOf(false)
    }

    val currentUser by appViewModel.currentUser

    LaunchedEffect(key1 = dispatch) {
        ///appViewModel.logout()
        /*navController.navigate("login"){
            popUpTo("login"){
                inclusive = true
            }
        }*/
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        item {
            Text(
                text = " ${currentUser.full_name} ",
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(start = 5.dp, top = 10.dp, end = 5.dp)
            )
        }
        item {
            Text(
                text = " ${currentUser.email} ",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(5.dp)
            )
        }
        item {
            Spacer(modifier = Modifier.height(25.dp))

            Button(
                onClick = {
                    dispatch = true
                }
            ) {
                Text(text = "Cerrar Sesión")
            }
        }
    }
}