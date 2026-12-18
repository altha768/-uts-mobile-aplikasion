package com.example.utsmobileaplikasion.data.sync

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.utsmobileaplikasion.data.FinRepository
import com.example.utsmobileaplikasion.util.FirebaseGuard
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.TimeUnit

/**
 * Worker sinkronisasi. Karena diberi constraint CONNECTED, WorkManager otomatis
 * menjalankannya begitu internet kembali - user tidak perlu menekan tombol apa pun.
 */
class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        if (!FirebaseGuard.isReady(applicationContext)) return Result.success()
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return Result.success()
        val repo = FinRepository.get(applicationContext)
        return try {
            repo.sync(uid)
            repo.notifyChanged()
            Result.success()
        } catch (e: Exception) {
            Log.w("SyncWorker", "Sync gagal, akan dicoba lagi: ${e.message}")
            Result.retry()
        }
    }
}

object SyncScheduler {
    private const val ONE_TIME = "finmates_sync_now"
    private const val PERIODIC = "finmates_sync_periodic"

    private val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /** Antrekan sync segera; jalan otomatis saat ada internet. */
    fun enqueue(context: Context) {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(ONE_TIME, ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }

    /** Jaring pengaman: sync berkala tiap 15 menit walau aplikasi tidak dibuka. */
    fun schedulePeriodic(context: Context) {
        val request = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP, request)
    }
}
