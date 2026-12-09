package com.pointsindonesia.katalog

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.pointsindonesia.katalog.data.Kategori
import com.pointsindonesia.katalog.data.KatalogRepository
import com.pointsindonesia.katalog.data.ProdukKatalog
import com.pointsindonesia.katalog.data.VarianKatalog
import com.pointsindonesia.katalog.data.keRupiah
import kotlinx.coroutines.launch

class DetailLayananActivity : AppCompatActivity() {

    private var kategoriId: String = "sablon"

    // Disimpan supaya bukaForm() bisa mencari nama produk dari id-nya
    private var daftarProduk: List<ProdukKatalog> = emptyList()

    companion object {
        fun buka(context: Context, kategoriId: String) {
            val i = Intent(context, DetailLayananActivity::class.java)
            i.putExtra("kategoriId", kategoriId)
            context.startActivity(i)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_detail_layanan)

        kategoriId = intent.getStringExtra("kategoriId") ?: "sablon"

        // ===== Inset status bar dan navigasi =====
        val btnKembali = findViewById<View>(R.id.btnKembali)
        val areaBawah = findViewById<View>(R.id.areaBawah)
        val topAwal = (btnKembali.layoutParams as RelativeLayout.LayoutParams).topMargin
        val bawahAwal = areaBawah.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.rootDetail)) { _, insets ->
            val bar = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val lp = btnKembali.layoutParams as RelativeLayout.LayoutParams
            lp.topMargin = topAwal + bar.top
            btnKembali.layoutParams = lp
            areaBawah.setPadding(
                areaBawah.paddingLeft, areaBawah.paddingTop,
                areaBawah.paddingRight, bawahAwal + bar.bottom
            )
            insets
        }
        btnKembali.setOnClickListener { finish() }

        // ===== Tombol bawah (tanpa produk tertentu) =====
        findViewById<MaterialButton>(R.id.btnPesanSekarang).setOnClickListener {
            bukaForm(-1)
        }

        // ===== Data =====
        lifecycleScope.launch {
            val kategori = KatalogRepository.ambilKategori().firstOrNull { it.id == kategoriId }
            if (kategori == null) {
                finish()
                return@launch
            }
            tampilkanKategori(kategori)
            daftarProduk = KatalogRepository.ambilProdukLayanan(kategoriId)
            tampilkanProduk(daftarProduk)
        }
    }

    // ===== Header dan tombol pricelist =====
    private fun tampilkanKategori(k: Kategori) {
        findViewById<TextView>(R.id.tvDetailJudul).text = k.nama
        findViewById<TextView>(R.id.tvDetailDeskripsi).text = k.deskripsi
        Glide.with(this).load(k.gambarUrl).centerCrop()
            .into(findViewById<ImageView>(R.id.imgDetail))

        val btnPricelist = findViewById<MaterialButton>(R.id.btnPricelist)
        if (k.pricelistUrl.isBlank()) {
            btnPricelist.visibility = View.GONE
        } else {
            btnPricelist.setOnClickListener {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(k.pricelistUrl)))
                } catch (e: Exception) {
                    Toast.makeText(this, "Tidak bisa membuka pricelist", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ===== Kartu produk =====
    private fun tampilkanProduk(daftar: List<ProdukKatalog>) {
        val wadah = findViewById<LinearLayout>(R.id.wadahProduk)
        wadah.removeAllViews()
        val inflater = LayoutInflater.from(this)

        for (p in daftar) {
            val item = inflater.inflate(R.layout.item_produk_katalog, wadah, false)
            item.findViewById<TextView>(R.id.tvProdukNama).text = p.nama
            item.findViewById<View>(R.id.tvBadgeCustom).visibility =
                if (p.custom) View.VISIBLE else View.GONE

            val termurah = p.varian.flatMap { it.tingkat }.mapNotNull { it.harga }.minOrNull()
            val ringkas = "${p.varian.size} varian · " +
                    (if (termurah != null) "mulai ${termurah.keRupiah()}/pcs" else "harga dikonfirmasi admin")
            item.findViewById<TextView>(R.id.tvProdukRingkas).text = ringkas

            val isi = item.findViewById<View>(R.id.isiProduk)
            val panah = item.findViewById<TextView>(R.id.tvPanah)
            val wadahVarian = item.findViewById<LinearLayout>(R.id.wadahVarian)
            for (v in p.varian) {
                wadahVarian.addView(buatBarisVarian(inflater, wadahVarian, v))
            }

            item.findViewById<View>(R.id.barisProduk).setOnClickListener {
                val buka = isi.visibility != View.VISIBLE
                isi.visibility = if (buka) View.VISIBLE else View.GONE
                panah.text = if (buka) "▴" else "▾"
            }
            item.findViewById<View>(R.id.btnPesanProduk).setOnClickListener {
                bukaForm(p.id)
            }
            wadah.addView(item)
        }
    }

    private fun buatBarisVarian(inflater: LayoutInflater, induk: ViewGroup, v: VarianKatalog): View {
        val baris = inflater.inflate(R.layout.item_varian_harga, induk, false)
        baris.findViewById<TextView>(R.id.tvVarianNama).text = v.nama

        val awal = v.minimalPesanan()
        if (awal > 1) {
            val tvMin = baris.findViewById<TextView>(R.id.tvVarianMin)
            tvMin.text = "Minimal pesanan $awal pcs"
            tvMin.visibility = View.VISIBLE
        }

        val wadahTingkat = baris.findViewById<LinearLayout>(R.id.wadahTingkat)
        for (t in v.tingkat) {
            val r = inflater.inflate(R.layout.item_tingkat, wadahTingkat, false)
            val rentang = when {
                t.max == null -> "> ${t.min - 1} pcs"
                t.min == t.max -> "${t.min} pcs"
                else -> "${t.min}–${t.max} pcs"
            }
            r.findViewById<TextView>(R.id.tvTingkatRentang).text = rentang

            val tvHarga = r.findViewById<TextView>(R.id.tvTingkatHarga)
            if (t.harga != null) {
                tvHarga.text = "${t.harga.keRupiah()}/pcs"
            } else {
                tvHarga.text = "Konfirmasi admin"
                tvHarga.setTextColor(0xFF8A94A6.toInt())
            }
            wadahTingkat.addView(r)
        }
        return baris
    }

    // produkId = -1 (tombol bawah) berarti tanpa produk tertentu.
    // Kalau dari kartu produk, nama produknya ikut dikirim agar detail custom tampil di form.
    private fun bukaForm(produkId: Int) {
        FormPesananActivity.buka(this, kategoriId, produkId)
    }
}