package com.pointsindonesia.katalog

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.pointsindonesia.katalog.data.AdminSesi
import com.pointsindonesia.katalog.data.HasilAdminApi
import com.pointsindonesia.katalog.data.KatalogRepository
import com.pointsindonesia.katalog.data.ProdukAdmin
import kotlinx.coroutines.launch

// Daftar produk untuk admin. Ketuk produk untuk melihat jenis bahan dan harga bertingkatnya
class ProdukHargaActivity : AppCompatActivity() {

    companion object {
        fun buka(context: Context) {
            context.startActivity(Intent(context, ProdukHargaActivity::class.java))
        }
    }

    // ===== Status =====
    private var semua: List<ProdukAdmin> = emptyList()
    private var filter = "semua"
    private var siap = false

    // ===== Tampilan =====
    private lateinit var tvSub: TextView
    private lateinit var wadahFilter: LinearLayout
    private lateinit var wadahDaftar: LinearLayout
    private lateinit var tvMemuat: TextView
    private lateinit var tvKosong: TextView
    private lateinit var bagianGalat: View
    private lateinit var tvGalat: TextView

    private val biru = 0xFF0D52DC.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Hanya admin yang boleh di sini
        if (!AdminSesi.sesiAdminAktif(this)) {
            PilihPeranActivity.bukaBaru(this)
            return
        }

        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_katalog_admin)

        findViewById<TextView>(R.id.tvJudulKatalogAdmin).text = "Harga dan Bahan"
        tvSub = findViewById(R.id.tvSubKatalogAdmin)
        wadahFilter = findViewById(R.id.wadahFilterKatalogAdmin)
        wadahDaftar = findViewById(R.id.wadahDaftarKatalogAdmin)
        tvMemuat = findViewById(R.id.tvMemuatKatalogAdmin)
        tvKosong = findViewById(R.id.tvKosongKatalogAdmin)
        bagianGalat = findViewById(R.id.bagianGalatKatalogAdmin)
        tvGalat = findViewById(R.id.tvGalatKatalogAdmin)

        val tvInfo = findViewById<TextView>(R.id.tvInfoKatalogAdmin)
        tvInfo.text = "Pilih produk untuk melihat jenis bahan dan harga bertingkatnya. " +
                "Produk standar dan custom punya harga sendiri-sendiri, jadi ubah keduanya bila perlu."
        tvInfo.visibility = View.VISIBLE

        // ===== Inset status bar dan navigasi =====
        val header = findViewById<View>(R.id.headerKatalogAdmin)
        val isi = findViewById<View>(R.id.isiKatalogAdmin)
        val atasAwal = header.paddingTop
        val bawahAwal = isi.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.rootKatalogAdmin)) { _, insets ->
            val bar = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            header.setPadding(
                header.paddingLeft, atasAwal + bar.top,
                header.paddingRight, header.paddingBottom
            )
            isi.setPadding(isi.paddingLeft, isi.paddingTop, isi.paddingRight, bawahAwal + bar.bottom)
            insets
        }

        findViewById<View>(R.id.btnKembaliKatalogAdmin).setOnClickListener { finish() }
        findViewById<View>(R.id.btnMuatUlangKatalogAdmin).setOnClickListener { muat() }
        findViewById<View>(R.id.btnCobaLagiKatalogAdmin).setOnClickListener { muat() }

        siap = true
    }

    // Dimuat ulang tiap layar tampil, supaya jumlah bahan aktif ikut berubah sepulang dari layar bahan
    override fun onResume() {
        super.onResume()
        if (siap) muat()
    }

    // =====================================================
    // MEMUAT DAFTAR
    // =====================================================
    private fun muat() {
        tvMemuat.visibility = View.VISIBLE
        bagianGalat.visibility = View.GONE
        tvKosong.visibility = View.GONE
        wadahDaftar.removeAllViews()

        lifecycleScope.launch {
            when (val hasil = KatalogRepository.adminAmbilProduk()) {
                is HasilAdminApi.Berhasil -> {
                    tvMemuat.visibility = View.GONE
                    semua = hasil.data
                    if (filter != "semua" && semua.none { it.layananId == filter }) filter = "semua"
                    isiFilter()
                    tampilkanDaftar()
                }
                HasilAdminApi.SesiBerakhir -> {
                    tvMemuat.visibility = View.GONE
                    sesiBerakhir()
                }
                is HasilAdminApi.Ditolak -> tampilGalat(hasil.pesan)
                HasilAdminApi.TidakTerhubung ->
                    tampilGalat("Server tidak terjangkau. Pastikan server menyala, lalu coba lagi.")
            }
        }
    }

    private fun tampilGalat(pesan: String) {
        tvMemuat.visibility = View.GONE
        tvGalat.text = pesan
        bagianGalat.visibility = View.VISIBLE
    }

    // =====================================================
    // FILTER DAN DAFTAR
    // =====================================================
    private fun isiFilter() {
        wadahFilter.removeAllViews()
        val layanan = semua.map { it.layananId to it.layananNama }.distinct()
        val daftar = listOf("semua" to "Semua") + layanan

        for ((kunci, label) in daftar) {
            val jumlah = if (kunci == "semua") semua.size else semua.count { it.layananId == kunci }
            val aktif = kunci == filter

            val chip = TextView(this)
            chip.text = "$label ($jumlah)"
            chip.textSize = 13f
            chip.setTypeface(chip.typeface, Typeface.BOLD)
            chip.setTextColor(if (aktif) Color.WHITE else biru)
            chip.setBackgroundResource(if (aktif) R.drawable.bg_pilihan_aktif else R.drawable.bg_pilihan)
            chip.setPadding(dp(16), dp(10), dp(16), dp(10))
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lp.rightMargin = dp(8)
            chip.layoutParams = lp
            chip.setOnClickListener {
                filter = kunci
                isiFilter()
                tampilkanDaftar()
            }
            wadahFilter.addView(chip)
        }
    }

    private fun tampilkanDaftar() {
        wadahDaftar.removeAllViews()
        val tampil = if (filter == "semua") semua else semua.filter { it.layananId == filter }

        tvSub.text = "${semua.size} produk"
        tvKosong.text = "Belum ada produk."
        tvKosong.visibility = if (tampil.isEmpty()) View.VISIBLE else View.GONE

        for (p in tampil) wadahDaftar.addView(buatKartu(p))
    }

    private fun buatKartu(p: ProdukAdmin): View {
        val item = LayoutInflater.from(this).inflate(R.layout.item_produk_admin, wadahDaftar, false)

        item.findViewById<TextView>(R.id.tvAdminProdukNama).text = p.nama
        item.findViewById<View>(R.id.tvAdminProdukCustom).visibility =
            if (p.custom) View.VISIBLE else View.GONE
        item.findViewById<View>(R.id.tvAdminProdukNonaktif).visibility =
            if (p.aktif) View.GONE else View.VISIBLE
        item.findViewById<TextView>(R.id.tvAdminProdukLayanan).text = p.layananNama
        item.findViewById<TextView>(R.id.tvAdminProdukBahan).text =
            "${p.jumlahVarianAktif} bahan aktif dari ${p.jumlahVarian}"

        if (!p.aktif) item.alpha = 0.6f
        item.setOnClickListener { BahanAdminActivity.buka(this, p.id, p.nama) }
        return item
    }

    private fun sesiBerakhir() {
        AdminSesi.keluar(this)
        AlertDialog.Builder(this)
            .setTitle("Sesi admin berakhir")
            .setMessage("Silakan masuk lagi untuk melanjutkan.")
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ -> PilihPeranActivity.bukaBaru(this) }
            .show()
    }

    private fun dp(nilai: Int): Int = (nilai * resources.displayMetrics.density).toInt()
}