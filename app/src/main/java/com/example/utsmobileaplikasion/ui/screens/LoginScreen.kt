package com.example.utsmobileaplikasion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utsmobileaplikasion.ui.components.AppTextField
import com.example.utsmobileaplikasion.ui.components.OutlineButton
import com.example.utsmobileaplikasion.ui.components.PrimaryButton
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.util.BiometricHelper
import com.example.utsmobileaplikasion.util.findFragmentActivity
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel

@Composable
fun LoginScreen(
    viewModel: FinMatesViewModel = viewModel(),
    onLoginSuccess: () -> Unit = {},
    onNavigateToRegister: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var alertMessage by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()

    if (alertMessage != null) {
        AlertDialog(
            onDismissRequest = { alertMessage = null },
            title = {
                Text("Informasi", fontWeight = FontWeight.Bold, color = FinForest)
            },
            text = {
                Text(alertMessage ?: "", fontSize = 14.sp, color = FinForest)
            },
            confirmButton = {
                Button(
                    onClick = { alertMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("OK", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FinForest)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Top decorative area with rotated shadow cards & headline
            Spacer(modifier = Modifier.height(40.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(horizontal = 24.dp)
            ) {
                // Rotated card 1 (-6 deg)
                Card(
                    colors = CardDefaults.cardColors(containerColor = FinLime),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .width(180.dp)
                        .height(80.dp)
                        .align(Alignment.TopStart)
                        .rotate(-6f),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "Sisa uang", fontSize = 11.sp, color = FinForest, fontWeight = FontWeight.Medium)
                        Text(text = "Rp 3.183.000", fontSize = 14.sp, color = FinForest, fontWeight = FontWeight.Bold)
                    }
                }

                // Rotated card 2 (+5 deg)
                Card(
                    colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .width(160.dp)
                        .height(75.dp)
                        .align(Alignment.TopEnd)
                        .rotate(5f),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "Listrik kos", fontSize = 11.sp, color = FinTextMuted, fontWeight = FontWeight.Medium)
                        Text(text = "Rp 20.000/org", fontSize = 13.sp, color = FinForest, fontWeight = FontWeight.Bold)
                    }
                }

                // Headline "Selamat datang kembali."
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "Selamat datang",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Row {
                        Text(
                            text = "kembali.",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FinLime
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Bottom sheet in cream #F4F1EA with top radius 34
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                shape = FinShapeTokens.loginBottomSheet,
                color = FinCream,
                shadowElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFDE8E8),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                color = FinExpense,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Email input
                    AppTextField(
                        value = email,
                        onValueChange = { email = it; errorMessage = null },
                        label = "Email",
                        placeholder = "",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    // Password input
                    AppTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        label = "Password",
                        placeholder = "",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    // Lupa password?
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "Lupa password?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FinForest,
                            modifier = Modifier.clickable {
                                val isEmailValid = email.isNotBlank() && email.contains("@")
                                if (isEmailValid) {
                                    viewModel.sendPasswordReset(email.trim()) { message ->
                                        alertMessage = message
                                    }
                                } else {
                                    alertMessage = "Email belum valid! Masukkan email yang valid terlebih dahulu untuk mereset password."
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Masuk button
                    PrimaryButton(
                        text = if (isLoading) "Memproses..." else "Masuk",
                        onClick = {
                            if (isLoading) {
                                // sedang memproses, abaikan klik berikutnya
                            } else if (email.isBlank() || password.isBlank()) {
                                errorMessage = "Email dan password wajib diisi!"
                            } else if (!email.contains("@")) {
                                errorMessage = "Format email tidak valid!"
                            } else {
                                isLoading = true
                                viewModel.signIn(email.trim(), password) { error ->
                                    isLoading = false
                                    if (error == null) onLoginSuccess() else errorMessage = error
                                }
                            }
                        },
                        containerColor = FinForest,
                        contentColor = Color.White
                    )

                    // Masuk dengan sidik jari outline button
                    OutlineButton(
                        text = if (viewModel.hasSavedSession && viewModel.isBiometricEnabled) "Masuk dengan sidik jari" else "Masuk dengan sidik jari (Nonaktif)",
                        onClick = {
                            val activity = context.findFragmentActivity()
                            when {
                                !viewModel.hasSavedSession ->
                                    errorMessage = "Masuk dengan email dan password sekali dulu, setelah itu sidik jari bisa dipakai saat membuka aplikasi."
                                !viewModel.isBiometricEnabled ->
                                    errorMessage = "Kunci biometrik sedang dinonaktifkan. Aktifkan di Profil, atau masuk menggunakan email dan password."
                                activity == null ->
                                    errorMessage = "Sidik jari tidak bisa dibuka dari layar ini."
                                else -> BiometricHelper.authenticate(
                                    activity = activity,
                                    title = "Masuk ke FinMates",
                                    subtitle = "Tempelkan jari untuk membuka akun ${viewModel.currentUserEmail}",
                                    onSuccess = { onLoginSuccess() },
                                    onError = { message -> errorMessage = message }
                                )
                            }
                        },
                        contentColor = if (viewModel.isBiometricEnabled) FinForest else FinTextMuted
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Register prompt
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Belum punya akun? ",
                            fontSize = 14.sp,
                            color = FinTextMuted
                        )
                        Text(
                            text = "Daftar",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = FinForest,
                            modifier = Modifier.clickable { onNavigateToRegister() }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    UtsMobileAplikasionTheme {
        LoginScreen()
    }
}
