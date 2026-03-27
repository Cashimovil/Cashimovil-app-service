package com.e22.locker.components.home

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.e22.locker.CashiDeviceAdminReceiver
import com.e22.locker.CheckPaymentsService
import com.e22.locker.LockerApp
import com.e22.locker.R
import com.e22.locker.apputils.buttons.CustomButton
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.components.login.NetworkSettings
import com.e22.locker.data.models.payments.PaymentsResponse
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.presentation.AppViewModel
import com.e22.locker.presentation.PaymentsViewModel
import com.e22.locker.presentation.credit.CreditViewModel
import com.e22.locker.ui.theme.CustomTypography
import com.e22.locker.ui.theme.cardBackgroundColor
import com.e22.locker.ui.theme.grayLabelColor
import com.e22.locker.ui.theme.grayLightLabelColor
import com.e22.locker.ui.theme.greenButtonColor
import com.e22.locker.ui.theme.overdueColor
import com.e22.locker.ui.theme.payedColor
import com.e22.locker.ui.theme.pendingColor
import com.e22.locker.ui.theme.redErrorTextColor
import com.e22.locker.ui.theme.satisFactoryColor

@Composable
fun HomeContent(
    navController: NavController,
    appViewModel: AppViewModel,
    paymentsViewModel: PaymentsViewModel,
    sharedPreferencesManager: SharedPreferencesManager,
    snackBarHostState: androidx.compose.material3.SnackbarHostState
) {

    val context = LocalContext.current

    val componentName = ComponentName(context, CashiDeviceAdminReceiver::class.java)

    var isDataLoaded by remember { mutableStateOf(false) }

    val allPaymentsState by paymentsViewModel.allPaymentsState.collectAsState()
    var allSavedPayments by remember { mutableStateOf(PaymentsResponse(listOf())) }
    val creditViewModel: CreditViewModel = hiltViewModel()

    var dispatch by remember {
        mutableStateOf(true)
    }

    val errorMessage = remember { mutableStateOf<String?>(null) } // Estado para el mensaje de error
    val devicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager


    LaunchedEffect(key1 = dispatch) {
        if (dispatch) {
            dispatch = false
            paymentsViewModel.getAllPaymentsUi()
            creditViewModel.getCredit(SharedPreferencesManager.getJwtData().creditActive.toString())
        }
    }

    // Manejo de los estados de login, pero SOLO si shouldHandleResponse es true
    LaunchedEffect(key1 = allPaymentsState) {



        when (val state = allPaymentsState) {
            is ApiResponse.Loading -> {
                println("Loading payments")
            }

            is ApiResponse.Success -> {
                val response = state.data
                sharedPreferencesManager.savePaymentsData(response, devicePolicyManager, componentName)
                allSavedPayments = sharedPreferencesManager.getPaymentsData()
                isDataLoaded = true
            }

            is ApiResponse.Error -> {
                println("Error at fetching payments: ${state.message}")
                errorMessage.value = state.message
            }
        }
    }

    if (errorMessage.value != null) {
        LaunchedEffect(errorMessage.value) {
            snackBarHostState.showSnackbar(errorMessage.value ?: "")
            errorMessage.value = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {

        Text(
            text = stringResource(R.string.mi_credito_title),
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
                .padding(top = 10.dp),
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
                stringResource(R.string.mi_credito),
                style = CustomTypography.labelMedium,
                color = grayLabelColor
            )
        }


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 15.dp) // Añade espacio alrededor de la tarjeta
        ) {
            Card(
                modifier = Modifier
                    .shadow(10.dp, shape = RoundedCornerShape(16.dp)) // Sombra más grande
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = cardBackgroundColor
                )
            ) {

                Column(modifier = Modifier.padding(15.dp)) {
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

            }
        }



        if (isDataLoaded) {


            val pieList = mutableListOf<PieChartPayment>()
            pieList.addAll(getChartData(allSavedPayments))
            PaymentsCard(
                chartData = pieList,
                total = pieList.sumOf { it.pagos },
                onDispatchChanged = { newValue -> dispatch = newValue },
                context,
                navController,
                sharedPreferencesManager
            )
        }
    }
}

