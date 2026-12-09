package com.pointsindonesia.katalog

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

// Membuka WhatsApp admin dengan teks otomatis
object WaHelper {
    const val NOMOR_ADMIN_1 = "6282128787270"
    const val NOMOR_ADMIN_2 = "6282355534970"

    fun buka(context: Context, pesan: String, nomor: String = NOMOR_ADMIN_1) {
        val url = "https://wa.me/$nomor?text=" + Uri.encode(pesan)
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(context, "Tidak dapat membuka WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }
}