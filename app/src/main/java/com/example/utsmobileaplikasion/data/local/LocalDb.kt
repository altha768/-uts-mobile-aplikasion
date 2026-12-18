package com.example.utsmobileaplikasion.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.utsmobileaplikasion.data.Record
import com.example.utsmobileaplikasion.data.SyncState

/**
 * Database lokal (SQLite) = sumber data utama (single source of truth).
 * UI selalu membaca dari sini; Firestore hanya cermin yang disinkronkan.
 *
 * Kolom sync_state:
 *  0 = sudah sinkron, 1 = menunggu dikirim (create/update), 2 = menunggu dihapus di server.
 */
class LocalDb private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE records (
                uid TEXT NOT NULL,
                kind TEXT NOT NULL,
                id TEXT NOT NULL,
                json TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                sync_state INTEGER NOT NULL DEFAULT 1,
                PRIMARY KEY (uid, kind, id)
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_records_sync ON records (uid, sync_state)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS records")
        onCreate(db)
    }

    private fun Cursor.toRecord() = Record(
        uid = getString(0),
        kind = getString(1),
        id = getString(2),
        json = getString(3),
        createdAt = getLong(4),
        updatedAt = getLong(5),
        syncState = getInt(6)
    )

    private val columns = arrayOf("uid", "kind", "id", "json", "created_at", "updated_at", "sync_state")

    /** Semua data satu jenis milik user ini, kecuali yang sudah ditandai hapus. Terbaru di atas. */
    @Synchronized
    fun list(uid: String, kind: String): List<Record> {
        val out = mutableListOf<Record>()
        readableDatabase.query(
            "records", columns,
            "uid = ? AND kind = ? AND sync_state != ?",
            arrayOf(uid, kind, SyncState.PENDING_DELETE.toString()),
            null, null, "created_at DESC, updated_at DESC"
        ).use { c -> while (c.moveToNext()) out.add(c.toRecord()) }
        return out
    }

    @Synchronized
    fun get(uid: String, kind: String, id: String): Record? =
        readableDatabase.query(
            "records", columns, "uid = ? AND kind = ? AND id = ?",
            arrayOf(uid, kind, id), null, null, null
        ).use { c -> if (c.moveToFirst()) c.toRecord() else null }

    /**
     * Simpan perubahan buatan user (create/update). Selalu ditandai PENDING_UPSERT.
     * createdAt = null berarti pertahankan createdAt lama (kalau baris sudah ada).
     */
    @Synchronized
    fun upsertLocal(uid: String, kind: String, id: String, json: String, createdAt: Long?, now: Long): Record {
        val existing = get(uid, kind, id)
        val created = createdAt ?: existing?.createdAt ?: now
        val values = ContentValues().apply {
            put("uid", uid); put("kind", kind); put("id", id); put("json", json)
            put("created_at", created); put("updated_at", now)
            put("sync_state", SyncState.PENDING_UPSERT)
        }
        writableDatabase.insertWithOnConflict("records", null, values, SQLiteDatabase.CONFLICT_REPLACE)
        return Record(uid, kind, id, json, created, now, SyncState.PENDING_UPSERT)
    }

    /** Hapus buatan user: baris ditandai dulu, baru benar-benar dibuang setelah server menghapusnya. */
    @Synchronized
    fun markDeleted(uid: String, kind: String, id: String, now: Long) {
        val values = ContentValues().apply {
            put("sync_state", SyncState.PENDING_DELETE)
            put("updated_at", now)
        }
        writableDatabase.update("records", values, "uid = ? AND kind = ? AND id = ?", arrayOf(uid, kind, id))
    }

    @Synchronized
    fun pending(uid: String): List<Record> {
        val out = mutableListOf<Record>()
        readableDatabase.query(
            "records", columns, "uid = ? AND sync_state != ?",
            arrayOf(uid, SyncState.SYNCED.toString()), null, null, "updated_at ASC"
        ).use { c -> while (c.moveToNext()) out.add(c.toRecord()) }
        return out
    }

    @Synchronized
    fun pendingCount(uid: String): Int =
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM records WHERE uid = ? AND sync_state != 0", arrayOf(uid)
        ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }

    /**
     * Dipanggil setelah server menerima perubahan. Hanya menandai selesai kalau baris
     * belum diubah lagi oleh user selama proses kirim (updated_at masih sama).
     */
    @Synchronized
    fun markSynced(record: Record) {
        if (record.syncState == SyncState.PENDING_DELETE) {
            writableDatabase.delete(
                "records",
                "uid = ? AND kind = ? AND id = ? AND sync_state = ? AND updated_at = ?",
                arrayOf(record.uid, record.kind, record.id, SyncState.PENDING_DELETE.toString(), record.updatedAt.toString())
            )
        } else {
            val values = ContentValues().apply { put("sync_state", SyncState.SYNCED) }
            writableDatabase.update(
                "records", values,
                "uid = ? AND kind = ? AND id = ? AND updated_at = ?",
                arrayOf(record.uid, record.kind, record.id, record.updatedAt.toString())
            )
        }
    }

    /**
     * Terapkan data dari server. Strategi konflik: last-write-wins berdasarkan updated_at.
     * Kalau data lokal masih menunggu dikirim dan lebih baru/sama, data server diabaikan.
     * Return true kalau ada baris yang berubah.
     */
    @Synchronized
    fun applyRemote(uid: String, kind: String, id: String, json: String, createdAt: Long, updatedAt: Long): Boolean {
        val local = get(uid, kind, id)
        if (local != null && local.syncState != SyncState.SYNCED && local.updatedAt >= updatedAt) return false
        if (local != null && local.syncState == SyncState.SYNCED && local.updatedAt == updatedAt && local.json == json) return false
        val values = ContentValues().apply {
            put("uid", uid); put("kind", kind); put("id", id); put("json", json)
            put("created_at", createdAt); put("updated_at", updatedAt)
            put("sync_state", SyncState.SYNCED)
        }
        writableDatabase.insertWithOnConflict("records", null, values, SQLiteDatabase.CONFLICT_REPLACE)
        return true
    }

    /** Baris yang sudah sinkron tapi hilang di server = dihapus dari perangkat lain. */
    @Synchronized
    fun removeSyncedNotIn(uid: String, remoteKeys: Set<String>): Boolean {
        var changed = false
        val toDelete = mutableListOf<Pair<String, String>>()
        readableDatabase.query(
            "records", arrayOf("kind", "id"), "uid = ? AND sync_state = ?",
            arrayOf(uid, SyncState.SYNCED.toString()), null, null, null
        ).use { c ->
            while (c.moveToNext()) {
                val kind = c.getString(0); val id = c.getString(1)
                if ("$kind::$id" !in remoteKeys) toDelete.add(kind to id)
            }
        }
        toDelete.forEach { (kind, id) ->
            writableDatabase.delete("records", "uid = ? AND kind = ? AND id = ?", arrayOf(uid, kind, id))
            changed = true
        }
        return changed
    }

    companion object {
        private const val DB_NAME = "finmates.db"
        private const val DB_VERSION = 1

        @Volatile private var instance: LocalDb? = null

        fun get(context: Context): LocalDb =
            instance ?: synchronized(this) {
                instance ?: LocalDb(context).also { instance = it }
            }
    }
}
