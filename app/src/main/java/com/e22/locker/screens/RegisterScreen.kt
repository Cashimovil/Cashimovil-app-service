package com.e22.locker.screens

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.UserManager
import android.telephony.TelephonyManager
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.e22.locker.CashiDeviceAdminReceiver
import com.e22.locker.LockerApp.Companion.context
import com.e22.locker.R
import com.e22.locker.apputils.buttons.CustomButton
import com.e22.locker.apputils.input.OutlinedTextInput
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.components.login.NetworkSettings
import com.e22.locker.data.models.auth.LoginSchema
import com.e22.locker.data.models.auth.LoginValidator
import com.e22.locker.data.models.enabledevice.CheckCodeRequest
import com.e22.locker.data.models.enabledevice.CheckCodeResponse
import com.e22.locker.data.models.enabledevice.EnableDeviceRequest
import com.e22.locker.data.models.enabledevice.EnableDeviceResponse
import com.e22.locker.data.repo.DeviceImeiRepositoryImpl
import com.e22.locker.data.repo.SystemRepoImpl
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.model.EnableDeviceViewModel
import com.e22.locker.domain.service.enable.EnableService
import com.e22.locker.domain.usecase.enable.CheckCodeUseCaseImpl
import com.e22.locker.domain.usecase.enable.EnableDeviceUseCaseImpl
import com.e22.locker.domain.usecase.signature.GetDeviceImeiUseCaseImpl
import com.e22.locker.presentation.AppViewModel
import com.e22.locker.ui.theme.CustomTypography
import com.e22.locker.ui.theme.blackLabelColor
import com.e22.locker.ui.theme.lightGrayColor
import com.e22.locker.ui.theme.primaryColor
import com.e22.locker.ui.theme.redErrorTextColor
import retrofit2.Response


@Composable
fun RegisterDeviceScreen(
    navController: NavController,
    appViewModel: AppViewModel,
    sharedPreferencesManager: SharedPreferencesManager,
    enableDeviceViewModel: EnableDeviceViewModel,
) {


    val context = LocalContext.current
    val devicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    val adminComponent = ComponentName(context, CashiDeviceAdminReceiver::class.java)

    var error by remember { mutableStateOf("") }

    val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

    var loading by remember { mutableStateOf(false) }
    var loadingCode by remember { mutableStateOf(false) }

    var imei1: String
    var imei2: String
    try {
        imei1 = telephonyManager.getImei(0) ?: ""
        imei2 = telephonyManager.getImei(1) ?: ""


    } catch (e: Exception) {
        imei1 = "000000000000000"
        imei2 = "000000000000000"
    }

    val enableDeviceState by enableDeviceViewModel.enableDeviceState.collectAsState()
    val checkCodeState by enableDeviceViewModel.checkCodeState.collectAsState()

    LaunchedEffect(enableDeviceState) {
        when (enableDeviceState) {
            is ApiResponse.Success -> {
                sharedPreferencesManager.saveRegisterStatus(true)
                devicePolicyManager.addUserRestriction(
                    adminComponent,
                    UserManager.DISALLOW_FACTORY_RESET
                )
                //sharedPreferencesManager.deleteTokenApi()
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                }
                loading = false
            }

            is ApiResponse.Error -> {
                val errorMsg = (enableDeviceState as ApiResponse.Error).message
                Log.e("REGISTRO", "Error al registrar dispositivo: $errorMsg")
                error = errorMsg
                loading = false
            }

            is ApiResponse.Loading -> {
                Log.d("REGISTRO", "Registrando dispositivo...")
            }

        }
    }

    LaunchedEffect(checkCodeState) {
        when (checkCodeState) {
            is ApiResponse.Success -> {
                sharedPreferencesManager.saveRegisterStatus(true)
                devicePolicyManager.addUserRestriction(
                    adminComponent,
                    UserManager.DISALLOW_FACTORY_RESET
                )
                //sharedPreferencesManager.deleteTokenApi()
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                }
                loading = false
            }

            is ApiResponse.Error -> {
                val errorMsg = (checkCodeState as ApiResponse.Error).message
                Log.e("REGISTRO", "Error al checar código: $errorMsg")
                error = errorMsg
                loading = false
            }

            is ApiResponse.Loading -> {
                Log.d("REGISTRO", "Checando código...")
            }

        }
    }


    AdminPolicyComplianceScreen(
        imei1,
        imei2,
        appViewModel,
        enableDeviceViewModel,
        loading = loading,
        onLoadingChange = { loading = it },
        error = error,
        onErrorChange = { error = it },
        navController
    )
}

