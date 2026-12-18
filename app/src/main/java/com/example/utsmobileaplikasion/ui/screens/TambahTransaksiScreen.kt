package com.example.utsmobileaplikasion.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahTransaksiScreen(
    viewModel: FinMatesViewModel = viewModel(),
    onSaveSuccess: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    var isExpense by remember { mutableStateOf(true) }
    var nominalStr by remember { mutableStateOf("25000") }
    var selectedCategory by remember { mutableStateOf("Makan") }
    var dateInput by remember { mutableStateOf("Hari ini") }
    var noteInput by remember { mutableStateOf("Makan siang kantin") }
    var selectedMateName by remember { mutableStateOf<String?>(null) }
    var expandedMateDropdown by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    // DatePicker State
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    val localeID = Locale.forLanguageTag("id-ID")
    val scrollState = rememberScrollState()

    // Categories based on Type
    val expenseCategories = listOf(
        Triple("Makan", "🍜", MakanTile),
        Triple("Transport", "🚗", TransportTile),
        Triple("Hiburan", "🎬", HiburanTile),
        Triple("Kos", "🏠", KosTile),
        Triple("Belanja", "🛍️", Color(0xFFF3E5F5)),
        Triple("Pendidikan", "📚", Color(0xFFE8EAF6)),
        Triple("Tagihan", "🧾", QuickBudget),
        Triple("Lainnya", "💡", Color(0xFFECEFF1))
    )

    val incomeCategories = listOf(
        Triple("Pemasukan", "💰", QuickCatat),
        Triple("Gaji", "💵", Color(0xFFE8F5E9)),
        Triple("Kiriman", "🎁", Color(0xFFFFF3E0)),
        Triple("Settle Up", "🤝", QuickMates),
        Triple("Investasi", "📈", Color(0xFFE0F2F1)),
        Triple("Lainnya", "💡", Color(0xFFECEFF1))
    )

    val currentCategories = if (isExpense) expenseCategories else incomeCategories

    // Budget Information & Warning for Expense
    val budgets = viewModel.budgets.value
    val matchedBudget = remember(budgets, selectedCategory, isExpense) {
        if (isExpense) budgets.find { it.categoryName.equals(selectedCategory, ignoreCase = true) } else null
    }

    val currentNominal = nominalStr.toDoubleOrNull() ?: 0.0
    val remainingBudget = remember(matchedBudget) {
        if (matchedBudget != null) (matchedBudget.limit - matchedBudget.spent).coerceAtLeast(0.0) else null
    }
    val isExceedingBudget = remember(matchedBudget, currentNominal, remainingBudget) {
        matchedBudget != null && remainingBudget != null && currentNominal > remainingBudget
    }

    // DatePicker Dialog
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val formatter = SimpleDateFormat("dd MMM yyyy", localeID)
                        dateInput = formatter.format(Date(millis))
                    }
                    showDatePicker = false
                }) {
                    Text("Pilih", color = FinForest, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = FinForest)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Success Dialog
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onSaveSuccess()
            },
            title = { Text("Transaksi Berhasil", fontWeight = FontWeight.Bold, color = FinForest) },
            text = { Text("Transaksi berhasil ditambahkan ke riwayat!", fontSize = 14.sp, color = FinForest) },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onSaveSuccess()
                    },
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

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = FinCream
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header with Close Button
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = FinCardWhite,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Text(text = "✕", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = FinForest)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tambah Transaksi Baru",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = FinForest
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = FinExpense.copy(alpha = 0.15f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            color = FinExpense,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                // Type Toggle (Pengeluaran vs Pemasukan)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = FinCardWhite,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = {
                                isExpense = true
                                selectedCategory = "Makan"
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isExpense) FinExpense else Color.Transparent
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "💸 Pengeluaran",
                                color = if (isExpense) Color.White else FinTextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = {
                                isExpense = false
                                selectedCategory = "Pemasukan"
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isExpense) FinIncome else Color.Transparent
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "💰 Pemasukan",
                                color = if (!isExpense) Color.White else FinTextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Nominal Input Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = "Nominal Transaksi", fontSize = 13.sp, color = FinTextMuted, fontWeight = FontWeight.Medium)
                        
                        OutlinedTextField(
                            value = nominalStr,
                            onValueChange = { nominalStr = it; errorMessage = null },
                            placeholder = { Text("0") },
                            prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = FinForest) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = FinForest,
                                unfocusedBorderColor = FinBorderInput
                            )
                        )

                        // Quick Nominal Chips
                        Text(text = "Nominal Cepat:", fontSize = 12.sp, color = FinTextMuted, fontWeight = FontWeight.Medium)
                        val quickChips = if (isExpense) {
                            listOf("10rb" to "10000", "25rb" to "25000", "50rb" to "50000", "100rb" to "100000", "250rb" to "250000", "500rb" to "500000")
                        } else {
                            listOf("100rb" to "100000", "500rb" to "500000", "1Jt" to "1000000", "2Jt" to "2000000", "5Jt" to "5000000")
                        }

                        quickChips.chunked(3).forEach { rowChips ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowChips.forEach { (chipLabel, chipValue) ->
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { nominalStr = chipValue },
                                        shape = RoundedCornerShape(10.dp),
                                        color = FinCream
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = chipLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FinForest)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Budget Impact & Warning Indicator (For Expenses)
                if (isExpense && matchedBudget != null) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isExceedingBudget) FinWarningBg else FinLunasBg
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "📊 Info Budget (${matchedBudget.categoryName}):",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isExceedingBudget) FinWarningText else FinLunasText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Sisa budget saat ini: Rp ${String.format(localeID, "%,.0f", remainingBudget ?: 0.0).replace(',', '.')} dari limit Rp ${String.format(localeID, "%,.0f", matchedBudget.limit).replace(',', '.')}",
                                fontSize = 12.sp,
                                color = if (isExceedingBudget) FinWarningText else FinLunasText
                            )
                            if (isExceedingBudget) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "⚠️ Perhatian: Nominal transaksi Rp ${String.format(localeID, "%,.0f", currentNominal).replace(',', '.')} melebihi sisa budget kategori ini!",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FinExpense
                                )
                            }
                        }
                    }
                }

                // Category Grid Selection
                Card(
                    colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = "Pilih Kategori", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FinForest)

                        currentCategories.chunked(4).forEach { rowCats ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowCats.forEach { (catName, icon, tileColor) ->
                                    val isSelected = selectedCategory == catName
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedCategory = catName },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) FinForest else tileColor
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(text = icon, fontSize = 22.sp)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = catName,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else FinForest
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Date & Friend Tagging
                Card(
                    colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date selector
                        OutlinedTextField(
                            value = dateInput,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tanggal Transaksi") },
                            trailingIcon = {
                                IconButton(onClick = { showDatePicker = true }) {
                                    Text("📅", fontSize = 18.sp)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDatePicker = true },
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Quick Date Choice Chips
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Hari ini", "Kemarin").forEach { quickDate ->
                                Surface(
                                    modifier = Modifier.clickable { dateInput = quickDate },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (dateInput == quickDate) FinForest else FinCream
                                ) {
                                    Text(
                                        text = quickDate,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (dateInput == quickDate) Color.White else FinForest
                                    )
                                }
                            }
                        }

                        // Friend / Mate Tagging Dropdown (Optional)
                        val matesList = viewModel.mates.value
                        if (matesList.isNotEmpty()) {
                            ExposedDropdownMenuBox(
                                expanded = expandedMateDropdown,
                                onExpandedChange = { expandedMateDropdown = !expandedMateDropdown }
                            ) {
                                OutlinedTextField(
                                    value = selectedMateName ?: "Tanpa Teman (Pribadi)",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Patungan / Teman (Opsional)") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMateDropdown) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedMateDropdown,
                                    onDismissRequest = { expandedMateDropdown = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Tanpa Teman (Pribadi)") },
                                        onClick = {
                                            selectedMateName = null
                                            expandedMateDropdown = false
                                        }
                                    )
                                    matesList.forEach { m ->
                                        DropdownMenuItem(
                                            text = { Text("👥 ${m.name.substringBefore(" - ").trim()}") },
                                            onClick = {
                                                selectedMateName = m.name.substringBefore(" - ").trim()
                                                expandedMateDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Catatan / Deskripsi Field
                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            label = { Text("Catatan / Keterangan (Opsional)") },
                            placeholder = { Text("mis. Makan siang kantin bersama Budi") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                // Save Button
                Button(
                    onClick = {
                        val amountVal = nominalStr.toDoubleOrNull()
                        if (nominalStr.isBlank() || amountVal == null || amountVal <= 0) {
                            errorMessage = "Nominal harus berupa angka valid lebih dari 0!"
                        } else {
                            var titleText = if (noteInput.isNotBlank()) noteInput else selectedCategory
                            if (selectedMateName != null) {
                                titleText += " (Bersama $selectedMateName)"
                            }

                            viewModel.addTransaction(
                                title = titleText,
                                amount = amountVal,
                                category = selectedCategory,
                                date = dateInput,
                                type = if (isExpense) TransactionType.EXPENSE else TransactionType.INCOME
                            )
                            showSuccessDialog = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isExpense) FinExpense else FinIncome
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = if (isExpense) "Simpan Pengeluaran" else "Simpan Pemasukan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TambahTransaksiScreenPreview() {
    UtsMobileAplikasionTheme {
        TambahTransaksiScreen()
    }
}
