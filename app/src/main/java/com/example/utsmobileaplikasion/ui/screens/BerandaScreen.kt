package com.example.utsmobileaplikasion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utsmobileaplikasion.model.TransactionType
import com.example.utsmobileaplikasion.ui.components.BalanceCard
import com.example.utsmobileaplikasion.ui.components.FloatingNavBar
import com.example.utsmobileaplikasion.ui.components.QuickActionTile
import com.example.utsmobileaplikasion.ui.theme.FinCardWhite
import com.example.utsmobileaplikasion.ui.theme.FinCream
import com.example.utsmobileaplikasion.ui.theme.FinExpense
import com.example.utsmobileaplikasion.ui.theme.FinForest
import com.example.utsmobileaplikasion.ui.theme.FinIncome
import com.example.utsmobileaplikasion.ui.theme.FinTextMuted
import com.example.utsmobileaplikasion.ui.theme.FinWarningBg
import com.example.utsmobileaplikasion.ui.theme.FinWarningText
import com.example.utsmobileaplikasion.ui.theme.HiburanTile
import com.example.utsmobileaplikasion.ui.theme.KosTile
import com.example.utsmobileaplikasion.ui.theme.MakanTile
import com.example.utsmobileaplikasion.ui.theme.QuickBudget
import com.example.utsmobileaplikasion.ui.theme.QuickCatat
import com.example.utsmobileaplikasion.ui.theme.QuickMates
import com.example.utsmobileaplikasion.ui.theme.QuickSplit
import com.example.utsmobileaplikasion.ui.theme.TransportTile
import com.example.utsmobileaplikasion.ui.theme.UtsMobileAplikasionTheme
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    viewModel: FinMatesViewModel = viewModel(),
    onNavigateToAdd: () -> Unit = {},
    onNavigateToDetail: (String) -> Unit = {},
    onNavigate: (String) -> Unit = {},
    currentRoute: String = "beranda"
) {
    val transactions = viewModel.transactions.value
    val budgets = viewModel.budgets.value
    val mates = viewModel.mates.value

    val totalIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val balance = 3183000.0 + totalIncome - totalExpense
    val localeID = Locale.forLanguageTag("id-ID")

    var showNotificationDialog by remember { mutableStateOf(false) }

    // Top Up State & Dialogs
    var showTopUpDialog by remember { mutableStateOf(false) }
    var topUpNominalStr by remember { mutableStateOf("100000") }
    var selectedPaymentMethod by remember { mutableStateOf("Virtual Account BCA") }
    var expandedPaymentDropdown by remember { mutableStateOf(false) }
    var showTopUpConfirmDialog by remember { mutableStateOf(false) }
    var showTopUpSuccessDialog by remember { mutableStateOf(false) }
    var topUpSuccessMsg by remember { mutableStateOf("") }
    var topUpErrorMsg by remember { mutableStateOf<String?>(null) }

    val paymentMethods = listOf("Virtual Account BCA", "GoPay / QRIS", "Mandiri Virtual Account", "Transfer Bank (BRI)", "OVO / Dana")

    // Top Up Input Dialog
    if (showTopUpDialog) {
        AlertDialog(
            onDismissRequest = { showTopUpDialog = false; topUpErrorMsg = null },
            title = { Text("💳 Top Up Saldo", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (topUpErrorMsg != null) {
                        Text(topUpErrorMsg ?: "", color = FinExpense, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }

                    OutlinedTextField(
                        value = topUpNominalStr,
                        onValueChange = { topUpNominalStr = it; topUpErrorMsg = null },
                        label = { Text("Nominal Top Up (Rp)") },
                        prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = FinForest) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Quick Nominal Chips
                    Text("Pilih Nominal Cepat:", fontSize = 12.sp, color = FinTextMuted, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("50rb" to "50000", "100rb" to "100000", "200rb" to "200000", "500rb" to "500000").forEach { (label, valStr) ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { topUpNominalStr = valStr },
                                shape = RoundedCornerShape(8.dp),
                                color = FinCream
                            ) {
                                Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FinForest)
                                }
                            }
                        }
                    }

                    // Payment Method Selection
                    @OptIn(ExperimentalMaterial3Api::class)
                    ExposedDropdownMenuBox(
                        expanded = expandedPaymentDropdown,
                        onExpandedChange = { expandedPaymentDropdown = !expandedPaymentDropdown }
                    ) {
                        OutlinedTextField(
                            value = selectedPaymentMethod,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Metode Pembayaran") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPaymentDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedPaymentDropdown,
                            onDismissRequest = { expandedPaymentDropdown = false }
                        ) {
                            paymentMethods.forEach { pm ->
                                DropdownMenuItem(
                                    text = { Text(pm) },
                                    onClick = {
                                        selectedPaymentMethod = pm
                                        expandedPaymentDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = topUpNominalStr.toDoubleOrNull()
                        if (topUpNominalStr.isBlank() || amt == null || amt <= 0) {
                            topUpErrorMsg = "Nominal harus berupa angka valid lebih dari 0!"
                        } else {
                            showTopUpConfirmDialog = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Lanjut Top Up", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTopUpDialog = false; topUpErrorMsg = null }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Top Up Confirmation Dialog
    if (showTopUpConfirmDialog) {
        val amt = topUpNominalStr.toDoubleOrNull() ?: 0.0
        val amtFormatted = String.format(localeID, "%,.0f", amt).replace(',', '.')
        AlertDialog(
            onDismissRequest = { showTopUpConfirmDialog = false },
            title = { Text("Konfirmasi Top Up Saldo", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin melakukan Top Up saldo sebesar Rp $amtFormatted via $selectedPaymentMethod?",
                    fontSize = 14.sp,
                    color = FinForest
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addTransaction("Top Up Saldo ($selectedPaymentMethod)", amt, "Pemasukan", "Hari ini", TransactionType.INCOME)
                        topUpSuccessMsg = "Top Up Saldo sebesar Rp $amtFormatted via $selectedPaymentMethod berhasil ditambahkan ke saldo Anda!"
                        showTopUpDialog = false
                        showTopUpConfirmDialog = false
                        showTopUpSuccessDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ya, Top Up Sekarang", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTopUpConfirmDialog = false }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Top Up Success Pop-up Dialog
    if (showTopUpSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showTopUpSuccessDialog = false },
            title = { Text("Top Up Berhasil 🎉", fontWeight = FontWeight.Bold, color = FinForest) },
            text = { Text(topUpSuccessMsg, fontSize = 14.sp, color = FinForest) },
            confirmButton = {
                Button(
                    onClick = { showTopUpSuccessDialog = false },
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

    // Notification Dialog
    if (showNotificationDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🔔", fontSize = 20.sp)
                    Text("Pemberitahuan & Notifikasi", fontWeight = FontWeight.Bold, color = FinForest, fontSize = 18.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Item 1: Budget Warnings
                    val warningBudgets = budgets.filter { it.warningMessage != null }
                    if (warningBudgets.isNotEmpty()) {
                        warningBudgets.forEach { b ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = FinWarningBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("⚠️", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = b.warningMessage ?: "",
                                        fontSize = 13.sp,
                                        color = FinWarningText,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Item 2: Mates Tagihan
                    mates.forEach { m ->
                        val (icon, color, text) = if (m.isOwedByMe) {
                            Triple("🔴", FinExpense, "Kamu perlu membayar ${m.name}: Rp ${String.format(localeID, "%,.0f", m.amount).replace(',', '.')}")
                        } else {
                            Triple("🟢", FinIncome, "Kamu menagih ${m.name}: Rp ${String.format(localeID, "%,.0f", m.amount).replace(',', '.')}")
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = FinCream,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(icon, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = text, fontSize = 12.sp, color = color, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // Item 3: System Status
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = QuickCatat,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("📱", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Integrasi Push Notification & Biometrik Aktif",
                                fontSize = 12.sp,
                                color = FinForest,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showNotificationDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    // Header avatar "A", date, greeting "Halo, Altha", notification bell
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onNavigate(Screen.Profil.route) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(FinForest, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = viewModel.currentUserName.take(1).uppercase().ifEmpty { "U" },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Selasa, 3 Nov",
                                    fontSize = 12.sp,
                                    color = FinTextMuted,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Halo, ${viewModel.currentUserName}",
                                    color = FinForest,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Notification Bell Button with Red Dot Badge
                        Surface(
                            shape = CircleShape,
                            color = FinCardWhite,
                            modifier = Modifier
                                .size(44.dp)
                                .clickable { showNotificationDialog = true },
                            shadowElevation = 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🔔", fontSize = 16.sp)
                                // Red Badge Dot if there are notifications
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(FinExpense, CircleShape)
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-6).dp, y = 6.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    // Balance Card with Top Up Option
                    BalanceCard(
                        balance = balance,
                        subtitle = "Aman Rp 159.150/hari · 20 hari lagi",
                        localeID = localeID,
                        onTopUpClick = { showTopUpDialog = true }
                    )
                }

                item {
                    // Quick menu grid (Input Cepat, Split Bill, Tagihan & Rutin, Settle Up)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickActionTile(
                            icon = "⚡",
                            label = "Input Cepat",
                            backgroundColor = QuickCatat,
                            onClick = { onNavigate(Screen.InputCepat.route) }
                        )
                        QuickActionTile(
                            icon = "🧾",
                            label = "Split Bill",
                            backgroundColor = QuickSplit,
                            onClick = { onNavigate(Screen.BuatSplitBill.route) }
                        )
                        QuickActionTile(
                            icon = "🔄",
                            label = "Tagihan",
                            backgroundColor = QuickBudget,
                            onClick = { onNavigate(Screen.TagihanRutin.route) }
                        )
                        QuickActionTile(
                            icon = "🤝",
                            label = "Settle Up",
                            backgroundColor = QuickMates,
                            onClick = { onNavigate(Screen.SettleUp.route) }
                        )
                    }
                }

                item {
                    // Two debt cards ("Kamu ditagih" & "Kamu menagih")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val ditagihMate = mates.firstOrNull { it.isOwedByMe }
                        val menagihMate = mates.firstOrNull { !it.isOwedByMe }

                        // Left: Kamu ditagih (Tombol Bayar di luar & di atas kotak)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (ditagihMate != null) viewModel.targetMateId = ditagihMate.id
                                    onNavigate(Screen.Mates.route)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = FinExpense),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = "Bayar", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = "Kamu ditagih", fontSize = 12.sp, color = FinTextMuted, fontWeight = FontWeight.Medium)
                                    val amtStr = if (ditagihMate != null) "Rp ${String.format(localeID, "%,.0f", ditagihMate.amount).replace(',', '.')}" else "Rp 0"
                                    Text(text = amtStr, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FinExpense)
                                }
                            }
                        }

                        // Right: Kamu menagih (Tombol Minta di luar & di atas kotak)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (menagihMate != null) viewModel.targetMateId = menagihMate.id
                                    onNavigate(Screen.Mates.route)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = FinIncome),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = "Minta", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = "Kamu menagih", fontSize = 12.sp, color = FinTextMuted, fontWeight = FontWeight.Medium)
                                    val amtStr = if (menagihMate != null) "Rp ${String.format(localeID, "%,.0f", menagihMate.amount).replace(',', '.')}" else "Rp 0"
                                    Text(text = amtStr, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FinIncome)
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Terbaru",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = FinForest
                        )
                        Text(
                            text = "Lihat semua",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FinIncome,
                            modifier = Modifier.clickable { onNavigate(Screen.Riwayat.route) }
                        )
                    }
                }

                items(transactions.take(4)) { tx ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToDetail(tx.id) },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val (tileColor, iconEmoji) = when (tx.category.lowercase()) {
                                "makan" -> MakanTile to "🍜"
                                "transport" -> TransportTile to "🚗"
                                "hiburan" -> HiburanTile to "🎬"
                                "kos" -> KosTile to "🏠"
                                else -> QuickBudget to "💡"
                            }
                            Surface(
                                shape = CircleShape,
                                color = tileColor,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = iconEmoji, fontSize = 20.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "${tx.date} • 10:30 AM",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = FinIncome
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = tx.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FinForest
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Kategori: ${tx.category}",
                                    fontSize = 12.sp,
                                    color = FinTextMuted
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(120.dp)) // Bottom padding for FloatingNavBar
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BerandaScreenPreview() {
    UtsMobileAplikasionTheme {
        BerandaScreen()
    }
}
