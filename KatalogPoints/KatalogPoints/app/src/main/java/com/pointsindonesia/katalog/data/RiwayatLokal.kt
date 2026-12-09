package com.pointsindonesia.katalog.data

import android.content.Context

// Menyimpan kode pesanan di HP (terbaru di depan) beserta waktu pemesanannya
object RiwayatLokal {

    private const val BERKAS = "riwayat_pesanan"
    private const val KUNCI = "daftar_kode"
    private const val KUNCI_WAKTU = "waktu_kode"
    private const val MAKSIMAL = 50

    fun semua(context: Context): List<String> {
        val teks = context.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)
            .getString(KUNCI, "") ?: ""
        return teks.split(",").filter { it.isNotBlank() }
    }

    fun simpan(context: Context, kode: String) {
        val baru = (listOf(kode) + semua(context).filter { it != kode }).take(MAKSIMAL)

        // Waktu pesanan dicatat saat tersimpan; waktu milik kode yang sudah terbuang ikut dibuang
        val waktu = semuaWaktu(context).toMutableMap()
        waktu[kode] = System.currentTimeMillis()
        val bersih = waktu.filterKeys { it in baru }

        context.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)
            .edit()
            .putString(KUNCI, baru.joinToString(","))
            .putString(KUNCI_WAKTU, bersih.entries.joinToString(",") { "${it.key}:${it.value}" })
            .apply()
    }

    // Waktu pemesanan (milidetik) yang dicatat di HP, atau null untuk kode lama
    fun waktu(context: Context, kode: String): Long? = semuaWaktu(context)[kode]

    private fun semuaWaktu(context: Context): Map<String, Long> {
        val teks = context.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)
            .getString(KUNCI_WAKTU, "") ?: ""
        return teks.split(",").mapNotNull { s ->
            val bagian = s.split(":")
            if (bagian.size == 2) bagian[1].toLongOrNull()?.let { bagian[0] to it } else null
        }.toMap()
    }
}