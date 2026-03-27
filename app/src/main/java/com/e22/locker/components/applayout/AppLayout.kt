package com.e22.locker.components.applayout

import android.app.admin.DevicePolicyManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.ExitToApp
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.twotone.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.e22.locker.LockerApp.Companion.context
import com.e22.locker.R
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.presentation.AppViewModel
import com.e22.locker.ui.theme.CustomTypography
import com.e22.locker.ui.theme.blackColor
import com.e22.locker.ui.theme.grayLabelColor
import com.e22.locker.ui.theme.menuIconsSetting
import com.e22.locker.ui.theme.primaryColor
import com.e22.locker.ui.theme.selectedItem
import com.e22.locker.ui.theme.whiteColor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch


@Composable
fun AppLayout(
    navController: NavController,
    viewModel: AppViewModel = hiltViewModel(),
    content: @Composable (NavController, AppViewModel) -> Unit,
    sharedPreferencesManager: SharedPreferencesManager,
    snackbarHostState: SnackbarHostState
) {
    // Estado para los drawers
    val drawerStateLeft = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerStateRight = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val scopeBack = rememberCoroutineScope()

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp // Ancho de la pantalla en dp
    val drawerWidth = (screenWidth * 0.8f).coerceAtMost(350.dp)



    BackHandler(enabled = drawerStateLeft.isOpen || drawerStateRight.isOpen) {
        scopeBack.launch {
            // Cerrar el drawer que esté abierto
            when {
                drawerStateLeft.isOpen -> drawerStateLeft.close()
                drawerStateRight.isOpen -> drawerStateRight.close()
                else -> println("Back pressed with no action")
            }
        }
    }

    // ModalNavigationDrawer para el Drawer izquierdo
    ModalNavigationDrawer(
        drawerState = drawerStateLeft,
        drawerContent = {

            Column(
                modifier = Modifier
                    .width(drawerWidth)
                    .fillMaxHeight()
                    .background(primaryColor)
            ) {
                LeftDrawerContent(navController, drawerStateLeft, scope, viewModel)
            }
        },
        gesturesEnabled = drawerStateLeft.isOpen
        // Deshabilitar gesto de deslizamiento
    ) {
        // ModalNavigationDrawer para el Drawer derecho
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {

            ModalNavigationDrawer(
                drawerState = drawerStateRight,
                drawerContent = {
                    Column(
                        modifier = Modifier
                            .width(drawerWidth)
                            .fillMaxHeight()
                            .background(whiteColor)
                    ) {
                        RightDrawerContent()
                    }
                },
                gesturesEnabled = drawerStateRight.isOpen,
                modifier = Modifier.fillMaxSize()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {

                    // Scaffold para el contenido principal
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            Card(
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 8.dp // Altura de la sombra
                                ),
                                shape = RectangleShape,
                            ) {
                                Topbar(
                                    settingsAction = {
                                        // Abre el drawer derecho
                                        scope.launch {
                                            if (drawerStateRight.isClosed) drawerStateRight.open() else drawerStateRight.close()
                                        }
                                    },
                                    navAction = {
                                        // Abre el drawer izquierdo
                                        scope.launch {
                                            if (drawerStateLeft.isClosed) drawerStateLeft.open() else drawerStateLeft.close()
                                        }
                                    },
                                    sharedPreferencesManager = sharedPreferencesManager,
                                    navController
                                )
                            }

                        },
                        content = { paddingValues ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(paddingValues)
                                    .windowInsetsPadding(
                                        WindowInsets.safeDrawing.only(
                                            WindowInsetsSides.Horizontal
                                        )
                                    )
                            ) {
                                content(navController, viewModel)
                            }
                        }
                    )
                }

            }


        }

    }
}

@Composable
fun LeftDrawerContent(
    navController: NavController,
    drawerStateLeft: DrawerState,
    scope: CoroutineScope,
    viewModel: AppViewModel
) {

    val currentRoute =
        remember { mutableStateOf(navController.currentBackStackEntry?.destination?.route) }

    // Usamos LaunchedEffect para actualizar la ruta cada vez que cambie
    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect { backStackEntry ->
            currentRoute.value = backStackEntry.destination.route
        }
    }

    Column(
        modifier = Modifier
            .padding(top = 16.dp, bottom = 16.dp, start = 5.dp, end = 5.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),

        ) {

        Text(
            text = "Cashimovil v${viewModel.getVersionName()}",
            color = whiteColor,
            fontSize = 16.sp,
            modifier = Modifier
                .padding(top = 15.dp, start = 15.dp)
                .fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        Image(
            painter = painterResource(R.drawable.large_logo),
            contentDescription = "Logo cashimovil en esquina superior izquierda",
            modifier = Modifier.padding(50.dp)
        )

        val interactionSource = remember { MutableInteractionSource() }

        Box(
            modifier = Modifier
                .clickable(
                    onClick = {
                        navigate(navController, "home_content")
                        scope.launch { drawerStateLeft.close() }
                    },
                    indication = null, // No muestra el ripple
                    interactionSource = remember { MutableInteractionSource() }
                )
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
                .background(
                    color = if (currentRoute.value == "home_content") selectedItem else Color.Transparent,
                    shape = RoundedCornerShape(8.dp)
                ),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(10.dp)
            ) {
                Icon(
                    Icons.Outlined.Home,
                    contentDescription = "Ícono de home en menú lateral izquierdo",
                    tint = whiteColor
                )

                Text(
                    "Mi crédito",
                    fontSize = 16.sp,
                    modifier = Modifier.padding(start = 10.dp),
                    color = whiteColor
                )
            }
        }

        Box(
            modifier = Modifier
                .clickable(
                    onClick = {
                        navigate(navController, "list_payments")
                        scope.launch { drawerStateLeft.close() }
                    },
                    indication = null, // No muestra el ripple
                    interactionSource = remember { MutableInteractionSource() }
                )
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
                .background(
                    color = if (currentRoute.value == "list_payments") selectedItem else Color.Transparent,
                    shape = RoundedCornerShape(8.dp)
                ),
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(10.dp)
            ) {
                Icon(
                    painterResource(R.drawable.credit_card_24px),
                    contentDescription = "Ícono de home en menú lateral izquierdo",
                    tint = whiteColor
                )
                Text(
                    "Pagos",
                    fontSize = 16.sp,
                    modifier = Modifier.padding(start = 10.dp),
                    color = whiteColor
                )
            }

        }


    }

}

