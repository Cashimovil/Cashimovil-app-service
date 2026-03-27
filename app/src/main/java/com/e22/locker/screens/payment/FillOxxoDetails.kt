package com.e22.locker.screens.payment

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.e22.locker.R
import com.e22.locker.apputils.buttons.CustomButton
import com.e22.locker.apputils.input.OutlinedTextInput
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.data.models.payments.OxxoPayCreateRequest
import com.e22.locker.data.models.payments.OxxoPayFormSchema
import com.e22.locker.data.models.payments.OxxoPayFormValidator
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.model.payments.OxxoPaymentsViewModel
import com.e22.locker.presentation.PaymentsViewModel
import com.e22.locker.ui.theme.CustomTypography
import com.e22.locker.ui.theme.cardBackgroundColor
import com.e22.locker.ui.theme.grayLabelColor
import com.e22.locker.ui.theme.grayLightLabelColor
import com.e22.locker.ui.theme.primaryColor
import com.e22.locker.ui.theme.redErrorTextColor
import com.e22.locker.ui.theme.whiteColor
import com.google.gson.Gson

@Composable
fun FillOxxoDetails(
    navController: NavController,
    sharedPreferencesManager: SharedPreferencesManager,
    snackbarHostState: SnackbarHostState,
    paymentJson: String?
) {


    val paymentsViewModel: PaymentsViewModel = hiltViewModel()
    val scrollState = rememberScrollState()
    val errorMessage = remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    var loading by remember { mutableStateOf(false) }

    var paymentLoaded by remember { mutableStateOf(false) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val paymentByIdState by paymentsViewModel.paymentByIdState.collectAsState()

    var error by remember { mutableStateOf("") }

    var shouldHandleResponse by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf(sharedPreferencesManager.getJwtData().name.toString() + " " + sharedPreferencesManager.getJwtData().lastName.toString()) }
    var email by remember { mutableStateOf(sharedPreferencesManager.getJwtData().email.toString()) }
    var phoneNumber by remember {
        mutableStateOf(
            sharedPreferencesManager.getJwtData().phone.toString().replace("+52", "")
        )
    }

    var emailErrors by remember { mutableStateOf(false) }
    var emailMessage by remember { mutableStateOf("") }

    var nameErrors by remember { mutableStateOf(false) }
    var nameMessage by remember { mutableStateOf("") }

    var phoneErrors by remember { mutableStateOf(false) }
    var phoneMessage by remember { mutableStateOf("") }

    val oxxoPaymentViewModel: OxxoPaymentsViewModel = hiltViewModel()
    val oxxoPaymentDataState by oxxoPaymentViewModel.oxxoPaymentDataState.collectAsState()
    var dispatch by remember {
        mutableStateOf(false)
    }


    LaunchedEffect(key1 = dispatch) {

        if (dispatch) {

            oxxoPaymentViewModel.createPayment(
                OxxoPayCreateRequest(
                    name = fullName,
                    email = email,
                    phone = phoneNumber,
                    payment_id = paymentJson.toString()
                )
            )

            val validationErrors = OxxoPayFormValidator.validate(
                OxxoPayFormSchema(
                    name = fullName,
                    email = email,
                    phoneNumber = phoneNumber
                )
            )

            if (validationErrors.isEmpty()) {
                emailErrors = false
                emailMessage = ""
                nameErrors = false
                nameMessage = ""
                phoneErrors = false
                phoneMessage = ""
                loading = true

                shouldHandleResponse = true

            } else {
                validationErrors.forEach {
                    when (it.key) {
                        "email" -> {
                            emailErrors = true
                            emailMessage = it.value
                        }

                        "name" -> {
                            nameErrors = true
                            nameMessage = it.value
                        }

                        "phoneNumber" -> {
                            phoneErrors = true
                            phoneMessage = it.value
                        }
                    }
                }

                if (!validationErrors.containsKey("email")) {
                    emailErrors = false
                    emailMessage = ""
                }

                if (!validationErrors.containsKey("phoneNumber")) {
                    phoneErrors = false
                    phoneMessage = ""
                }

                if (!validationErrors.containsKey("name")) {
                    nameErrors = false
                    nameMessage = ""
                }
            }

            dispatch = false
        }
    }


    LaunchedEffect(key1 = oxxoPaymentDataState, key2 = shouldHandleResponse) {

        if (shouldHandleResponse) {
            when (oxxoPaymentDataState) {
                is ApiResponse.Success -> {

                    val gson = Gson()
                    val paymentData =
                        gson.toJson((oxxoPaymentDataState as ApiResponse.Success).data)
                    navController.navigate("oxxo_payments_details?payment=${paymentData}") {
                        popUpTo(navController.currentDestination?.route ?: "current_route") {
                            inclusive = true
                        }
                    }
                    loading = false
                }

                is ApiResponse.Error -> {
                    val errorMsg = (oxxoPaymentDataState as ApiResponse.Error).message
                    Log.e("REGISTRO", "Error al crear referencia de oxxo: $errorMsg")
                    error = errorMsg
                    loading = false
                }

                is ApiResponse.Loading -> {
                    Log.d("REGISTRO", "Creando referencia de oxxo...")
                }

            }

        }


    }

    LaunchedEffect(navBackStackEntry?.destination?.route) {
        println("🚀 Reentrando a pantalla, recargando...")
        paymentsViewModel.getPaymentById(paymentJson.toString())
    }


    LaunchedEffect(key1 = paymentByIdState) {
        when (val state = paymentByIdState) {
            is ApiResponse.Loading -> {
                println("Loading payment")
            }

            is ApiResponse.Success -> {
                paymentLoaded = true
            }

            is ApiResponse.Error -> {
                println("Error at gettign payment: ${state.message}")
                errorMessage.value = state.message
            }
        }
    }

    if (errorMessage.value != null) {
        LaunchedEffect(errorMessage.value) {
            snackbarHostState.showSnackbar(errorMessage.value ?: "")
            errorMessage.value = null
        }
    }

    if (paymentLoaded) {

        MaterialTheme {
            Scaffold(
                topBar = { TopBarWithLogo(navController) }
            ) { padding ->

                Column(
                    modifier = Modifier
                        .background(whiteColor)
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp)
                ) {
                    // 🔺 ENCABEZADO (Siempre arriba)
                    Text(
                        text = "Pagos",
                        style = CustomTypography.titleLarge,
                        modifier = Modifier
                            .padding(top = 15.dp)
                            .align(Alignment.Start)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 15.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.panel),
                            style = CustomTypography.labelMedium,
                            color = grayLightLabelColor
                        )
                        Text(" > ", style = CustomTypography.labelMedium)
                        Text(
                            "Realizar pago con Oxxo",
                            style = CustomTypography.labelMedium,
                            color = grayLabelColor
                        )
                    }

                    BoxWithConstraints {
                        val screenHeight = maxHeight
                        val payment = (paymentByIdState as? ApiResponse.Success)?.data?.data





                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState),
                            contentAlignment = if (payment == null) Alignment.Center else Alignment.TopCenter
                        ) {
                            if (!paymentLoaded || payment == null) {
                                CircularProgressIndicator()
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = screenHeight),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Top
                                ) {

                                    Card(
                                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                        modifier = Modifier
                                            .background(whiteColor)
                                            .fillMaxWidth()
                                            .padding(top = 10.dp)
                                            .shadow(4.dp, shape = RoundedCornerShape(16.dp)),
                                        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = "Detalles del pago",
                                                style = CustomTypography.titleMedium,
                                                color = primaryColor
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            InfoRow(
                                                label = "Descripción",
                                                value = payment.description
                                            )
                                            InfoRow(
                                                label = "Total a pagar",
                                                value = payment.amount.toFormattedAmount()
                                            )
                                            InfoRow(
                                                label = "Fecha de vencimiento",
                                                value = payment.dateDue.toFormattedDate()
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(24.dp))
                                    OxxoLogo()
                                    Spacer(Modifier.height(20.dp))

                                    Text(
                                        text = "Por favor, ingresa los siguientes datos para generar tu pago en Oxxo.",
                                        style = CustomTypography.labelMedium,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(Modifier.height(30.dp))

                                    Text(
                                        "Tu nombre y apellidos",
                                        style = CustomTypography.labelSmall,
                                        fontSize = 15.sp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    OutlinedTextInput(
                                        placeholder = "Ej. Jane",
                                        keyboardType = KeyboardType.Email,
                                        value = fullName,
                                        onValueChange = { fullName = it },
                                    )

                                    if (nameErrors) {
                                        Text(
                                            text = nameMessage,
                                            style = CustomTypography.labelSmall,
                                            fontSize = 13.sp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 5.dp),
                                            textAlign = TextAlign.Start,
                                            color = redErrorTextColor,
                                        )
                                    }

                                    Spacer(Modifier.height(16.dp))

                                    Text(
                                        "Correo electrónico",
                                        style = CustomTypography.labelSmall,
                                        fontSize = 15.sp,
                                        modifier = Modifier.fillMaxWidth()
                                    )



                                    Spacer(Modifier.height(5.dp))
                                    OutlinedTextInput(
                                        placeholder = stringResource(R.string.email_placeholder),
                                        keyboardType = KeyboardType.Email,
                                        value = email,
                                        onValueChange = { email = it },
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

                                    Spacer(Modifier.height(16.dp))

                                    Text(
                                        "Número de teléfono a 10 dígitos",
                                        style = CustomTypography.labelSmall,
                                        fontSize = 15.sp,
                                        modifier = Modifier.fillMaxWidth()
                                    )


                                    Spacer(Modifier.height(5.dp))

                                    OutlinedTextInput(
                                        placeholder = "Ej. 5566778899",
                                        keyboardType = KeyboardType.Number,
                                        singleLine = true,
                                        value = phoneNumber,
                                        onValueChange = { phoneNumber = it },
                                        onlyNumbers = true
                                    )

                                    if (phoneErrors) {
                                        Text(
                                            text = phoneMessage,
                                            style = CustomTypography.labelSmall,
                                            fontSize = 13.sp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 5.dp),
                                            textAlign = TextAlign.Start,
                                            color = redErrorTextColor,
                                        )
                                    }

                                    Spacer(Modifier.height(24.dp))

                                    CustomButton(
                                        onClick = {


                                            dispatch = true


                                        },
                                        text = if (loading) "Generando orden de pago..." else "Generar orden de pago",
                                        enabled = !loading,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    error.let {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(it, color = MaterialTheme.colorScheme.error)
                                    }

                                }
                            }
                        }
                    }


                }
            }

        }


    }
}


@Composable
fun OxxoLogo() {
    Column {
        Image(
            painter = painterResource(id = R.drawable.oxxo),
            modifier = Modifier
                .width(150.dp)
                .padding(all = 5.dp)
                .align(Alignment.CenterHorizontally),
            contentDescription = "Oxxo Image "
        )
    }

}

@Preview
@Composable
private fun MainUiPreview() {

    val sharedPreferencesManager = SharedPreferencesManager
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    MaterialTheme {
        PaymentsListScreen(
            rememberNavController(),
            sharedPreferencesManager,
            snackbarHostState = snackbarHostState
        )
    }
}


