package com.e22.locker.screens.payment

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.e22.locker.CashiDeviceAdminReceiver
import com.e22.locker.R
import com.e22.locker.apputils.buttons.CustomButton
import com.e22.locker.apputils.spinner.Arrow
import com.e22.locker.apputils.spinner.CustomSpinner
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.data.models.payments.PaymentDataDraw
import com.e22.locker.data.models.payments.PaymentsDataTable
import com.e22.locker.data.models.payments.PaymentsPaginationResponse
import com.e22.locker.data.models.payments.PaymentsResponseList
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.presentation.PaymentsViewModel
import com.e22.locker.presentation.credit.CreditViewModel
import com.e22.locker.ui.theme.CustomTypography
import com.e22.locker.ui.theme.blackColor
import com.e22.locker.ui.theme.cardBackgroundColor
import com.e22.locker.ui.theme.dueOrCanceledPaymentColor
import com.e22.locker.ui.theme.dueOrCanceledPaymentTextColor
import com.e22.locker.ui.theme.grayLabelColor
import com.e22.locker.ui.theme.grayLightLabelColor
import com.e22.locker.ui.theme.payedDueColor
import com.e22.locker.ui.theme.payedTextColor
import com.e22.locker.ui.theme.paymentToDueColor
import com.e22.locker.ui.theme.paymentToDueTextColor
import com.e22.locker.ui.theme.rejectedPaymentColor
import com.e22.locker.ui.theme.rejectedPaymentTextColor
import com.e22.locker.ui.theme.tableHeader
import com.e22.locker.ui.theme.whiteColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone


@Composable
fun PaymentsListScreen(
    navController: NavController,
    sharedPreferencesManager: SharedPreferencesManager,
    snackbarHostState: SnackbarHostState
) {

    val context = LocalContext.current
    val creditViewModel: CreditViewModel = hiltViewModel()
    val paymentsViewModel: PaymentsViewModel = hiltViewModel()

    val allPaymentsPagState by paymentsViewModel.allPaymentsPagState.collectAsState()
    val allPaymentsUiState by paymentsViewModel.allPaymentsState.collectAsState()

    var allSavedPayments by remember { mutableStateOf(PaymentsPaginationResponse(listOf())) }
    var isDataLoaded by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    var limit by remember { mutableIntStateOf(10) }
    var skip by remember { mutableIntStateOf(0) }
    var page by remember { mutableIntStateOf(0) }

    val items = listOf("10", "20", "30", "40", "50")
    var selectedItem by remember { mutableStateOf(items[0]) }

    val columnItems = listOf("Descripcion", "Monto", "Estatus", "Acciones")
    val selectedItems = remember { mutableStateMapOf<String, Boolean>() }

    val errorMessage = remember { mutableStateOf<String?>(null) }

    var dispatch by remember {
        mutableStateOf(true)
    }

    val devicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    val componentName = ComponentName(context, CashiDeviceAdminReceiver::class.java)

    val navBackStackEntry by navController.currentBackStackEntryAsState()


    LaunchedEffect(navBackStackEntry) {
        // loadPayments()
        println("Abierto y recarga")
    }


    LaunchedEffect(key1 = dispatch) {
        if (dispatch) {
            dispatch = false
            paymentsViewModel.getAllPaymentsWithPagination(limit = limit, skip = skip)
            paymentsViewModel.getAllPaymentsUi()
            creditViewModel.getCredit(SharedPreferencesManager.getJwtData().creditActive.toString())
        }
    }

    LaunchedEffect(selectedItem) {
        limit = selectedItem.toInt()
        skip = 0
        paymentsViewModel.getAllPaymentsWithPagination(limit = limit, skip = skip)
    }

    LaunchedEffect(key1 = allPaymentsUiState) {
        when (val state = allPaymentsUiState) {
            is ApiResponse.Loading -> {
                println("Loading payments")
            }

            is ApiResponse.Success -> {
                val response = state.data
                sharedPreferencesManager.savePaymentsData(response, devicePolicyManager, componentName)
            }

            is ApiResponse.Error -> {
                println("Error at gettign payments: ${state.message}")
            }
        }
    }

    LaunchedEffect(key1 = allPaymentsPagState) {
        when (val state = allPaymentsPagState) {
            is ApiResponse.Loading -> {
                println("Loading payments")
            }

            is ApiResponse.Success -> {
                val response = state.data
                val sortedList = response.data.sortedWith(
                    compareBy(
                        { getStatusPriority(it.status) },
                        { it.dateDue }
                    )
                )

                allSavedPayments = response.copy(data = sortedList)
                isDataLoaded = true
            }

            is ApiResponse.Error -> {
                println("Error at gettign payments: ${state.message}")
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

    if (isDataLoaded) {

        Scaffold { padding ->

            Column(modifier = Modifier.background(whiteColor)) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp)
                        .verticalScroll(scrollState), // Scroll principal
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.Start
                ) {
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
                            "Pagos",
                            style = CustomTypography.labelMedium,
                            color = grayLightLabelColor
                        )

                        Text(
                            " > ",
                            style = CustomTypography.labelMedium,
                        )
                        Text(
                            "Pagos",
                            style = CustomTypography.labelMedium,
                            color = grayLabelColor
                        )
                    }

                    val dataTableList = createCells(allSavedPayments.data)

                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(padding)
                    ) {

                        if (!isDataLoaded) {
                            CircularProgressIndicator()
                        } else {


                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(10.dp, shape = RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(
                                    containerColor = cardBackgroundColor,
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 8.dp // Altura de la sombra
                                ),
                            ) {

                                Column {

                                    Row(
                                        modifier = Modifier
                                            .wrapContentHeight()
                                            .fillMaxWidth()
                                            .padding(
                                                top = 15.dp,
                                                bottom = 15.dp,
                                                end = 30.dp,
                                                start = 0.dp
                                            ),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically,

                                        ) {

                                        DropDownWithClickableItem(
                                            columnItems,
                                            selectedItems
                                        )

                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.CenterHorizontally)
                                    ) {

                                        DataTablePayments(
                                            dataTableList = dataTableList,
                                            selectedItems = selectedItems,
                                            navController = navController
                                        )

                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 10.dp, vertical = 20.dp)
                                            .pointerInput(Unit) {
                                                if (!isDataLoaded) {
                                                    return@pointerInput
                                                }
                                            }, // El contenedor ocupa to do el espacio disponible
                                        contentAlignment = Alignment.Center // Centra el contenido horizontal y verticalmente
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {

                                            Text(
                                                "Fila por página",
                                                modifier = Modifier.padding(end = 5.dp)
                                            )

                                            CustomSpinner(
                                                items = items,
                                                selectedItem = selectedItem,
                                                onItemSelected = { newItem ->
                                                    selectedItem =
                                                        newItem // Actualiza el ítem seleccionado
                                                },
                                            )

                                            Arrow("left", onClick = {
                                                if (skip > 0) {
                                                    skip -= limit
                                                    paymentsViewModel.getAllPaymentsWithPagination(
                                                        limit = limit, skip = skip
                                                    )
                                                }

                                            })
                                            Arrow("right", onClick = {
                                                val lastPageIndex =
                                                    (allSavedPayments.total ?: 0) - limit
                                                if (skip < lastPageIndex) {
                                                    skip += limit
                                                    paymentsViewModel.getAllPaymentsWithPagination(
                                                        limit = limit, skip = skip
                                                    )
                                                }
                                            })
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
}


private fun createCells(paymentsResponseList: List<PaymentsResponseList>): List<PaymentsDataTable> =
    buildList {
        paymentsResponseList.forEach {
            add(
                PaymentsDataTable(
                    dateDue = it.dateDue.toFormattedDate(),
                    amount = it.amount.toFormattedAmount(),
                    description = it.description,
                    status = it.status.toStatusString(),
                    enablePayment = it.enablePayment,
                    id = it.id
                )
            )
        }
    }


fun Int.toStatusString(): PaymentDataDraw {
    return when (this) {
        0 -> PaymentDataDraw(
            text = "Pendiente",
            color = paymentToDueColor,
            textColor = paymentToDueTextColor
        )

        1 -> PaymentDataDraw(text = "Pagado", color = payedDueColor, textColor = payedTextColor)
        2 -> PaymentDataDraw(
            text = "Rechazado",
            color = rejectedPaymentColor,
            textColor = rejectedPaymentTextColor
        )

        3 -> PaymentDataDraw(
            text = "Cancelado",
            color = dueOrCanceledPaymentColor,
            textColor = dueOrCanceledPaymentTextColor
        )

        4 -> PaymentDataDraw(
            text = "Vencido",
            color = dueOrCanceledPaymentColor,
            textColor = dueOrCanceledPaymentTextColor
        )

        6 -> PaymentDataDraw(
            text = "Por vencer",
            color = paymentToDueColor,
            textColor = paymentToDueTextColor
        )

        else -> PaymentDataDraw(
            text = "Desconocido",
            color = rejectedPaymentColor,
            textColor = rejectedPaymentTextColor
        )
    }
}

fun String.toFormattedDate(): String {

    val isoDate = this

    val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC") // Interpretamos la fecha como UTC
    }

    val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("America/Mexico_City") // Convertimos a CDMX
    }

    val date: Date = isoFormat.parse(isoDate)!!
    val formattedDate = outputFormat.format(date)

    return formattedDate
}

fun Double.toFormattedAmount(): String {
    val originalAmount = this
    val formattedNumber = String.format(Locale.getDefault(), "%,.2f", originalAmount)
    return "$$formattedNumber MXN"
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

@Suppress("ComplexMethod")
@Composable
private fun Cell(
    paymentsResponseList: PaymentsDataTable,
    column: Int,
    selectedItems: MutableMap<String, Boolean>,
    navController: NavController
) {

    if (column != 0 && selectedItems[getColumnKey(column)] == false) return

    val content = when (column) {
        0 -> paymentsResponseList.dateDue
        1 -> paymentsResponseList.description
        2 -> paymentsResponseList.amount
        3 -> paymentsResponseList.status.text
        4 -> paymentsResponseList.dateDue
        else -> error("")
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .background(whiteColor)
            .width(
                when (column) {
                    0 -> 120.dp
                    1 -> 100.dp
                    2 -> 100.dp
                    3 -> 100.dp
                    else -> 96.dp
                }
            )
            .height(50.dp)
            .drawBehind {
                val borderWidth = 0.2.dp.toPx()
                drawLine(
                    color = grayLightLabelColor,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = borderWidth
                )
            }
    ) {

        when (column) {
            2 -> {
                Text(
                    text = content,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
            }

            3 -> {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = paymentsResponseList.status.color,
                    )
                ) {
                    Text(
                        text = content,
                        color = paymentsResponseList.status.textColor,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontStyle = CustomTypography.labelMedium.fontStyle,
                        modifier = Modifier.padding(vertical = 5.dp, horizontal = 10.dp)
                    )
                }
            }

            4 -> {

                if (paymentsResponseList.enablePayment) {
                    CustomButton(
                        "Pagar",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = 2.dp,
                                horizontal = 2.dp
                            ),
                        fontSize = 14.sp,
                        onClick = {
                            navController.navigate("select_payment_method?payment=${paymentsResponseList.id}")
                        }
                    )
                }

            }

            else -> {
                Text(
                    text = content,
                    textAlign = TextAlign.Center,
                    fontStyle = CustomTypography.labelMedium.fontStyle
                )
            }
        }
    }
}

@Composable
private fun HeaderCell(
    column: Int,
    selectedItems: MutableMap<String, Boolean>
) {

    if (column != 0 && selectedItems[getColumnKey(column)] == false) return

    val content = when (column) {
        0 -> "Fecha de vencimiento"
        1 -> "Descripcion"
        2 -> "Monto"
        3 -> "Estatus"
        4 -> "Acciones"
        else -> error("")
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .background(tableHeader)
            .drawBehind {
                val borderWidth = 1.dp.toPx()
                drawLine(
                    color = grayLightLabelColor,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = borderWidth
                )
            }
            .width(
                when (column) {
                    0 -> 120.dp
                    1 -> 100.dp
                    2 -> 100.dp
                    3 -> 100.dp
                    else -> 96.dp
                }
            )
            .height(50.dp)

    ) {
        Text(
            text = content,
            modifier = Modifier.fillMaxWidth(),
            style = CustomTypography.labelMedium,
            textAlign = TextAlign.Center,
            color = grayLightLabelColor,
            fontSize = 14.sp
        )
    }
}


@Composable
fun DataTablePayments(
    dataTableList: List<PaymentsDataTable>,
    selectedItems: MutableMap<String, Boolean>,
    navController: NavController
) {
    val scrollStateHorizontal = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(state = scrollStateHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        val repeatList = dataTableList.size

        Row {
            repeat(5) { r ->
                Column {
                    HeaderCell(r, selectedItems) // Aquí va el encabezado para cada columna
                }
            }
        }

        repeat(repeatList) { item ->
            Row {
                repeat(5) { r ->
                    Column {
                        Cell(
                            paymentsResponseList = dataTableList[item],
                            column = r,
                            selectedItems = selectedItems,
                            navController = navController
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DropDownWithClickableItem(
    items: List<String>,
    selectedItems: MutableMap<String, Boolean>
) {

    var expanded by remember { mutableStateOf(false) }

    items.forEach { item ->
        if (selectedItems[item] == null) {
            selectedItems[item] = true
        }
    }

    Box {
        Box(
            modifier = Modifier
                .clickable { expanded = !expanded } // Cambia el estado al hacer clic
                .padding(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.baseline_visibility_24),
                    tint = grayLabelColor,
                    contentDescription = "Icon columns"
                )

                Text(
                    text = "Columnas", // Muestra el item seleccionado
                    fontStyle = CustomTypography.labelMedium.fontStyle,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }
        }

        // Mostrar el DropdownMenu
        DropdownMenu(
            expanded = expanded, // Controla si el menú está expandido o no
            onDismissRequest = { expanded = false }, // Cierra el menú al hacer clic fuera
            modifier = Modifier
                .width(150.dp)
                .wrapContentHeight()
                .background(whiteColor),
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp, horizontal = 2.dp),
                textAlign = TextAlign.Center,
                fontSize = 16.sp,
                color = blackColor,
                style = CustomTypography.labelLarge,
                fontWeight = FontWeight.Bold,
                text = "Alternar columnas"
            )

            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.1.dp)
            )

            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item) },
                    onClick = { selectedItems[item] = !(selectedItems[item] ?: false) },
                    leadingIcon = {
                        if (selectedItems[item] == true) {
                            Icon(
                                imageVector = Icons.TwoTone.Check,
                                contentDescription = "Checked"
                            )
                        }
                    }
                )
            }
        }
    }

}

// Función auxiliar para obtener el nombre de la columna
private fun getColumnKey(column: Int): String = when (column) {
    0 -> "Fecha de vencimiento"
    1 -> "Descripcion"
    2 -> "Monto"
    3 -> "Estatus"
    4 -> "Acciones"
    else -> error("")
}
