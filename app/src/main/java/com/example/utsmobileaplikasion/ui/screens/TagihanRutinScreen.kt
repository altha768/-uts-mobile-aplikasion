package com.example.utsmobileaplikasion.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utsmobileaplikasion.model.RoutineBillItem
import com.example.utsmobileaplikasion.model.TransactionType
import com.example.utsmobileaplikasion.ui.components.FloatingNavBar
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagihanRutinScreen(
    viewModel: FinMatesViewModel = viewModel(),
    onBack: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    currentRoute: String = "tagihan_rutin"
) {
    val bills = viewModel.routineBills.value
    val allBills = bills

    var selectedTab by remember { mutableStateOf(0) } // 0 = Tagihan, 1 = Rutin
    var showAddDialog by remember { mutableStateOf(false) }
    var showAddSuccessDialog by remember { mutableStateOf(false) }
    var titleInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var dueInput by remember { mutableStateOf("") }
    var selectedCategoryType by remember { mutableStateOf("Tagihan") }
    var expandedDropdown by remember { mutableStateOf(false) }

    // Detail, Edit & Delete Confirmation State
    var selectedBillForDetail by remember { mutableStateOf<RoutineBillItem?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var billToEdit by remember { mutableStateOf<RoutineBillItem?>(null) }
    var editTitleInput by remember { mutableStateOf("") }
    var editAmountInput by remember { mutableStateOf("") }
    var editDueInput by remember { mutableStateOf("") }
    var editCategoryType by remember { mutableStateOf("Tagihan") }

    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var billToDelete by remember { mutableStateOf<RoutineBillItem?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    var validationAlertMsg by remember { mutableStateOf<String?>(null) }
    var successAlertMsg by remember { mutableStateOf<String?>(null) }
    var billToSettle by remember { mutableStateOf<RoutineBillItem?>(null) }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val formatter = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
                        val formattedDate = formatter.format(Date(millis))
                        if (showEditDialog) {
                            editDueInput = formattedDate
                        } else {
                            dueInput = formattedDate
                        }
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

    // Success Add Pop-up Dialog
    if (showAddSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showAddSuccessDialog = false },
            title = { Text("Berhasil Ditambahkan", fontWeight = FontWeight.Bold, color = FinForest) },
            text = { Text("Tagihan / Rutin baru berhasil ditambahkan!", fontSize = 14.sp, color = FinForest) },
            confirmButton = {
                Button(
                    onClick = { showAddSuccessDialog = false },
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

    // Success Settle Pop-up Dialog
    if (successAlertMsg != null) {
        AlertDialog(
            onDismissRequest = { successAlertMsg = null },
            title = { Text("Pembayaran Berhasil", fontWeight = FontWeight.Bold, color = FinForest) },
            text = { Text(successAlertMsg ?: "", fontSize = 14.sp, color = FinForest) },
            confirmButton = {
                Button(
                    onClick = { successAlertMsg = null },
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

    // Delete Confirmation Dialog
    if (showDeleteConfirmDialog && billToDelete != null) {
        val bill = billToDelete!!
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false; billToDelete = null },
            title = { Text("Konfirmasi Hapus", fontWeight = FontWeight.Bold, color = FinExpense) },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin menghapus tagihan \"${bill.title}\"?",
                    fontSize = 14.sp,
                    color = FinForest
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (bill.id.startsWith("sb_")) {
                            viewModel.deleteSplitBill(bill.id.removePrefix("sb_"))
                        } else {
                            viewModel.deleteRoutineBill(bill.id)
                        }
                        showDeleteConfirmDialog = false
                        billToDelete = null
                        selectedBillForDetail = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinExpense),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ya, Hapus", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false; billToDelete = null }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Confirmation Dialog for Settling/Paying a Bill
    if (billToSettle != null) {
        val bill = billToSettle!!
        AlertDialog(
            onDismissRequest = { billToSettle = null },
            title = { Text("Konfirmasi Pelunasan", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin melunasi ${bill.title} sebesar Rp ${String.format(
                        Locale("id", "ID"), "%,.0f", bill.amount).replace(',', '.')}?",
                    fontSize = 14.sp,
                    color = FinForest
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val title = bill.title
                        if (bill.id.startsWith("sb_")) {
                            viewModel.deleteSplitBill(bill.id.removePrefix("sb_"))
                        } else {
                            viewModel.payRoutineBill(bill.id)
                        }
                        billToSettle = null
                        successAlertMsg = "Pembayaran untuk \"$title\" berhasil dilakukan!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ya, Lunas", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { billToSettle = null }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Detail Dialog
    if (selectedBillForDetail != null) {
        val bill = selectedBillForDetail!!
        val isSplit = bill.id.startsWith("sb_")
        AlertDialog(
            onDismissRequest = { selectedBillForDetail = null },
            title = { Text(if (isSplit) "Detail Split Bill" else "Detail Tagihan / Rutin", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Judul: ${bill.title}", fontWeight = FontWeight.Medium, color = FinForest)
                    Text("Nominal: Rp ${String.format(Locale("id", "ID"), "%,.0f", bill.amount).replace(',', '.')}", color = FinForest)
                    Text("Jatuh Tempo: ${bill.dueDate}", color = FinTextMuted)
                    Text("Kategori: ${bill.categoryType}", color = FinTextMuted)
                    if (isSplit) {
                        Text("Catatan: Split bill hanya dapat dilihat detailnya atau dihapus.", fontSize = 12.sp, color = FinExpense)
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!isSplit) {
                        Button(
                            onClick = {
                                billToEdit = bill
                                editTitleInput = bill.title
                                editAmountInput = bill.amount.toLong().toString()
                                editDueInput = bill.dueDate
                                editCategoryType = bill.categoryType
                                selectedBillForDetail = null
                                showEditDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = QuickBudget),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Edit", color = FinForest, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = {
                            billToDelete = bill
                            showDeleteConfirmDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FinExpense),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Hapus", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedBillForDetail = null }) {
                    Text("Tutup", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Edit Dialog
    if (showEditDialog && billToEdit != null) {
        var editCategoryDropdown by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Tagihan / Rutin", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editTitleInput,
                        onValueChange = { editTitleInput = it },
                        label = { Text("Nama Tagihan / Rutin") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = editAmountInput,
                        onValueChange = { editAmountInput = it },
                        label = { Text("Nominal (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = editDueInput,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Jatuh Tempo") },
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Text("📅", fontSize = 16.sp)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true },
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenuBox(
                        expanded = editCategoryDropdown,
                        onExpandedChange = { editCategoryDropdown = !editCategoryDropdown }
                    ) {
                        OutlinedTextField(
                            value = editCategoryType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kategori") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = editCategoryDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = editCategoryDropdown,
                            onDismissRequest = { editCategoryDropdown = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Tagihan") },
                                onClick = {
                                    editCategoryType = "Tagihan"
                                    editCategoryDropdown = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Rutin") },
                                onClick = {
                                    editCategoryType = "Rutin"
                                    editCategoryDropdown = false
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = editAmountInput.toDoubleOrNull()
                        if (editTitleInput.isBlank() || editAmountInput.isBlank() || editDueInput.isBlank()) {
                            validationAlertMsg = "Semua field wajib diisi!"
                        } else if (amt == null || amt <= 0) {
                            validationAlertMsg = "Nominal harus berupa angka valid!"
                        } else {
                            if (billToEdit != null) {
                                viewModel.updateRoutineBill(billToEdit!!.id, editTitleInput, amt, editDueInput, editCategoryType)
                            }
                            showEditDialog = false
                            billToEdit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Validation Alert Dialog
    if (validationAlertMsg != null) {
        AlertDialog(
            onDismissRequest = { validationAlertMsg = null },
            title = { Text("Peringatan", fontWeight = FontWeight.Bold, color = FinExpense) },
            text = { Text(validationAlertMsg ?: "", fontSize = 14.sp, color = FinForest) },
            confirmButton = {
                Button(
                    onClick = { validationAlertMsg = null },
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

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Tambah Tagihan / Rutin", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Nama Tagihan / Rutin") },
                        placeholder = { Text("mis. Spotify / Iuran Sampah") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        label = { Text("Nominal (Rp)") },
                        placeholder = { Text("mis. 50000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Calendar DatePicker Field
                    OutlinedTextField(
                        value = dueInput,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Jatuh Tempo (Pilih Kalender)") },
                        placeholder = { Text("Pilih tanggal dari kalender") },
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Text("📅", fontSize = 16.sp)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true },
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Dropdown for Category Type (Tagihan vs Rutin)
                    ExposedDropdownMenuBox(
                        expanded = expandedDropdown,
                        onExpandedChange = { expandedDropdown = !expandedDropdown }
                    ) {
                        OutlinedTextField(
                            value = selectedCategoryType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kategori") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Tagihan") },
                                onClick = {
                                    selectedCategoryType = "Tagihan"
                                    expandedDropdown = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Rutin") },
                                onClick = {
                                    selectedCategoryType = "Rutin"
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountInput.toDoubleOrNull()
                        if (titleInput.isBlank() || amountInput.isBlank() || dueInput.isBlank()) {
                            validationAlertMsg = "Semua field wajib diisi!"
                        } else if (amt == null || amt <= 0) {
                            validationAlertMsg = "Nominal harus berupa angka valid!"
                        } else {
                            viewModel.addRoutineBill(titleInput, amt, dueInput, selectedCategoryType)
                            showAddDialog = false
                            titleInput = ""
                            amountInput = ""
                            dueInput = ""
                            showAddSuccessDialog = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Batal", color = FinForest)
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
                            text = "🔄 Tagihan & Rutin",
                            color = FinForest,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("+ Tambah", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }

                // Slide Tabs ("Tagihan" vs "Rutin")
                item {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = FinCardWhite,
                        contentColor = FinForest,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = FinForest
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Tagihan", fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Rutin", fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                // Summary Card ("digit pembayarannya" di atas tagihannya)
                item {
                    val currentTabBills = allBills.filter {
                        if (selectedTab == 0) !it.isPaid && it.categoryType.equals("Tagihan", ignoreCase = true)
                        else it.categoryType.equals("Rutin", ignoreCase = true)
                    }
                    val totalAmountSummary = currentTabBills.filter { if (selectedTab == 0) true else !it.isPaid }.sumOf { it.amount }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = FinForest),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Text(
                                text = if (selectedTab == 0) "Total Tagihan Belum Lunas" else "Total Rutin Bulan Ini",
                                fontSize = 13.sp,
                                color = FinTextForestSecondary,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Rp ${String.format(Locale("id", "ID"), "%,.0f", totalAmountSummary).replace(',', '.')}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FinTextForestPrimary
                            )
                        }
                    }
                }

                // Slide Content with Slide Transition
                item {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            if (targetState > initialState) {
                                slideInHorizontally { width -> width } + fadeIn() togetherWith
                                        slideOutHorizontally { width -> -width } + fadeOut()
                            } else {
                                slideInHorizontally { width -> -width } + fadeIn() togetherWith
                                        slideOutHorizontally { width -> width } + fadeOut()
                            }
                        },
                        label = "slideTransition"
                    ) { tab ->
                        val filteredBills = allBills.filter {
                            if (tab == 0) {
                                !it.isPaid && it.categoryType.equals("Tagihan", ignoreCase = true)
                            } else {
                                it.categoryType.equals("Rutin", ignoreCase = true)
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (filteredBills.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (tab == 0) "Semua Tagihan sudah lunas!" else "Semua Rutin sudah lunas!",
                                        color = FinTextMuted,
                                        fontSize = 14.sp
                                    )
                                }
                            } else {
                                filteredBills.forEach { bill ->
                                    val iconEmoji = if (bill.id.startsWith("sb_")) "🧾" else "📅"
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedBillForDetail = bill },
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = QuickBudget,
                                                    modifier = Modifier.size(44.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(text = iconEmoji, fontSize = 18.sp)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(14.dp))
                                                Column {
                                                    Text(
                                                        text = bill.title,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = FinForest
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "Jatuh tempo: ${bill.dueDate}",
                                                        fontSize = 12.sp,
                                                        color = FinTextMuted
                                                    )
                                                }
                                            }

                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "Rp ${String.format(Locale("id", "ID"), "%,.0f", bill.amount).replace(',', '.')}",
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = FinForest
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                if (tab == 1 && bill.isPaid) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text("✓", color = FinIncome, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Lunas bulan ini!", fontSize = 12.sp, color = FinIncome, fontWeight = FontWeight.SemiBold)
                                                    }
                                                } else {
                                                    Button(
                                                        onClick = { billToSettle = bill },
                                                        colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                                                        shape = RoundedCornerShape(10.dp),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                        modifier = Modifier.height(32.dp)
                                                    ) {
                                                        Text(text = "Bayar", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                    }
                                                }
                                            }
                                        }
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
