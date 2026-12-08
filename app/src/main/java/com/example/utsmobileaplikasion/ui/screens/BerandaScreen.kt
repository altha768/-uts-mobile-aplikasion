package com.example.utsmobileaplikasion.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utsmobileaplikasion.model.TransactionType
import com.example.utsmobileaplikasion.ui.components.BalanceCard
import com.example.utsmobileaplikasion.ui.components.DebtCard
import com.example.utsmobileaplikasion.ui.components.FloatingNavBar
import com.example.utsmobileaplikasion.ui.components.QuickActionTile
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel
import java.util.Locale

@Composable
fun BerandaScreen(
    viewModel: FinMatesViewModel,
    onNavigateToAdd: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onNavigate: (String) -> Unit,
    currentRoute: String
) {
    val transactions = viewModel.transactions.value
    val budgets = viewModel.budgets.value
    val mates = viewModel.mates.value

    val totalIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val balance = 3183000.0 + totalIncome - totalExpense
    val localeID = Locale.forLanguageTag("id-ID")

    var showNotificationDialog by remember { mutableStateOf(false) }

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
                    // Balance Card
                    BalanceCard(
                        balance = balance,
                        subtitle = "Aman Rp 159.150/hari · 20 hari lagi",
                        localeID = localeID
                    )
                }

                item {
                    // Quick menu grid (Catat, Split Bill, Budget, Mates)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickActionTile(
                            icon = "➕",
                            label = "Catat",
                            backgroundColor = QuickCatat,
                            onClick = onNavigateToAdd
                        )
                        QuickActionTile(
                            icon = "⚡",
                            label = "Split Bill",
                            backgroundColor = QuickSplit,
                            onClick = { onNavigate(Screen.BuatSplitBill.route) }
                        )
                        QuickActionTile(
                            icon = "📊",
                            label = "Budget",
                            backgroundColor = QuickBudget,
                            onClick = { onNavigate(Screen.Budget.route) }
                        )
                        QuickActionTile(
                            icon = "👥",
                            label = "Mates",
                            backgroundColor = QuickMates,
                            onClick = { onNavigate(Screen.Mates.route) }
                        )
                    }
                }

                item {
                    // Two debt cards ("Kamu ditagih" & "Kamu menagih")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            DebtCard(
                                title = "Kamu ditagih",
                                amount = "Rp 15.000",
                                textColor = FinExpense,
                                actionText = "Bayar",
                                onActionClick = { onNavigate(Screen.Mates.route) }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            DebtCard(
                                title = "Kamu menagih",
                                amount = "Rp 120.000",
                                textColor = FinIncome,
                                actionText = "Ingatkan",
                                onActionClick = { onNavigate(Screen.Mates.route) }
                            )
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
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
                                        text = tx.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = FinForest
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${tx.category} • ${tx.date}",
                                        fontSize = 12.sp,
                                        color = FinTextMuted
                                    )
                                }
                            }
                            val prefix = if (tx.type == TransactionType.INCOME) "+" else "-"
                            val color = if (tx.type == TransactionType.INCOME) FinIncome else FinExpense
                            val formattedAmount = "$prefix${String.format(localeID, "%,.0f", tx.amount).replace(',', '.')}"
                            Text(
                                text = formattedAmount,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = color
                            )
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
