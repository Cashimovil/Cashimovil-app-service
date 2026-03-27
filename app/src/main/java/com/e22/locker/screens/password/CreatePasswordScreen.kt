package com.e22.locker.screens.password

import android.annotation.SuppressLint
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.telephony.TelephonyManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.e22.locker.BuildConfig
import com.e22.locker.LockerApp.Companion.context
import com.e22.locker.R
import com.e22.locker.apputils.buttons.CustomButton
import com.e22.locker.apputils.input.OutlinedTextInput
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.data.models.auth.CreatePasswordRequest
import com.e22.locker.data.models.auth.CreatePasswordSchema
import com.e22.locker.data.models.auth.CreatePasswordValidator
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.presentation.AppViewModel
import com.e22.locker.presentation.AuthViewModel
import com.e22.locker.presentation.auth.CreatePasswordViewModel
import com.e22.locker.ui.theme.CustomTypography
import com.e22.locker.ui.theme.blackLabelColor
import com.e22.locker.ui.theme.cardBackgroundColor
import com.e22.locker.ui.theme.greenColor
import com.e22.locker.ui.theme.primaryColor
import com.e22.locker.ui.theme.redErrorTextColor
import com.e22.locker.ui.theme.whiteColor
import com.e22.locker.utils.helpers.SecureStorage
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject


@EntryPoint
@InstallIn(SingletonComponent::class)
interface SecureStorageEntryPoint {
    fun secureStorage(): SecureStorage
}

@Composable
fun CreatePasswordScreen(
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    appViewModel: AppViewModel,
    sharedPreferencesManager: SharedPreferencesManager,
    createPasswordViewModel: CreatePasswordViewModel = hiltViewModel()
) {

    val appCtx = LocalContext.current.applicationContext
    val secureStorage = EntryPointAccessors.fromApplication(
        appCtx,
        SecureStorageEntryPoint::class.java
    ).secureStorage()
    val scrollState = rememberScrollState()



    Scaffold(
        topBar = { TopBarWithLogo(navController) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    )
    {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(whiteColor)
        ) {


            Image(
                painter = painterResource(id = R.drawable.back),
                contentDescription = "Background Image",
                contentScale = ContentScale.Crop,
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
                CreatePasswordContent(
                    navController = navController,
                    appViewModel = appViewModel,
                    sharedPreferencesManager = sharedPreferencesManager,
                    snackbarHostState = snackbarHostState,
                    createPasswordViewModel = createPasswordViewModel,
                    secureStorage = secureStorage
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarWithLogo(navController: NavController) {
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = greenColor,
            navigationIconContentColor = Color.Black,
            titleContentColor = Color.Black,
            actionIconContentColor = Color.Black
        ),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.large_logo), // Logo en drawable
                    contentDescription = "Logo",
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .height(40.dp)
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar",
                    tint = whiteColor
                )
            }
        }
    )
}

