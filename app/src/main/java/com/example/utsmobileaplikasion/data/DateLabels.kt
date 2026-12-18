package com.example.utsmobileaplikasion.data

import java.util.Calendar

/**
 * Label tanggal "Hari ini" / "Kemarin" / "N hari lalu" disimpan bersama waktu pembuatan (createdAt),
 * lalu dihitung ulang setiap data dimuat. Tanpa ini, data yang disimpan kemarin tetap berlabel "Hari ini".
 */
object DateLabels {
    private const val DAY = 24L * 60 * 60 * 1000
    private val relative = Regex("^(\\d+) hari lalu$")

    fun isRelative(label: String) = label == "Hari ini" || label == "Kemarin" || relative.matches(label)

    /** Perkiraan waktu pembuatan dari label yang dipilih user (mis. "Kemarin" = 1 hari lalu). */
    fun createdAtFor(label: String, now: Long = System.currentTimeMillis()): Long = when {
        label == "Kemarin" -> now - DAY
        relative.matches(label) -> now - (relative.matchEntire(label)!!.groupValues[1].toLong() * DAY)
        else -> now
    }

    /** Label yang benar untuk ditampilkan sekarang. */
    fun resolve(label: String, createdAt: Long, now: Long = System.currentTimeMillis()): String {
        if (!isRelative(label)) return label
        val days = ((startOfDay(now) - startOfDay(createdAt)) / DAY).toInt()
        return when {
            days <= 0 -> "Hari ini"
            days == 1 -> "Kemarin"
            else -> "$days hari lalu"
        }
    }

    private fun startOfDay(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
