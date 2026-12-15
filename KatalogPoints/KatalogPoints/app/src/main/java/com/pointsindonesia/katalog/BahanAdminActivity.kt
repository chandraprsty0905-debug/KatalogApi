package com.pointsindonesia.katalog

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.pointsindonesia.katalog.data.AdminSesi
import com.pointsindonesia.katalog.data.AdminVarianRepository
import com.pointsindonesia.katalog.data.HasilAdminApi
import com.pointsindonesia.katalog.data.SimpanVarianRequest
import com.pointsindonesia.katalog.data.TingkatHarga
import com.pointsindonesia.katalog.data.TingkatHargaRequest
import com.pointsindonesia.katalog.data.VarianAdmin
import com.pointsindonesia.katalog.data.keRupiah
import kotlinx.coroutines.launch

class BahanAdminActivity : AppCompatActivity() {

    companion object {
        private const val EKSTRA_ID = "produkId"
        private const val EKSTRA_NAMA = "produkNama"

        fun buka(context: Context, produkId: Int, produkNama: String) {
            val intent = Intent(context, BahanAdminActivity::class.java)
            intent.putExtra(EKSTRA_ID, produkId)
            intent.putExtra(EKSTRA_NAMA, produkNama)
            context.startActivity(intent)
        }
    }

    private var produkId = -1
    private var produkNama = ""
    private var semua: List<VarianAdmin> = emptyList()
    private var sedangProses = false

    private lateinit var tvSub: TextView
    private lateinit var wadahDaftar: LinearLayout
    private lateinit var tvMemuat: TextView
    private lateinit var tvKosong: TextView
    private lateinit var bagianGalat: View
    private lateinit var tvGalat: TextView
    private lateinit var btnTambah: MaterialButton

