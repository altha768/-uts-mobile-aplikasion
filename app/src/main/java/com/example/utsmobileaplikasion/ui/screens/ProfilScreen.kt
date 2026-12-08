package com.example.utsmobileaplikasion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utsmobileaplikasion.ui.components.FloatingNavBar
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel

@Composable
fun ProfilScreen(
    viewModel: FinMatesViewModel,
    onLogout: () -> Unit,
    onNavigateToAdd: () -> Unit,
    onNavigate: (String) -> Unit,
    currentRoute: String
) {
    var biometric by remember { mutableStateOf(viewModel.isBiometricEnabled) }
    var notification by remember { mutableStateOf(viewModel.isNotificationEnabled) }
    var darkMode by remember { mutableStateOf(viewModel.isDarkModeEnabled) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = "Konfirmasi Keluar",
                    fontWeight = FontWeight.Bold,
                    color = FinForest
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin keluar dari akun ini?",
                    color = FinTextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinExpense),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Keluar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = FinForest, fontWeight = FontWeight.SemiBold)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    Scaffold(
        bottomBar = {
            FloatingNavBar(
                currentRoute = currentRoute,
                onNavigate = onNavigate,
                onFabClick = onNavigateToAdd
            )
        },
        containerColor = FinCream
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Profile Header Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = FinForest),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar Circle
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .background(FinLime, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = viewModel.currentUserName.take(1).uppercase().ifEmpty { "U" },
                                color = FinForest,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = viewModel.currentUserName.ifEmpty { "Pengguna" },
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = viewModel.currentUserEmail.ifEmpty { "email@domain.com" },
                                color = FinTextForestSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.15f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Akun Aktif",
                                    color = FinLime,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Section Title
                Text(
                    text = "Pengaturan & Keamanan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = FinForest,
                    modifier = Modifier.padding(top = 8.dp)
                )

                // Settings Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Biometric Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔒", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Kunci Biometrik", fontSize = 15.sp, color = FinForest, fontWeight = FontWeight.Medium)
                            }
                            Switch(
                                checked = biometric,
                                onCheckedChange = {
                                    biometric = it
                                    viewModel.updateSettings(it, notification, viewModel.budgetAlertThreshold)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = FinForest
                                )
                            )
                        }

                        HorizontalDivider(color = FinCream)

                        // Notification Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔔", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Notifikasi Tagihan", fontSize = 15.sp, color = FinForest, fontWeight = FontWeight.Medium)
                            }
                            Switch(
                                checked = notification,
                                onCheckedChange = {
                                    notification = it
                                    viewModel.updateSettings(biometric, it, viewModel.budgetAlertThreshold)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = FinForest
                                )
                            )
                        }

                        HorizontalDivider(color = FinCream)

                        // Mode Gelap Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🌙", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Mode Gelap", fontSize = 15.sp, color = FinForest, fontWeight = FontWeight.Medium)
                            }
                            Switch(
                                checked = darkMode,
                                onCheckedChange = {
                                    darkMode = it
                                    viewModel.toggleDarkMode(it)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = FinForest
                                )
                            )
                        }

                        HorizontalDivider(color = FinCream)

                        // Budget Alert Threshold
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("⚠️", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Peringatan Budget", fontSize = 15.sp, color = FinForest, fontWeight = FontWeight.Medium)
                            }
                            Text(
                                text = "${viewModel.budgetAlertThreshold}%",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = FinForest
                            )
                        }
                    }
                }

                // Native Feature Info Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = QuickCatat),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📱", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Fitur Biometrik + Push Notification Aktif",
                            color = FinForest,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Log Out Button Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Button(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FinExpense),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text("🚪", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Keluar dari Akun",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(120.dp)) // Padding for FloatingNavBar
            }
        }
    }
}
