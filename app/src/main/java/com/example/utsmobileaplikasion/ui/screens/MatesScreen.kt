package com.example.utsmobileaplikasion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utsmobileaplikasion.ui.components.DebtCard
import com.example.utsmobileaplikasion.ui.components.FloatingNavBar
import com.example.utsmobileaplikasion.ui.components.PrimaryButton
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel
import java.util.Locale

@Composable
fun MatesScreen(
    viewModel: FinMatesViewModel,
    onNavigateToSplitBill: () -> Unit,
    onNavigate: (String) -> Unit,
    currentRoute: String
) {
    val mates = viewModel.mates.value
    val localeID = Locale.forLanguageTag("id-ID")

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
                    // Header with Mates title and avatar bubbles in top right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mates & Split Bill",
                            color = FinForest,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy((-8).dp)
                        ) {
                            listOf(
                                Triple("B", Color(0xFF1565C0), Color.White),
                                Triple("D", Color(0xFF8D6E63), Color.White),
                                Triple("R", Color(0xFF512DA8), Color.White)
                            ).forEach { (initial, bg, fg) ->
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(bg, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(initial, color = fg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    // Summary cards with action buttons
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
                                onActionClick = {
                                    viewModel.addTransaction("Bayar Tagihan Mates", 15000.0, "Makan", "Hari ini", com.example.utsmobileaplikasion.model.TransactionType.EXPENSE)
                                }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            DebtCard(
                                title = "Kamu menagih",
                                amount = "Rp 120.000",
                                textColor = FinIncome,
                                actionText = "Ingatkan",
                                onActionClick = {
                                    // Trigger notification simulation
                                }
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Aktivitas Mates",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = FinForest
                    )
                }

                items(mates, key = { it.id }) { mate ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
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
                                Surface(
                                    shape = CircleShape,
                                    color = QuickMates,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = when {
                                                mate.name.contains("Galon", true) -> "💧"
                                                mate.name.contains("Nasi", true) -> "🍛"
                                                else -> "⚡"
                                            },
                                            fontSize = 20.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = mate.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = FinForest
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = mate.date,
                                        fontSize = 12.sp,
                                        color = FinTextMuted
                                    )
                                }
                            }

                            val prefix = if (mate.isOwedByMe) "-" else "+"
                            val color = if (mate.isOwedByMe) FinExpense else FinIncome
                            val formattedAmount = "$prefix${String.format(localeID, "%,.0f", mate.amount).replace(',', '.')}"
                            Text(
                                text = formattedAmount,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = color
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    PrimaryButton(
                        text = "Bagi Tagihan (Split Bill)",
                        onClick = onNavigateToSplitBill,
                        containerColor = FinForest,
                        contentColor = Color.White
                    )

                    Spacer(modifier = Modifier.height(120.dp))
                }
            }
        }
    }
}