    private val biru = 0xFF0D52DC.toInt()
    private val merah = 0xFFC62828.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!AdminSesi.sesiAdminAktif(this)) {
            PilihPeranActivity.bukaBaru(this)
            finish()
            return
        }

        produkId = intent.getIntExtra(EKSTRA_ID, -1)
        produkNama = intent.getStringExtra(EKSTRA_NAMA) ?: ""

        if (produkId <= 0) {
            finish()
            return
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContentView(R.layout.activity_katalog_admin)

        findViewById<TextView>(R.id.tvJudulKatalogAdmin).text = "Jenis Bahan"
        findViewById<View>(R.id.barFilterKatalogAdmin).visibility = View.GONE

        tvSub = findViewById(R.id.tvSubKatalogAdmin)
        tvSub.text = produkNama

        wadahDaftar = findViewById(R.id.wadahDaftarKatalogAdmin)
        tvMemuat = findViewById(R.id.tvMemuatKatalogAdmin)
        tvKosong = findViewById(R.id.tvKosongKatalogAdmin)
        bagianGalat = findViewById(R.id.bagianGalatKatalogAdmin)
        tvGalat = findViewById(R.id.tvGalatKatalogAdmin)

        val tvInfo = findViewById<TextView>(R.id.tvInfoKatalogAdmin)
        tvInfo.text =
            "Bahan nonaktif tidak tampil di form pemesanan pelanggan. " +
                    "Pesanan yang sudah masuk tidak berubah."
        tvInfo.visibility = View.VISIBLE

        btnTambah = findViewById(R.id.btnTambahVarianAdmin)
        btnTambah.visibility = View.VISIBLE
        btnTambah.setOnClickListener {
            dialogSimpanVarian(null)
        }

        val header = findViewById<View>(R.id.headerKatalogAdmin)
        val isi = findViewById<View>(R.id.isiKatalogAdmin)
        val atasAwal = header.paddingTop
        val bawahAwal = isi.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.rootKatalogAdmin)
        ) { _, insets ->
            val bar = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            header.setPadding(
                header.paddingLeft,
                atasAwal + bar.top,
                header.paddingRight,
                header.paddingBottom
            )

            isi.setPadding(
                isi.paddingLeft,
                isi.paddingTop,
                isi.paddingRight,
                bawahAwal + bar.bottom
            )

            insets
        }

        findViewById<View>(R.id.btnKembaliKatalogAdmin)
            .setOnClickListener { finish() }

        findViewById<View>(R.id.btnMuatUlangKatalogAdmin)
            .setOnClickListener { muat() }

        findViewById<View>(R.id.btnCobaLagiKatalogAdmin)
            .setOnClickListener { muat() }

        muat()
    }

    // MEMUAT DAFTAR VARIAN

    private fun muat() {
        tvMemuat.visibility = View.VISIBLE
        bagianGalat.visibility = View.GONE
        tvKosong.visibility = View.GONE
        wadahDaftar.removeAllViews()

        lifecycleScope.launch {
            when (
                val hasil =
                    com.pointsindonesia.katalog.data.KatalogRepository
                        .adminAmbilVarian(produkId)
            ) {
                is HasilAdminApi.Berhasil -> {
                    tvMemuat.visibility = View.GONE
                    semua = hasil.data
                    tampilkanDaftar()
                }

                HasilAdminApi.SesiBerakhir -> {
                    tvMemuat.visibility = View.GONE
                    sesiBerakhir()
                }

                is HasilAdminApi.Ditolak -> {
                    tampilGalat(hasil.pesan)
                }

                HasilAdminApi.TidakTerhubung -> {
                    tampilGalat(
                        "Server tidak terjangkau. Pastikan server menyala, lalu coba lagi."
                    )
                }
            }
        }
    }

    private fun tampilGalat(pesan: String) {
        tvMemuat.visibility = View.GONE
        tvGalat.text = pesan
        bagianGalat.visibility = View.VISIBLE
    }

    private fun tampilkanDaftar() {
        wadahDaftar.removeAllViews()

        val aktif = semua.count { it.aktif }

        tvSub.text = "$produkNama • $aktif aktif dari ${semua.size}"
        tvKosong.text = "Produk ini belum punya jenis bahan."

        tvKosong.visibility =
            if (semua.isEmpty()) View.VISIBLE else View.GONE

        semua.forEach { varian ->
            wadahDaftar.addView(buatKartu(varian))
        }
    }

    // KARTU BAHAN

    private fun buatKartu(v: VarianAdmin): View {
        val item = LayoutInflater.from(this)
            .inflate(R.layout.item_varian_admin, wadahDaftar, false)

        item.findViewById<TextView>(R.id.tvVarianNama).text = v.nama

        val tvStatus = item.findViewById<TextView>(R.id.tvVarianStatus)

        val (label, latar, teks) = if (v.aktif) {
            Triple(
                "Aktif",
                0xFFE8F5E9.toInt(),
                0xFF2E7D32.toInt()
            )
        } else {
            Triple(
                "Nonaktif",
                0xFFF1F3F6.toInt(),
                0xFF8A94A6.toInt()
            )
        }

        tvStatus.text = label
        tvStatus.setTextColor(teks)

        val bgStatus = GradientDrawable().apply {
            cornerRadius = dp(10).toFloat()
            setColor(latar)
        }

        tvStatus.background = bgStatus

        val pertama = v.tingkat.firstOrNull()

        item.findViewById<TextView>(R.id.tvVarianMinimal).text =
            if (pertama != null) {
                "Minimal pesanan ${pertama.min} pcs"
            } else {
                "Belum ada harga bertingkat"
            }

        val wadahTingkat =
            item.findViewById<LinearLayout>(R.id.wadahTingkat)

        if (v.tingkat.isEmpty()) {
            wadahTingkat.addView(
                barisTeks(
                    "Belum ada harga. Pelanggan melihat \"Dikonfirmasi admin\".",
                    ""
                )
            )
        }

        v.tingkat.forEach { tingkat ->
            wadahTingkat.addView(
                barisTeks(
                    rentang(tingkat),
                    tingkat.harga?.keRupiah() ?: "Konfirmasi admin",
                    tingkat.harga != null
                )
            )
        }

        item.findViewById<MaterialButton>(R.id.btnEditVarian)
            .setOnClickListener {
                dialogSimpanVarian(v)
            }

        val tombol =
            item.findViewById<MaterialButton>(R.id.btnToggleVarian)

        if (v.aktif) {
            tombol.text = "Nonaktifkan bahan"
            tombol.setTextColor(merah)
            tombol.strokeColor = ColorStateList.valueOf(merah)
            tombol.setOnClickListener {
                konfirmasiNonaktif(v)
            }
        } else {
            tombol.text = "Aktifkan bahan"
            tombol.setTextColor(biru)
            tombol.strokeColor = ColorStateList.valueOf(biru)
            tombol.setOnClickListener {
                ubahAktif(v, true)
            }
        }

        if (!v.aktif) item.alpha = 0.7f

        return item
    }

    private fun barisTeks(
        kiri: String,
        kanan: String,
        adaHarga: Boolean = true
    ): View {
        val baris = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(5), 0, dp(5))
        }

        val tvKiri = TextView(this).apply {
            text = kiri
            textSize = 13f
            setTextColor(0xFF1A1A1A.toInt())
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val tvKanan = TextView(this).apply {
            text = kanan
            textSize = 13f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(
                if (adaHarga) biru else 0xFF8A94A6.toInt()
            )
        }

        baris.addView(tvKiri)
        baris.addView(tvKanan)

        return baris
    }

    private fun rentang(t: TingkatHarga): String = when {
        t.max == null -> "> ${t.min - 1} pcs"
        t.min == t.max -> "${t.min} pcs"
        else -> "${t.min}–${t.max} pcs"
    }

    // FORM TAMBAH / EDIT BAHAN DAN HARGA

    private data class BarisEditor(
        val root: View,
        val tvNomor: TextView,
        val tvJudul: TextView,
        val btnHapus: View,
        val min: EditText,
        val max: EditText,
        val harga: EditText
    )

    private fun dialogSimpanVarian(varian: VarianAdmin?) {
        if (sedangProses) return

        val tampilan = LayoutInflater.from(this).inflate(R.layout.dialog_simpan_varian, null)
        val tvJudulDialog = tampilan.findViewById<TextView>(R.id.tvDialogVarianJudul)
        val tvSubDialog = tampilan.findViewById<TextView>(R.id.tvDialogVarianSub)
        val btnTutup = tampilan.findViewById<View>(R.id.btnTutupDialogVarian)
        val scroll = tampilan.findViewById<ScrollView>(R.id.scrollSimpanVarian)
        val inputNama = tampilan.findViewById<EditText>(R.id.edtNamaVarian)
        val tvJumlahTingkat = tampilan.findViewById<TextView>(R.id.tvJumlahTingkat)
        val wadahBaris = tampilan.findViewById<LinearLayout>(R.id.wadahBarisTingkat)
        val btnTambahTingkat = tampilan.findViewById<MaterialButton>(R.id.btnTambahTingkat)
        val tvGalatDialog = tampilan.findViewById<TextView>(R.id.tvGalatDialogVarian)
        val btnSimpan = tampilan.findViewById<MaterialButton>(R.id.btnSimpanVarian)
        val btnBatal = tampilan.findViewById<MaterialButton>(R.id.btnBatalVarian)

        val teksTombolSimpan = if (varian == null) "Simpan bahan" else "Simpan perubahan"
        tvJudulDialog.text = if (varian == null) "Tambah bahan / varian" else "Edit bahan dan harga"
        tvSubDialog.text = produkNama
        btnSimpan.text = teksTombolSimpan
        inputNama.setText(varian?.nama.orEmpty())

        val lebarDialog = (resources.displayMetrics.widthPixels * 0.92).toInt()
        val lebarScroll = (lebarDialog - dp(40)).coerceAtLeast(dp(200))
        val tinggiMaksScroll = (resources.displayMetrics.heightPixels * 0.52).toInt()

        fun perbaruiTinggiScroll() {
            val isiScroll = scroll.getChildAt(0) ?: return
            isiScroll.measure(
                View.MeasureSpec.makeMeasureSpec(lebarScroll, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            val lp = scroll.layoutParams
            lp.height = if (isiScroll.measuredHeight > tinggiMaksScroll) {
                tinggiMaksScroll
            } else {
                ViewGroup.LayoutParams.WRAP_CONTENT
            }
            scroll.layoutParams = lp
        }

        val daftarBaris = mutableListOf<BarisEditor>()
        val inflater = LayoutInflater.from(this)

        fun tampilkanGalat(pesan: String, fokus: EditText? = null) {
            tvGalatDialog.text = pesan
            tvGalatDialog.visibility = View.VISIBLE
            if (fokus != null) {
                fokus.error = pesan
                fokus.requestFocus()
            }
        }

        fun bersihkanGalat() {
            tvGalatDialog.visibility = View.GONE
            inputNama.error = null
            daftarBaris.forEach {
                it.min.error = null
                it.max.error = null
                it.harga.error = null
            }
        }

        fun tambahBaris(
            min: String = "",
            max: String = "",
            harga: String = ""
        ): BarisEditor {
            val kartu = inflater.inflate(R.layout.item_editor_tingkat, wadahBaris, false)
            val baris = BarisEditor(
                root = kartu,
                tvNomor = kartu.findViewById(R.id.tvNomorTingkat),
                tvJudul = kartu.findViewById(R.id.tvJudulTingkat),
                btnHapus = kartu.findViewById(R.id.btnHapusTingkat),
                min = kartu.findViewById(R.id.edtTingkatMin),
                max = kartu.findViewById(R.id.edtTingkatMax),
                harga = kartu.findViewById(R.id.edtTingkatHarga)
            )
            baris.min.setText(min)
            baris.max.setText(max)
            baris.harga.setText(harga)
            daftarBaris.add(baris)
            return baris
        }

        if (varian != null && varian.tingkat.isNotEmpty()) {
            varian.tingkat.forEach {
                tambahBaris(
                    it.min.toString(),
                    it.max?.toString().orEmpty(),
                    it.harga?.toString().orEmpty()
                )
            }
        } else {
            tambahBaris(min = "1")
        }

        fun gambarBaris() {
            wadahBaris.removeAllViews()
            tvJumlahTingkat.text = "${daftarBaris.size}/10 tingkat"
            btnTambahTingkat.isEnabled = !sedangProses && daftarBaris.size < 10

            daftarBaris.forEachIndexed { index, baris ->
                baris.tvNomor.text = "${index + 1}"
                baris.tvJudul.text = "Tingkat harga ${index + 1}"

                if (daftarBaris.size > 1) {
                    baris.btnHapus.visibility = View.VISIBLE
                    baris.btnHapus.setOnClickListener {
                        if (sedangProses || daftarBaris.size <= 1) return@setOnClickListener
                        bersihkanGalat()
                        daftarBaris.remove(baris)
                        gambarBaris()
                    }
                } else {
                    baris.btnHapus.visibility = View.GONE
                    baris.btnHapus.setOnClickListener(null)
                }

                // Pastikan kartu terlepas dari parent lama sebelum dipasang kembali.
                (baris.root.parent as? ViewGroup)?.removeView(baris.root)
                wadahBaris.addView(baris.root)
            }

            perbaruiTinggiScroll()
        }

        gambarBaris()

        btnTambahTingkat.setOnClickListener {
            if (sedangProses) return@setOnClickListener
            bersihkanGalat()

            if (daftarBaris.size >= 10) {
                tampilkanGalat("Maksimal 10 tingkat harga.")
                return@setOnClickListener
            }

            val terakhir = daftarBaris.lastOrNull()
            val minSebelumnya = terakhir?.min?.text?.toString()?.trim()?.toIntOrNull()
            val teksMax = terakhir?.max?.text?.toString()?.trim().orEmpty()
            val maxSebelumnya = teksMax.toIntOrNull()

            if (teksMax.isEmpty()) {
                tampilkanGalat(
                    "Isi batas maksimal pada tingkat sebelumnya sebelum menambah tingkat baru.",
                    terakhir?.max
                )
                return@setOnClickListener
            }

            if (maxSebelumnya == null || maxSebelumnya == Int.MAX_VALUE) {
                tampilkanGalat(
                    "Batas maksimal terlalu besar untuk menambahkan tingkat baru.",
                    terakhir?.max
                )
                return@setOnClickListener
            }

            if (minSebelumnya != null && maxSebelumnya < minSebelumnya) {
                tampilkanGalat(
                    "Batas maksimal pada tingkat sebelumnya tidak boleh lebih kecil dari minimal.",
                    terakhir?.max
                )
                return@setOnClickListener
            }

            val barisBaru = tambahBaris(min = (maxSebelumnya + 1).toString())
            gambarBaris()
            scroll.post {
                scroll.fullScroll(View.FOCUS_DOWN)
                barisBaru.max.requestFocus()
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setView(tampilan)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCanceledOnTouchOutside(false)

        fun setStatusProses(proses: Boolean) {
            sedangProses = proses
            dialog.setCancelable(!proses)
            btnSimpan.isEnabled = !proses
            btnSimpan.text = if (proses) "Menyimpan..." else teksTombolSimpan
            btnBatal.isEnabled = !proses
            btnTutup.isEnabled = !proses
            btnTambahTingkat.isEnabled = !proses && daftarBaris.size < 10
        }

        btnTutup.setOnClickListener {
            if (!sedangProses) dialog.dismiss()
        }
        btnBatal.setOnClickListener {
            if (!sedangProses) dialog.dismiss()
        }

        btnSimpan.setOnClickListener {
            if (sedangProses) return@setOnClickListener
            bersihkanGalat()

            val nama = inputNama.text.toString().trim()
            if (nama.isBlank()) {
                tampilkanGalat("Nama bahan wajib diisi.", inputNama)
                return@setOnClickListener
            }

            if (daftarBaris.isEmpty()) {
                tampilkanGalat("Tambahkan minimal satu tingkat harga.")
                return@setOnClickListener
            }

            val tingkatRequest = mutableListOf<TingkatHargaRequest>()

            for ((index, baris) in daftarBaris.withIndex()) {
                val min = baris.min.text.toString().trim().toIntOrNull()
                val teksMax = baris.max.text.toString().trim()
                val max = teksMax.toIntOrNull()
                val teksHarga = baris.harga.text.toString().trim()
                val harga = teksHarga.toLongOrNull()

                if (min == null || min <= 0) {
                    tampilkanGalat(
                        "Jumlah minimal pada tingkat ${index + 1} harus lebih dari 0.",
                        baris.min
                    )
                    return@setOnClickListener
                }

                if (teksMax.isNotEmpty() && (max == null || max < min)) {
                    tampilkanGalat(
                        "Batas maksimal pada tingkat ${index + 1} tidak valid.",
                        baris.max
                    )
                    return@setOnClickListener
                }

                if (teksHarga.isNotEmpty() && (harga == null || harga <= 0L)) {
                    tampilkanGalat(
                        "Harga pada tingkat ${index + 1} harus lebih dari 0.",
                        baris.harga
                    )
                    return@setOnClickListener
                }

                val terakhir = index == daftarBaris.lastIndex
                if (!terakhir && max == null) {
                    tampilkanGalat(
                        "Isi batas maksimal pada tingkat ${index + 1}.",
                        baris.max
                    )
                    return@setOnClickListener
                }

                if (index > 0) {
                    val maxLama = tingkatRequest[index - 1].max
                    if (maxLama == null || maxLama == Int.MAX_VALUE || min != maxLama + 1) {
                        tampilkanGalat(
                            "Rentang tingkat ${index + 1} harus berurutan tanpa celah atau tumpang tindih.",
                            baris.min
                        )
                        return@setOnClickListener
                    }
                }

                tingkatRequest.add(
                    TingkatHargaRequest(
                        min = min,
                        max = max,
                        harga = harga
                    )
                )
            }

            val request = SimpanVarianRequest(
                nama = nama,
                tingkat = tingkatRequest
            )

            setStatusProses(true)

            lifecycleScope.launch {
                val hasil = if (varian == null) {
                    AdminVarianRepository.tambah(produkId, request)
                } else {
                    AdminVarianRepository.ubah(varian.id, request)
                }

                if (isFinishing || isDestroyed) {
                    sedangProses = false
                    return@launch
                }

                when (hasil) {
                    is HasilAdminApi.Berhasil -> {
                        setStatusProses(false)
                        dialog.dismiss()
                        Toast.makeText(
                            this@BahanAdminActivity,
                            if (varian == null) {
                                "Bahan berhasil ditambahkan"
                            } else {
                                "Bahan dan harga berhasil diperbarui"
                            },
                            Toast.LENGTH_SHORT
                        ).show()
                        muat()
                    }

                    HasilAdminApi.SesiBerakhir -> {
                        setStatusProses(false)
                        dialog.dismiss()
                        sesiBerakhir()
                    }

                    is HasilAdminApi.Ditolak -> {
                        setStatusProses(false)
                        tampilkanGalat(hasil.pesan)
                    }

                    HasilAdminApi.TidakTerhubung -> {
                        setStatusProses(false)
                        tampilkanGalat(
                            "Server tidak terjangkau. Data belum berhasil disimpan, periksa koneksi lalu coba lagi."
                        )
                    }
                }
            }
        }

        dialog.show()
        dialog.window?.apply {
            clearFlags(
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM
            )
            @Suppress("DEPRECATION")
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            setLayout(lebarDialog, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    // AKTIF / NONAKTIF

    private fun konfirmasiNonaktif(v: VarianAdmin) {
        AlertDialog.Builder(this)
            .setTitle("Nonaktifkan bahan?")
            .setMessage(
                "Bahan \"${v.nama}\" tidak akan tampil lagi di form " +
                        "pemesanan pelanggan. Pesanan lama tetap aman, dan " +
                        "bahan ini bisa diaktifkan lagi kapan saja."
            )
            .setPositiveButton("Ya, nonaktifkan") { _, _ ->
                ubahAktif(v, false)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun ubahAktif(
        v: VarianAdmin,
        aktifBaru: Boolean
    ) {
        if (sedangProses) return

        sedangProses = true

        lifecycleScope.launch {
            val hasil =
                com.pointsindonesia.katalog.data.KatalogRepository
                    .adminUbahAktifVarian(v.id, aktifBaru)

            sedangProses = false

            when (hasil) {
                is HasilAdminApi.Berhasil -> {
                    val baru = hasil.data

                    semua = semua.map {
                        if (it.id == baru.id) baru else it
                    }

                    tampilkanDaftar()

                    Toast.makeText(
                        this@BahanAdminActivity,
                        if (baru.aktif) {
                            "Bahan diaktifkan"
                        } else {
                            "Bahan dinonaktifkan"
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                }

                HasilAdminApi.SesiBerakhir -> sesiBerakhir()

                is HasilAdminApi.Ditolak ->
                    dialogInfo("Belum bisa diubah", hasil.pesan)

                HasilAdminApi.TidakTerhubung ->
                    Toast.makeText(
                        this@BahanAdminActivity,
                        "Server tidak terjangkau. Status belum berubah.",
                        Toast.LENGTH_LONG
                    ).show()
            }
        }
    }

    private fun dialogInfo(judul: String, isi: String) {
        AlertDialog.Builder(this)
            .setTitle(judul)
            .setMessage(isi)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun sesiBerakhir() {
        AdminSesi.keluar(this)

        AlertDialog.Builder(this)
            .setTitle("Sesi admin berakhir")
            .setMessage("Silakan masuk lagi untuk melanjutkan.")
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ ->
                PilihPeranActivity.bukaBaru(this)
                finish()
            }
            .show()
    }

    private fun dp(nilai: Int): Int =
        (nilai * resources.displayMetrics.density).toInt()
}