@Composable
fun DropDownCloseSession(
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

fun navigate(navController: NavController, destination: String) {
    navController.navigate(destination)
}

@Composable
fun RightDrawerContent() {
    Column {
        Image(
            painter = painterResource(R.drawable.large_logo),
            contentDescription = "Logo cashimovil en esquina superior izquierda"
        )
        // Aquí puedes agregar tus ítems o botones para el menú derecho
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Topbar(
    settingsAction: () -> Unit = {},
    navAction: () -> Unit = {},
    sharedPreferencesManager: SharedPreferencesManager,
    navController: NavController
) {

    var expandedUserMenu by remember { mutableStateOf(false) }
    val dropdownItems = listOf("Cerrar sesión")
    val selectedItems = remember { mutableStateMapOf<String, Boolean>() }
    val devicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults
            .centerAlignedTopAppBarColors()
            .copy(
                containerColor = whiteColor,
                navigationIconContentColor = Color.Black,
                titleContentColor = Color.White,
                actionIconContentColor = Color.White
            ),
        title = {
            Text("")
        },
        navigationIcon = {
            IconButton(
                onClick = {

                    if (!devicePolicyManager.isDeviceOwnerApp(context.packageName)) {
                        expandedUserMenu = true
                    }
                },
                modifier = Modifier.padding(start = 10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(menuIconsSetting)
                ) {
                    IconButton(onClick = navAction) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "Desplegar menú de navegación",
                            tint = whiteColor
                        )
                    }
                }
            }
        },
        actions = {

            IconButton(
                onClick = settingsAction
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                    //.background(Color.LightGray)  // Color de fondo
                ) {
                    /*Icon(
                        imageVector = Icons.Outlined.Notifications,
                        tint = Color.Black,
                        contentDescription = "Menú de opciones de la cuenta"
                    )*/
                }
            }

            IconButton(
                onClick = { expandedUserMenu = true },
                modifier = Modifier.padding(end = 10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(primaryColor)
                ) {
                    Text(
                        text = sharedPreferencesManager.getUserInitials(),
                        color = whiteColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            if (!devicePolicyManager.isDeviceOwnerApp(context.packageName)) {

                DropdownMenu(
                    expanded = expandedUserMenu,
                    onDismissRequest = { expandedUserMenu = false },
                    modifier = Modifier
                        .width(220.dp)
                        .background(whiteColor)
                ) {
                    // Encabezado: Nombre y correo
                    /*Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = sharedPreferencesManager.getFullName(),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = blackColor
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = sharedPreferencesManager.getUserEmail(),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Divider(thickness = 0.5.dp, color = Color.LightGray)*/

                    // Opción: Cuenta
                    /*DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .padding(end = 8.dp),
                                    tint = Color.Gray
                                )
                                Text("Cuenta")
                            }
                        },
                        onClick = {
                            expandedUserMenu = false
                            // Navega a la pantalla de cuenta si quieres
                        }
                    )

                    Divider(thickness = 0.5.dp, color = Color.LightGray)*/

                    // Opción: Cerrar sesión

                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.ExitToApp,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .padding(end = 8.dp),
                                    tint = Color.Gray
                                )
                                Text("Cerrar sesión")
                            }
                        },
                        onClick = {
                            expandedUserMenu = false

                            //sharedPreferencesManager.deleteTokenApi()
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }


            }
        },
    )
}

@Preview
@Composable
fun AppLayoutPreview() {

    val snackbarHostState = remember { SnackbarHostState() }

    AppLayout(
        navController = NavController(context = LocalContext.current),
        content = { _, _ -> Text("Contenido principal") },
        sharedPreferencesManager = SharedPreferencesManager,
        snackbarHostState = snackbarHostState
    )
}

