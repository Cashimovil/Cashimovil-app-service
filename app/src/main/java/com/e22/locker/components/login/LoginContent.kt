package com.e22.locker.components.login

import android.Manifest
import android.annotation.SuppressLint
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.TelephonyManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.e22.locker.BuildConfig
import com.e22.locker.LockerApp
import com.e22.locker.LockerApp.Companion.context
import com.e22.locker.R
import com.e22.locker.apputils.buttons.CustomButton
import com.e22.locker.apputils.input.OutlinedTextInput
import com.e22.locker.components.extra.JwtManager
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.data.models.auth.AuthRequest
import com.e22.locker.data.models.auth.LoginSchema
import com.e22.locker.data.models.auth.LoginValidator
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.presentation.AppViewModel
import com.e22.locker.presentation.AuthViewModel
import com.e22.locker.presentation.location.LocationViewModel
import com.e22.locker.ui.theme.CustomTypography
import com.e22.locker.ui.theme.blackLabelColor
import com.e22.locker.ui.theme.cardBackgroundColor
import com.e22.locker.ui.theme.greenColor
import com.e22.locker.ui.theme.primaryColor
import com.e22.locker.ui.theme.redColor
import com.e22.locker.ui.theme.redErrorTextColor
import com.e22.locker.utils.helpers.SecureStorage
import javax.inject.Inject