@Composable
fun AdminPolicyComplianceScreen(
    imei1: String,
    imei2: String,
    appViewModel: AppViewModel,
    enableDeviceViewModel: EnableDeviceViewModel,
    loading: Boolean,
    onLoadingChange: (Boolean) -> Unit,
    error: String,
    onErrorChange: (String) -> Unit,
    navController: NavController
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var passwordErrors by remember { mutableStateOf(false) }
    var passwordMessage by remember { mutableStateOf("") }
    var emailErrors by remember { mutableStateOf(false) }
    var emailMessage by remember { mutableStateOf("") }

    val passwordVisible = rememberSaveable { mutableStateOf(false) }

    val focusPassword = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    var showDialog by remember { mutableStateOf(false) }
    var inputOne by remember { mutableStateOf("") }
    val devicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    val scrollState = rememberScrollState()

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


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


            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(lightGrayColor)
                    .padding(all = 6.dp)
            ) {
                // Card Header
                Text(
                    text = "Ajustes de red",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
                NetworkSettings(appViewModel, devicePolicyManager)
            }

            Image(
                painter = painterResource(id = R.drawable.large_logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .width(180.dp)
                    .padding(bottom = 20.dp, top = 30.dp)
            )

            Text(
                text = "¡Finaliza tu venta!",
                style = CustomTypography.titleLarge
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Por favor, ingresa tu usuario y contraseña para registrar la venta del dispositivo.",
                style = CustomTypography.labelMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
            )

            Spacer(Modifier.height(30.dp))

            Text(
                text = "Correo electrónico del vendedor",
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
                onValueChange = { username = it },
                keyboardType = KeyboardType.Email,
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(
                    onNext = { focusPassword.requestFocus() }
                )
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

            Spacer(modifier = Modifier.height(16.dp))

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
                value = password,
                isPassword = true,
                onValueChange = { password = it },
                isPasswordVisible = passwordVisible.value,
                onPasswordToggle = { passwordVisible.value = !passwordVisible.value },
                keyboardType = KeyboardType.Password,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusPassword),
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                )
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

            Spacer(modifier = Modifier.height(24.dp))

            CustomButton(
                onClick = {

                    enableDeviceViewModel.enableDevice(imei1, imei2, username, password)

                    val validationErrors = LoginValidator.validate(
                        LoginSchema(username, password, false)
                    )

                    if (validationErrors.isEmpty()) {
                        emailErrors = false
                        emailMessage = ""
                        passwordErrors = false
                        passwordMessage = ""
                        onLoadingChange(true)
                        onErrorChange("")

                    } else {
                        validationErrors.forEach {
                            when (it.key) {
                                "email" -> {
                                    emailErrors = true
                                    emailMessage = it.value
                                }

                                "password" -> {
                                    passwordErrors = true
                                    passwordMessage = it.value
                                }
                            }
                        }

                        if (!validationErrors.containsKey("email")) {
                            emailErrors = false
                            emailMessage = ""
                        }

                        if (!validationErrors.containsKey("password")) {
                            passwordErrors = false
                            passwordMessage = ""
                        }
                    }
                },
                text = if (loading) "Registrando dispositivo..." else "Registrar dispositivo",
                enabled = !loading,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "No puedo registrar el dispositivo",
                modifier = Modifier
                    .padding(all = 2.dp)
                    .clickable {
                        showDialog = true
                    },
            )

            error.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            if (showDialog) {
                CreditCodeDialog(
                    input = inputOne,
                    onInputChange = { inputOne = it },
                    onDismiss = { showDialog = false },
                    onConfirm = {
                        showDialog = false
                        enableDeviceViewModel.checkCode(
                            CheckCodeRequest(
                                code = inputOne
                            )
                        )
                    }
                )
            }

        }
    }
}


@Composable
fun CreditCodeDialog(
    input: String,
    onInputChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {

    val focusCode = remember { FocusRequester() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Ingresa lo siguiente")
        },
        text = {
            Column {
                OutlinedTextInput(
                    value = input,
                    onValueChange = {
                        if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                            onInputChange(it)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusCode),
                    placeholder = "Número de 6 dígitos",
                    keyboardType = KeyboardType.Number
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Continuar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}


@Preview(showBackground = true)
@Composable
fun AdminPolicyCompliancePreview() {

    val context = LocalContext.current

    val fakeEnableService = FakeEnableService()

    AdminPolicyComplianceScreen(
        "",
        "",
        appViewModel = dummyViewModel(context),
        enableDeviceViewModel = dummyDeViewModel(fakeEnableService),
        loading = false,
        onLoadingChange = {},
        error = "",
        onErrorChange = {},
        navController = NavController(context)
    )
}


fun dummyViewModel(context: Context): AppViewModel {


    return AppViewModel(
        systemRepo = SystemRepoImpl(context),
        context = context
    )
}


fun dummyDeViewModel(enableDeviceRepository: EnableService): EnableDeviceViewModel {

    return EnableDeviceViewModel(
        getDeviceImeiUseCase = GetDeviceImeiUseCaseImpl(DeviceImeiRepositoryImpl()),
        enableDeviceUseCase = EnableDeviceUseCaseImpl(enableDeviceRepository),
        checkCodeUseCase = CheckCodeUseCaseImpl(enableDeviceRepository)
    )
}

class FakeEnableService : EnableService {
    override suspend fun enableDevice(request: EnableDeviceRequest): Response<EnableDeviceResponse> {
        return Response.success(
            EnableDeviceResponse(
                isAppInstalled = true
            )
        )
    }

    override suspend fun checkCode(request: CheckCodeRequest): Response<CheckCodeResponse> {
        return Response.success(
            CheckCodeResponse(
                codeValid = true
            )
        )
    }
}
