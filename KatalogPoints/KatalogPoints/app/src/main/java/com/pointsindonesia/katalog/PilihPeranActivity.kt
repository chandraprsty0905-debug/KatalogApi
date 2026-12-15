package com.pointsindonesia.katalog

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Layar pilihan peran. Dibuka dari tautan "Masuk sebagai Admin" di halaman Profil
class PilihPeranActivity : AppCompatActivity() {

    companion object {
        // Dibuka dari halaman Profil
        fun buka(context: Context) {
            context.startActivity(Intent(context, PilihPeranActivity::class.java))
        }

        // Kembali ke mode tamu (Beranda), dipakai setelah Keluar atau saat sesi admin berakhir.
        // Namanya dipertahankan supaya layar admin lain tidak perlu diubah
        fun bukaBaru(context: Context) {
            val i = Intent(context, MainActivity::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            context.startActivity(i)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_pilih_peran)

        // ===== Inset status bar dan navigasi =====
        val header = findViewById<View>(R.id.headerPeran)
        val isi = findViewById<View>(R.id.isiPeran)
        val atasAwal = header.paddingTop
        val bawahAwal = isi.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.rootPeran)) { _, insets ->
            val bar = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            header.setPadding(
                header.paddingLeft, atasAwal + bar.top,
                header.paddingRight, header.paddingBottom
            )
            isi.setPadding(isi.paddingLeft, isi.paddingTop, isi.paddingRight, bawahAwal + bar.bottom)
            insets
        }

        // Tamu: tutup layar ini, kembali ke halaman Profil
        findViewById<View>(R.id.btnPeranTamu).setOnClickListener { finish() }

        findViewById<View>(R.id.btnPeranAdmin).setOnClickListener {
            LoginAdminActivity.buka(this)
        }
    }
}
