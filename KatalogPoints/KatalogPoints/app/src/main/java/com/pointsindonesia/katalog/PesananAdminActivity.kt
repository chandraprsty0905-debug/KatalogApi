package com.pointsindonesia.katalog

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.pointsindonesia.katalog.data.AdminSesi
import com.pointsindonesia.katalog.data.HasilAdminApi
import com.pointsindonesia.katalog.data.KatalogRepository
import com.pointsindonesia.katalog.data.PesananDetail
import com.pointsindonesia.katalog.data.keRupiah
import kotlinx.coroutines.launch

class PesananAdminActivity : AppCompatActivity() {

    companion object {
        fun buka(context: Context) {
            context.startActivity(Intent(context, PesananAdminActivity::class.java))
        }
    }

    // ===== Status =====
    private var semua: List<PesananDetail> = emptyList()
    private var filter = "semua"
    private var sedangProses = false

    // ===== Tampilan =====
    private lateinit var tvSub: TextView
    private lateinit var btnMuatUlang: TextView
    private lateinit var wadahFilter: LinearLayout
    private lateinit var wadahDaftar: LinearLayout
    private lateinit var tvMemuat: TextView
    private lateinit var tvKosong: TextView
    private lateinit var bagianGalat: View
    private lateinit var tvGalat: TextView
    private lateinit var btnCobaLagi: MaterialButton