@SuppressLint("SuspiciousIndentation")
@Composable
fun CreatePasswordContent(
    navController: NavController,
    appViewModel: AppViewModel,
    sharedPreferencesManager: SharedPreferencesManager,
    snackbarHostState: SnackbarHostState,
    createPasswordViewModel: CreatePasswordViewModel = hiltViewModel(),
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

    val context = LocalContext.current

    val initialUsername = if (BuildConfig.DEBUG) {
        BuildConfig.emailDev.ifEmpty {
            sharedPreferencesManager.getJwtData().email ?: ""
        }
    } else {
        sharedPreferencesManager.getJwtData().email ?: ""
    }

    var email by remember {
        mutableStateOf(initialUsername)
    }

    var password by remember {
            mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    val passwordVisible = rememberSaveable { mutableStateOf(false) }
    val confirmPasswordVisible = rememberSaveable { mutableStateOf(false) }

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

    var confirmPasswordMessage by remember {
        mutableStateOf("")
    }
    var confirmPasswordErrors by remember {
        mutableStateOf(false)
    }


    val createPasswordState by createPasswordViewModel.createPasswordState.collectAsState()
    var shouldHandleResponse by remember { mutableStateOf(false) }
    val errorMessage = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(key1 = dispatch) {

        if (dispatch) {


            val defaultLoginSchema = CreatePasswordSchema(
                email = email,
                password = password,
                confirmPassword = confirmPassword
            )

            val userInput =
                defaultLoginSchema.copy(email = email, password = password, confirmPassword = confirmPassword)
            val validationErrors = CreatePasswordValidator.validate(userInput)

            if (validationErrors.isEmpty()) {

                println("Validación exitosa!")

                emailErrors = false
                emailMessage = ""

                passwordErrors = false
                passwordMessage = ""

                createPasswordViewModel.createPassword(
                    CreatePasswordRequest(
                        email = email,
                        confirmPassword = confirmPassword,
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
                        "confirmPassword" -> {
                            confirmPasswordErrors = true
                            confirmPasswordMessage = it.value
                        }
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

                if (!validationErrors.any { it.key == "confirmPassword" }) {
                    confirmPasswordErrors = false
                    confirmPasswordMessage = ""
                }

                println("email is $emailErrors, password is $passwordErrors")
            }


            dispatch = false

        }
    }

    val devicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

    var showSuccessDialog by remember { mutableStateOf(false) }

    // Manejo de los estados de login, pero SOLO si shouldHandleResponse es true
    LaunchedEffect(key1 = shouldHandleResponse, key2 = createPasswordState) {
        if (shouldHandleResponse) {
            when (val state = createPasswordState) {

                is ApiResponse.Loading -> {
                    println("Loading login")
                }

                is ApiResponse.Success -> {
                    val created = state.data.createdPassword
                    if(created){

                        sharedPreferencesManager.setPasswordCreated(true)
                        showSuccessDialog = true

                        secureStorage.saveCredentials(email, password)


                    }else{
                        errorMessage.value = "No se pudo crear la contraseña"
                    }

                }

                is ApiResponse.Error -> {
                    println("Error at create password: ${state.message}")
                    errorMessage.value = state.message
                }
            }


        }

    }


    if (showSuccessDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { },
            title = { Text("¡Contraseña creada!") },
            text = { Text("Tu contraseña ha sido creada con éxito, inicia sesión con tu correo y tu nueva contraseña.") },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        showSuccessDialog = false
                        navController.navigate("login") {
                            popUpTo(navController.graph.startDestinationId) {
                                inclusive = true
                            }
                        }
                    }
                ) {
                    Text("Aceptar")
                }
            }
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
                text = "Crea tu contraseña",
                style = CustomTypography.titleLarge
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Tu contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número",
                style = CustomTypography.labelMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
            )

            Spacer(Modifier.height(30.dp))

            Text(
                text = "Ingresa el correo electrónico con el que creaste tu crédito",
                style = CustomTypography.labelSmall,
                fontSize = 15.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
                color = if (emailErrors) redErrorTextColor else blackLabelColor
            )

            Spacer(modifier = Modifier.height(5.dp))


            OutlinedTextInput(
                placeholder = "Correo electrónico",
                value = email,
                onValueChange = {
                    email = it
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


            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Ingresa tu contraseña",
                style = CustomTypography.labelSmall,
                fontSize = 15.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
                color = if (passwordErrors) redErrorTextColor else blackLabelColor
            )

            Spacer(modifier = Modifier.height(5.dp))

            OutlinedTextInput(
                placeholder = "Contraseña",
                value = password,
                isPassword = true,
                onValueChange = {
                    password = it
                },
                keyboardType = KeyboardType.Password,
                isPasswordVisible = passwordVisible.value,
                onPasswordToggle = { passwordVisible.value = !passwordVisible.value },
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


            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "Confirma tu contraseña",
                style = CustomTypography.labelSmall,
                fontSize = 15.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
                color = if (confirmPasswordErrors) redErrorTextColor else blackLabelColor
            )

            Spacer(modifier = Modifier.height(5.dp))

            OutlinedTextInput(
                placeholder = "Confirmar contraseña",
                isPassword = true,
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                isPasswordVisible = confirmPasswordVisible.value,
                onPasswordToggle = { confirmPasswordVisible.value = !confirmPasswordVisible.value },
                keyboardType = KeyboardType.Password
            )

            if (confirmPasswordErrors) {
                Text(
                    text = confirmPasswordMessage,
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
                text ="Crear contraseña",
                onClick = {
                    dispatch = true
                }
            )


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