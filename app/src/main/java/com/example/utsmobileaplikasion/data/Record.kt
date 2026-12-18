package com.example.utsmobileaplikasion.data

/** Status sinkronisasi satu baris data lokal. */
object SyncState {
    const val SYNCED = 0
    const val PENDING_UPSERT = 1
    const val PENDING_DELETE = 2
}

/** Jenis data yang disimpan (satu "kind" = satu tabel logis). */
object Kind {
    const val TRANSACTION = "transaction"
    const val BUDGET = "budget"
    const val MATE = "mate"
    const val SPLIT_BILL = "split_bill"
    const val ROUTINE_BILL = "routine_bill"
    const val SETTINGS = "settings"
    const val PROFILE = "profile"

    val LISTS = listOf(TRANSACTION, BUDGET, MATE, SPLIT_BILL, ROUTINE_BILL)
}

/** Satu baris data: sama persis bentuknya di SQLite lokal dan di Firestore. */
data class Record(
    val uid: String,
    val kind: String,
    val id: String,
    val json: String,
    val createdAt: Long,
    val updatedAt: Long,
    val syncState: Int
)