@SuppressLint("SuspiciousIndentation")
@Composable
fun LoginContent(
    navController: NavController,
    authViewModel: AuthViewModel,
    appViewModel: AppViewModel,
    sharedPreferencesManager: SharedPreferencesManager,
    jwtManager: JwtManager,
    snackbarHostState: SnackbarHostState,
    secureStorage: SecureStorage
) {



    val telephonyManager =
        context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

    var imei1: String
    var imei2: String
    try {
        imei1 = telephonyManager.getImei(0) ?: ""
        imei2 = telephonyManager.getImei(1) ?: ""


    } catch (e: Exception) {
        imei1 = "000000000000000"
        imei2 = "000000000000000"
    }

    val locationViewModel: LocationViewModel = hiltViewModel()
    val context = LocalContext.current



    var username by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {
        username = secureStorage.getUsername().orEmpty()
        password = secureStorage.getPassword().orEmpty()
    }

    val passwordVisible = rememberSaveable { mutableStateOf(false) }

    var dispatch by remember {
        mutableStateOf(false)
    }
    var emailMessage by remember {
        mutableStateOf("")
    }
    var emailErrors by remember {
        mutableStateOf(false)
    }
    var passwordMessage by remember {
        mutableStateOf("")
    }
    var passwordErrors by remember {
        mutableStateOf(false)
    }

    val loginState by authViewModel.loginState.collectAsState()
    var shouldHandleResponse by remember { mutableStateOf(false) }
    val errorMessage = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(key1 = dispatch) {

        if (dispatch) {


            val defaultLoginSchema = LoginSchema(
                email = username,
                password = password,
                remember = false
            )

            val userInput =
                defaultLoginSchema.copy(email = username, password = password, remember = true)
            val validationErrors = LoginValidator.validate(userInput)

            if (validationErrors.isEmpty()) {

                println("Validación exitosa!")

                emailErrors = false
                emailMessage = ""

                passwordErrors = false
                passwordMessage = ""

                authViewModel.login(
                    AuthRequest(
                        email = username,
                        password = password
                    )
                )
                shouldHandleResponse = true

            } else {

                validationErrors.forEach {
                    when (it.key) {
                        "email" -> {
                            emailErrors = true
                            emailMessage = it.value
                        } // Si la clave es 'email', marcamos el error
                        "password" -> {
                            passwordErrors = true
                            passwordMessage = it.value
                        }  // Si la clave es 'password', marcamos el error
                    }
                }
                // Limpiar los errores si no se encontraron
                if (!validationErrors.any { it.key == "email" }) {
                    emailErrors = false
                    emailMessage = ""
                }

                if (!validationErrors.any { it.key == "password" }) {
                    passwordErrors = false
                    passwordMessage = ""
                }

                println("email is $emailErrors, password is $passwordErrors")
            }


            dispatch = false

        }
    }

    var alertMessage by remember { mutableStateOf("") }
    var showAlert by remember { mutableStateOf(false) }
    val devicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

    // Manejo de los estados de login, pero SOLO si shouldHandleResponse es true
    LaunchedEffect(key1 = shouldHandleResponse, key2 = loginState) {
        if (shouldHandleResponse) {
            when (val state = loginState) {

                is ApiResponse.Loading -> {
                    println("Loading login")
                }

                is ApiResponse.Success -> {
                    val token = state.data.accessToken


                    val imei = jwtManager.getDataFromJwt(token).imei

                    println("El imei del jwt es " + imei)

                    println("Es modo DEBUG? " + BuildConfig.DEBUG)

                    secureStorage.saveCredentials(username, password)


                    if (BuildConfig.DEBUG) {

                        sharedPreferencesManager.saveTokenApi(token)
                        sharedPreferencesManager.saveJwtData(jwtManager.getDataFromJwt(token))
                        sharedPreferencesManager.setPasswordCreated(true)
                        navController.navigate("home") {
                            popUpTo(navController.graph.startDestinationId) {
                                inclusive = true
                            }
                        }


                        val userLocation = locationViewModel.getUserLocation()
                        println(
                            "The user location is \n Latitude: {$userLocation.latitude}" +
                                    "\n Longitude: {$userLocation.longitude}"
                        )

                    } else {

                        if (!devicePolicyManager.isDeviceOwnerApp(LockerApp.context.packageName)) {

                            sharedPreferencesManager.saveTokenApi(token)
                            sharedPreferencesManager.saveJwtData(jwtManager.getDataFromJwt(token))
                            sharedPreferencesManager.setPasswordCreated(true)
                            navController.navigate("home") {
                                popUpTo(navController.graph.startDestinationId) {
                                    inclusive = true
                                }
                            }


                            val userLocation = locationViewModel.getUserLocation()
                            println(
                                "The user location is \n Latitude: {$userLocation.latitude}" +
                                        "\n Longitude: {$userLocation.longitude}"
                            )

                        } else {

                            if (imei?.trim() != getImei(telephonyManager)) {
                                alertMessage =
                                    "La cuenta ingresada no pertenece a este dispositivo."
                                showAlert = true

                            } else {

                                sharedPreferencesManager.saveTokenApi(token)
                                sharedPreferencesManager.saveJwtData(jwtManager.getDataFromJwt(token))
                                sharedPreferencesManager.setPasswordCreated(true)
                                navController.navigate("home") {
                                    popUpTo(navController.graph.startDestinationId) {
                                        inclusive = true
                                    }
                                }


                                val userLocation = locationViewModel.getUserLocation()
                                println(
                                    "The user location is \n Latitude: {$userLocation.latitude}" +
                                            "\n Longitude: {$userLocation.longitude}"
                                )
                            }

                        }
                    }
                }

                is ApiResponse.Error -> {
                    println("Error at login: ${state.message}")
                    errorMessage.value = state.message
                }
            }


        }

    }


    // Diálogo de alerta
    if (showAlert) {
        AlertDialog(
            onDismissRequest = { showAlert = false },
            confirmButton = {
                Button(onClick = { showAlert = false }) {
                    Text("Aceptar")
                }
            },
            title = { Text("No es posible iniciar sesión") },
            text = { Text(alertMessage) }
        )
    }

    if (errorMessage.value != null) {
        LaunchedEffect(errorMessage.value) {
            snackbarHostState.showSnackbar(errorMessage.value ?: "")
            errorMessage.value = null
        }
    }


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(horizontal = 10.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardBackgroundColor
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(start = 10.dp, end = 10.dp, top = 20.dp, bottom = 50.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            if(devicePolicyManager.isDeviceOwnerApp(context.packageName)) {

                Column(
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {


                    Text(
                        text = "IMEI1: $imei1",
                        color = primaryColor,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "IMEI2: $imei2",
                        color = primaryColor,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start,
                        fontWeight = FontWeight.SemiBold
                    )

                }

            }


            Column(
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                Text(
                    text = "Cashimovil v${appViewModel.getVersionName()}",
                    color = primaryColor,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                    fontWeight = FontWeight.SemiBold
                )
            }

            NetworkSettings(appViewModel, devicePolicyManager)

            HorizontalDivider(
                modifier = Modifier.padding(top = 25.dp)
            )

            Image(
                painterResource(id = R.drawable.large_logo),
                "Elica",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(200.dp)
                    .padding(20.dp)
            )
            Text(
                text = stringResource(R.string.titulo_login),
                style = CustomTypography.titleLarge
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.subtitulo_login),
                style = CustomTypography.labelMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
            )

            Spacer(Modifier.height(30.dp))

            Text(
                text = stringResource(R.string.email),
                style = CustomTypography.labelSmall,
                fontSize = 15.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
                color = if (emailErrors) redErrorTextColor else blackLabelColor
            )

            Spacer(modifier = Modifier.height(5.dp))

            OutlinedTextInput(
                placeholder = stringResource(R.string.email_placeholder),
                value = username,
                onValueChange = {
                    username = it
                },
                keyboardType = KeyboardType.Email,
            )

            if (emailErrors) {
                Text(
                    text = emailMessage,
                    style = CustomTypography.labelSmall,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp),
                    textAlign = TextAlign.Start,
                    color = redErrorTextColor,
                )
            }


            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = stringResource(R.string.enter_password),
                style = CustomTypography.labelSmall,
                fontSize = 15.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
                color = if (passwordErrors) redErrorTextColor else blackLabelColor
            )

            Spacer(modifier = Modifier.height(5.dp))

            OutlinedTextInput(
                placeholder = stringResource(R.string.placeholder_contrasena),
                isPassword = true,
                value = password,
                onValueChange = { password = it },
                isPasswordVisible = passwordVisible.value,
                onPasswordToggle = { passwordVisible.value = !passwordVisible.value },
                keyboardType = KeyboardType.Password
            )

            if (passwordErrors) {
                Text(
                    text = passwordMessage,
                    style = CustomTypography.labelSmall,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp),
                    textAlign = TextAlign.Start,
                    color = redErrorTextColor,
                )
            }
            Spacer(modifier = Modifier.height(20.dp))

            CustomButton(
                text = stringResource(R.string.texto_btn_ingresar),
                onClick = {
                    dispatch = true
                }
            )


            if(!sharedPreferencesManager.isPasswordCreated()){
                Text(
                    text = stringResource(R.string.password_create),
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .clickable {
                        navController.navigate("create_password")
                    },
                    style = CustomTypography.labelSmall,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Start,
                )
            }else{
                /*Text(
                    text = stringResource(R.string.forgot_password),
                    modifier = Modifier.padding(top = 10.dp),
                    style = CustomTypography.labelSmall,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Start,
                )*/
            }


        }
    }

}


