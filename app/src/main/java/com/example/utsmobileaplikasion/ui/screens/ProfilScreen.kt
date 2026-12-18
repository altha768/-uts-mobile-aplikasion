package com.example.utsmobileaplikasion.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.utsmobileaplikasion.util.BiometricHelper
import com.example.utsmobileaplikasion.util.PhotoUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utsmobileaplikasion.ui.components.FloatingNavBar
import com.example.utsmobileaplikasion.ui.theme.*
import com.example.utsmobileaplikasion.viewmodel.FinMatesViewModel

@Composable
fun ProfilScreen(
    viewModel: FinMatesViewModel = viewModel(),
    onLogout: () -> Unit = {},
    onNavigateToAdd: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    currentRoute: String = "profil"
) {
    var biometric by remember { mutableStateOf(viewModel.isBiometricEnabled) }
    var notification by remember { mutableStateOf(viewModel.isNotificationEnabled) }
    var darkMode by remember { mutableStateOf(viewModel.isDarkModeEnabled) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Edit Name & Photo Dialog States
    var showEditNameDialog by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf(viewModel.currentUserName) }
    var nameSuccessMsg by remember { mutableStateOf<String?>(null) }

    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var showCameraDeniedDialog by remember { mutableStateOf(false) }
    var biometricUnavailableMsg by remember { mutableStateOf<String?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var showAvatarPicker by remember { mutableStateOf(false) }
    var photoSuccessMsg by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()
    val context = LocalContext.current

    // Kamera sungguhan: minta izin CAMERA saat dibutuhkan, lalu buka kamera HP.
    val takePictureLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = pendingCameraUri
        pendingCameraUri = null
        if (saved && uri != null) {
            viewModel.setProfilePhotoFromUri(uri) { ok ->
                photoSuccessMsg = if (ok) "Foto dari kamera berhasil dipasang sebagai foto profil!"
                else "Foto gagal diproses. Coba ambil ulang."
            }
        }
    }
    fun launchCamera() {
        val uri = PhotoUtils.newCameraUri(context)
        pendingCameraUri = uri
        takePictureLauncher.launch(uri)
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera() else showCameraDeniedDialog = true
    }

    // Galeri sungguhan: Photo Picker bawaan Android (tidak butuh izin penyimpanan).
    val pickMediaLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            viewModel.setProfilePhotoFromUri(uri) { ok ->
                photoSuccessMsg = if (ok) "Foto dari galeri berhasil dipasang sebagai foto profil!"
                else "Foto gagal diproses. Pilih gambar lain."
            }
        }
    }

    // Dialog: Edit Nama
    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("✏️ Ubah Nama Pengguna", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Masukkan nama pengguna baru Anda:", fontSize = 13.sp, color = FinTextMuted)
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Nama Pengguna") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            viewModel.updateUserName(nameInput)
                            showEditNameDialog = false
                            nameSuccessMsg = "Nama pengguna berhasil diperbarui!"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Dialog: Pilih Sumber Foto Profil
    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            title = { Text("📷 Ubah Foto Profil", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Pilih metode pengubahan foto profil:", fontSize = 13.sp, color = FinTextMuted)

                    // Option 1: Camera
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showPhotoSourceDialog = false
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    launchCamera()
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = FinCream
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📷", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Ambil Foto dari Kamera", fontWeight = FontWeight.Bold, color = FinForest, fontSize = 14.sp)
                                Text("Buka kamera HP dan ambil foto baru", fontSize = 12.sp, color = FinTextMuted)
                            }
                        }
                    }

                    // Option 2: Gallery
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showPhotoSourceDialog = false
                                pickMediaLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = FinCream
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🖼️", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Pilih dari Galeri Foto", fontWeight = FontWeight.Bold, color = FinForest, fontSize = 14.sp)
                                Text("Pilih gambar dari penyimpanan HP", fontSize = 12.sp, color = FinTextMuted)
                            }
                        }
                    }

                    // Option 3: Avatar Preset
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showPhotoSourceDialog = false
                                showAvatarPicker = true
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = FinCream
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("👤", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Pilih Avatar Preset", fontWeight = FontWeight.Bold, color = FinForest, fontSize = 14.sp)
                                Text("Gunakan ilustrasi avatar / emoji keren", fontSize = 12.sp, color = FinTextMuted)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoSourceDialog = false }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Dialog: izin kamera ditolak
    if (showCameraDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showCameraDeniedDialog = false },
            title = { Text("Izin kamera ditolak", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Text(
                    "Tanpa izin kamera, foto tidak bisa diambil. Kamu tetap bisa memilih foto dari galeri atau memakai avatar preset, atau izinkan kamera lewat Pengaturan HP > Aplikasi > FinMates > Izin.",
                    fontSize = 14.sp, color = FinForest
                )
            },
            confirmButton = {
                Button(
                    onClick = { showCameraDeniedDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("OK", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Dialog: biometrik tidak tersedia
    if (biometricUnavailableMsg != null) {
        AlertDialog(
            onDismissRequest = { biometricUnavailableMsg = null },
            title = { Text("Biometrik tidak tersedia", fontWeight = FontWeight.Bold, color = FinForest) },
            text = { Text(biometricUnavailableMsg ?: "", fontSize = 14.sp, color = FinForest) },
            confirmButton = {
                Button(
                    onClick = { biometricUnavailableMsg = null },
                    colors = ButtonDefaults.buttonColors(containerColor = FinForest),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("OK", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Dialog: Avatar Emoji Picker
    if (showAvatarPicker) {
        AlertDialog(
            onDismissRequest = { showAvatarPicker = false },
            title = { Text("👤 Pilih Avatar Preset", fontWeight = FontWeight.Bold, color = FinForest) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val avatars = listOf("🦊", "🦁", "👑", "🚀", "🎓", "⚡", "🌟", "👨‍💻", "🦸", "🦄")
                    avatars.chunked(5).forEach { rowAvatars ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowAvatars.forEach { av ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            viewModel.updateProfilePhoto(av)
                                            showAvatarPicker = false
                                            photoSuccessMsg = "Avatar $av berhasil dipilih sebagai foto profil!"
                                        },
                                    shape = CircleShape,
                                    color = FinCream
                                ) {
                                    Box(
                                        modifier = Modifier.padding(10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(av, fontSize = 24.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAvatarPicker = false }) {
                    Text("Batal", color = FinForest)
                }
            },
            containerColor = FinCardWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Success Alerts for Name & Photo
    if (nameSuccessMsg != null) {
        AlertDialog(
            onDismissRequest = { nameSuccessMsg = null },
            title = { Text("Nama Diperbarui", fontWeight = FontWeight.Bold, color = FinForest) },
            text = { Text(nameSuccessMsg ?: "", fontSize = 14.sp, color = FinForest) },
            confirmButton = {
                Button(
                    onClick = { nameSuccessMsg = null },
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

    if (photoSuccessMsg != null) {
        AlertDialog(
            onDismissRequest = { photoSuccessMsg = null },
            title = { Text("Foto Profil Diperbarui 🎉", fontWeight = FontWeight.Bold, color = FinForest) },
            text = { Text(photoSuccessMsg ?: "", fontSize = 14.sp, color = FinForest) },
            confirmButton = {
                Button(
                    onClick = { photoSuccessMsg = null },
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

    // Logout Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = "Konfirmasi Keluar",
                    fontWeight = FontWeight.Bold,
                    color = FinForest
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin keluar dari akun ini?",
                    color = FinTextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinExpense),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Keluar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = FinForest, fontWeight = FontWeight.SemiBold)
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Profile Header Card with Avatar & Name Edit Options
                Card(
                    colors = CardDefaults.cardColors(containerColor = FinForestCardBg),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar Circle with Camera Badge
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clickable { showPhotoSourceDialog = true }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(FinLime, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val currentPhoto = viewModel.userProfilePhoto
                                val photoBitmap = remember(currentPhoto) {
                                    if (PhotoUtils.isImage(currentPhoto)) PhotoUtils.decode(currentPhoto!!) else null
                                }
                                if (photoBitmap != null) {
                                    Image(
                                        bitmap = photoBitmap,
                                        contentDescription = "Foto profil",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                } else if (currentPhoto != null && !PhotoUtils.isImage(currentPhoto)) {
                                    Text(
                                        text = currentPhoto.take(2),
                                        fontSize = 24.sp
                                    )
                                } else {
                                    Text(
                                        text = viewModel.currentUserName.take(1).uppercase().ifEmpty { "U" },
                                        color = FinForest,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 26.sp
                                    )
                                }
                            }

                            // Camera Badge Button
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .background(FinForest, CircleShape)
                                    .align(Alignment.BottomEnd),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📷", fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    nameInput = viewModel.currentUserName
                                    showEditNameDialog = true
                                }
                            ) {
                                Text(
                                    text = viewModel.currentUserName.ifEmpty { "Pengguna" },
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("✏️", fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = viewModel.currentUserEmail.ifEmpty { "email@domain.com" },
                                color = FinTextForestSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(alpha = 0.15f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Akun Aktif",
                                        color = FinLime,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Surface(
                                    modifier = Modifier.clickable { showPhotoSourceDialog = true },
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "Ubah Foto",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Section Title
                Text(
                    text = "Pengaturan & Keamanan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = FinForest,
                    modifier = Modifier.padding(top = 8.dp)
                )

                // Settings Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Biometric Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔒", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Kunci Biometrik", fontSize = 15.sp, color = FinForest, fontWeight = FontWeight.Medium)
                            }
                            Switch(
                                checked = biometric,
                                onCheckedChange = { wantOn ->
                                    val reason = if (wantOn) BiometricHelper.unavailableReason(context) else null
                                    if (reason != null) {
                                        biometricUnavailableMsg = reason
                                    } else {
                                        biometric = wantOn
                                        viewModel.updateSettings(wantOn, notification, viewModel.budgetAlertThreshold)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = FinForest
                                )
                            )
                        }

                        HorizontalDivider(color = FinCream)

                        // Notification Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔔", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Notifikasi Tagihan", fontSize = 15.sp, color = FinForest, fontWeight = FontWeight.Medium)
                            }
                            Switch(
                                checked = notification,
                                onCheckedChange = {
                                    notification = it
                                    viewModel.updateSettings(biometric, it, viewModel.budgetAlertThreshold)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = FinForest
                                )
                            )
                        }

                        HorizontalDivider(color = FinCream)

                        // Mode Gelap Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🌙", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Mode Gelap", fontSize = 15.sp, color = FinForest, fontWeight = FontWeight.Medium)
                            }
                            Switch(
                                checked = darkMode,
                                onCheckedChange = {
                                    darkMode = it
                                    viewModel.toggleDarkMode(it)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = FinForest
                                )
                            )
                        }

                        HorizontalDivider(color = FinCream)

                        // Budget Alert Threshold
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("⚠️", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Peringatan Budget", fontSize = 15.sp, color = FinForest, fontWeight = FontWeight.Medium)
                            }
                            Text(
                                text = "${viewModel.budgetAlertThreshold}%",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = FinForest
                            )
                        }
                    }
                }

                // Native Feature Info Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = QuickCatat),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📱", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Fitur Biometrik + Push Notification Aktif",
                            color = Color(0xFF123524),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Log Out Button Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = FinCardWhite),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Button(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FinExpense),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text("🚪", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Keluar dari Akun",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(120.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfilScreenPreview() {
    UtsMobileAplikasionTheme {
        ProfilScreen()
    }
}
