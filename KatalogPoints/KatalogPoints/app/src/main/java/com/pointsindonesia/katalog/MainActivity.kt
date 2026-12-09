package com.pointsindonesia.katalog

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    private lateinit var kapsul: List<LinearLayout>
    private lateinit var ikon: List<ImageView>
    private lateinit var label: List<TextView>

    // Urutan: 0 Beranda, 1 Produk, 2 Profil, 3 Portofolio
    private val halaman: List<() -> Fragment> = listOf(
        { HomeFragment() },
        { ProdukFragment() },
        { ProfilFragment() },
        { PortofolioFragment() }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_main)

        // Navbar diangkat setinggi tombol navigasi sistem supaya tidak tertutup
        val cardNavbar = findViewById<MaterialCardView>(R.id.cardNavbar)
        val jarakDasar = (16 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val params = cardNavbar.layoutParams as RelativeLayout.LayoutParams
            params.bottomMargin = jarakDasar + bars.bottom
            cardNavbar.layoutParams = params
            insets
        }

        kapsul = listOf(
            findViewById(R.id.capHome), findViewById(R.id.capProduk),
            findViewById(R.id.capProfil), findViewById(R.id.capPortofolio)
        )
        ikon = listOf(
            findViewById(R.id.icHome), findViewById(R.id.icProduk),
            findViewById(R.id.icProfil), findViewById(R.id.icPortofolio)
        )
        label = listOf(
            findViewById(R.id.txtHome), findViewById(R.id.txtProduk),
            findViewById(R.id.txtProfil), findViewById(R.id.txtPortofolio)
        )

        val tombolMenu = listOf(R.id.navHome, R.id.navProduk, R.id.navProfil, R.id.navPortofolio)
        for (i in tombolMenu.indices) {
            findViewById<LinearLayout>(tombolMenu[i]).setOnClickListener { keMenu(i) }
        }

        // Tombol WhatsApp melayang
        findViewById<MaterialCardView>(R.id.fabWa).setOnClickListener {
            WaHelper.buka(this, "Halo Points Indonesia, saya ingin bertanya mengenai layanan Anda.")
        }

        // Halaman pertama saat aplikasi dibuka
        pilihMenu(0)
        if (savedInstanceState == null) {
            tampilkan(halaman[0]())
        }
    }

    // Dipanggil dari halaman lain untuk membuka sebuah tab (misal tautan "Lihat seluruh portofolio")
    fun keMenu(index: Int, filter: String? = null, fokusCari: Boolean = false) {
        pilihMenu(index)
        if (index == 3) {
            // Tab Portofolio bisa dibuka dengan filter kategori atau langsung mode cari
            tampilkan(PortofolioFragment.baru(filter, fokusCari))
        } else {
            tampilkan(halaman[index]())
        }
    }

    // Menu aktif: kapsul biru + ikon putih + teks biru tebal. Menu lain: abu-abu
    private fun pilihMenu(aktif: Int) {
        val biru = ContextCompat.getColor(this, R.color.points_blue)
        val abu = ContextCompat.getColor(this, R.color.points_gray)
        for (i in ikon.indices) {
            val dipilih = i == aktif
            kapsul[i].setBackgroundResource(if (dipilih) R.drawable.bg_nav_active else 0)
            ImageViewCompat.setImageTintList(
                ikon[i],
                ColorStateList.valueOf(if (dipilih) Color.WHITE else abu)
            )
            label[i].setTextColor(if (dipilih) biru else abu)
            label[i].setTypeface(null, if (dipilih) Typeface.BOLD else Typeface.NORMAL)
        }
    }

    private fun tampilkan(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}