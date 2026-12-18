package com.example.utsmobileaplikasion.util

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/** Pembungkus BiometricPrompt (sidik jari / biometrik bawaan HP). */
object BiometricHelper {
    private const val AUTH = BiometricManager.Authenticators.BIOMETRIC_WEAK

    /** Null kalau biometrik siap dipakai, selain itu berisi alasan yang bisa ditampilkan ke user. */
    fun unavailableReason(context: Context): String? =
        when (BiometricManager.from(context).canAuthenticate(AUTH)) {
            BiometricManager.BIOMETRIC_SUCCESS -> null
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                "Perangkat ini tidak punya sensor sidik jari."
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                "Sensor sidik jari sedang tidak bisa dipakai. Coba lagi nanti."
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                "Belum ada sidik jari terdaftar. Tambahkan dulu di Pengaturan HP > Keamanan."
            else -> "Biometrik tidak tersedia di perangkat ini."
        }

    fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val reason = unavailableReason(activity)
        if (reason != null) {
            onError(reason)
            return
        }
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    // Dibatalkan sendiri oleh user: tidak perlu menampilkan error.
                    if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                        errorCode != BiometricPrompt.ERROR_CANCELED
                    ) {
                        onError(errString.toString())
                    }
                }
                // onAuthenticationFailed: sidik jari tidak cocok, sistem otomatis mengizinkan coba lagi.
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("Batal")
            .setAllowedAuthenticators(AUTH)
            .build()
        prompt.authenticate(info)
    }
}
