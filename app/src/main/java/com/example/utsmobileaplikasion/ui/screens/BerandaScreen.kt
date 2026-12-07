package com.example.utsmobileaplikasion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
    val totalIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val balance = 3183000.0 + totalIncome - totalExpense
    val localeID = Locale.forLanguageTag("id-ID")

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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(FinForest, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = viewModel.currentUserName.take(1).uppercase(),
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

                        Surface(
                            shape = CircleShape,
                            color = FinCardWhite,
                            modifier = Modifier.size(44.dp),
                            shadowElevation = 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🔔", fontSize = 16.sp)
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
