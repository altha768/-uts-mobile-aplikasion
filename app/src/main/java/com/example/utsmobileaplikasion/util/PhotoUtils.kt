package com.example.utsmobileaplikasion.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File

object PhotoUtils {
    const val IMAGE_PREFIX = "img:"
    private const val MAX_SIDE = 384

    /** Uri kosong di cache untuk diisi aplikasi kamera. */
    fun newCameraUri(context: Context): Uri {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File.createTempFile("profile_", ".jpg", dir)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    /**
     * Baca foto dari kamera/galeri, putar sesuai EXIF, potong persegi, perkecil ke 384px,
     * lalu jadikan teks Base64 (JPEG) supaya kecil dan bisa disimpan di database.
     * Return null kalau gagal.
     */
    fun toStoredPhoto(context: Context, uri: Uri): String? = try {
        val resolver = context.contentResolver

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= MAX_SIDE * 2 && bounds.outHeight / (sample * 2) >= MAX_SIDE * 2) sample *= 2

        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        if (decoded == null) null else {
            val orientation = resolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL
            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            val rotated = if (degrees != 0f) {
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, Matrix().apply { postRotate(degrees) }, true)
            } else decoded

            val side = minOf(rotated.width, rotated.height)
            val square = Bitmap.createBitmap(rotated, (rotated.width - side) / 2, (rotated.height - side) / 2, side, side)
            val scaled = Bitmap.createScaledBitmap(square, MAX_SIDE.coerceAtMost(side), MAX_SIDE.coerceAtMost(side), true)

            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 80, out)
            IMAGE_PREFIX + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }
    } catch (e: Exception) {
        null
    } finally {
        // Foto sementara dari kamera tidak perlu disimpan.
        try {
            if (uri.authority == "${context.packageName}.fileprovider") {
                File(context.cacheDir, "camera").listFiles()?.forEach { it.delete() }
            }
        } catch (_: Exception) { }
    }

    fun isImage(photo: String?): Boolean = photo != null && photo.startsWith(IMAGE_PREFIX)

    fun decode(photo: String): ImageBitmap? = try {
        val bytes = Base64.decode(photo.removePrefix(IMAGE_PREFIX), Base64.NO_WRAP)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}
