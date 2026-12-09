package com.pointsindonesia.katalog

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
        val min: EditText,
        val max: EditText,
        val harga: EditText
    )

    private fun buatInput(
        hintText: String,
        nilai: String = "",
        tipe: Int = InputType.TYPE_CLASS_NUMBER
    ): EditText {
        return EditText(this).apply {
            hint = hintText
            setSingleLine(true)
            inputType = tipe
            setText(nilai)
            textSize = 13f
            setPadding(dp(8), 0, dp(4), 0)
        }
    }

    private fun dialogSimpanVarian(varian: VarianAdmin?) {
        if (sedangProses) return

        val isi = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(12))
        }

        val inputNama = buatInput(
            "Nama bahan / varian",
            varian?.nama.orEmpty(),
            InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        )

        isi.addView(
            inputNama,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(54)
            )
        )

        val petunjuk = TextView(this).apply {
            text =
                "Masukkan rentang jumlah dan harga per pcs. " +
                        "Batas maksimal pada tingkat terakhir boleh diisi atau dikosongkan. " +
                        "Harga boleh dikosongkan jika perlu konfirmasi admin."
            textSize = 12f
            setTextColor(0xFF687386.toInt())
            setPadding(0, dp(8), 0, dp(12))
        }

        isi.addView(petunjuk)

        val wadahBaris = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        isi.addView(wadahBaris)

        val daftarBaris = mutableListOf<BarisEditor>()

        fun tambahBaris(
            min: String = "",
            max: String = "",
            harga: String = ""
        ) {
            daftarBaris.add(
                BarisEditor(
                    buatInput("Min", min),
                    buatInput("Maks", max),
                    buatInput("Harga", harga)
                )
            )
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

            daftarBaris.forEachIndexed { index, baris ->
                val blok = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(0, dp(5), 0, dp(8))
                }

                val judul = TextView(this).apply {
                    text = "Tingkat harga ${index + 1}"
                    textSize = 13f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(0xFF1A1A1A.toInt())
                }

                blok.addView(judul)

                val kolom = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }

                baris.min.layoutParams =
                    LinearLayout.LayoutParams(0, dp(50), 0.8f)
                        .apply { marginEnd = dp(4) }

                baris.max.layoutParams =
                    LinearLayout.LayoutParams(0, dp(50), 0.8f)
                        .apply { marginEnd = dp(4) }

                baris.harga.layoutParams =
                    LinearLayout.LayoutParams(0, dp(50), 1.2f)

                kolom.addView(baris.min)
                kolom.addView(baris.max)
                kolom.addView(baris.harga)

                blok.addView(kolom)

                if (daftarBaris.size > 1) {
                    val tombolHapus = MaterialButton(
                        this,
                        null,
                        com.google.android.material.R.attr.materialButtonOutlinedStyle
                    ).apply {
                        text = "Hapus tingkat ini"
                        textSize = 11f
                        setTextColor(merah)
                        strokeColor = ColorStateList.valueOf(merah)

                        setOnClickListener {
                            daftarBaris.removeAt(index)
                            gambarBaris()
                        }
                    }

                    blok.addView(tombolHapus)
                }

                wadahBaris.addView(blok)
            }
        }

        gambarBaris()

        val tombolTambah = MaterialButton(
            this,
            null,
            com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = "+ Tambah tingkat harga"
            setTextColor(biru)
            strokeColor = ColorStateList.valueOf(biru)

            setOnClickListener {
                if (daftarBaris.size >= 10) {
                    dialogInfo(
                        "Batas tingkat harga",
                        "Maksimal 10 tingkat harga."
                    )
                    return@setOnClickListener
                }

                val maxSebelumnya =
                    daftarBaris.lastOrNull()
                        ?.max?.text?.toString()
                        ?.trim()?.toIntOrNull()

                if (maxSebelumnya == null) {
                    dialogInfo(
                        "Batas maksimal belum diisi",
                        "Isi batas maksimal pada tingkat sebelumnya sebelum menambah tingkat baru."
                    )
                    return@setOnClickListener
                }

                if (maxSebelumnya == Int.MAX_VALUE) {
                    dialogInfo(
                        "Batas maksimal tidak valid",
                        "Batas maksimal terlalu besar untuk menambahkan tingkat baru."
                    )
                    return@setOnClickListener
                }

                tambahBaris(min = (maxSebelumnya + 1).toString())
                gambarBaris()
            }
        }

        isi.addView(tombolTambah)

        val scroll = ScrollView(this).apply {
            addView(isi)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(
                if (varian == null) {
                    "Tambah bahan"
                } else {
                    "Edit bahan dan harga"
                }
            )
            .setView(scroll)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
                    if (sedangProses) return@setOnClickListener

                    val nama = inputNama.text.toString().trim()

                    if (nama.isBlank()) {
                        inputNama.error = "Nama bahan wajib diisi"
                        return@setOnClickListener
                    }

                    if (daftarBaris.isEmpty()) {
                        dialogInfo(
                            "Data belum lengkap",
                            "Tambahkan minimal satu tingkat harga."
                        )
                        return@setOnClickListener
                    }

                    val tingkatRequest =
                        mutableListOf<TingkatHargaRequest>()

                    for ((index, baris) in daftarBaris.withIndex()) {
                        val min = baris.min.text.toString()
                            .trim().toIntOrNull()

                        val teksMax = baris.max.text.toString().trim()
                        val max = teksMax.toIntOrNull()

                        val teksHarga =
                            baris.harga.text.toString().trim()
                        val harga = teksHarga.toLongOrNull()

                        if (min == null || min <= 0) {
                            baris.min.error =
                                "Jumlah minimal harus lebih dari 0"
                            return@setOnClickListener
                        }

                        if (
                            teksMax.isNotEmpty() &&
                            (max == null || max < min)
                        ) {
                            baris.max.error =
                                "Batas maksimal tidak valid"
                            return@setOnClickListener
                        }

                        if (
                            teksHarga.isNotEmpty() &&
                            (harga == null || harga <= 0L)
                        ) {
                            baris.harga.error =
                                "Harga harus lebih dari 0"
                            return@setOnClickListener
                        }

                        val terakhir =
                            index == daftarBaris.lastIndex

                        if (!terakhir && max == null) {
                            baris.max.error =
                                "Isi batas maksimal tingkat ini"
                            return@setOnClickListener
                        }

                        // Batas maksimal tingkat terakhir boleh diisi
                        // maupun dikosongkan.

                        if (index > 0) {
                            val maxLama =
                                tingkatRequest[index - 1].max

                            if (
                                maxLama == null ||
                                maxLama == Int.MAX_VALUE ||
                                min != maxLama + 1
                            ) {
                                baris.min.error =
                                    "Rentang harus berurutan tanpa celah atau tumpang tindih"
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

                    sedangProses = true

                    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .isEnabled = false

                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                        .isEnabled = false

                    lifecycleScope.launch {
                        val hasil = if (varian == null) {
                            AdminVarianRepository.tambah(
                                produkId,
                                request
                            )
                        } else {
                            AdminVarianRepository.ubah(
                                varian.id,
                                request
                            )
                        }

                        sedangProses = false

                        when (hasil) {
                            is HasilAdminApi.Berhasil -> {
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
                                dialog.dismiss()
                                sesiBerakhir()
                            }

                            is HasilAdminApi.Ditolak -> {
                                dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                                ).isEnabled = true

                                dialog.getButton(
                                    AlertDialog.BUTTON_NEGATIVE
                                ).isEnabled = true

                                dialogInfo(
                                    "Tidak dapat menyimpan",
                                    hasil.pesan
                                )
                            }

                            HasilAdminApi.TidakTerhubung -> {
                                dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                                ).isEnabled = true

                                dialog.getButton(
                                    AlertDialog.BUTTON_NEGATIVE
                                ).isEnabled = true

                                dialogInfo(
                                    "Server tidak terjangkau",
                                    "Data belum berhasil disimpan. Periksa koneksi server lalu coba lagi."
                                )
                            }
                        }
                    }
                }
        }

        dialog.show()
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
