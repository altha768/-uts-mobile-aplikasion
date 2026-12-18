package com.example.utsmobileaplikasion.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utsmobileaplikasion.model.TransactionType
import com.example.utsmobileaplikasion.ui.components.FloatingNavBar
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel
import com.example.utsmobileaplikasion.viewmodel.SplitBillItemModel
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

@Composable
fun SettleUpScreen(
    viewModel: FinMatesViewModel = viewModel(),
    onBack: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    currentRoute: String = "settle_up"
) {
    val splitBills = viewModel.splitBills.value
    var settledIds by remember { mutableStateOf(setOf<String>()) }
    var splitBillToSettle by remember { mutableStateOf<SplitBillItemModel?>(null) }
    var selectedSplitBillDetail by remember { mutableStateOf<SplitBillItemModel?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMsg by remember { mutableStateOf("") }
    val localeID = Locale.forLanguageTag("id-ID")

    // Clean up settled split bills when leaving the screen
    DisposableEffect(Unit) {
        onDispose {
            if (settledIds.isNotEmpty()) {
                settledIds.forEach { id ->
                    viewModel.deleteSplitBill(id)
                }
            }
        }
    }

    // Confirmation Dialog for Split Bill Settle Up
    if (splitBillToSettle != null) {
        val sb = splitBillToSettle!!
        AlertDialog(
            onDismissRequest = { splitBillToSettle = null },
            title = { Text("Konfirmasi Settle Up", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin melunasi tagihan dengan ${sb.friendName} sebesar Rp ${String.format(localeID, "%,.0f", sb.totalAmount).replace(',', '.')}?",
                    fontSize = 14.sp,
                    color = FinForest
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        settledIds = settledIds + sb.id
                        viewModel.addTransaction("Lunas Split Bill: ${sb.title} (${sb.friendName})", sb.totalAmount, "Split Bill", sb.date, TransactionType.INCOME)
                        successMsg = "Pembayaran untuk tagihan ${sb.friendName} berhasil dilakukan!"
                        splitBillToSettle = null
                        showSuccessDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ya, Settle Up", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { splitBillToSettle = null }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Success Pop-up Dialog
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("Pembayaran Berhasil", fontWeight = FontWeight.Bold, color = FinForest) },
            text = { Text(successMsg, fontSize = 14.sp, color = FinForest) },
            confirmButton = {
                Button(
                    onClick = { showSuccessDialog = false },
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

    // Detail Dialog (View Only)
    if (selectedSplitBillDetail != null) {
        val sb = selectedSplitBillDetail!!
        AlertDialog(
            onDismissRequest = { selectedSplitBillDetail = null },
            title = { Text("Detail Tagihan Split Bill", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Teman: ${sb.friendName}", fontWeight = FontWeight.Bold, color = FinForest)
                    Text("Judul: ${sb.title}", color = FinForest)
                    Text("Keterangan: ${if (sb.description.isNotBlank()) sb.description else "-"}", color = FinTextMuted)
                    Text("Total Nominal: Rp ${String.format(localeID, "%,.0f", sb.totalAmount).replace(',', '.')}", color = FinExpense, fontWeight = FontWeight.Bold)
                    Text("Kategori Split: ${sb.splitCategory}", color = FinTextMuted)
                    Text("Waktu: ${sb.date}", color = FinTextMuted)
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedSplitBillDetail = null },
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
                onFabClick = { onNavigate(Screen.TambahTransaksi.route) }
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🤝 Settle Up",
                            color = FinForest,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onBack) {
                            Text("Kembali", color = FinForest, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = FinForest),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(text = "Total Saldo Settle Up", color = FinTextForestSecondary, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            val totalSplitSum = splitBills.sumOf { it.totalAmount }
                            Text(text = "Rp ${String.format(localeID, "%,.0f", totalSplitSum).replace(',', '.')}", color = FinTextForestPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Lunasi tagihan bersama teman dengan mudah dan aman.", color = FinTextForestSecondary, fontSize = 12.sp)
                        }
                    }
                }

                if (splitBills.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada tagihan split bill aktif.",
                                color = FinTextMuted,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    items(splitBills, key = { it.id }) { sb ->
                        val isSettled = settledIds.contains(sb.id)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSettled) FinLunasBg else FinCardWhite
                            ),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedSplitBillDetail = sb },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Tombol Settle Up di atas kotak tagihannya
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Rp ${String.format(localeID, "%,.0f", sb.totalAmount).replace(',', '.')}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSettled) FinLunasText else FinExpense
                                    )

                                    if (!isSettled) {
                                        Button(
                                            onClick = { splitBillToSettle = sb },
                                            colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text(text = "Settle Up", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = FinLunasText.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = "✅ Lunas",
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = FinLunasText
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = FinCream, thickness = 1.dp)

                                // Nama teman & keterangan (description)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSettled) FinLunasText.copy(alpha = 0.2f) else QuickMates,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(text = if (isSettled) "✅" else "👤", fontSize = 18.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = sb.friendName, // Cukup nama teman saja
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSettled) FinLunasText else FinForest
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (sb.description.isNotBlank()) sb.description else sb.title, // Keterangan yang ditulis saat membuat split bill
                                            fontSize = 13.sp,
                                            color = if (isSettled) FinLunasText else FinTextMuted
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Waktu: ${sb.date}",
                                            fontSize = 11.sp,
                                            color = FinTextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(120.dp))
                }
            }
        }
    }
}
