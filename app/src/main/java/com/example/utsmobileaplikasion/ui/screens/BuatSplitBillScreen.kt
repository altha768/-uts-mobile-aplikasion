package com.example.utsmobileaplikasion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utsmobileaplikasion.ui.components.FloatingNavBar
import com.example.utsmobileaplikasion.ui.components.PrimaryButton
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuatSplitBillScreen(
    viewModel: FinMatesViewModel = viewModel(),
    onSplitSuccess: () -> Unit = {},
    onBack: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    currentRoute: String = "buat_split_bill"
) {
    var title by remember { mutableStateOf("") }
    var totalAmountStr by remember { mutableStateOf("") }
    
    // Split Category Dropdown ("Bagi rata" vs "Custom")
    var splitCategory by remember { mutableStateOf("Bagi rata") }
    var expandedCategoryDropdown by remember { mutableStateOf(false) }
    val splitCategories = listOf("Bagi rata", "Custom")

    // Multiple Friend Selection with Search (Max 7 people total including user)
    val mates = viewModel.mates.value
    var friendSearchQuery by remember { mutableStateOf("") }
    var selectedFriends by remember { mutableStateOf(listOf<String>()) }
    var expandedFriendDropdown by remember { mutableStateOf(false) }
    val filteredMates = mates.filter { it.name.contains(friendSearchQuery, ignoreCase = true) }

    // Custom amounts if custom split selected
    var customAmounts by remember { mutableStateOf(mapOf<String, String>()) }

    // Optional Description
    var description by remember { mutableStateOf("") }

    var alertMsg by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val total = totalAmountStr.toDoubleOrNull() ?: 0.0
    val totalPeople = selectedFriends.size + 1
    val equalShare = if (totalPeople > 0) total / totalPeople else 0.0

    val userAmt = if (splitCategory == "Bagi rata") equalShare else (customAmounts["Kamu"]?.toDoubleOrNull() ?: equalShare)
    val friendAmt = if (splitCategory == "Bagi rata") equalShare else (customAmounts[selectedFriends.firstOrNull() ?: ""]?.toDoubleOrNull() ?: equalShare)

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

    // Success Pop-up Dialog
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onSplitSuccess()
            },
            title = { Text("Berhasil", fontWeight = FontWeight.Bold, color = FinForest) },
            text = { Text("Split bill berhasil dibuat!", fontSize = 14.sp, color = FinForest) },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onSplitSuccess()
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
                            text = "🧾 Buat Split Bill",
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
                        colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Judul Tagihan
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Judul Tagihan") },
                                placeholder = { Text("Contoh: Listrik kos") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )

                            // Total Nominal
                            OutlinedTextField(
                                value = totalAmountStr,
                                onValueChange = { totalAmountStr = it },
                                label = { Text("Total Nominal (Rp)") },
                                placeholder = { Text("80000") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )

                            // Split Category Dropdown ("Bagi rata" vs "Custom")
                            ExposedDropdownMenuBox(
                                expanded = expandedCategoryDropdown,
                                onExpandedChange = { expandedCategoryDropdown = !expandedCategoryDropdown }
                            ) {
                                OutlinedTextField(
                                    value = splitCategory,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Kategori Split") },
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
                                    splitCategories.forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat) },
                                            onClick = {
                                                splitCategory = cat
                                                expandedCategoryDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Friend Selection Dropdown with Search (Up to 7 people total including user)
                            ExposedDropdownMenuBox(
                                expanded = expandedFriendDropdown,
                                onExpandedChange = { expandedFriendDropdown = !expandedFriendDropdown }
                            ) {
                                OutlinedTextField(
                                    value = if (selectedFriends.isEmpty()) "Pilih Teman" else "${selectedFriends.size} teman dipilih",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Pilih Teman") },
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
                                    filteredMates.forEach { mate ->
                                        val pureName = mate.name.substringBefore(" - ").trim()
                                        val isSelected = selectedFriends.contains(pureName)
                                        DropdownMenuItem(
                                            text = {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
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
                                                    if (isSelected) {
                                                        Text("✓", color = FinIncome, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            },
                                            onClick = {
                                                if (isSelected) {
                                                    selectedFriends = selectedFriends - pureName
                                                } else {
                                                    if (selectedFriends.size < 6) {
                                                        selectedFriends = selectedFriends + pureName
                                                    } else {
                                                        alertMsg = "Maksimal total 7 orang (Kamu + 6 teman)!"
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            // Once friends are selected, show payment amount fields for user and each friend
                            if (selectedFriends.isNotEmpty()) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = FinCream),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(text = "Rincian Pembayaran ($totalPeople Orang):", fontWeight = FontWeight.Bold, color = FinForest, fontSize = 13.sp)

                                        // User amount
                                        val userAmt = if (splitCategory == "Bagi rata") equalShare else (customAmounts["Kamu"]?.toDoubleOrNull() ?: equalShare)
                                        if (splitCategory == "Bagi rata") {
                                            OutlinedTextField(
                                                value = "Rp ${userAmt.toInt()}",
                                                onValueChange = {},
                                                readOnly = true,
                                                label = { Text("Bagian Anda (Kamu)") },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                        } else {
                                            OutlinedTextField(
                                                value = customAmounts["Kamu"] ?: "",
                                                onValueChange = { customAmounts = customAmounts + ("Kamu" to it) },
                                                label = { Text("Bagian Anda (Kamu)") },
                                                placeholder = { Text("Nominal...") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                        }

                                        // Friends amounts
                                        selectedFriends.forEach { friend ->
                                            val friendAmt = if (splitCategory == "Bagi rata") equalShare else (customAmounts[friend]?.toDoubleOrNull() ?: equalShare)
                                            if (splitCategory == "Bagi rata") {
                                                OutlinedTextField(
                                                    value = "Rp ${friendAmt.toInt()}",
                                                    onValueChange = {},
                                                    readOnly = true,
                                                    label = { Text("Bagian $friend") },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                            } else {
                                                OutlinedTextField(
                                                    value = customAmounts[friend] ?: "",
                                                    onValueChange = { customAmounts = customAmounts + (friend to it) },
                                                    label = { Text("Bagian $friend") },
                                                    placeholder = { Text("Nominal...") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Optional Description field
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Deskripsi Tagihan (Opsional)") },
                                placeholder = { Text("Catatan tambahan...") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Simpan Button
                            PrimaryButton(
                                text = "Simpan",
                                onClick = {
                                    if (title.isBlank() || total <= 0 || selectedFriends.isEmpty()) {
                                        alertMsg = "Judul, total nominal, dan minimal 1 teman wajib diisi!"
                                    } else {
                                        val friendsJoined = selectedFriends.joinToString(", ")
                                        viewModel.addSplitBillCustom(title, total, splitCategory, friendsJoined, userAmt, equalShare, description)
                                        showSuccessDialog = true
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
