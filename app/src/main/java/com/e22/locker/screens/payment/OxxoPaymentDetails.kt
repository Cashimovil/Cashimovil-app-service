package com.e22.locker.screens.payment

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.e22.locker.R
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.data.models.payments.OxxoPayCreateResponse
import com.e22.locker.ui.theme.CustomTypography
import com.e22.locker.ui.theme.cardBackgroundColor
import com.e22.locker.ui.theme.grayLabelColor
import com.e22.locker.ui.theme.grayLightLabelColor
import com.e22.locker.ui.theme.primaryColor
import com.e22.locker.ui.theme.whiteColor
import com.google.gson.Gson
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun OxxoPaymentDetails(
    navController: NavController,
    sharedPreferencesManager: SharedPreferencesManager,
    snackbarHostState: SnackbarHostState,
    paymentJson: String?
) {

    val gson = Gson()
    val paymentDetail = gson.fromJson(paymentJson, OxxoPayCreateResponse::class.java)
    val scrollState = rememberScrollState()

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
                        "Referencia de pago Oxxo",
                        style = CustomTypography.labelMedium,
                        color = grayLabelColor
                    )
                }

                BoxWithConstraints {
                    val screenHeight = maxHeight



                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = screenHeight),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Top
                        ) {

                            OxxoPayLogo()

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
                                        text = "Hola ${paymentDetail?.customerInfo?.name}",
                                        style = CustomTypography.titleMedium,
                                        color = primaryColor,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                        fontSize = 20.sp
                                    )
                                    Spacer(modifier = Modifier.height(25.dp))

                                    Text(
                                        text = "¡Tu referencia para pagar en efectivo en Tiendas OXXO está lista!",
                                        style = CustomTypography.labelMedium,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(25.dp))
                                    GlideImage(
                                        model = paymentDetail!!.charges.data[0].paymentMethod.barcodeUrl,
                                        contentDescription = "Barcode oxxo pay",
                                        modifier = Modifier
                                            .width(300.dp)
                                            .height(120.dp)
                                            .align(Alignment.CenterHorizontally)
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Text(
                                        text = paymentDetail.charges.data[0].paymentMethod.reference,
                                        style = CustomTypography.labelLarge,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                        fontSize = 22.sp
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Text(
                                        text = "Monto a pagar:",
                                        style = CustomTypography.labelLarge,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                        fontSize = 15.sp,
                                        color = primaryColor
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    val formattedAmount = String.format(
                                        Locale.US,
                                        "$%.2f", paymentDetail.amount / 100.0
                                    ) + " MXN"

                                    Text(
                                        text = formattedAmount,
                                        style = CustomTypography.labelLarge,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                        fontSize = 22.sp
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Text(
                                        text = "+ Comisión de Tiendas OXXO",
                                        style = CustomTypography.labelMedium,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                        fontSize = 15.sp
                                    )

                                }


                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = formatExpiration(paymentDetail.charges.data[0].paymentMethod.expiresAt),
                                style = CustomTypography.labelSmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OxxoPayLogo() {
    Column {
        Image(
            painter = painterResource(id = R.drawable.oxxopay),
            modifier = Modifier
                .width(250.dp)
                .height(50.dp)
                .padding(all = 5.dp)
                .align(Alignment.CenterHorizontally),
            contentDescription = "Oxxo Image "
        )
    }

}

fun formatExpiration(timestamp: Long): String {
    val zoneOffset = ZoneOffset.of("-06:00")
    val formatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd 'a las' HH:mm", Locale.forLanguageTag("es-MX"))
            .withZone(zoneOffset)

    return "Paga antes del ${formatter.format(Instant.ofEpochSecond(timestamp))} hora centro de México."
}


@Preview
@Composable
private fun MainUiPreview() {

    val sharedPreferencesManager = SharedPreferencesManager
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    MaterialTheme {
        OxxoPaymentDetails(
            rememberNavController(),
            sharedPreferencesManager,
            snackbarHostState = snackbarHostState,
            ""
        )
    }
}


