package com.pointsindonesia.katalog

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Pembantu tampilan pesanan untuk layar admin
object PesananUi {

    val DAFTAR_STATUS = listOf("baru", "diproses", "selesai", "dibatalkan")

    // Mengembalikan label, warna latar, dan warna teks
    fun gayaStatus(status: String): Triple<String, Int, Int> = when (status) {
        "baru" -> Triple("Baru", 0xFFE8F0FE.toInt(), 0xFF0D52DC.toInt())
        "diproses" -> Triple("Diproses", 0xFFFFF8E1.toInt(), 0xFF8A5A00.toInt())
        "selesai" -> Triple("Selesai", 0xFFE8F5E9.toInt(), 0xFF2E7D32.toInt())
        "dibatalkan" -> Triple("Dibatalkan", 0xFFFDECEA.toInt(), 0xFFC62828.toInt())
        else -> Triple(status.replaceFirstChar { it.uppercase() }, 0xFFF1F3F6.toInt(), 0xFF8A94A6.toInt())
    }

    fun keteranganStatus(status: String): String = when (status) {
        "baru" -> "Pesanan baru masuk, belum diproses"
        "diproses" -> "Sedang dikerjakan"
        "selesai" -> "Pesanan sudah selesai"
        "dibatalkan" -> "Pesanan dibatalkan"
        else -> ""
    }

    // Contoh masukan dari server: 2026-12-05T15:28:18+00:00
    fun bacaWaktuServer(teks: String?): Long? {
        if (teks.isNullOrBlank()) return null
        return try {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).parse(teks)?.time
        } catch (e: Exception) {
            null
        }
    }

    // Jam selalu ditampilkan dalam WITA (UTC+8)
    fun formatWita(ms: Long): String {
        val format = SimpleDateFormat("d MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID"))
        format.timeZone = TimeZone.getTimeZone("GMT+08:00")
        return format.format(Date(ms)) + " WITA"
    }
}