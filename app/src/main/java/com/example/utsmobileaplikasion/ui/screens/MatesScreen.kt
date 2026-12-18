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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utsmobileaplikasion.model.MateItem
import com.example.utsmobileaplikasion.ui.components.FloatingNavBar
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

@Composable
fun MatesScreen(
    viewModel: FinMatesViewModel = viewModel(),
    onNavigateToSplitBill: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    currentRoute: String = "mates"
) {
    val mates = viewModel.mates.value
    val localeID = Locale.forLanguageTag("id-ID")

    var showAddMateDialog by remember { mutableStateOf(false) }
    var mateNameInput by remember { mutableStateOf("") }
    var matePhoneInput by remember { mutableStateOf("") }
    var mateEmailInput by remember { mutableStateOf("") }
    var mateAccountInput by remember { mutableStateOf("") }
    var mateNoteInput by remember { mutableStateOf("") }
    var mateAddError by remember { mutableStateOf<String?>(null) }

    // Detail, Edit, Delete, Pay, & Cancel Mate State
    var selectedMateForDetail by remember { mutableStateOf<MateItem?>(null) }
    var showEditMateDialog by remember { mutableStateOf(false) }
    var mateToEdit by remember { mutableStateOf<MateItem?>(null) }
    var editMateName by remember { mutableStateOf("") }
    var editMatePhone by remember { mutableStateOf("") }
    var editMateEmail by remember { mutableStateOf("") }
    var editMateAccount by remember { mutableStateOf("") }
    var editMateNote by remember { mutableStateOf("") }

    // Confirmation & Action Pop-ups
    var mateToPayConfirm by remember { mutableStateOf<MateItem?>(null) }
    var mateToCancelConfirm by remember { mutableStateOf<MateItem?>(null) }
    var actionSuccessMsg by remember { mutableStateOf<String?>(null) }

    // Automatically open target mate profile if navigated from BerandaScreen
    LaunchedEffect(viewModel.targetMateId, mates) {
        val targetId = viewModel.targetMateId
        if (targetId != null) {
            val found = mates.find { it.id == targetId }
            if (found != null) {
                selectedMateForDetail = found
            }
            viewModel.targetMateId = null
        }
    }

    // Action Success Pop-up Dialog
    if (actionSuccessMsg != null) {
        AlertDialog(
            onDismissRequest = { actionSuccessMsg = null },
            title = { Text("Aksi Berhasil", fontWeight = FontWeight.Bold, color = FinForest) },
            text = { Text(actionSuccessMsg ?: "", fontSize = 14.sp, color = FinForest) },
            confirmButton = {
                Button(
                    onClick = { actionSuccessMsg = null },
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

    // Confirmation Dialog: Membayar Tagihan
    if (mateToPayConfirm != null) {
        val mate = mateToPayConfirm!!
        AlertDialog(
            onDismissRequest = { mateToPayConfirm = null },
            title = { Text("Konfirmasi Pembayaran", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin membayar tagihan kepada ${mate.name.substringBefore(" - ").trim()} sebesar Rp ${String.format(localeID, "%,.0f", mate.amount).replace(',', '.')}?",
                    fontSize = 14.sp,
                    color = FinForest
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val name = mate.name.substringBefore(" - ").trim()
                        val amtStr = String.format(localeID, "%,.0f", mate.amount).replace(',', '.')
                        viewModel.payMate(mate.id)
                        mateToPayConfirm = null
                        selectedMateForDetail = null
                        actionSuccessMsg = "Pembayaran tagihan kepada $name sebesar Rp $amtStr berhasil dilakukan!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ya, Bayar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mateToPayConfirm = null }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Confirmation Dialog: Membatalkan Permintaan Tagihan
    if (mateToCancelConfirm != null) {
        val mate = mateToCancelConfirm!!
        AlertDialog(
            onDismissRequest = { mateToCancelConfirm = null },
            title = { Text("Konfirmasi Pembatalan", fontWeight = FontWeight.Bold, color = FinExpense) },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin membatalkan permintaan tagihan kepada ${mate.name.substringBefore(" - ").trim()} sebesar Rp ${String.format(localeID, "%,.0f", mate.amount).replace(',', '.')}?",
                    fontSize = 14.sp,
                    color = FinForest
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val name = mate.name.substringBefore(" - ").trim()
                        viewModel.cancelMateRequest(mate.id)
                        mateToCancelConfirm = null
                        selectedMateForDetail = null
                        actionSuccessMsg = "Permintaan tagihan kepada $name berhasil dibatalkan!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinExpense),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ya, Batalkan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mateToCancelConfirm = null }) {
                    Text("Kembali", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Dialog: Tambah Teman Baru (Semua field wajib diisi kecuali Catatan/Keterangan)
    if (showAddMateDialog) {
        AlertDialog(
            onDismissRequest = { showAddMateDialog = false; mateAddError = null },
            title = { Text("Tambah Teman Baru", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (mateAddError != null) {
                        Text(mateAddError ?: "", color = FinExpense, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    OutlinedTextField(
                        value = mateNameInput,
                        onValueChange = { mateNameInput = it; mateAddError = null },
                        label = { Text("Nama Teman (Wajib)") },
                        placeholder = { Text("mis. Andi Pratama") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = matePhoneInput,
                        onValueChange = { matePhoneInput = it; mateAddError = null },
                        label = { Text("Nomor HP (Wajib)") },
                        placeholder = { Text("mis. 08123456789") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = mateEmailInput,
                        onValueChange = { mateEmailInput = it; mateAddError = null },
                        label = { Text("Email (Wajib)") },
                        placeholder = { Text("mis. andi@email.com") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = mateAccountInput,
                        onValueChange = { mateAccountInput = it; mateAddError = null },
                        label = { Text("Nomor Rekening (Wajib)") },
                        placeholder = { Text("mis. BCA 1234567890") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = mateNoteInput,
                        onValueChange = { mateNoteInput = it },
                        label = { Text("Catatan / Keterangan (Opsional)") },
                        placeholder = { Text("mis. Teman kos / kuliah") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mateNameInput.isBlank() || matePhoneInput.isBlank() || mateEmailInput.isBlank() || mateAccountInput.isBlank()) {
                            mateAddError = "Nama, No. HP, Email, dan Nomor Rekening wajib diisi!"
                        } else {
                            viewModel.addMate(mateNameInput, matePhoneInput, mateEmailInput, mateAccountInput, mateNoteInput)
                            showAddMateDialog = false
                            mateNameInput = ""
                            matePhoneInput = ""
                            mateEmailInput = ""
                            mateAccountInput = ""
                            mateNoteInput = ""
                            mateAddError = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMateDialog = false; mateAddError = null }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Dialog: Detail & Profil Spesifik Teman (Tanpa Tumpang Tindih Tombol Tutup)
    if (selectedMateForDetail != null) {
        val mate = selectedMateForDetail!!
        val isDitagih = mate.isOwedByMe
        val statusTitle = if (isDitagih) "Status: Kamu ditagih (Perlu Bayar)" else "Status: Kamu menagih (Menunggu Pembayaran)"
        val statusColor = if (isDitagih) FinExpense else FinIncome

        AlertDialog(
            onDismissRequest = { selectedMateForDetail = null },
            title = { Text("Profil & Detail Teman", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = statusColor.copy(alpha = 0.15f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusTitle,
                            modifier = Modifier.padding(10.dp),
                            color = statusColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text("Nama: ${mate.name}", fontWeight = FontWeight.Bold, color = FinForest, fontSize = 15.sp)
                    if (mate.amount > 0) {
                        Text(
                            text = "Nominal Tagihan: Rp ${String.format(localeID, "%,.0f", mate.amount).replace(',', '.')}",
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Text("No. HP: ${if (mate.phone.isNotBlank()) mate.phone else "-"}", color = FinTextMuted, fontSize = 13.sp)
                    Text("Email: ${if (mate.email.isNotBlank()) mate.email else "-"}", color = FinTextMuted, fontSize = 13.sp)
                    Text("No. Rekening: ${if (mate.accountNumber.isNotBlank()) mate.accountNumber else "-"}", color = FinForest, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Catatan: ${if (mate.note.isNotBlank()) mate.note else "-"}", color = FinTextMuted, fontSize = 13.sp)
                    Text("Aktivitas: ${mate.activityTitle}", color = FinTextMuted, fontSize = 13.sp)
                    Text("Tanggal: ${mate.date}", color = FinTextMuted, fontSize = 13.sp)
                }
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (mate.amount > 0) {
                        if (isDitagih) {
                            Button(
                                onClick = { mateToPayConfirm = mate },
                                colors = ButtonDefaults.buttonColors(containerColor = FinExpense),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Bayar Tagihan", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { mateToCancelConfirm = mate },
                                colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Batalkan Permintaan", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                mateToEdit = mate
                                editMateName = mate.name
                                editMatePhone = mate.phone
                                editMateEmail = mate.email
                                editMateAccount = mate.accountNumber
                                editMateNote = mate.note
                                selectedMateForDetail = null
                                showEditMateDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = QuickBudget),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Edit", color = FinForest, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                viewModel.deleteMate(mate.id)
                                selectedMateForDetail = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FinExpense),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Hapus", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = { selectedMateForDetail = null },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tutup", color = FinForest, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            dismissButton = null,
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Dialog: Edit Teman
    if (showEditMateDialog && mateToEdit != null) {
        AlertDialog(
            onDismissRequest = { showEditMateDialog = false },
            title = { Text("Edit Data Teman", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editMateName,
                        onValueChange = { editMateName = it },
                        label = { Text("Nama Teman") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = editMatePhone,
                        onValueChange = { editMatePhone = it },
                        label = { Text("Nomor HP") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = editMateEmail,
                        onValueChange = { editMateEmail = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = editMateAccount,
                        onValueChange = { editMateAccount = it },
                        label = { Text("Nomor Rekening") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = editMateNote,
                        onValueChange = { editMateNote = it },
                        label = { Text("Catatan / Keterangan") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editMateName.isNotBlank() && mateToEdit != null) {
                            viewModel.updateMate(mateToEdit!!.id, editMateName, editMatePhone, editMateEmail, editMateAccount, editMateNote)
                            showEditMateDialog = false
                            mateToEdit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditMateDialog = false }) {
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
                            text = "👥 Mates & Teman",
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
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Aktivitas Mates",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = FinForest
                        )
                        TextButton(onClick = { showAddMateDialog = true }) {
                            Text("+ Tambah Teman", color = FinForest, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                items(mates, key = { it.id }) { mate ->
                    val isDitagih = mate.isOwedByMe
                    val statusText = if (isDitagih) "Ditagih" else "Menagih"
                    val statusColor = if (isDitagih) FinExpense else FinIncome

                    Card(
                        colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMateForDetail = mate },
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
                                                else -> "👤"
                                            },
                                            fontSize = 20.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = mate.name.substringBefore(" - ").trim(),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = FinForest
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = statusColor.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = statusText,
                                                color = statusColor,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (mate.accountNumber.isNotBlank()) "Rek: ${mate.accountNumber}" else mate.date,
                                        fontSize = 12.sp,
                                        color = FinTextMuted
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                if (mate.amount > 0) {
                                    val prefix = if (isDitagih) "-" else "+"
                                    Text(
                                        text = "$prefix Rp ${String.format(localeID, "%,.0f", mate.amount).replace(',', '.')}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = statusColor
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                }
                                Text(
                                    text = "Detail >",
                                    fontSize = 11.sp,
                                    color = FinForest,
                                    fontWeight = FontWeight.SemiBold
                                )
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
