package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.StaffMemberEntity
import com.example.data.model.UserRole
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MilkAccountsScreen
import com.example.ui.screens.PosBillingScreen
import com.example.ui.screens.ProductsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.RetailCreditScreen
import com.example.ui.screens.SettingsStaffScreen
import com.example.ui.screens.WhatsAppScreen
import com.example.ui.state.AppModule
import com.example.ui.state.PosCartState
import com.example.ui.state.ShopDataState
import com.example.ui.state.ShopViewModel
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.NilkanthDairyTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ShopViewModel = viewModel()
            val dataState by viewModel.dataState.collectAsStateWithLifecycle()
            val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
            val authError by viewModel.authError.collectAsStateWithLifecycle()
            val cartState by viewModel.cartState.collectAsStateWithLifecycle()

            NilkanthDairyTheme(darkTheme = dataState.settings.isDarkMode) {
                if (currentUser == null) {
                    LoginScreen(
                        settings = dataState.settings,
                        authError = authError,
                        onLogin = viewModel::login,
                        onClearError = viewModel::clearAuthError,
                        onToggleDarkMode = viewModel::toggleDarkMode
                    )
                } else {
                    ShopAuthenticatedShell(
                        viewModel = viewModel,
                        data = dataState,
                        cart = cartState,
                        currentUser = currentUser!!
                    )
                }
            }
        }
    }
}

