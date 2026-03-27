package com.e22.locker.screens.information

import android.app.admin.DevicePolicyManager
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.e22.locker.R
import com.e22.locker.apputils.buttons.CustomButton
import com.e22.locker.screens.payment.TopBarWithLogo
import com.e22.locker.ui.theme.CustomTypography
import com.e22.locker.ui.theme.cardBackgroundColor
import com.e22.locker.utils.helpers.FactoryResetHelper

@Composable
fun PaymentCompletedScreen(
    navController: NavController
) {
    val context = LocalContext.current


    MaterialTheme {
        Scaffold(
            topBar = { TopBarWithLogo(navController) }
        ) { padding ->

            // Contenedor de pantalla completa, respeta el padding del Scaffold
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.TopCenter // centramos horizontal y dejamos top natural
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)        // ancho relativo en phone
                        .widthIn(max = 720.dp)      // tope para tablet/escritorio
                        .wrapContentHeight(),
                    colors = CardDefaults.cardColors(containerColor = cardBackgroundColor)
                ) {
                    // Hacemos el contenido scrolleable
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Top,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // Header
                        Image(
                            painterResource(id = R.drawable.large_logo),
                            contentDescription = "Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .width(200.dp)
                                .padding(vertical = 12.dp)
                        )

                        Text(
                            text = stringResource(R.string.pagos_completados_title),
                            style = CustomTypography.titleLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 10.dp)
                        )

                        Text(
                            text = stringResource(R.string.pagos_completados_subtitle),
                            style = CustomTypography.labelMedium,
                            textAlign = TextAlign.Center,
                            fontSize = 16.sp,
                            modifier = Modifier.fillMaxWidth()
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 18.dp))

                        // Bullets
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "• " + stringResource(R.string.restricciones_eliminadas),
                                style = CustomTypography.labelSmall,
                                fontSize = 16.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "• " + stringResource(R.string.aviso_reset_menu),
                                style = CustomTypography.labelSmall,
                                fontSize = 16.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "• " + stringResource(R.string.recomendacion_respaldo),
                                style = CustomTypography.labelSmall,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(Modifier.height(24.dp))

                        CustomButton(
                            text = stringResource(R.string.btn_abrir_menu_restablecimiento),
                            onClick = { FactoryResetHelper.openSettings(context) }
                        )



                        Spacer(Modifier.height(12.dp))
                    }
                }

            }
        }
    }
}
