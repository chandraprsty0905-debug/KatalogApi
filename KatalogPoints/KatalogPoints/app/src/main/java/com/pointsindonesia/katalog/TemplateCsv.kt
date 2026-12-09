package com.pointsindonesia.katalog

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

// Membuat file template daftar nama: satu baris per pcs, kolom ukuran terisi otomatis
object TemplateCsv {

    fun buat(
        context: Context,
        pemesan: String,
        produk: String,
        ukuran: Map<String, Int>,
        kolom: List<String>
    ): Uri? {
        return try {
            val folder = File(context.cacheDir, "template")
            folder.mkdirs()
            val berkas = File(folder, "template_nama_${bersihkan(pemesan)}.csv")

            val sb = StringBuilder()
            sb.append('\uFEFF') // penanda UTF-8 supaya Excel membaca huruf dengan benar
            baris(sb, listOf("TEMPLATE DAFTAR NAMA - POINTS INDONESIA"))
            baris(sb, listOf("Pemesan", pemesan.ifBlank { "-" }))
            baris(sb, listOf("Produk", produk))
            baris(
                sb, listOf(
                    "Petunjuk",
                    "Isi kolom nama/nomor. Kalau sama untuk semua orang, cukup isi 1 baris saja. Jangan ubah kolom Ukuran."
                )
            )
            sb.append("\r\n")
            baris(sb, listOf("No", "Ukuran") + kolom)

            var no = 1
            for ((u, jumlah) in ukuran) {
                for (i in 1..jumlah) {
                    baris(sb, listOf(no.toString(), u) + kolom.map { "" })
                    no++
                }
            }

            berkas.writeText(sb.toString(), Charsets.UTF_8)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", berkas)
        } catch (e: Exception) {
            null
        }
    }

    // Pemisah titik koma, cocok untuk Excel dengan pengaturan Indonesia
    private fun baris(sb: StringBuilder, isi: List<String>) {
        sb.append(isi.joinToString(";") { escape(it) }).append("\r\n")
    }

    private fun escape(s: String): String {
        val perlu = s.any { it == ';' || it == '"' || it == '\n' || it == '\r' }
        return if (perlu) "\"" + s.replace("\"", "\"\"") + "\"" else s
    }

    private fun bersihkan(nama: String): String =
        nama.trim().lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifEmpty { "pesanan" }
            .take(30)
}