private fun moduleIcon(module: AppModule): ImageVector = when (module) {
    AppModule.DASHBOARD -> Icons.Rounded.Dashboard
    AppModule.POS -> Icons.Rounded.PointOfSale
    AppModule.MILK -> Icons.Rounded.LocalCafe
    AppModule.CREDIT -> Icons.Rounded.CreditCard
    AppModule.PRODUCTS -> Icons.Rounded.ShoppingBag
    AppModule.INVENTORY -> Icons.Rounded.Inventory2
    AppModule.EXPENSES -> Icons.Rounded.Payments
    AppModule.WHATSAPP -> Icons.Rounded.Chat
    AppModule.REPORTS -> Icons.Rounded.Assessment
    AppModule.SETTINGS -> Icons.Rounded.Settings
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShopAuthenticatedShell(
    viewModel: ShopViewModel,
    data: ShopDataState,
    cart: PosCartState,
    currentUser: StaffMemberEntity
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppModule.DASHBOARD.route
    val currentModule = AppModule.entries.find { it.route == currentRoute } ?: AppModule.DASHBOARD

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val allowedModules = remember(currentUser.role) {
        AppModule.entries.filter { !it.ownerOnly || currentUser.role == UserRole.OWNER }
    }
    val bottomModules = remember {
        listOf(AppModule.DASHBOARD, AppModule.POS, AppModule.MILK, AppModule.CREDIT, AppModule.INVENTORY)
    }

    LaunchedEffect(Unit) {
        viewModel.uiMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun navigateTo(module: AppModule) {
        if (module.ownerOnly && currentUser.role != UserRole.OWNER) {
            viewModel.emitMessage("Owner access required for ${module.label}")
            return
        }
        navController.navigate(module.route) {
            popUpTo(AppModule.DASHBOARD.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTablet = maxWidth >= 840.dp

        val mainScaffold: @Composable (Boolean) -> Unit = { showHamburger ->
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = LocalExtendedColors.current.navyHeader,
                            titleContentColor = LocalExtendedColors.current.onNavyHeader,
                            navigationIconContentColor = LocalExtendedColors.current.onNavyHeader,
                            actionIconContentColor = LocalExtendedColors.current.onNavyHeader
                        ),
                        navigationIcon = {
                            if (showHamburger) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("nav_drawer_button")
                                ) {
                                    Icon(Icons.Rounded.Menu, contentDescription = "Open navigation menu")
                                }
                            }
                        },
                        title = {
                            Column {
                                Text(
                                    text = currentModule.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${data.settings.shopName} • ${data.settings.branchName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFCBD5E1),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            StatusPill(
                                text = if (currentUser.role == UserRole.OWNER) "Owner" else "Cashier",
                                color = Color.White,
                                containerColor = LocalExtendedColors.current.success,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            IconButton(
                                onClick = { viewModel.toggleDarkMode() },
                                modifier = Modifier.testTag("topbar_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (data.settings.isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = "Toggle theme"
                                )
                            }
                            IconButton(
                                onClick = { viewModel.logout() },
                                modifier = Modifier.testTag("topbar_logout_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Logout")
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isTablet) {
                        NavigationBar(windowInsets = WindowInsets.navigationBars) {
                            bottomModules.forEach { mod ->
                                NavigationBarItem(
                                    selected = currentModule == mod,
                                    onClick = { navigateTo(mod) },
                                    icon = { Icon(moduleIcon(mod), contentDescription = mod.label) },
                                    label = {
                                        Text(
                                            text = when (mod) {
                                                AppModule.POS -> "POS"
                                                AppModule.MILK -> "Milk"
                                                AppModule.CREDIT -> "Udhar"
                                                else -> mod.label
                                            },
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier.testTag("bottom_nav_${mod.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    ShopNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        data = data,
                        cart = cart,
                        currentUser = currentUser,
                        onNavigate = ::navigateTo
                    )
                }
            }
        }

        if (isTablet) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(modifier = Modifier.width(260.dp)) {
                        DrawerContentBody(
                            data = data,
                            currentUser = currentUser,
                            allowedModules = allowedModules,
                            currentModule = currentModule,
                            onSelectModule = ::navigateTo,
                            onLogout = { viewModel.logout() }
                        )
                    }
                }
            ) {
                mainScaffold(false)
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(modifier = Modifier.width(288.dp)) {
                        DrawerContentBody(
                            data = data,
                            currentUser = currentUser,
                            allowedModules = allowedModules,
                            currentModule = currentModule,
                            onSelectModule = { mod ->
                                scope.launch { drawerState.close() }
                                navigateTo(mod)
                            },
                            onLogout = {
                                scope.launch { drawerState.close() }
                                viewModel.logout()
                            }
                        )
                    }
                }
            ) {
                mainScaffold(true)
            }
        }
    }
}

@Composable
private fun DrawerContentBody(
    data: ShopDataState,
    currentUser: StaffMemberEntity,
    allowedModules: List<AppModule>,
    currentModule: AppModule,
    onSelectModule: (AppModule) -> Unit,
    onLogout: () -> Unit
) {
    val ext = LocalExtendedColors.current
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Surface(
            color = ext.navyHeader,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = ext.success, shape = RoundedCornerShape(8.dp)) {
                        Icon(
                            Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.padding(6.dp).size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(data.settings.shopName, style = MaterialTheme.typography.titleSmall, color = Color.White)
                        Text(data.settings.branchName, style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "${currentUser.name} (${currentUser.role.label})",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        allowedModules.forEach { mod ->
            NavigationDrawerItem(
                label = { Text(mod.label, fontWeight = if (currentModule == mod) FontWeight.SemiBold else FontWeight.Normal) },
                selected = currentModule == mod,
                onClick = { onSelectModule(mod) },
                icon = { Icon(moduleIcon(mod), contentDescription = mod.label) },
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .testTag("drawer_${mod.route}")
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

        NavigationDrawerItem(
            label = { Text("Sign Out") },
            selected = false,
            onClick = onLogout,
            icon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign Out") }
        )
    }
}

@Composable
private fun ShopNavHost(
    navController: NavHostController,
    viewModel: ShopViewModel,
    data: ShopDataState,
    cart: PosCartState,
    currentUser: StaffMemberEntity,
    onNavigate: (AppModule) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = AppModule.DASHBOARD.route
    ) {
        composable(AppModule.DASHBOARD.route) {
            DashboardScreen(data = data, currentUser = currentUser, onNavigate = onNavigate)
        }
        composable(AppModule.POS.route) {
            PosBillingScreen(
                data = data,
                cart = cart,
                currentUser = currentUser,
                onAddToCart = viewModel::addToCart,
                onUpdateQty = viewModel::updateCartQuantity,
                onRemoveItem = viewModel::removeFromCart,
                onClearCart = viewModel::clearCart,
                onDiscountChange = viewModel::setDiscount,
                onPaymentMethodChange = viewModel::setPaymentMethod,
                onSelectCreditCustomer = viewModel::selectCreditCustomer,
                onPartialPaidChange = viewModel::setInitialPartialPaid,
                onCreateInlineCreditCustomer = { name, phone, addr, limit ->
                    viewModel.saveCreditCustomer(null, name, phone, addr, limit, true, selectInPos = true)
                },
                onCompleteCheckout = viewModel::completeCheckout,
                onDismissReceipt = viewModel::dismissLastReceipt,
                onLogWhatsApp = viewModel::logWhatsAppShare
            )
        }
        composable(AppModule.MILK.route) {
            MilkAccountsScreen(
                data = data,
                onSaveCustomer = viewModel::saveMilkCustomer,
                onRecordDailyMilk = viewModel::recordDailyMilk,
                onCollectMilkPayment = viewModel::collectMilkPayment,
                onLogWhatsApp = viewModel::logWhatsAppShare
            )
        }
        composable(AppModule.CREDIT.route) {
            RetailCreditScreen(
                data = data,
                currentUser = currentUser,
                onSaveCreditCustomer = viewModel::saveCreditCustomer,
                onToggleCreditEnabled = viewModel::toggleCreditEnabled,
                onCollectPayment = viewModel::collectCreditPayment,
                onLogWhatsApp = viewModel::logWhatsAppShare
            )
        }
        composable(AppModule.PRODUCTS.route) {
            ProductsScreen(
                data = data,
                onSaveProduct = viewModel::saveProduct,
                onDeleteProduct = viewModel::deleteProduct
            )
        }
        composable(AppModule.INVENTORY.route) {
            InventoryScreen(
                data = data,
                onRecordStockMovement = viewModel::recordStockAdjustment
            )
        }
        composable(AppModule.EXPENSES.route) {
            OwnerGuard(currentUser) {
                ExpensesScreen(
                    data = data,
                    onAddExpense = viewModel::addExpense,
                    onDeleteExpense = viewModel::deleteExpense
                )
            }
        }
        composable(AppModule.WHATSAPP.route) {
            WhatsAppScreen(
                data = data,
                onLogWhatsApp = viewModel::logWhatsAppShare,
                onShowMessage = viewModel::emitMessage
            )
        }
        composable(AppModule.REPORTS.route) {
            OwnerGuard(currentUser) {
                ReportsScreen(data = data)
            }
        }
        composable(AppModule.SETTINGS.route) {
            OwnerGuard(currentUser) {
                SettingsStaffScreen(
                    data = data,
                    currentUser = currentUser,
                    onUpdateSettings = viewModel::updateShopSettings,
                    onToggleDarkMode = viewModel::toggleDarkMode,
                    onSaveStaff = viewModel::saveStaffMember,
                    onToggleStaffActive = viewModel::toggleStaffActive
                )
            }
        }
    }
}

@Composable
private fun OwnerGuard(
    currentUser: StaffMemberEntity,
    content: @Composable () -> Unit
) {
    if (currentUser.role == UserRole.OWNER) {
        content()
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptyStateCard(
                icon = Icons.Rounded.Lock,
                title = "Owner Access Required",
                subtitle = "Employees/Cashiers do not have permission to view this module."
            )
        }
    }
}
