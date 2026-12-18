package com.example.utsmobileaplikasion.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

/** DTO satu dokumen di Firestore: users/{uid}/records/{kind__id}. */
data class RemoteRecord(
    val kind: String,
    val id: String,
    val json: String,
    val createdAt: Long,
    val updatedAt: Long
)

/**
 * Sumber data online (Firestore). Mendukung Create/Update (set), Read (get), dan Delete.
 * Id dokumen = "kind__id" (id berupa UUID), jadi mengirim ulang data yang sama tidak membuat duplikat.
 */
class RemoteDataSource {
    private val db get() = FirebaseFirestore.getInstance()

    private fun col(uid: String) = db.collection("users").document(uid).collection("records")
    private fun docId(kind: String, id: String) = "${kind}__$id"

    suspend fun upsert(uid: String, record: RemoteRecord) {
        val data = hashMapOf<String, Any>(
            "kind" to record.kind,
            "id" to record.id,
            "json" to record.json,
            "createdAt" to record.createdAt,
            "updatedAt" to record.updatedAt
        )
        col(uid).document(docId(record.kind, record.id)).set(data).await()
    }

    suspend fun delete(uid: String, kind: String, id: String) {
        col(uid).document(docId(kind, id)).delete().await()
    }

    /** Baca dari server (bukan cache), supaya gagal bila offline dan sync diulang nanti. */
    suspend fun fetchAll(uid: String): List<RemoteRecord> {
        val snapshot = col(uid).get(Source.SERVER).await()
        return snapshot.documents.mapNotNull { d ->
            val kind = d.getString("kind") ?: return@mapNotNull null
            val id = d.getString("id") ?: return@mapNotNull null
            val json = d.getString("json") ?: return@mapNotNull null
            RemoteRecord(
                kind = kind,
                id = id,
                json = json,
                createdAt = d.getLong("createdAt") ?: 0L,
                updatedAt = d.getLong("updatedAt") ?: 0L
            )
        }
    }
}
