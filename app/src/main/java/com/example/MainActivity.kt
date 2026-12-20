package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.auth.LocalAuthManager
import com.example.data.model.PortalRole
import com.example.ui.navigation.PetCareNavHost
import com.example.ui.screens.auth.AuthScreen
import com.example.ui.screens.auth.OnboardingScreen
import com.example.ui.screens.auth.SplashScreen
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.PeachLight
import com.example.ui.theme.PeachPrimaryDark
import com.example.ui.theme.PetCareTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmCream
import com.example.ui.viewmodel.PetCareViewModel
import kotlinx.coroutines.launch

private data class NavTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PetCareTheme(darkTheme = false) {
                PetCareRoot()
            }
        }
    }
}

@Composable
private fun PetCareRoot() {
    val context = LocalContext.current
    val authFlow = remember(context) { LocalAuthManager.observeCurrentUserId(context) }
    val currentUserId by authFlow.collectAsStateWithLifecycle(initialValue = null)
    var unauthStep by remember { mutableStateOf("splash") }

    if (currentUserId == null) {
        when (unauthStep) {
            "splash" -> SplashScreen(
                onStartOnboarding = { unauthStep = "onboarding" },
                onGoToLogin = { unauthStep = "login" }
            )
            "onboarding" -> {
                BackHandler { unauthStep = "splash" }
                OnboardingScreen(onFinish = { unauthStep = "login" })
            }
            else -> {
                BackHandler { unauthStep = "splash" }
                AuthScreen(
                    onAuthSuccess = {},
                    onBackToSplash = { unauthStep = "splash" }
                )
            }
        }
    } else {
        val uid = currentUserId!!
        key(uid) {
            val viewModel: PetCareViewModel = viewModel(
                key = "petcare_vm_$uid",
                factory = PetCareViewModel.factory(uid)
            )
            PetCareAuthenticatedApp(viewModel = viewModel)
        }
    }
}

@Composable
private fun PetCareAuthenticatedApp(viewModel: PetCareViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedPortal by viewModel.selectedPortal.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val startDestination = remember(viewModel.currentUserId) {
        when (viewModel.selectedPortal.value) {
            PortalRole.CUSTOMER -> "customer_home"
            PortalRole.ADMIN -> "admin_dashboard"
            PortalRole.STAFF -> "staff_dashboard"
        }
    }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val portalTabs = remember(selectedPortal) {
        when (selectedPortal) {
            PortalRole.CUSTOMER -> listOf(
                NavTabItem("customer_home", "Beranda", Icons.Default.Home),
                NavTabItem("customer_pets", "Hewan", Icons.Default.Pets),
                NavTabItem("customer_services", "Layanan", Icons.Default.Hotel),
                NavTabItem("customer_history", "Riwayat", Icons.Default.History),
                NavTabItem("shared_profile", "Profil", Icons.Default.Person)
            )
            PortalRole.ADMIN -> listOf(
                NavTabItem("admin_dashboard", "Beranda", Icons.Default.Dashboard),
                NavTabItem("admin_bookings", "Booking", Icons.Default.ReceiptLong),
                NavTabItem("admin_payments", "Bayar", Icons.Default.Payment),
                NavTabItem("admin_reports", "Laporan", Icons.Default.BarChart),
                NavTabItem("shared_profile", "Profil", Icons.Default.Person)
            )
            PortalRole.STAFF -> listOf(
                NavTabItem("staff_dashboard", "Beranda", Icons.Default.Dashboard),
                NavTabItem("staff_pets", "Hewan", Icons.Default.Pets),
                NavTabItem("staff_history", "Riwayat", Icons.Default.History),
                NavTabItem("shared_profile", "Profil", Icons.Default.Person)
            )
        }
    }

    val baseRoute = currentRoute?.substringBefore("?")
    val showChrome = baseRoute in portalTabs.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(WarmCream)) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            containerColor = WarmCream,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome && !isExpanded) {
                    Column {
                        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                        NavigationBar(containerColor = PureWhite) {
                            portalTabs.forEach { tab ->
                                val selected = baseRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PeachPrimaryDark,
                                        selectedTextColor = PeachPrimaryDark,
                                        indicatorColor = PeachLight,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && isExpanded) {
                    NavigationRail(containerColor = PureWhite, modifier = Modifier.fillMaxHeight()) {
                        Spacer(modifier = Modifier.weight(0.1f))
                        portalTabs.forEach { tab ->
                            val selected = baseRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PeachPrimaryDark,
                                    selectedTextColor = PeachPrimaryDark,
                                    indicatorColor = PeachLight
                                )
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    PetCareNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        startDestination = startDestination,
                        selectedPortal = selectedPortal,
                        isBusy = isBusy,
                        onSignOut = {
                            scope.launch { LocalAuthManager.signOut(context) }
                        }
                    )
                }
            }
        }
    }
}
