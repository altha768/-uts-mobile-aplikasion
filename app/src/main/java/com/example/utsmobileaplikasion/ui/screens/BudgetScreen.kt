package com.example.utsmobileaplikasion.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utsmobileaplikasion.model.BudgetItem
import com.example.utsmobileaplikasion.ui.components.DonutProgress
import com.example.utsmobileaplikasion.ui.components.FloatingNavBar
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun BudgetScreen(
    viewModel: FinMatesViewModel = viewModel(),
    onNavigate: (String) -> Unit = {},
    currentRoute: String = "budget"
) {
    val budgets = viewModel.budgets.value
    val localeID = Locale.forLanguageTag("id-ID")

    val totalSpent = remember(budgets) { budgets.sumOf { it.spent } }
    val totalLimit = remember(budgets) { budgets.sumOf { it.limit } }
    
    // Entrance Animation for Progress Circle (re-triggers on every screen enter)
    var progressTarget by remember { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "donutAnimation"
    )
    LaunchedEffect(currentRoute, totalSpent, totalLimit) {
        progressTarget = 0f
        delay(50)
        progressTarget = if (totalLimit > 0) (totalSpent / totalLimit).toFloat().coerceIn(0f, 1f) else 0f
    }
    val animatedPercentage = (animatedProgress * 100).toInt()

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var newCategoryLimit by remember { mutableStateOf("") }
    var addError by remember { mutableStateOf<String?>(null) }

    var selectedBudgetForEdit by remember { mutableStateOf<BudgetItem?>(null) }
    var editCategoryLimit by remember { mutableStateOf("") }

    // Dialog: Ubah Total Limit Budget
    var showEditTotalLimitDialog by remember { mutableStateOf(false) }
    var newTotalLimitInput by remember { mutableStateOf(totalLimit.toLong().toString()) }

    if (showEditTotalLimitDialog) {
        AlertDialog(
            onDismissRequest = { showEditTotalLimitDialog = false },
            title = { Text("Ubah Total Limit Budget", fontWeight = FontWeight.Bold, color = FinForest, fontSize = 18.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Masukkan limit total baru. Perubahan akan disesuaikan ke kategori secara proporsional.", fontSize = 13.sp, color = FinTextMuted)
                    OutlinedTextField(
                        value = newTotalLimitInput,
                        onValueChange = { newTotalLimitInput = it },
                        label = { Text("Total Limit (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newTotal = newTotalLimitInput.toDoubleOrNull()
                        if (newTotal != null && newTotal > 0 && totalLimit > 0) {
                            val ratio = newTotal / totalLimit
                            budgets.forEach { b ->
                                viewModel.updateBudgetLimit(b.id, b.limit * ratio)
                            }
                            showEditTotalLimitDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditTotalLimitDialog = false }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Dialog: Tambah Kategori
    if (showAddCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false; addError = null },
            title = {
                Text("Tambah Kategori Budget", fontWeight = FontWeight.Bold, color = FinForest, fontSize = 18.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (addError != null) {
                        Text(addError ?: "", color = FinExpense, fontSize = 13.sp)
                    }
                    OutlinedTextField(
                        value = newCategoryName,
                        onValueChange = { newCategoryName = it; addError = null },
                        label = { Text("Nama Kategori") },
                        placeholder = { Text("mis. Belanja, Kuliah") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = newCategoryLimit,
                        onValueChange = { newCategoryLimit = it; addError = null },
                        label = { Text("Limit Budget (Rp)") },
                        placeholder = { Text("mis. 500000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val limitVal = newCategoryLimit.toDoubleOrNull()
                        if (newCategoryName.isBlank()) {
                            addError = "Nama kategori tidak boleh kosong!"
                        } else if (limitVal == null || limitVal <= 0) {
                            addError = "Limit budget harus berupa angka valid!"
                        } else {
                            viewModel.addBudgetCategory(newCategoryName, limitVal)
                            showAddCategoryDialog = false
                            newCategoryName = ""
                            newCategoryLimit = ""
                            addError = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Tambah", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false; addError = null }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Dialog: Detail & Edit Kategori
    selectedBudgetForEdit?.let { budget ->
        AlertDialog(
            onDismissRequest = { selectedBudgetForEdit = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = when (budget.categoryName.lowercase()) {
                            "makan" -> "🍜"
                            "transport" -> "🚗"
                            "hiburan" -> "🎬"
                            "kos" -> "🏠"
                            else -> "💡"
                        },
                        fontSize = 20.sp
                    )
                    Text("Budget: ${budget.categoryName}", fontWeight = FontWeight.Bold, color = FinForest, fontSize = 18.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FinCream,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Terpakai: Rp ${String.format(localeID, "%,.0f", budget.spent).replace(',', '.')}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = FinForest
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Limit Saat Ini: Rp ${String.format(localeID, "%,.0f", budget.limit).replace(',', '.')}",
                                fontSize = 13.sp,
                                color = FinTextMuted
                            )
                        }
                    }

                    OutlinedTextField(
                        value = editCategoryLimit,
                        onValueChange = { editCategoryLimit = it },
                        label = { Text("Ubah Limit Budget (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newLimit = editCategoryLimit.toDoubleOrNull()
                        if (newLimit != null && newLimit > 0) {
                            viewModel.updateBudgetLimit(budget.id, newLimit)
                            selectedBudgetForEdit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Simpan Limit", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            viewModel.deleteBudgetCategory(budget.id)
                            selectedBudgetForEdit = null
                        }
                    ) {
                        Text("Hapus", color = FinExpense, fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(onClick = { selectedBudgetForEdit = null }) {
                        Text("Batal", color = FinForest)
                    }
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
                        Column {
                            Text(
                                text = "Budget",
                                color = FinForest,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "November 2026",
                                fontSize = 13.sp,
                                color = FinTextMuted
                            )
                        }

                        Button(
                            onClick = { showAddCategoryDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Text(text = "+ Kategori", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FinLime)
                        }
                    }
                }

                item {
                    // Summary Card with Clickable option to change limit budget
                    Card(
                        colors = CardDefaults.cardColors(containerColor = FinForest),
                        shape = RoundedCornerShape(30.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                newTotalLimitInput = totalLimit.toLong().toString()
                                showEditTotalLimitDialog = true
                            },
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Total Terpakai (Ketuk untuk Ubah Limit)",
                                    fontSize = 12.sp,
                                    color = FinTextForestSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Rp ${String.format(localeID, "%,.0f", totalSpent).replace(',', '.')}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = FinTextForestPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "dari limit Rp ${String.format(localeID, "%,.0f", totalLimit).replace(',', '.')}",
                                    fontSize = 12.sp,
                                    color = FinTextForestSecondary
                                )
                            }

                            DonutProgress(percentage = animatedPercentage)
                        }
                    }
                }

                items(budgets, key = { it.id }) { budget ->
                    val (tileBg, iconColor, barColor, trackColor) = when (budget.categoryName.lowercase()) {
                        "makan" -> Quad(MakanTile, MakanIcon, MakanBar, MakanTrack)
                        "transport" -> Quad(TransportTile, TransportIcon, TransportBar, TransportTrack)
                        "hiburan" -> Quad(HiburanTile, HiburanIcon, HiburanBar, HiburanTrack)
                        "kos" -> Quad(KosTile, KosIcon, FinIncome, FinProgressTrack)
                        else -> Quad(QuickBudget, FinForest, FinForest, FinProgressTrack)
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedBudgetForEdit = budget
                                editCategoryLimit = budget.limit.toLong().toString()
                            },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = tileBg,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = when (budget.categoryName.lowercase()) {
                                                    "makan" -> "🍜"
                                                    "transport" -> "🚗"
                                                    "hiburan" -> "🎬"
                                                    "kos" -> "🏠"
                                                    else -> "💡"
                                                },
                                                fontSize = 20.sp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = budget.categoryName,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = FinForest
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        val spentStr = String.format(localeID, "%,.0f", budget.spent).replace(',', '.')
                                        val limitStr = String.format(localeID, "%,.0f", budget.limit).replace(',', '.')
                                        Text(
                                            text = "Rp $spentStr / Rp $limitStr",
                                            fontSize = 13.sp,
                                            color = FinTextMuted
                                        )
                                    }
                                }

                                if (budget.isLunas) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = FinLunasBg
                                    ) {
                                        Text(
                                            text = "Lunas",
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = FinLunasText
                                        )
                                    }
                                } else {
                                    val percent = if (budget.limit > 0) ((budget.spent / budget.limit) * 100).toInt() else 0
                                    Text(
                                        text = "$percent%",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (percent >= 90) FinExpense else FinForest
                                    )
                                }
                            }

                            if (!budget.isLunas) {
                                val progress = if (budget.limit > 0) (budget.spent / budget.limit).toFloat().coerceIn(0f, 1f) else 0f
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (progress >= 0.9f) FinExpense else barColor,
                                    trackColor = trackColor
                                )
                            }

                            if (budget.warningMessage != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = FinWarningBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "⚠️ ${budget.warningMessage}",
                                        color = FinWarningText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(12.dp)
                                    )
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

data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
