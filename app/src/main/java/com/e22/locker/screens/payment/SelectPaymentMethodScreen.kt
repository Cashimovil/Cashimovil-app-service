package com.e22.locker.screens.payment

import android.content.Intent
import android.graphics.drawable.VectorDrawable
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.e22.locker.R
import com.e22.locker.apputils.buttons.CustomButton
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.data.models.payments.PaymentDataDraw
import com.e22.locker.data.models.payments.PaymentsResponseList
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.presentation.PaymentsViewModel
import com.e22.locker.presentation.stripe.StripeViewModel
import com.e22.locker.screens.StripeWebViewActivity
import com.e22.locker.ui.theme.CustomTypography
import com.e22.locker.ui.theme.cardBackgroundColor
import com.e22.locker.ui.theme.grayLabelColor
import com.e22.locker.ui.theme.grayLightLabelColor
import com.e22.locker.ui.theme.grayTextColor
import com.e22.locker.ui.theme.greenButtonColor
import com.e22.locker.ui.theme.primaryColor
import com.e22.locker.ui.theme.whiteColor

@Composable
fun SelectPaymentMethodScreen(
    navController: NavController,
    sharedPreferencesManager: SharedPreferencesManager,
    snackbarHostState: SnackbarHostState,
    paymentJson: String?
) {

    val paymentsViewModel: PaymentsViewModel = hiltViewModel()
    val scrollState = rememberScrollState()
    val errorMessage = remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    var paymentIntentClientSecret by remember { mutableStateOf<String?>(null) }

    val stripeViewModel: StripeViewModel = hiltViewModel()

    val webViewState by stripeViewModel.webViewState.collectAsState()

    var stripeLoaded by remember { mutableStateOf(false) }
    var paymentLoaded by remember { mutableStateOf(false) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val paymentByIdState by paymentsViewModel.paymentByIdState.collectAsState()


    var showDialog by remember { mutableStateOf(false) }
    val onDialogShow: (Boolean) -> Unit = { showDialog = it }
    val selectedPayment = paymentJson.toString()


    PaymentDialog(
        showDialog,
        onDialogShow = onDialogShow,
        selectedPayment,
        navController
    )



    val lifecycleOwner = LocalContext.current as androidx.lifecycle.LifecycleOwner
    DisposableEffect(Unit) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                stripeLoaded = false
                paymentsViewModel.getPaymentById(paymentJson.toString())
            }
        }

        val lifecycle = lifecycleOwner.lifecycle
        lifecycle.addObserver(observer)

        onDispose {
            lifecycle.removeObserver(observer)
        }
    }


    LaunchedEffect(key1 = stripeLoaded) {
        if (stripeLoaded) {

            stripeLoaded = false
            stripeViewModel.resetWebViewState()

            val intent = Intent(context, StripeWebViewActivity::class.java).apply {
                putExtra("payment_url", paymentIntentClientSecret)
                flags = Intent.FLAG_ACTIVITY_NO_HISTORY
            }
            context.startActivity(intent)

        }
    }

    LaunchedEffect(key1 = webViewState) {
        when (val state = webViewState) {

            is ApiResponse.Loading -> {
                println("Loading Stripe payment")
            }

            is ApiResponse.Success -> {
                println("Success at getting Stripe payment")
                paymentIntentClientSecret = state.data.paymentUrl
                stripeLoaded = true
                stripeViewModel.resetWebViewState()

            }

            is ApiResponse.Error -> {
                println("Error at getting Stripe payment: ${state.message}")
                Toast.makeText(
                    context,
                    "Error al cargar pago: ${state.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }

        }
    }

    LaunchedEffect(navBackStackEntry) {
        // loadPayments()
        println("Abierto y recarga")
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

                topBar = { TopBarWithLogo(navController) },

                ) { padding ->

                Column(
                    modifier = Modifier
                        .background(whiteColor)
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    val payment = (paymentByIdState as? ApiResponse.Success)?.data?.data

                    if (!paymentLoaded || payment == null) {
                        CircularProgressIndicator()
                    } else {

                        Text(
                            text = "Pagos",
                            textAlign = TextAlign.Start,  // Alineación del texto
                            modifier = Modifier
                                .wrapContentSize(Alignment.CenterStart)
                                .fillMaxWidth()
                                .padding(top = 15.dp),
                            style = CustomTypography.titleLarge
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

                            Text(
                                " > ",
                                style = CustomTypography.labelMedium,
                            )
                            Text(
                                "Realizar pago",
                                style = CustomTypography.labelMedium,
                                color = grayLabelColor
                            )
                        }



                        PaymentDetailCard(payment)
                        Spacer(modifier = Modifier.height(20.dp))

                        Card(
                            modifier = Modifier
                                .shadow(
                                    4.dp,
                                    shape = RoundedCornerShape(16.dp)
                                ) // Sombra más grande
                                .fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = cardBackgroundColor
                            )
                        ) {


                            PaymentMethodItem("Tarjeta de crédito o débito", R.drawable.credit_card_24px) {
                                handleCardClick(stripeViewModel, paymentJson.toString())
                            }

                            PaymentMethodItem("Pago en OXXO", R.drawable.oxxo) {
                                showDialog = true
                            }
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarWithLogo(navController: NavController) {
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = primaryColor,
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

@Composable
fun PaymentDetailCard(payment: PaymentsResponseList) {
    Card(
        modifier = Modifier
            .background(whiteColor)
            .fillMaxWidth()
            .shadow(4.dp, shape = RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor)
    ) {


        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Detalles del pago",
                style = CustomTypography.titleMedium,
                color = primaryColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            InfoRow(label = "Descripción", value = payment.description)
            InfoRow(label = "Total a pagar", value = payment.amount.toFormattedAmount())
            InfoRow(label = "Fecha de vencimiento", value = payment.dateDue.toFormattedDate())

            Spacer(modifier = Modifier.height(12.dp))


            PaymentStatusSection(
                payment = payment.status.toStatusString(),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = "$label: ",
            style = CustomTypography.labelLarge,
            color = grayLabelColor
        )
        Text(
            text = value,
            style = CustomTypography.labelLarge,
            color = Color.Black
        )
    }
}

@Composable
fun PaymentStatusSection(payment: PaymentDataDraw, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = payment.color,
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        Text(
            text = payment.text,
            color = payment.textColor,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            style = CustomTypography.labelMedium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 12.dp)
        )
    }
}


@Composable
fun PaymentMethodItem(title: String, @DrawableRes iconResId: Int, onClick: () -> Unit) {

    val context = LocalContext.current
    val isVector = remember(iconResId) {
        val drawable = AppCompatResources.getDrawable(context, iconResId)
        drawable is VectorDrawable || drawable is VectorDrawableCompat
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = whiteColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(id = iconResId),
                    contentDescription = null,
                    modifier = Modifier
                        .size(45.dp)
                        .padding(end = 10.dp),
                    colorFilter = if (isVector) ColorFilter.tint(primaryColor) else null
                )

                Column {
                    Text(
                        text = title,
                        color = primaryColor,
                        fontStyle = CustomTypography.labelMedium.fontStyle
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (title) {
                            "Tarjeta de crédito o débito" -> "Realiza tu pago con tarjeta de crédito o débito"
                            "Pago en OXXO" -> "Obtén un código para pagar en tiendas OXXO dentro del territorio mexicano."
                            else -> ""
                        },
                        fontSize = 12.sp,
                        fontStyle = CustomTypography.labelSmall.fontStyle,
                        color = grayTextColor
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Ir",
                tint = greenButtonColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun PaymentDialog(
    showDialog: Boolean,
    onDialogShow: (Boolean) -> Unit,
    selectedPayment: String,
    navController: NavController
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { onDialogShow(false) },

            icon = {
                Image(
                    painter = painterResource(id = R.drawable.oxxo),
                    contentDescription = "Logo de OXXO",
                    modifier = Modifier
                        .padding(8.dp)
                        .height(60.dp)
                        .width(100.dp)
                )
            },

            title = {
                Text(
                    "Atención",
                    style = CustomTypography.titleLarge,
                )
            },
            text = {
                Text(
                    style = CustomTypography.bodyLarge,
                    text = "Si tu pago lo realizas a través de OXXO, puede tardar entre 24 y 72 horas en reflejarse. No te preocupes, te notificaremos en cuanto el pago sea reflejado. ¡Gracias por tu paciencia! \uD83D\uDE0A"
                )
            },
            confirmButton = {
                CustomButton(
                    text = "Continar",
                    onClick = {

                        onDialogShow(false)

                        handleOxxoClick(
                            selectedPayment,
                            navController = navController
                        )
                    }
                )
            },
            dismissButton = {
                Text(
                    text = "Cancelar",
                    style = CustomTypography.labelMedium,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onDialogShow(false)
                        }
                        .padding(12.dp)
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        )
    }
}

fun getStatusPriority(status: Int): Int {
    return when (status) {
        4 -> 1 // vencido
        6 -> 2 // por vencer
        0 -> 3 // procesado
        1 -> 4 // pendiente
        3 -> 5 // cancelado
        else -> 6
    }
}

fun handleCardClick(
    stripeViewModel: StripeViewModel,
    id: String
) {
    stripeViewModel.getPaymentWebView(paymentId = id)
}


fun handleOxxoClick(
    id: String,
    navController: NavController
) {
    navController.navigate("fill_oxxo_details?payment=${id}")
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