@Composable
fun PaymentsCard(
    chartData: List<PieChartPayment>,
    total: Int,
    onDispatchChanged: (Boolean) -> Unit,
    context: Context,
    navController: NavController,
    sharedPreferencesManager: SharedPreferencesManager
) {

    var dispatcherUpdate by remember { mutableStateOf(false) }
    val devicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

    if (chartData.isNotEmpty()) {

        val pagosAtrasados = chartData.filter { it.status == "vencido" }.sumOf { it.pagos }
        val pagosRealizados = chartData.filter { it.status == "pagado" }.sumOf { it.pagos }
        val pagosPendientes = chartData.filter { it.status == "pendiente" }.sumOf { it.pagos }


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 15.dp,
                    bottom = 10.dp) // Añade espacio alrededor de la tarjeta
        ) {
            Card(
                modifier = Modifier
                    .shadow(10.dp, shape = RoundedCornerShape(16.dp)) // Sombra más grande
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = cardBackgroundColor
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Card Header
                    Text(
                        text = "Tus Pagos",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )

                    // Card Content
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .padding(bottom = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedPieChart(chartData)
                    }

                    // Card Footer
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text(
                            text = if (pagosAtrasados > 0) {
                                if (pagosAtrasados == 1) {
                                    "Tienes $pagosAtrasados pago vencido."
                                } else {
                                    "Tienes $pagosAtrasados pagos vencidos."
                                }

                            } else {
                                "Pagos $pagosRealizados de $total realizados."
                            },
                            style = CustomTypography.labelMedium,
                            color = if (pagosAtrasados > 0) redErrorTextColor else grayLabelColor,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Text(

                            text = if(sharedPreferencesManager.getAllPaymentsPayed()){
                                ""
                            }else{
                                if (pagosAtrasados > 0) {
                                    stringResource(R.string.dispositivo_bloqueado)
                                } else {
                                    stringResource(R.string.sigue_asi)
                                }
                            },
                            style = CustomTypography.labelLarge,
                            color = if (pagosAtrasados > 0) redErrorTextColor else satisFactoryColor,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text(
                            text =

                                if(sharedPreferencesManager.getAllPaymentsPayed()){
                                    stringResource(R.string.pagos_completados)
                                }else{

                                    if (pagosAtrasados > 0) {
                                        stringResource(R.string.para_desbloquear)
                                    } else {
                                        stringResource(
                                            R.string.pagos_tiempo_y_forma
                                        )
                                    }
                                },
                            style = MaterialTheme.typography.bodyLarge,
                            color = grayLabelColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        if(devicePolicyManager.isDeviceOwnerApp(LockerApp.context.packageName)){
                            if(sharedPreferencesManager.getAllPaymentsPayed()){

                                CustomButton(
                                    text = "Ver mas información",
                                    onClick = {

                                        navController.navigate("completed_payments")

                                    }
                                )
                            }
                        }


                        if (pagosAtrasados > 0) {
                            CustomButton(
                                text = "Ir a pagos",
                                onClick = { navController.navigate("list_payments") }
                            )
                        }
                    }
                }
            }

        }

        if (devicePolicyManager.isDeviceOwnerApp(LockerApp.context.packageName)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp) // Añade espacio alrededor de la tarjeta
            ) {
                Card(
                    modifier = Modifier
                        .shadow(10.dp, shape = RoundedCornerShape(16.dp)) // Sombra más grande
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = cardBackgroundColor
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Card Header
                        Text(
                            text = "¿Ya realizaste tu pago?",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center

                        )

                        Text(
                            "Si ya realizaste tu pago y aún no se ve reflejado," +
                                    " haz click en el siguiente botón, si tu equipo no se desbloquea, por favor, reinícialo.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge,
                            color = grayLabelColor,
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .fillMaxWidth(),
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CustomButton(
                                text = "Validar mis pagos",
                                onClick = { onDispatchChanged(true) },
                                backgroundColor = greenButtonColor
                            )
                        }

                    }
                }

            }
        }

    }

    LaunchedEffect(key1 = dispatcherUpdate) {

        if (dispatcherUpdate) {

            dispatcherUpdate = false
            println("Restarting service...")
            val serviceIntent = Intent(context, CheckPaymentsService::class.java)
            context.stopService(serviceIntent)
            context.startForegroundService(serviceIntent)
            println("Service restarted")
        }

    }


}

