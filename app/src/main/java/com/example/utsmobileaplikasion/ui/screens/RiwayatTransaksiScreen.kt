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
import com.example.utsmobileaplikasion.model.TransactionItem
import com.example.utsmobileaplikasion.model.TransactionType
import com.example.utsmobileaplikasion.ui.components.FloatingNavBar
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel
import java.util.Locale

@Composable
fun RiwayatTransaksiScreen(
    viewModel: FinMatesViewModel,
    onNavigateToDetail: (String) -> Unit,
    onNavigate: (String) -> Unit,
    currentRoute: String
) {
    val transactions = viewModel.transactions.value
    val localeID = Locale.forLanguageTag("id-ID")

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Semua") }
    var selectedSort by remember { mutableStateOf("Terbaru") }
    var selectedPeriod by remember { mutableStateOf("Semua") }
    var showSortFilterDialog by remember { mutableStateOf(false) }

    val filteredList = remember(transactions, searchQuery, selectedFilter, selectedSort, selectedPeriod) {
        var list = transactions.filter { tx ->
            val matchesQuery = tx.title.contains(searchQuery, ignoreCase = true) ||
                tx.category.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                "Pengeluaran" -> tx.type == TransactionType.EXPENSE
                "Pemasukan" -> tx.type == TransactionType.INCOME
                else -> true
            }
            val matchesPeriod = when (selectedPeriod) {
                "Hari ini" -> tx.date.equals("Hari ini", ignoreCase = true)
                "Kemarin" -> tx.date.equals("Kemarin", ignoreCase = true)
                else -> true
            }
            matchesQuery && matchesFilter && matchesPeriod
        }

        list = when (selectedSort) {
            "Terlama" -> list.reversed()
            "Jumlah Terbesar" -> list.sortedByDescending { it.amount }
            "Jumlah Terkecil" -> list.sortedBy { it.amount }
            else -> list // "Terbaru"
        }

        list
    }

    val totalIncome = remember(transactions) { transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount } }
    val totalExpense = remember(transactions) { transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount } }

    // Dialog: Urutan & Periode Waktu (Tampil saat ikon Jam 🕒 diklik)
    if (showSortFilterDialog) {
        AlertDialog(
            onDismissRequest = { showSortFilterDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🕒", fontSize = 20.sp)
                    Text("Urutan & Periode Waktu", fontWeight = FontWeight.Bold, color = FinForest, fontSize = 18.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Section 1: Urutan Transaksi
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Urutan Transaksi", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FinForest)
                        val sortOptions = listOf("Terbaru", "Terlama", "Jumlah Terbesar", "Jumlah Terkecil")
                        sortOptions.chunked(2).forEach { rowOptions ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowOptions.forEach { option ->
                                    val isSelected = selectedSort == option
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedSort = option },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) FinForest else FinCream
                                    ) {
                                        Text(
                                            text = option,
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) Color.White else FinForest
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = FinCream)

                    // Section 2: Periode Waktu
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Filter Waktu", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FinForest)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Semua", "Hari ini", "Kemarin").forEach { period ->
                                val isSelected = selectedPeriod == period
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedPeriod = period },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) FinLime else FinCream
                                ) {
                                    Text(
                                        text = period,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = FinForest
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSortFilterDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Terapkan", color = Color.White, fontWeight = FontWeight.Bold)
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Riwayat Transaksi",
                            color = FinForest,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Clock Icon Surface with active sort highlight
                        val isCustomActive = selectedSort != "Terbaru" || selectedPeriod != "Semua"
                        Surface(
                            shape = CircleShape,
                            color = if (isCustomActive) FinLime else FinCardWhite,
                            modifier = Modifier
                                .size(40.dp)
                                .clickable { showSortFilterDialog = true },
                            shadowElevation = 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🕒", fontSize = 16.sp)
                            }
                        }
                    }
                }

                item {
                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari transaksi atau catatan", fontSize = 14.sp, color = FinTextMuted) },
                        leadingIcon = { Text("🔍", fontSize = 16.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = FinCardWhite,
                            unfocusedContainerColor = FinCardWhite,
                            disabledContainerColor = FinCardWhite,
                            focusedBorderColor = FinForest,
                            unfocusedBorderColor = FinBorderInput
                        )
                    )
                }

                item {
                    // Filter Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Semua", "Pengeluaran", "Pemasukan").forEach { filter ->
                            val isSelected = selectedFilter == filter
                            Surface(
                                modifier = Modifier.clickable { selectedFilter = filter },
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) FinForest else FinCardWhite,
                                shadowElevation = if (isSelected) 2.dp else 0.dp
                            ) {
                                Text(
                                    text = filter,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else FinTextMuted
                                )
                            }
                        }
                    }
                }

                item {
                    // Summary Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.weight(1f),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = "Total Masuk", fontSize = 12.sp, color = FinTextMuted, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Rp ${String.format(localeID, "%,.0f", totalIncome).replace(',', '.')}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FinIncome
                                )
                            }
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.weight(1f),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = "Total Keluar", fontSize = 12.sp, color = FinTextMuted, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Rp ${String.format(localeID, "%,.0f", totalExpense).replace(',', '.')}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FinExpense
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daftar Transaksi",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = FinForest
                        )
                        if (selectedSort != "Terbaru" || selectedPeriod != "Semua") {
                            Text(
                                text = "$selectedSort • $selectedPeriod",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = FinForest
                            )
                        }
                    }
                }

                items(filteredList, key = { it.id }) { tx ->
                    RiwayatTransactionCard(tx = tx, localeID = localeID, onClick = { onNavigateToDetail(tx.id) })
                }

                item {
                    Spacer(modifier = Modifier.height(120.dp))
                }
            }
        }
    }
}

@Composable
fun RiwayatTransactionCard(tx: TransactionItem, localeID: Locale, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = FinCardWhite),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
