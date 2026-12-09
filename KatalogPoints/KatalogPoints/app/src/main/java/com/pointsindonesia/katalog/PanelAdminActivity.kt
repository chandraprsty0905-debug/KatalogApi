package com.pointsindonesia.katalog

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.pointsindonesia.katalog.data.AdminSesi

// Pintu masuk semua fitur pengelolaan. Menu baru cukup ditambahkan di daftar "menu"
class PanelAdminActivity : AppCompatActivity() {

    companion object {
        fun buka(context: Context) {
            context.startActivity(Intent(context, PanelAdminActivity::class.java))
        }
    }

    private class MenuAdmin(val judul: String, val deskripsi: String, val aksi: () -> Unit)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Hanya admin yang boleh di sini
        if (!AdminSesi.sesiAdminAktif(this)) {
            PilihPeranActivity.bukaBaru(this)
            return
        }

        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_panel_admin)

        // ===== Inset status bar dan navigasi =====
        val header = findViewById<View>(R.id.headerPanel)
        val isi = findViewById<View>(R.id.isiPanel)
        val atasAwal = header.paddingTop
        val bawahAwal = isi.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.rootPanel)) { _, insets ->
            val bar = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            header.setPadding(
                header.paddingLeft, atasAwal + bar.top,
                header.paddingRight, header.paddingBottom
            )
            isi.setPadding(isi.paddingLeft, isi.paddingTop, isi.paddingRight, bawahAwal + bar.bottom)
            insets
        }

        findViewById<View>(R.id.btnKembaliPanel).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvPanelEmail).text = AdminSesi.emailAdmin(this) ?: ""

        // ===== Menu =====
        val menu = listOf(
            MenuAdmin("Pesanan Masuk", "Lihat semua pesanan pelanggan dan ubah statusnya.") {
                PesananAdminActivity.buka(this)
            },
            MenuAdmin("Harga dan Bahan", "Lihat harga bertingkat dan kelola jenis bahan setiap produk.") {
                ProdukHargaActivity.buka(this)
            }
        )

        val wadah = findViewById<LinearLayout>(R.id.wadahMenuAdmin)
        val inflater = LayoutInflater.from(this)
        for (m in menu) {
            val item = inflater.inflate(R.layout.item_menu_admin, wadah, false)
            item.findViewById<TextView>(R.id.tvMenuJudul).text = m.judul
            item.findViewById<TextView>(R.id.tvMenuDeskripsi).text = m.deskripsi
            item.setOnClickListener { m.aksi() }
            wadah.addView(item)
        }
    }
}