@Composable
fun AnimatedPieChart(
    chartData: List<PieChartPayment>,
    chartBarWidth: Dp = 35.dp,
    animDuration: Int = 1000
) {
    val total = chartData.sumOf { it.pagos }

    if (total == 0) return // Prevenir errores si no hay datos

    // Agrupar los datos por estado
    val groupedData = chartData.groupBy { it.status }

    // Colores de las porciones
    val statusColors = mapOf(
        "pendiente" to pendingColor,
        "pagado" to payedColor,
        "vencido" to overdueColor
    )

    // Determinar el segmento más pequeño
    val smallestSegment = groupedData.minByOrNull { (_, paymentsByStatus) ->
        paymentsByStatus.sumOf { it.pagos }
    }

    // Estado de animación
    var animationPlayed by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f, // Animar de 0 a 1
        animationSpec = tween(
            durationMillis = animDuration,
            easing = LinearOutSlowInEasing
        ), label = ""
    )

    // Lanzar la animación
    LaunchedEffect(key1 = true) {
        animationPlayed = true
    }

    // Canvas que contiene el gráfico
    Canvas(
        modifier = Modifier.size(200.dp)
    ) {
        var startAngle = 360f // Comienza desde el extremo derecho

        // Dibujar primero el segmento más pequeño (estático)
        smallestSegment?.let { (status, paymentsByStatus) ->
            val pagos = paymentsByStatus.sumOf { it.pagos }
            val sweepAngle = (pagos.toFloat() / total) * 360f

            if (sweepAngle > 0) {
                drawArc(
                    color = statusColors[status] ?: Color.Black,
                    startAngle = startAngle,
                    sweepAngle = -sweepAngle, // Barrido en sentido inverso
                    useCenter = false,
                    style = Stroke(chartBarWidth.toPx(), cap = StrokeCap.Butt)
                )
                startAngle -= sweepAngle // Ajustar el inicio para los demás segmentos
            }
        }

        // Dibujar los demás segmentos (animados)
        groupedData.entries
            .filter { it != smallestSegment } // Excluir el segmento más pequeño
            .forEach { (status, paymentsByStatus) ->
                val pagos = paymentsByStatus.sumOf { it.pagos }
                val sweepAngle = (pagos.toFloat() / total) * 360f * animatedProgress

                if (sweepAngle > 0) {
                    drawArc(
                        color = statusColors[status] ?: Color.Black,
                        startAngle = startAngle,
                        sweepAngle = -sweepAngle,
                        useCenter = false,
                        style = Stroke(chartBarWidth.toPx(), cap = StrokeCap.Butt)
                    )
                    startAngle -= (pagos.toFloat() / total) * 360f // Ajustar para el siguiente segmento
                }
            }
    }
}


data class PieChartPayment(
    val status: String,
    val pagos: Int,
    val fill: String
)

fun getChartData(payments: PaymentsResponse): List<PieChartPayment> {
    // Mapeo de estados numéricos a nombres y colores
    val statusMap = mapOf(
        0 to PieChartPayment(status = "pendiente", pagos = 0, fill = "var(--color-pendiente)"),
        1 to PieChartPayment(status = "pagado", pagos = 0, fill = "var(--color-pagado)"),
        2 to PieChartPayment(status = "vencido", pagos = 0, fill = "var(--color-vencido)"),
        3 to PieChartPayment(status = "vencido", pagos = 0, fill = "var(--color-vencido)"),
        4 to PieChartPayment(status = "vencido", pagos = 0, fill = "var(--color-vencido)"),
    ).toMutableMap()

    // Inicializamos un contador para cada estado
    val countMap = mutableMapOf(0 to 0, 1 to 0, 4 to 0, 3 to 0, 2 to 0)

    // Contamos cuántos pagos hay para cada estado
    payments.data.forEach { payment ->
        val statusKey = payment.status // Asumiendo que payment.status es Int
        if (countMap.containsKey(statusKey)) {
            countMap[statusKey] = countMap[statusKey]!! + 1
        }
    }

    // Creamos la lista con el conteo de pagos para cada estado
    return statusMap.map { (statusKey, pieChartPayment) ->
        PieChartPayment(
            status = pieChartPayment.status,
            pagos = countMap[statusKey] ?: 0, // Usamos el contador de pagos por estado
            fill = pieChartPayment.fill
        )
    }
}