    private val biru = 0xFF0D52DC.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Hanya admin yang boleh di sini
        if (!AdminSesi.sesiAdminAktif(this)) {
            PilihPeranActivity.bukaBaru(this)
            return
        }

        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_pesanan_admin)

        tvSub = findViewById(R.id.tvPesananAdminSub)
        btnMuatUlang = findViewById(R.id.btnMuatUlangPesanan)
        wadahFilter = findViewById(R.id.wadahFilterPesanan)
        wadahDaftar = findViewById(R.id.wadahDaftarPesanan)
        tvMemuat = findViewById(R.id.tvMemuatPesanan)
        tvKosong = findViewById(R.id.tvKosongPesanan)
        bagianGalat = findViewById(R.id.bagianGalatPesanan)
        tvGalat = findViewById(R.id.tvGalatPesanan)
        btnCobaLagi = findViewById(R.id.btnCobaLagiPesanan)

        // ===== Inset status bar dan navigasi =====
        val header = findViewById<View>(R.id.headerPesananAdmin)
        val isi = findViewById<View>(R.id.isiPesananAdmin)
        val atasAwal = header.paddingTop
        val bawahAwal = isi.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.rootPesananAdmin)) { _, insets ->
            val bar = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            header.setPadding(
                header.paddingLeft, atasAwal + bar.top,
                header.paddingRight, header.paddingBottom
            )
            isi.setPadding(isi.paddingLeft, isi.paddingTop, isi.paddingRight, bawahAwal + bar.bottom)
            insets
        }

        findViewById<View>(R.id.btnKembaliPesananAdmin).setOnClickListener { finish() }
        btnMuatUlang.setOnClickListener { muat() }
        btnCobaLagi.setOnClickListener { muat() }

        muat()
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
            when (val hasil = KatalogRepository.adminAmbilPesanan()) {
                is HasilAdminApi.Berhasil -> {
                    tvMemuat.visibility = View.GONE
                    semua = hasil.data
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
        val daftar = listOf("semua" to "Semua") +
                PesananUi.DAFTAR_STATUS.map { it to PesananUi.gayaStatus(it).first }

        for ((kunci, label) in daftar) {
            val jumlah = if (kunci == "semua") semua.size else semua.count { it.status == kunci }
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
        val tampil = if (filter == "semua") semua else semua.filter { it.status == filter }

        tvSub.text = "${semua.size} pesanan"
        tvKosong.text = if (semua.isEmpty()) {
            "Belum ada pesanan masuk."
        } else {
            "Tidak ada pesanan dengan status ini."
        }
        tvKosong.visibility = if (tampil.isEmpty()) View.VISIBLE else View.GONE

        for (p in tampil) wadahDaftar.addView(buatKartu(p))
    }

    private fun buatKartu(p: PesananDetail): View {
        val item = LayoutInflater.from(this).inflate(R.layout.item_pesanan_admin, wadahDaftar, false)

        val waktu = PesananUi.bacaWaktuServer(p.dibuat)
        item.findViewById<TextView>(R.id.tvAdminTanggal).text =
            if (waktu != null) PesananUi.formatWita(waktu) else "Waktu tidak diketahui"
        item.findViewById<TextView>(R.id.tvAdminKode).text = "Kode: ${p.kode}"

        // ===== Status =====
        val (label, latar, teks) = PesananUi.gayaStatus(p.status)
        val tvStatus = item.findViewById<TextView>(R.id.tvAdminStatus)
        tvStatus.text = label
        tvStatus.setTextColor(teks)
        val bgStatus = GradientDrawable()
        bgStatus.cornerRadius = dp(10).toFloat()
        bgStatus.setColor(latar)
        tvStatus.background = bgStatus

        // ===== Pemesan dan produk =====
        item.findViewById<TextView>(R.id.tvAdminPemesan).text = p.namaPemesan
        item.findViewById<TextView>(R.id.tvAdminProduk).text = "${p.produk} • ${p.varian}"

        val dot = item.findViewById<View>(R.id.dotWarnaAdmin)
        val bgDot = GradientDrawable()
        bgDot.shape = GradientDrawable.OVAL
        try {
            bgDot.setColor(Color.parseColor(p.warnaHex))
        } catch (e: Exception) {
            bgDot.setColor(0xFFF1F3F6.toInt())
        }
        bgDot.setStroke(dp(1), 0xFFB8C2D1.toInt())
        dot.background = bgDot
        item.findViewById<TextView>(R.id.tvAdminWarna).text =
            if (p.warnaNama != null) "${p.warnaNama} (${p.warnaHex})" else p.warnaHex

        item.findViewById<TextView>(R.id.tvAdminUkuran).text =
            "Ukuran: " + p.ukuran.joinToString(", ") { "${it.ukuran} x${it.jumlah}" }

        val tvSpek = item.findViewById<TextView>(R.id.tvAdminSpek)
        if (p.spesifikasi.isNotEmpty()) {
            tvSpek.text = p.spesifikasi.joinToString("\n") { "${it.grup}: ${it.pilihan}" }
            tvSpek.visibility = View.VISIBLE
        }

        val tvCatatan = item.findViewById<TextView>(R.id.tvAdminCatatan)
        if (!p.catatan.isNullOrBlank()) {
            tvCatatan.text = p.catatan
            tvCatatan.visibility = View.VISIBLE
        }

        item.findViewById<TextView>(R.id.tvAdminJumlah).text = "${p.jumlahTotal} pcs"
        item.findViewById<TextView>(R.id.tvAdminTotal).text =
            p.totalEstimasi?.keRupiah() ?: "Dikonfirmasi admin"

        item.findViewById<View>(R.id.btnUbahStatus).setOnClickListener { dialogStatus(p) }
        return item
    }

    // =====================================================
    // UBAH STATUS
    // =====================================================
    private fun dialogStatus(p: PesananDetail) {
        val dialog = BottomSheetDialog(this)
        val tampilan = LayoutInflater.from(this).inflate(R.layout.dialog_ubah_status, null)
        tampilan.findViewById<TextView>(R.id.tvStatusKode).text = "${p.namaPemesan} • ${p.kode}"
        val wadah = tampilan.findViewById<LinearLayout>(R.id.wadahPilihanStatus)

        for (s in PesananUi.DAFTAR_STATUS) {
            val (label, latar, teks) = PesananUi.gayaStatus(s)
            val aktif = s == p.status

            val baris = LinearLayout(this)
            baris.orientation = LinearLayout.HORIZONTAL
            baris.gravity = Gravity.CENTER_VERTICAL
            baris.setPadding(dp(14), dp(14), dp(14), dp(14))
            val bgBaris = GradientDrawable()
            bgBaris.cornerRadius = dp(16).toFloat()
            bgBaris.setColor(Color.WHITE)
            bgBaris.setStroke(if (aktif) dp(2) else dp(1), if (aktif) biru else 0xFFD9E1EE.toInt())
            baris.background = bgBaris
            val lpBaris = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lpBaris.bottomMargin = dp(10)
            baris.layoutParams = lpBaris

            val pil = TextView(this)
            pil.text = label
            pil.textSize = 12f
            pil.setTypeface(pil.typeface, Typeface.BOLD)
            pil.setTextColor(teks)
            pil.setPadding(dp(10), dp(4), dp(10), dp(4))
            val bgPil = GradientDrawable()
            bgPil.cornerRadius = dp(10).toFloat()
            bgPil.setColor(latar)
            pil.background = bgPil

            val ket = TextView(this)
            ket.text = PesananUi.keteranganStatus(s)
            ket.textSize = 12f
            ket.setTextColor(0xFF8A94A6.toInt())
            val lpKet = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            lpKet.leftMargin = dp(12)
            ket.layoutParams = lpKet

            baris.addView(pil)
            baris.addView(ket)

            if (aktif) {
                val centang = TextView(this)
                centang.text = "✓"
                centang.textSize = 16f
                centang.setTypeface(centang.typeface, Typeface.BOLD)
                centang.setTextColor(biru)
                baris.addView(centang)
            }

            baris.setOnClickListener {
                dialog.dismiss()
                if (s != p.status) konfirmasiUbah(p, s)
            }
            wadah.addView(baris)
        }

        dialog.setContentView(tampilan)
        // Latar bawaan sheet dibuat transparan supaya sudut membulat terlihat
        (tampilan.parent as? View)?.setBackgroundColor(Color.TRANSPARENT)
        dialog.behavior.skipCollapsed = true
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.show()
    }

    private fun konfirmasiUbah(p: PesananDetail, status: String) {
        if (status == "dibatalkan") {
            AlertDialog.Builder(this)
                .setTitle("Batalkan pesanan?")
                .setMessage("Pesanan ${p.kode} atas nama ${p.namaPemesan} akan berstatus Dibatalkan, dan pelanggan melihat status itu di riwayatnya.")
                .setPositiveButton("Ya, batalkan") { _, _ -> ubahStatus(p, status) }
                .setNegativeButton("Tidak", null)
                .show()
        } else {
            ubahStatus(p, status)
        }
    }

    private fun ubahStatus(p: PesananDetail, status: String) {
        if (sedangProses) return
        sedangProses = true

        lifecycleScope.launch {
            val hasil = KatalogRepository.adminUbahStatus(p.kode, status)
            sedangProses = false
            when (hasil) {
                is HasilAdminApi.Berhasil -> {
                    val baru = hasil.data
                    semua = semua.map { if (it.kode == baru.kode) baru else it }
                    isiFilter()
                    tampilkanDaftar()
                    Toast.makeText(
                        this@PesananAdminActivity,
                        "Status menjadi ${PesananUi.gayaStatus(baru.status).first}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                HasilAdminApi.SesiBerakhir -> sesiBerakhir()
                is HasilAdminApi.Ditolak ->
                    Toast.makeText(this@PesananAdminActivity, hasil.pesan, Toast.LENGTH_LONG).show()
                HasilAdminApi.TidakTerhubung ->
                    Toast.makeText(
                        this@PesananAdminActivity,
                        "Server tidak terjangkau. Status belum berubah.",
                        Toast.LENGTH_LONG
                    ).show()
            }
        }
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