package com.pointsindonesia.katalog

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.pointsindonesia.katalog.data.InfoLokasi
import com.pointsindonesia.katalog.data.KatalogRepository
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

// Bagian bawah Beranda: keunggulan, cara order, dan lokasi
object HomeBawah {

    fun pasang(fragment: Fragment, view: View) {
        fragment.viewLifecycleOwner.lifecycleScope.launch {
            isiKeunggulan(view)
            isiLangkah(view)
            isiLokasi(view)
        }
    }

    // ===== 6 keunggulan dalam kotak 2 kolom =====
    private suspend fun isiKeunggulan(view: View) {
        val grid = view.findViewById<GridLayout>(R.id.gridUnggulan)
        val daftar = KatalogRepository.ambilKeunggulan()
        grid.removeAllViews()
        val inflater = LayoutInflater.from(view.context)
        val d = view.resources.displayMetrics.density

        for (item in daftar) {
            val kartu = inflater.inflate(R.layout.item_unggulan, grid, false)
            kartu.findViewById<TextView>(R.id.tvUnggulanJudul).text = item.judul
            kartu.findViewById<ImageView>(R.id.imgUnggulan).setImageResource(ikonUnggulan(item.ikon))

            val lp = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED, 1, GridLayout.FILL, 0f),
                GridLayout.spec(GridLayout.UNDEFINED, 1, GridLayout.FILL, 1f)
            )
            lp.width = 0
            lp.setMargins((6 * d).toInt(), (6 * d).toInt(), (6 * d).toInt(), (6 * d).toInt())
            grid.addView(kartu, lp)
        }
    }

    private fun ikonUnggulan(kode: String): Int = when (kode) {
        "bahan" -> R.drawable.ic_unggul_bahan
        "cepat" -> R.drawable.ic_unggul_cepat
        "garansi" -> R.drawable.ic_unggul_garansi
        "harga" -> R.drawable.ic_unggul_harga
        "desain" -> R.drawable.ic_unggul_desain
        else -> R.drawable.ic_unggul_konsultasi
    }

    // ===== Timeline cara order =====
    private suspend fun isiLangkah(view: View) {
        val wadah = view.findViewById<LinearLayout>(R.id.wadahLangkah)
        val daftar = KatalogRepository.ambilLangkahOrder()
        wadah.removeAllViews()
        val inflater = LayoutInflater.from(view.context)

        for ((i, langkah) in daftar.withIndex()) {
            val item = inflater.inflate(R.layout.item_langkah, wadah, false)
            item.findViewById<TextView>(R.id.tvLangkahNomor).text = langkah.nomor.toString()
            item.findViewById<TextView>(R.id.tvLangkahJudul).text = langkah.judul
            item.findViewById<TextView>(R.id.tvLangkahDesk).text = langkah.deskripsi
            // Langkah terakhir tidak punya garis ke bawah
            if (i == daftar.lastIndex) {
                item.findViewById<View>(R.id.garisLangkah).visibility = View.INVISIBLE
            }
            wadah.addView(item)
        }
    }

    // ===== Kartu lokasi =====
    private suspend fun isiLokasi(view: View) {
        val ctx = view.context
        val info = KatalogRepository.ambilLokasi()

        view.findViewById<TextView>(R.id.tvLokasiAlamat).text = info.alamat
        view.findViewById<TextView>(R.id.tvLokasiJam).text =
            "Senin – Sabtu: ${jam(info.bukaSenSab)} – ${jam(info.tutup)} WITA\n" +
                    "Minggu: ${jam(info.bukaMinggu)} – ${jam(info.tutup)} WITA"

        // Label Buka / Tutup sesuai jam sekarang (waktu Makassar)
        val tvStatus = view.findViewById<TextView>(R.id.tvStatusBuka)
        val (buka, teks) = statusBuka(info)
        tvStatus.text = teks
        if (buka) {
            tvStatus.setBackgroundResource(R.drawable.bg_status_buka)
            tvStatus.setTextColor(Color.parseColor("#1E9E57"))
        } else {
            tvStatus.setBackgroundResource(R.drawable.bg_status_tutup)
            tvStatus.setTextColor(Color.parseColor("#D64545"))
        }

        view.findViewById<MaterialButton>(R.id.btnPetunjuk).setOnClickListener {
            try {
                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(info.mapsUrl)))
            } catch (e: Exception) {
                Toast.makeText(ctx, "Tidak dapat membuka peta", Toast.LENGTH_SHORT).show()
            }
        }
        view.findViewById<MaterialButton>(R.id.btnHubungiAdmin).setOnClickListener {
            WaHelper.buka(ctx, "Halo Points Indonesia, saya ingin berkonsultasi mengenai pemesanan konveksi/apparel.")
        }
    }

    private fun jam(h: Int) = String.format("%02d.00", h)

    // Menghitung apakah toko sedang buka, dan kapan buka/tutup berikutnya
    private fun statusBuka(info: InfoLokasi): Pair<Boolean, String> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Makassar"))
        val hari = cal.get(Calendar.DAY_OF_WEEK)
        val menit = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        fun bukaPada(h: Int) = if (h == Calendar.SUNDAY) info.bukaMinggu else info.bukaSenSab

        val bukaHariIni = bukaPada(hari) * 60
        val tutup = info.tutup * 60

        return when {
            menit in bukaHariIni until tutup ->
                true to "Buka sekarang · tutup pukul ${jam(info.tutup)}"
            menit < bukaHariIni ->
                false to "Tutup · buka hari ini pukul ${jam(bukaPada(hari))}"
            else -> {
                val besok = if (hari == Calendar.SATURDAY) Calendar.SUNDAY else hari + 1
                false to "Tutup · buka besok pukul ${jam(bukaPada(besok))}"
            }
        }
    }
}