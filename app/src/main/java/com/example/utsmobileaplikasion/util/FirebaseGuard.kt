package com.example.utsmobileaplikasion.util

import android.content.Context
import com.google.firebase.FirebaseApp

object FirebaseGuard {
    /** False kalau google-services.json belum dipasang (Firebase belum terinisialisasi). */
    fun isReady(context: Context): Boolean =
        try {
            FirebaseApp.getApps(context.applicationContext).isNotEmpty()
        } catch (e: Exception) {
            false
        }

    const val NOT_CONFIGURED_MESSAGE =
        "Firebase belum disiapkan. Letakkan google-services.json di folder app/ lalu build ulang (lihat PANDUAN_SETUP.md)."
}
