package com.example.utsmobileaplikasion.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utsmobileaplikasion.model.TransactionType
import com.example.utsmobileaplikasion.ui.components.FloatingNavBar
import com.example.utsmobileaplikasion.ui.components.PrimaryButton
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

data class QuickTemplateItem(
    val title: String,
    val amount: Double,
    val category: String,
    val friendName: String?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputCepatScreen(
    viewModel: FinMatesViewModel = viewModel(),
    onBack: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    currentRoute: String = "input_cepat"
) {
    var customTitle by remember { mutableStateOf("") }
    var customAmount by remember { mutableStateOf("") }
    var accountNumber by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Makan") }
    var expandedCategoryDropdown by remember { mutableStateOf(false) }

    val mates = viewModel.mates.value
    var friendSearchQuery by remember { mutableStateOf("") }
    var selectedFriend by remember { mutableStateOf<String?>(null) }
    var expandedFriendDropdown by remember { mutableStateOf(false) }

    var successMsg by remember { mutableStateOf<String?>(null) }
    var alertMsg by remember { mutableStateOf<String?>(null) }

    // Add Template Dialog State
    var showAddTemplateDialog by remember { mutableStateOf(false) }
    var templateTitleInput by remember { mutableStateOf("") }
    var templateAmountInput by remember { mutableStateOf("") }
    var templateCategoryInput by remember { mutableStateOf("Makan") }
    var templateFriendInput by remember { mutableStateOf<String?>(null) }
    var expandedTemplateCat by remember { mutableStateOf(false) }
    var expandedTemplateFriend by remember { mutableStateOf(false) }
    var templateSearchQuery by remember { mutableStateOf("") }

    var quickTemplates by remember {
        mutableStateOf(
            mutableListOf(
                QuickTemplateItem("Kopi / Minum", 15000.0, "Makan", null),
                QuickTemplateItem("Makan Siang", 25000.0, "Makan", null),
                QuickTemplateItem("Ojek / Transport", 20000.0, "Transport", null)
            )
        )
    }

    val categories = listOf("Makan", "Transport", "Kos", "Hiburan", "Lainnya")
    val filteredMates = mates.filter { it.name.contains(friendSearchQuery, ignoreCase = true) }
    val filteredTemplateMates = mates.filter { it.name.contains(templateSearchQuery, ignoreCase = true) }

    // Alert Dialog
    if (alertMsg != null) {
        AlertDialog(
            onDismissRequest = { alertMsg = null },
            title = { Text("Peringatan", fontWeight = FontWeight.Bold, color = FinExpense) },
            text = { Text(alertMsg ?: "", fontSize = 14.sp, color = FinForest) },
            confirmButton = {
                Button(
                    onClick = { alertMsg = null },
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

    // Add Template Dialog
    if (showAddTemplateDialog) {
        AlertDialog(
            onDismissRequest = { showAddTemplateDialog = false },
            title = { Text("Tambah Template Baru", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = templateTitleInput,
                        onValueChange = { templateTitleInput = it },
                        label = { Text("Nama Template") },
                        placeholder = { Text("mis. Patungan Nongkrong") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = templateAmountInput,
                        onValueChange = { templateAmountInput = it },
                        label = { Text("Nominal Default (Rp)") },
                        placeholder = { Text("mis. 25000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Template Category Dropdown
                    ExposedDropdownMenuBox(
                        expanded = expandedTemplateCat,
                        onExpandedChange = { expandedTemplateCat = !expandedTemplateCat }
                    ) {
                        OutlinedTextField(
                            value = templateCategoryInput,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kategori") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTemplateCat) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedTemplateCat,
                            onDismissRequest = { expandedTemplateCat = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        templateCategoryInput = cat
                                        expandedTemplateCat = false
                                    }
                                )
                            }
                        }
                    }

                    // Template Friend Selection (Mandatory for templates: "template hanya bisa dibuat untuk teman saja")
                    ExposedDropdownMenuBox(
                        expanded = expandedTemplateFriend,
                        onExpandedChange = { expandedTemplateFriend = !expandedTemplateFriend }
                    ) {
                        OutlinedTextField(
                            value = templateFriendInput?.substringBefore(" - ")?.trim() ?: "Pilih Teman (Wajib)...",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Teman (Wajib)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTemplateFriend) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedTemplateFriend,
                            onDismissRequest = { expandedTemplateFriend = false }
                        ) {
                            OutlinedTextField(
                                value = templateSearchQuery,
                                onValueChange = { templateSearchQuery = it },
                                placeholder = { Text("Cari teman...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                shape = RoundedCornerShape(10.dp)
                            )
                            filteredTemplateMates.forEach { mate ->
                                val pureName = mate.name.substringBefore(" - ").trim()
                                DropdownMenuItem(
                                    text = { Text(pureName) },
                                    onClick = {
                                        templateFriendInput = pureName
                                        expandedTemplateFriend = false
                                        templateSearchQuery = ""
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
                        val amt = templateAmountInput.toDoubleOrNull()
                        if (templateTitleInput.isBlank() || templateAmountInput.isBlank() || templateFriendInput == null) {
                            alertMsg = "Semua field template wajib diisi dan template harus untuk teman!"
                        } else if (amt == null || amt <= 0) {
                            alertMsg = "Nominal harus berupa angka valid!"
                        } else if (amt > 200000.0) {
                            alertMsg = "Maksimal transaksi untuk input cepat adalah Rp 200.000!"
                        } else {
                            quickTemplates.add(QuickTemplateItem(templateTitleInput, amt, templateCategoryInput, templateFriendInput))
                            showAddTemplateDialog = false
                            templateTitleInput = ""
                            templateAmountInput = ""
                            templateFriendInput = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Simpan Template", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTemplateDialog = false }) {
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
                            text = "⚡ Input Cepat",
                            color = FinForest,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { showAddTemplateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("+ Tambah Template", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }

                if (successMsg != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = FinLunasBg),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = successMsg ?: "",
                                color = FinLunasText,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Template Cepat (1-Tap)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = FinForest
                    )
                }

                items(quickTemplates) { template ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                    ) {
                        // Display transaction amount/digits ABOVE the template card
                        Text(
                            text = "Rp ${template.amount.toInt()}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = FinExpense,
                            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val title = if (template.friendName != null) "${template.title} (untuk ${template.friendName.substringBefore(" - ").trim()})" else template.title
                                    viewModel.addTransaction(title, template.amount, template.category, "Hari ini", TransactionType.EXPENSE)
                                    successMsg = "Berhasil mencatat: $title (Rp ${template.amount.toInt()})"
                                },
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
                                        color = QuickCatat,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("⚡", fontSize = 18.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = template.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = FinForest)
                                        val pureFriend = template.friendName?.substringBefore(" - ")?.trim()
                                        val sub = buildString {
                                            append("Kategori: ${template.category}")
                                            if (pureFriend != null) append(" • Teman: $pureFriend")
                                        }
                                        Text(text = sub, fontSize = 12.sp, color = FinTextMuted)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Input Kustom",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = FinForest
                    )
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            OutlinedTextField(
                                value = customTitle,
                                onValueChange = { customTitle = it },
                                label = { Text("Nama Pengeluaran") },
                                placeholder = { Text("mis. Laundry, Bensin") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )

                            OutlinedTextField(
                                value = customAmount,
                                onValueChange = { customAmount = it },
                                label = { Text("Jumlah (Rp)") },
                                placeholder = { Text("mis. 15000 (Maks 200rb)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )

                            // Category Dropdown
                            ExposedDropdownMenuBox(
                                expanded = expandedCategoryDropdown,
                                onExpandedChange = { expandedCategoryDropdown = !expandedCategoryDropdown }
                            ) {
                                OutlinedTextField(
                                    value = selectedCategory,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Kategori") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategoryDropdown) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedCategoryDropdown,
                                    onDismissRequest = { expandedCategoryDropdown = false }
                                ) {
                                    categories.forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat) },
                                            onClick = {
                                                selectedCategory = cat
                                                expandedCategoryDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Friend Selection Dropdown with Search (pure name)
                            ExposedDropdownMenuBox(
                                expanded = expandedFriendDropdown,
                                onExpandedChange = { expandedFriendDropdown = !expandedFriendDropdown }
                            ) {
                                val pureSelectedFriend = selectedFriend?.substringBefore(" - ")?.trim()
                                OutlinedTextField(
                                    value = pureSelectedFriend ?: "Bayar untuk teman (opsional)...",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Bayar Untuk Teman") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedFriendDropdown) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedFriendDropdown,
                                    onDismissRequest = { expandedFriendDropdown = false }
                                ) {
                                    OutlinedTextField(
                                        value = friendSearchQuery,
                                        onValueChange = { friendSearchQuery = it },
                                        placeholder = { Text("Cari teman...") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(8.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Tidak ada / Sendiri") },
                                        onClick = {
                                            selectedFriend = null
                                            expandedFriendDropdown = false
                                            friendSearchQuery = ""
                                        }
                                    )
                                    filteredMates.forEach { mate ->
                                        val pureName = mate.name.substringBefore(" - ").trim()
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = FinForest,
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = pureName.take(1).uppercase(),
                                                                color = Color.White,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Text(pureName, fontWeight = FontWeight.Medium)
                                                }
                                            },
                                            onClick = {
                                                selectedFriend = pureName
                                                expandedFriendDropdown = false
                                                friendSearchQuery = ""
                                            }
                                        )
                                    }
                                }
                            }

                            // Nomor Rekening field: only appears if bayar untuk teman is empty (selectedFriend == null)
                            if (selectedFriend == null) {
                                OutlinedTextField(
                                    value = accountNumber,
                                    onValueChange = { accountNumber = it },
                                    label = { Text("Nomor Rekening Tujuan") },
                                    placeholder = { Text("mis. 1234567890 (BCA)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }

                            PrimaryButton(
                                text = "Bayar",
                                onClick = {
                                    val amt = customAmount.toDoubleOrNull()
                                    if (customTitle.isBlank() || customAmount.isBlank() || (selectedFriend == null && accountNumber.isBlank())) {
                                        alertMsg = "Semua field wajib diisi!"
                                    } else if (amt == null || amt <= 0) {
                                        alertMsg = "Jumlah uang harus berupa angka valid!"
                                    } else if (amt > 200000.0) {
                                        alertMsg = "Maksimal transaksi untuk input cepat adalah Rp 200.000!"
                                    } else {
                                        val finalTitle = if (selectedFriend != null) "$customTitle (untuk ${selectedFriend!!.substringBefore(" - ").trim()})" else "$customTitle (Rek: $accountNumber)"
                                        viewModel.addTransaction(finalTitle, amt, selectedCategory, "Hari ini", TransactionType.EXPENSE)
                                        successMsg = "Berhasil mencatat pembayaran: $finalTitle"
                                        customTitle = ""
                                        customAmount = ""
                                        accountNumber = ""
                                        selectedFriend = null
                                    }
                                },
                                containerColor = FinForest,
                                contentColor = Color.White
                            )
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