fun getImei(telephonyManager: TelephonyManager): String? {
    /*val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

    val operator = telephonyManager.simOperator
    val phoneNumber = if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_NUMBERS
        ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        // TODO: Consider calling
        //    ActivityCompat#requestPermissions
        // here to request the missing permissions, and then overriding
        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
        //                                          int[] grantResults)
        // to handle the case where the user grants the permission. See the documentation
        // for ActivityCompat#requestPermissions for more details.
        telephonyManager.simCarrierId
    } else {
        ""
    }

    val simState = telephonyManager.simState*/


    return telephonyManager.getImei(0).trim() // Solo disponible para apps con permisos de sistema o modo owner.


}


@Composable
fun NetworkSettings(appViewModel: AppViewModel, devicePolicyManager: DevicePolicyManager) {

    val isWifiEnabled by appViewModel.wifiEnabled.collectAsState()
    val isMobileDataEnabled by appViewModel.mobileDataEnabled.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Verifica el estado de Wi-Fi y datos móviles cuando se regresa a la pantalla
                appViewModel.isWifiEnabled() // Verifica el estado de Wi-Fi
                appViewModel.isMobileDataEnabled() // Verifica el estado de los datos móviles
            }
        }

        // Registramos el observer
        lifecycleOwner.lifecycle.addObserver(observer)

        // Limpiamos el observer cuando el composable es destruido
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(lifecycleOwner) {
        // Esto se ejecuta cuando el Composable está activo
        onDispose {
            // Esto se ejecuta cuando el Composable se desmonta
            appViewModel.isWifiEnabled()  // Verifica el estado de Wi-Fi al entrar o regresar
            appViewModel.isMobileDataEnabled()
        }
    }

    Column {


        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            if (devicePolicyManager.isDeviceOwnerApp(context.packageName)) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(onClick = {
                        appViewModel.openSettings()
                    }) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Settings icon",
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Text(
                        text = "Abrir ajustes",
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painterResource(R.drawable.wifi_24dp_e8eaed),
                    contentDescription = "Logo for wifi",
                    tint = if (!isWifiEnabled) redColor else greenColor,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = if (isWifiEnabled) "Wifi encendido" else "Wifi apagado",
                    modifier = Modifier.width(120.dp),
                    textAlign = TextAlign.Center
                )

            }


            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Icon(
                    painterResource(R.drawable.signal_cellular_alt_24dp_e8eaed),
                    contentDescription = "Logo for mobile data",
                    tint = if (!isMobileDataEnabled) redColor else greenColor,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = if (isMobileDataEnabled) "Datos móviles encendidos" else "Datos móviles apagados",
                    modifier = Modifier.width(120.dp),
                    textAlign = TextAlign.Center
                )

            }
        }
    }


}


@Preview
@Composable
fun LoginContentPreview() {
    val authViewModel: AuthViewModel = hiltViewModel()
    val appViewModel: AppViewModel = hiltViewModel()
    val navController = rememberNavController()
    //val dataStoreManager = DataStoreManager(context = Context())
    // LoginContent(navController, authViewModel, appViewModel, dataStoreManager = dataStoreManager)
}