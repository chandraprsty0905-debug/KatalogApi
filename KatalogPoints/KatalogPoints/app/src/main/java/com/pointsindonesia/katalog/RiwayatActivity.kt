package com.pointsindonesia.katalog

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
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
import androidx.lifecycle.lifecycleScope
import com.pointsindonesia.katalog.data.KatalogRepository
import com.pointsindonesia.katalog.data.PesananDetail
import com.pointsindonesia.katalog.data.RiwayatLokal
import com.pointsindonesia.katalog.data.keRupiah
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class RiwayatActivity : AppCompatActivity() {

    companion object {
        fun buka(context: Context) {
            context.startActivity(Intent(context, RiwayatActivity::class.java))
        }
    }

    // ===== Tampilan =====
    private lateinit var tvRiwayatSub: TextView
    private lateinit var tvInfoRiwayat: TextView
    private lateinit var tvMemuat: TextView
    private lateinit var bagianKosong: View
    private lateinit var wadahRiwayat: LinearLayout

    // Jam selalu ditampilkan dalam WITA (UTC+8), apa pun zona waktu HP
    private val zonaWita = TimeZone.getTimeZone("GMT+08:00")
    private val lokal = Locale.forLanguageTag("id-ID")

    private val biru = 0xFF0D52DC.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_riwayat)

        tvRiwayatSub = findViewById(R.id.tvRiwayatSub)
        tvInfoRiwayat = findViewById(R.id.tvInfoRiwayat)
        tvMemuat = findViewById(R.id.tvMemuat)
        bagianKosong = findViewById(R.id.bagianKosong)
        wadahRiwayat = findViewById(R.id.wadahRiwayat)

        // ===== Inset status bar dan navigasi =====
        val header = findViewById<View>(R.id.headerRiwayat)
        val isi = findViewById<View>(R.id.isiRiwayat)
        val atasAwal = header.paddingTop
        val bawahAwal = isi.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.rootRiwayat)) { _, insets ->
            val bar = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            header.setPadding(
                header.paddingLeft, atasAwal + bar.top,
                header.paddingRight, header.paddingBottom
            )
            isi.setPadding(isi.paddingLeft, isi.paddingTop, isi.paddingRight, bawahAwal + bar.bottom)
            insets
        }

        findViewById<View>(R.id.btnKembaliRiwayat).setOnClickListener { finish() }

        muat()
    }

    // =====================================================
    // MEMUAT RIWAYAT
    // =====================================================
    private fun muat() {
        val daftarKode = RiwayatLokal.semua(this)
        if (daftarKode.isEmpty()) {
            tvRiwayatSub.text = "Belum ada pesanan"
            bagianKosong.visibility = View.VISIBLE
            return
        }

        tvRiwayatSub.text = "${daftarKode.size} pesanan"
        tvMemuat.visibility = View.VISIBLE

        lifecycleScope.launch {
            val dariServer = KatalogRepository.ambilRiwayat(daftarKode)
            tvMemuat.visibility = View.GONE

            val peta = dariServer?.associateBy { it.kode } ?: emptyMap()
            if (dariServer == null) {
                tvInfoRiwayat.text = "Server tidak terjangkau. Yang tampil hanya kode dan waktu pesanan yang tersimpan di HP."
                tvInfoRiwayat.visibility = View.VISIBLE
            }
            tampilkan(daftarKode, peta)
        }
    }

    private fun tampilkan(daftarKode: List<String>, peta: Map<String, PesananDetail>) {
        wadahRiwayat.removeAllViews()
        val inflater = LayoutInflater.from(this)

        // Urutan sama dengan daftar di HP: pesanan terbaru di atas
        for (kode in daftarKode) {
            val detail = peta[kode]
            val item = inflater.inflate(R.layout.item_riwayat, wadahRiwayat, false)

            // Waktu dari server dipakai dulu, kalau tidak ada dipakai waktu yang disimpan di HP
            val waktuMs = bacaWaktuServer(detail?.dibuat) ?: RiwayatLokal.waktu(this, kode)
            item.findViewById<TextView>(R.id.tvTanggalJam).text =
                if (waktuMs != null) formatWita(waktuMs) else "Waktu tidak diketahui"
            item.findViewById<TextView>(R.id.tvKode).text = "Kode: $kode"

            if (detail != null) {
                isiRincian(item, detail)
            } else {
                item.findViewById<View>(R.id.tvInfoLokal).visibility = View.VISIBLE
            }
            wadahRiwayat.addView(item)
        }
    }

    private fun isiRincian(item: View, d: PesananDetail) {
        item.findViewById<View>(R.id.bagianRinci).visibility = View.VISIBLE
        item.findViewById<TextView>(R.id.tvProduk).text = d.produk
        item.findViewById<TextView>(R.id.tvVarian).text = d.varian
        item.findViewById<TextView>(R.id.tvJumlah).text = "${d.jumlahTotal} pcs"
        item.findViewById<TextView>(R.id.tvTotal).text =
            d.totalEstimasi?.keRupiah() ?: "Dikonfirmasi admin"

        val tvStatus = item.findViewById<TextView>(R.id.tvStatus)
        val (label, latar, teks) = gayaStatus(d.status)
        tvStatus.text = label
        tvStatus.setTextColor(teks)
        val bg = GradientDrawable()
        bg.cornerRadius = dp(10).toFloat()
        bg.setColor(latar)
        tvStatus.background = bg
        tvStatus.visibility = View.VISIBLE
    }

    // =====================================================
    // STATUS DAN WAKTU
    // =====================================================
    private fun gayaStatus(status: String): Triple<String, Int, Int> = when (status) {
        "baru" -> Triple("Baru", 0xFFE8F0FE.toInt(), biru)
        "diproses" -> Triple("Diproses", 0xFFFFF8E1.toInt(), 0xFF8A5A00.toInt())
        "selesai" -> Triple("Selesai", 0xFFE8F5E9.toInt(), 0xFF2E7D32.toInt())
        "dibatalkan" -> Triple("Dibatalkan", 0xFFFDECEA.toInt(), 0xFFC62828.toInt())
        else -> Triple(status.replaceFirstChar { it.uppercase() }, 0xFFF1F3F6.toInt(), 0xFF8A94A6.toInt())
    }

    // Contoh masukan dari server: 2026-12-05T15:28:18+00:00
    private fun bacaWaktuServer(teks: String?): Long? {
        if (teks.isNullOrBlank()) return null
        return try {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).parse(teks)?.time
        } catch (e: Exception) {
            null
        }
    }

    private fun formatWita(ms: Long): String {
        val format = SimpleDateFormat("d MMM yyyy, HH.mm", lokal)
        format.timeZone = zonaWita
        return format.format(Date(ms)) + " WITA"
    }

    private fun dp(nilai: Int): Int = (nilai * resources.displayMetrics.density).toInt()
}