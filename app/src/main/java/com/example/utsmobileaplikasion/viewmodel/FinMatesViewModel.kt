package com.example.utsmobileaplikasion.viewmodel

import android.app.Application
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.utsmobileaplikasion.data.Codec
import com.example.utsmobileaplikasion.data.DateLabels
import com.example.utsmobileaplikasion.data.FinRepository
import com.example.utsmobileaplikasion.data.Kind
import com.example.utsmobileaplikasion.data.sync.SyncScheduler
import com.example.utsmobileaplikasion.model.BudgetItem
import com.example.utsmobileaplikasion.model.MateItem
import com.example.utsmobileaplikasion.model.RoutineBillItem
import com.example.utsmobileaplikasion.model.TransactionItem
import com.example.utsmobileaplikasion.model.TransactionType
import com.example.utsmobileaplikasion.util.FirebaseGuard
import com.example.utsmobileaplikasion.util.PhotoUtils
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class SplitBillItemModel(
    val id: String,
    val title: String,
    val totalAmount: Double,
    val splitCategory: String, // "Bagi rata" or "Custom"
    val friendName: String,
    val userAmount: Double,
    val friendAmount: Double,
    val description: String,
    val date: String
)

/**
 * ViewModel aplikasi. Semua data dibaca/ditulis lewat [FinRepository] (SQLite lokal = sumber data utama)
 * dan disinkronkan otomatis ke Firestore oleh WorkManager. State di sini hanya cermin dari database lokal.
 */
class FinMatesViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application
    private val repo = FinRepository.get(app)
    private val firebaseReady = FirebaseGuard.isReady(app)
    private val auth: FirebaseAuth? get() = if (firebaseReady) FirebaseAuth.getInstance() else null

    private var uid: String? = null
    private var university: String = ""

    // ---------- Data (cermin database lokal) ----------
    var transactions = mutableStateOf(mutableListOf<TransactionItem>())
        private set

    var budgets = mutableStateOf(mutableListOf<BudgetItem>())
        private set

    var mates = mutableStateOf(mutableListOf<MateItem>())
        private set

    var splitBills = mutableStateOf(mutableListOf<SplitBillItemModel>())
        private set

    var routineBills = mutableStateOf(mutableListOf<RoutineBillItem>())
        private set

    var targetMateId by mutableStateOf<String?>(null)

    // ---------- Akun & pengaturan ----------
    var hasSavedSession by mutableStateOf(false)
        private set

    var currentUserEmail by mutableStateOf("")
        private set

    var currentUserName by mutableStateOf("")
        private set

    var userProfilePhoto by mutableStateOf<String?>(null)
        private set

    var isBiometricEnabled by mutableStateOf(false)
        private set

    var isNotificationEnabled by mutableStateOf(true)
        private set

    var budgetAlertThreshold by mutableStateOf(90)
        private set

    var isDarkModeEnabled by mutableStateOf(false)
        private set

    var lastNotificationMessage by mutableStateOf<String?>(null)
        private set

    // ---------- Status sinkronisasi ----------
    var isOnline by mutableStateOf(false)
        private set

    var pendingCount by mutableIntStateOf(0)
        private set

    /** 0 = tersinkron, 1 = menunggu sinkron, 2 = offline. */
    val syncStatusCode: Int
        get() = when {
            !isOnline -> 2
            pendingCount > 0 -> 1
            else -> 0
        }

    val syncStatusLabel: String
        get() = when (syncStatusCode) {
            2 -> if (pendingCount > 0) "Offline · $pendingCount menunggu sinkron" else "Offline"
            1 -> "Menyinkronkan · $pendingCount perubahan"
            else -> "Tersinkron"
        }

    // ---------- Antrean operasi database ----------
    // Semua tulis + muat ulang dijalankan berurutan di satu coroutine supaya tidak saling menimpa.
    private val ops = Channel<suspend () -> Unit>(Channel.UNLIMITED)

    private fun enqueue(op: suspend () -> Unit) {
        ops.trySend(op)
    }

    private fun newId(): String = UUID.randomUUID().toString()

    private fun persist(kind: String, id: String, json: String, createdAt: Long? = null) {
        val u = uid ?: return
        enqueue {
            repo.save(u, kind, id, json, createdAt)
            refreshPending(u)
            SyncScheduler.enqueue(app)
        }
    }

    private fun persistDelete(kind: String, id: String) {
        val u = uid ?: return
        enqueue {
            repo.remove(u, kind, id)
            refreshPending(u)
            SyncScheduler.enqueue(app)
        }
    }

    private suspend fun refreshPending(u: String) {
        val count = repo.pendingCount(u)
        withContext(Dispatchers.Main) { if (uid == u) pendingCount = count }
    }

    private suspend fun reload() {
        val u = uid ?: return
        val tx = repo.load(u, Kind.TRANSACTION).mapNotNull { Codec.decodeTransaction(it) }
        val bu = repo.load(u, Kind.BUDGET).mapNotNull { Codec.decodeBudget(it) }
        val ma = repo.load(u, Kind.MATE).mapNotNull { Codec.decodeMate(it) }
        val sp = repo.load(u, Kind.SPLIT_BILL).mapNotNull { Codec.decodeSplitBill(it) }
        val rb = repo.load(u, Kind.ROUTINE_BILL).mapNotNull { Codec.decodeRoutineBill(it) }
        val settings = repo.load(u, Kind.SETTINGS).firstOrNull()?.let { Codec.decodeSettings(it) }
        val profile = repo.load(u, Kind.PROFILE).firstOrNull()?.let { Codec.decodeProfile(it) }
        val pending = repo.pendingCount(u)
        withContext(Dispatchers.Main) {
            if (uid != u) return@withContext // user berganti saat memuat
            transactions.value = tx.toMutableList()
            budgets.value = bu.toMutableList()
            mates.value = ma.toMutableList()
            splitBills.value = sp.toMutableList()
            routineBills.value = rb.toMutableList()
            if (settings != null) {
                isBiometricEnabled = settings.biometric
                isNotificationEnabled = settings.notification
                budgetAlertThreshold = settings.threshold
                isDarkModeEnabled = settings.darkMode
            }
            if (profile != null) {
                if (profile.name.isNotBlank()) currentUserName = profile.name
                university = profile.university
                userProfilePhoto = profile.photo
            }
            pendingCount = pending
        }
    }

    // ---------- Sesi / autentikasi (Firebase Auth) ----------
    private fun fallbackName(email: String): String {
        val part = email.substringBefore("@").replaceFirstChar { it.uppercase() }
        return if (part.isNotBlank()) part else "User"
    }

    private fun resetState() {
        transactions.value = mutableListOf()
        budgets.value = mutableListOf()
        mates.value = mutableListOf()
        splitBills.value = mutableListOf()
        routineBills.value = mutableListOf()
        currentUserEmail = ""
        currentUserName = ""
        userProfilePhoto = null
        university = ""
        isBiometricEnabled = false
        isNotificationEnabled = true
        budgetAlertThreshold = 90
        pendingCount = 0
        targetMateId = null
        lastNotificationMessage = null
    }

    private fun startSession(newUid: String, email: String, name: String? = null, newUniversity: String = "", isNew: Boolean = false) {
        resetState()
        uid = newUid
        hasSavedSession = true
        currentUserEmail = email
        currentUserName = if (!name.isNullOrBlank()) name else fallbackName(email)
        university = newUniversity
        if (isNew) {
            saveProfile()
            DEFAULT_BUDGETS.forEach { (category, limit) ->
                val item = BudgetItem(newId(), category, 0.0, limit, false)
                budgets.value = (budgets.value + item).toMutableList()
                persist(Kind.BUDGET, item.id, Codec.encode(item))
            }
            persistSettings()
        }
        enqueue { reload() }
        SyncScheduler.enqueue(app)
    }

    /** Daftar akun baru. [onResult] dipanggil dengan null kalau sukses, atau pesan error. */
    fun signUp(name: String, email: String, password: String, newUniversity: String, onResult: (String?) -> Unit) {
        val a = auth
        if (a == null) {
            onResult(FirebaseGuard.NOT_CONFIGURED_MESSAGE)
            return
        }
        viewModelScope.launch {
            try {
                val result = a.createUserWithEmailAndPassword(email, password).await()
                val user = result.user ?: throw IllegalStateException("Akun gagal dibuat")
                startSession(user.uid, user.email ?: email, name, newUniversity, isNew = true)
                onResult(null)
            } catch (e: Exception) {
                onResult(authError(e))
            }
        }
    }

    fun signIn(email: String, password: String, onResult: (String?) -> Unit) {
        val a = auth
        if (a == null) {
            onResult(FirebaseGuard.NOT_CONFIGURED_MESSAGE)
            return
        }
        viewModelScope.launch {
            try {
                val result = a.signInWithEmailAndPassword(email, password).await()
                val user = result.user ?: throw IllegalStateException("Login gagal")
                startSession(user.uid, user.email ?: email)
                onResult(null)
            } catch (e: Exception) {
                onResult(authError(e))
            }
        }
    }

    /** Kirim email reset password lewat Firebase Auth. [onResult] menerima pesan untuk ditampilkan. */
    fun sendPasswordReset(email: String, onResult: (String) -> Unit) {
        val a = auth
        if (a == null) {
            onResult(FirebaseGuard.NOT_CONFIGURED_MESSAGE)
            return
        }
        viewModelScope.launch {
            try {
                a.sendPasswordResetEmail(email).await()
                onResult("Jika $email terdaftar, tautan reset password sudah dikirim. Cek kotak masuk dan folder spam.")
            } catch (e: Exception) {
                onResult(authError(e))
            }
        }
    }

    fun logout() {
        auth?.signOut()
        uid = null
        hasSavedSession = false
        resetState()
    }

    private fun authError(e: Exception): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "Password terlalu lemah, minimal 6 karakter."
        is FirebaseAuthUserCollisionException -> "Email ini sudah terdaftar. Silakan masuk."
        is FirebaseAuthInvalidUserException -> "Akun dengan email ini tidak ditemukan."
        is FirebaseAuthInvalidCredentialsException -> "Email atau password salah."
        is FirebaseNetworkException -> "Tidak ada koneksi internet. Coba lagi saat online."
        is FirebaseTooManyRequestsException -> "Terlalu banyak percobaan. Tunggu sebentar lalu coba lagi."
        else -> "Terjadi kesalahan: ${e.localizedMessage ?: "tidak diketahui"}"
    }

    // ---------- Profil & pengaturan ----------
    private fun saveProfile() {
        persist(Kind.PROFILE, "me", Codec.encode(Codec.Profile(currentUserName, university, userProfilePhoto)))
    }

    private fun persistSettings() {
        persist(
            Kind.SETTINGS, "main",
            Codec.encode(Codec.Settings(isBiometricEnabled, isNotificationEnabled, budgetAlertThreshold, isDarkModeEnabled))
        )
    }

    fun updateUserName(newName: String) {
        if (newName.isNotBlank()) {
            currentUserName = newName
            saveProfile()
        }
    }

    fun updateProfilePhoto(photo: String?) {
        userProfilePhoto = photo
        saveProfile()
    }

    /** Proses foto dari kamera/galeri (perkecil + Base64) lalu simpan sebagai foto profil. */
    fun setProfilePhotoFromUri(uri: Uri, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val photo = withContext(Dispatchers.IO) { PhotoUtils.toStoredPhoto(app, uri) }
            if (photo != null) updateProfilePhoto(photo)
            onDone(photo != null)
        }
    }

    fun updateSettings(biometric: Boolean, notification: Boolean, threshold: Int) {
        isBiometricEnabled = biometric
        isNotificationEnabled = notification
        budgetAlertThreshold = threshold
        persistSettings()
    }

    fun toggleDarkMode(enabled: Boolean) {
        isDarkModeEnabled = enabled
        persistSettings()
    }

    fun clearNotification() {
        lastNotificationMessage = null
    }

    // ---------- Transaksi ----------
    fun addTransaction(title: String, amount: Double, category: String, date: String, type: TransactionType) {
        val item = TransactionItem(newId(), title, amount, category, date, type)
        transactions.value = (listOf(item) + transactions.value).toMutableList()
        persist(Kind.TRANSACTION, item.id, Codec.encode(item), DateLabels.createdAtFor(date))

        if (type == TransactionType.EXPENSE) {
            budgets.value = budgets.value.map { budget ->
                if (budget.categoryName.equals(category, ignoreCase = true)) {
                    val updatedSpent = budget.spent + amount
                    var warning = budget.warningMessage
                    if (budget.limit > 0) {
                        val percentage = (updatedSpent / budget.limit) * 100
                        if (percentage >= budgetAlertThreshold) {
                            warning = "Peringatan: ${budget.categoryName} hampir habis (${percentage.toInt()}%)"
                            if (isNotificationEnabled) {
                                lastNotificationMessage = "Push Notification: Budget ${budget.categoryName} mencapai ${percentage.toInt()}%!"
                            }
                        }
                    }
                    val updated = budget.copy(spent = updatedSpent, warningMessage = warning)
                    persist(Kind.BUDGET, updated.id, Codec.encode(updated))
                    updated
                } else {
                    budget
                }
            }.toMutableList()
        }
    }

    fun deleteTransaction(id: String) {
        val tx = transactions.value.find { it.id == id } ?: return
        transactions.value = transactions.value.filter { it.id != id }.toMutableList()
        persistDelete(Kind.TRANSACTION, id)

        // Mengembalikan pengeluaran yang sudah dihitung ke budget kategorinya.
        if (tx.type == TransactionType.EXPENSE) {
            budgets.value = budgets.value.map { budget ->
                if (budget.categoryName.equals(tx.category, ignoreCase = true)) {
                    val updatedSpent = (budget.spent - tx.amount).coerceAtLeast(0.0)
                    val stillWarn = budget.limit > 0 && (updatedSpent / budget.limit) * 100 >= budgetAlertThreshold
                    val updated = budget.copy(
                        spent = updatedSpent,
                        warningMessage = if (stillWarn) budget.warningMessage else null
                    )
                    persist(Kind.BUDGET, updated.id, Codec.encode(updated))
                    updated
                } else {
                    budget
                }
            }.toMutableList()
        }
    }

    // ---------- Budget ----------
    fun addBudgetCategory(categoryName: String, limit: Double) {
        val item = BudgetItem(newId(), categoryName, 0.0, limit, false)
        budgets.value = (budgets.value + item).toMutableList()
        persist(Kind.BUDGET, item.id, Codec.encode(item))
    }

    fun updateBudgetLimit(budgetId: String, newLimit: Double) {
        budgets.value = budgets.value.map { budget ->
            if (budget.id == budgetId) {
                val percentage = if (newLimit > 0) (budget.spent / newLimit) * 100 else 0.0
                val warning = if (percentage >= budgetAlertThreshold) {
                    "Peringatan: ${budget.categoryName} hampir habis (${percentage.toInt()}%)"
                } else null
                val updated = budget.copy(limit = newLimit, warningMessage = warning)
                persist(Kind.BUDGET, updated.id, Codec.encode(updated))
                updated
            } else {
                budget
            }
        }.toMutableList()
    }

    fun deleteBudgetCategory(budgetId: String) {
        budgets.value = budgets.value.filter { it.id != budgetId }.toMutableList()
        persistDelete(Kind.BUDGET, budgetId)
    }

    // ---------- Mates ----------
    private fun nowText(): String =
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")).format(Date())

    fun payMate(mateId: String) {
        val mate = mates.value.find { it.id == mateId } ?: return
        addTransaction("Bayar Tagihan Mates: ${mate.name.substringBefore(" - ").trim()}", mate.amount, "Mates", "Hari ini", TransactionType.EXPENSE)
        mates.value = mates.value.filter { it.id != mateId }.toMutableList()
        persistDelete(Kind.MATE, mateId)
    }

    fun cancelMateRequest(mateId: String) {
        if (mates.value.none { it.id == mateId }) return
        mates.value = mates.value.filter { it.id != mateId }.toMutableList()
        persistDelete(Kind.MATE, mateId)
    }

    fun addMate(name: String, phone: String, email: String, accountNumber: String, note: String) {
        val item = MateItem(
            id = newId(),
            name = name,
            amount = 0.0,
            isOwedByMe = false,
            activityTitle = "Teman Baru",
            date = nowText(),
            phone = phone,
            email = email,
            accountNumber = accountNumber,
            note = note
        )
        mates.value = (listOf(item) + mates.value).toMutableList()
        persist(Kind.MATE, item.id, Codec.encode(item))
    }

    fun updateMate(id: String, name: String, phone: String, email: String, accountNumber: String, note: String) {
        mates.value = mates.value.map { mate ->
            if (mate.id == id) {
                val updated = mate.copy(name = name, phone = phone, email = email, accountNumber = accountNumber, note = note)
                persist(Kind.MATE, id, Codec.encode(updated))
                updated
            } else mate
        }.toMutableList()
    }

    fun deleteMate(id: String) {
        mates.value = mates.value.filter { it.id != id }.toMutableList()
        persistDelete(Kind.MATE, id)
    }

    // ---------- Split bill ----------
    fun addSplitBill(title: String, totalAmount: Double, splitCount: Int) {
        if (splitCount <= 0) return
        val perPerson = totalAmount / splitCount
        val item = MateItem(
            id = newId(),
            name = "Split Bill: $title",
            amount = perPerson * (splitCount - 1),
            isOwedByMe = false,
            activityTitle = title,
            date = "Hari ini"
        )
        mates.value = (listOf(item) + mates.value).toMutableList()
        persist(Kind.MATE, item.id, Codec.encode(item))
        lastNotificationMessage = "Push Notification: Tagihan baru '$title' dikirim ke $splitCount teman!"
    }

    fun addSplitBillCustom(
        title: String,
        totalAmount: Double,
        splitCategory: String,
        friendName: String,
        userAmount: Double,
        friendAmount: Double,
        description: String
    ) {
        val currentTime = nowText()
        val item = SplitBillItemModel(newId(), title, totalAmount, splitCategory, friendName, userAmount, friendAmount, description, currentTime)
        splitBills.value = (listOf(item) + splitBills.value).toMutableList()
        persist(Kind.SPLIT_BILL, item.id, Codec.encode(item))

        addTransaction("Split Bill: $title ($friendName)", totalAmount, "Split Bill", currentTime, TransactionType.EXPENSE)
        lastNotificationMessage = "Push Notification: Split Bill '$title' berhasil dibuat dengan $friendName!"
    }

    fun deleteSplitBill(id: String) {
        splitBills.value = splitBills.value.filter { it.id != id }.toMutableList()
        persistDelete(Kind.SPLIT_BILL, id)
    }

    // ---------- Tagihan & rutin ----------
    fun addRoutineBill(title: String, amount: Double, dueDate: String, categoryType: String) {
        // Tagihan baru hanya dicatat sebagai pengeluaran saat dibayar (payRoutineBill),
        // supaya tidak terhitung dua kali.
        val item = RoutineBillItem(newId(), title, amount, dueDate, categoryType, false)
        routineBills.value = (routineBills.value + item).toMutableList()
        persist(Kind.ROUTINE_BILL, item.id, Codec.encode(item))
    }

    fun updateRoutineBill(id: String, title: String, amount: Double, dueDate: String, categoryType: String) {
        routineBills.value = routineBills.value.map {
            if (it.id == id) {
                val updated = it.copy(title = title, amount = amount, dueDate = dueDate, categoryType = categoryType)
                persist(Kind.ROUTINE_BILL, id, Codec.encode(updated))
                updated
            } else it
        }.toMutableList()
    }

    fun deleteRoutineBill(id: String) {
        routineBills.value = routineBills.value.filter { it.id != id }.toMutableList()
        persistDelete(Kind.ROUTINE_BILL, id)
    }

    fun payRoutineBill(id: String) {
        val bill = routineBills.value.find { it.id == id } ?: return
        if (bill.isPaid) return
        val paid = bill.copy(isPaid = true)
        routineBills.value = routineBills.value.map { if (it.id == id) paid else it }.toMutableList()
        persist(Kind.ROUTINE_BILL, id, Codec.encode(paid))
        addTransaction("Bayar ${bill.title}", bill.amount, bill.categoryType, "Hari ini", TransactionType.EXPENSE)
    }

    // ---------- Jaringan ----------
    private val connectivity = app.getSystemService(ConnectivityManager::class.java)

    private fun currentlyOnline(): Boolean {
        val cm = connectivity ?: return false
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            // Internet kembali: sinkron otomatis, tanpa tombol.
            viewModelScope.launch {
                isOnline = true
                if (uid != null) SyncScheduler.enqueue(app)
            }
        }

        override fun onLost(network: Network) {
            viewModelScope.launch { isOnline = currentlyOnline() }
        }
    }

    init {
        isOnline = currentlyOnline()

        viewModelScope.launch(Dispatchers.IO) {
            for (op in ops) {
                try {
                    op()
                } catch (e: Exception) {
                    Log.e(TAG, "Operasi database gagal", e)
                }
            }
        }

        // Setiap sync mengubah data lokal -> muat ulang tampilan.
        viewModelScope.launch {
            repo.changes.collect { enqueue { reload() } }
        }

        try {
            connectivity?.registerDefaultNetworkCallback(networkCallback)
        } catch (e: Exception) {
            Log.w(TAG, "Tidak bisa memantau jaringan: ${e.message}")
        }

        if (firebaseReady) {
            SyncScheduler.schedulePeriodic(app)
            // Sesi Firebase tersimpan otomatis: pengguna tetap masuk setelah aplikasi dibuka ulang.
            auth?.currentUser?.let { user ->
                startSession(user.uid, user.email ?: "")
            }
        }
    }

    override fun onCleared() {
        try {
            connectivity?.unregisterNetworkCallback(networkCallback)
        } catch (_: Exception) { }
        ops.close()
        super.onCleared()
    }

    companion object {
        private const val TAG = "FinMatesViewModel"

        /** Budget awal untuk akun baru. */
        private val DEFAULT_BUDGETS = listOf(
            "Makan" to 900000.0,
            "Transport" to 300000.0,
            "Hiburan" to 300000.0,
            "Kos" to 1500000.0
        )
    }
}
