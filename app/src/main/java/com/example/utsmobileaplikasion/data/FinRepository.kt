package com.example.utsmobileaplikasion.data

import android.content.Context
import com.example.utsmobileaplikasion.data.local.LocalDb
import com.example.utsmobileaplikasion.data.remote.RemoteDataSource
import com.example.utsmobileaplikasion.data.remote.RemoteRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Repository offline-first.
 *  - Menulis: selalu ke SQLite lokal dulu (jalan tanpa internet), ditandai "pending".
 *  - Membaca: selalu dari SQLite lokal.
 *  - sync(): kirim semua yang pending ke Firestore, lalu tarik perubahan dari server.
 *
 * Strategi konflik: last-write-wins (updated_at terbaru menang). Id = UUID dan id dokumen
 * deterministik, jadi sync berulang tidak membuat data ganda.
 */
class FinRepository private constructor(context: Context) {
    private val local = LocalDb.get(context)
    private val remote = RemoteDataSource()
    private val syncMutex = Mutex()

    private val _changes = MutableStateFlow(0)
    /** Naik 1 setiap kali sync mengubah data lokal; ViewModel memuat ulang daftar saat ini berubah. */
    val changes: StateFlow<Int> = _changes

    fun load(uid: String, kind: String): List<Record> = local.list(uid, kind)

    fun save(uid: String, kind: String, id: String, json: String, createdAt: Long?) {
        local.upsertLocal(uid, kind, id, json, createdAt, System.currentTimeMillis())
    }

    fun remove(uid: String, kind: String, id: String) {
        local.markDeleted(uid, kind, id, System.currentTimeMillis())
    }

    fun pendingCount(uid: String): Int = local.pendingCount(uid)

    /** Lempar exception kalau gagal (mis. offline) supaya WorkManager mencoba lagi. */
    suspend fun sync(uid: String) = syncMutex.withLock {
        // 1) PUSH: kirim perubahan yang antre.
        for (r in local.pending(uid)) {
            if (r.syncState == SyncState.PENDING_DELETE) {
                remote.delete(uid, r.kind, r.id)
            } else {
                remote.upsert(uid, RemoteRecord(r.kind, r.id, r.json, r.createdAt, r.updatedAt))
            }
            local.markSynced(r)
        }
        // 2) PULL: ambil kondisi terbaru dari server.
        val remoteRecords = remote.fetchAll(uid)
        var changed = false
        for (rr in remoteRecords) {
            if (local.applyRemote(uid, rr.kind, rr.id, rr.json, rr.createdAt, rr.updatedAt)) changed = true
        }
        val keys = remoteRecords.map { "${it.kind}::${it.id}" }.toSet()
        if (local.removeSyncedNotIn(uid, keys)) changed = true
        if (changed) _changes.value = _changes.value + 1
        Unit
    }

    /** Dipanggil setelah sync selesai agar status "menunggu" di UI ikut diperbarui. */
    fun notifyChanged() { _changes.value = _changes.value + 1 }

    companion object {
        @Volatile private var instance: FinRepository? = null
        fun get(context: Context): FinRepository =
            instance ?: synchronized(this) {
                instance ?: FinRepository(context.applicationContext).also { instance = it }
            }
    }
}
