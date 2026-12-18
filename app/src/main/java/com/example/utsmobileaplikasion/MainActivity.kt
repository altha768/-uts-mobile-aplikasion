package com.example.utsmobileaplikasion

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.utsmobileaplikasion.ui.screens.*
import com.example.utsmobileaplikasion.ui.theme.UtsMobileAplikasionTheme
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel

// FragmentActivity dibutuhkan oleh BiometricPrompt (sidik jari).
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: FinMatesViewModel = viewModel()
            UtsMobileAplikasionTheme(darkTheme = viewModel.isDarkModeEnabled) {
                FinMatesApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun FinMatesApp(viewModel: FinMatesViewModel = viewModel()) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route ?: Screen.Splash.route

    // Show push notification popup if triggered
    val notificationMsg = viewModel.lastNotificationMessage
    LaunchedEffect(notificationMsg) {
        if (notificationMsg != null) {
            snackbarHostState.showSnackbar(notificationMsg)
            viewModel.clearNotification()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Screen.Splash.route
            ) {

                composable(Screen.Splash.route) {
                    SplashOnboardingScreen(
                        onStartClicked = {
                            // Sesi Firebase tersimpan + biometrik nonaktif -> langsung ke Beranda.
                            // Biometrik aktif -> lewat layar Login (minta sidik jari).
                            val destination =
                                if (viewModel.hasSavedSession && !viewModel.isBiometricEnabled) Screen.Beranda.route
                                else Screen.Login.route
                            navController.navigate(destination) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }

                // Layer 2: Login
                composable(Screen.Login.route) {
                    LoginScreen(
                        viewModel = viewModel,
                        onLoginSuccess = {
                            navController.navigate(Screen.Beranda.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                        onNavigateToRegister = {
                            navController.navigate(Screen.Register.route)
                        }
                    )
                }

                // Layer 3: Register
                composable(Screen.Register.route) { _: NavBackStackEntry ->
                    RegisterScreen(
                        viewModel = viewModel,
                        onRegisterSuccess = {
                            navController.navigate(Screen.Beranda.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                        onNavigateToLogin = {
                            navController.popBackStack()
                        }
                    )
                }

                // Layer 4: Beranda
                composable(Screen.Beranda.route) {
                    BerandaScreen(
                        viewModel = viewModel,
                        onNavigateToAdd = {
                            navController.navigate(Screen.TambahTransaksi.route)
                        },
                        onNavigateToDetail = { id ->
                            navController.navigate(Screen.DetailTransaksi.createRoute(id))
                        },
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Screen.Beranda.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        currentRoute = currentRoute
                    )
                }

                // Layer 5: Tambah Transaksi
                composable(Screen.TambahTransaksi.route) {
                    TambahTransaksiScreen(
                        viewModel = viewModel,
                        onSaveSuccess = {
                            navController.popBackStack()
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                // Layer 6: Riwayat Transaksi
                composable(Screen.Riwayat.route) {
                    RiwayatTransaksiScreen(
                        viewModel = viewModel,
                        onNavigateToDetail = { id ->
                            navController.navigate(Screen.DetailTransaksi.createRoute(id))
                        },
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Screen.Beranda.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        currentRoute = currentRoute
                    )
                }

                // Layer 7: Detail Transaksi (with Argument)
                composable(
                    route = Screen.DetailTransaksi.route,
                    arguments = listOf(navArgument("id") { type = NavType.StringType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getString("id") ?: "1"
                    DetailTransaksiScreen(
                        viewModel = viewModel,
                        transactionId = id,
                        onBack = { navController.popBackStack() },
                        onDeleted = { navController.popBackStack() }
                    )
                }

                // Layer 8: Budget
                composable(Screen.Budget.route) {
                    BudgetScreen(
                        viewModel = viewModel,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Screen.Beranda.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        currentRoute = currentRoute
                    )
                }

                // Layer 9: Mates & Split Bill
                composable(Screen.Mates.route) {
                    MatesScreen(
                        viewModel = viewModel,
                        onNavigateToSplitBill = {
                            navController.navigate(Screen.BuatSplitBill.route)
                        },
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Screen.Beranda.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        currentRoute = currentRoute
                    )
                }

                // Layer 12: Input Cepat
                composable(Screen.InputCepat.route) {
                    InputCepatScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Screen.Beranda.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        currentRoute = currentRoute
                    )
                }

                // Layer 13: Tagihan & Rutin
                composable(Screen.TagihanRutin.route) {
                    TagihanRutinScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Screen.Beranda.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        currentRoute = currentRoute
                    )
                }

                // Layer 14: Settle Up
                composable(Screen.SettleUp.route) {
                    SettleUpScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Screen.Beranda.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        currentRoute = currentRoute
                    )
                }

                // Layer 10: Buat Split Bill
                composable(Screen.BuatSplitBill.route) {
                    BuatSplitBillScreen(
                        viewModel = viewModel,
                        onSplitSuccess = {
                            navController.popBackStack()
                        },
                        onBack = {
                            navController.popBackStack()
                        },
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Screen.Beranda.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        currentRoute = currentRoute
                    )
                }

                // Layer 11: Profil / Pengaturan & Keamanan
                composable(Screen.Profil.route) {
                    ProfilScreen(
                        viewModel = viewModel,
                        onLogout = {
                            viewModel.logout()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onNavigateToAdd = {
                            navController.navigate(Screen.TambahTransaksi.route)
                        },
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Screen.Beranda.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        currentRoute = currentRoute
                    )
                }
            }

            // Indikator status sinkronisasi (tersinkron / menunggu / offline) untuk layar setelah login.
            val showSyncChip = viewModel.hasSavedSession &&
                currentRoute != Screen.Splash.route &&
                currentRoute != Screen.Login.route &&
                currentRoute != Screen.Register.route
            if (showSyncChip) {
                SyncStatusChip(
                    code = viewModel.syncStatusCode,
                    label = viewModel.syncStatusLabel,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }
}

@Composable
private fun SyncStatusChip(code: Int, label: String, modifier: Modifier = Modifier) {
    val dot = when (code) {
        0 -> Color(0xFF2E9E5B)
        1 -> Color(0xFFE0A100)
        else -> Color(0xFF8A8A8A)
    }
    Surface(
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 2.dp),
        shape = RoundedCornerShape(50),
        color = Color(0xE6FFFFFF),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(dot)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = label, fontSize = 10.sp, color = Color(0xFF333333))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FinMatesAppPreview() {
    UtsMobileAplikasionTheme {
        SplashOnboardingScreen(onStartClicked = {})
    }
}
