package com.pointsindonesia.katalog

import android.content.ClipData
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
import android.widget.EditText
import android.widget.HorizontalScrollView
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
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.gson.Gson
import com.pointsindonesia.katalog.data.ApiClient
import com.pointsindonesia.katalog.data.ApiGalat
import com.pointsindonesia.katalog.data.Estimasi
import com.pointsindonesia.katalog.data.GrupSpesifikasi
import com.pointsindonesia.katalog.data.KatalogRepository
import com.pointsindonesia.katalog.data.PesananDetail
import com.pointsindonesia.katalog.data.PesananRequest
import com.pointsindonesia.katalog.data.PilihanSpesifikasi
import com.pointsindonesia.katalog.data.ProdukKatalog
import com.pointsindonesia.katalog.data.RiwayatLokal
import com.pointsindonesia.katalog.data.TingkatHarga
import com.pointsindonesia.katalog.data.UkuranJumlah
import com.pointsindonesia.katalog.data.VarianKatalog
import com.pointsindonesia.katalog.data.WarnaUmum
import com.pointsindonesia.katalog.data.keRupiah
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class FormPesananActivity : AppCompatActivity() {

    companion object {
        fun buka(context: Context, kategoriId: String, produkId: Int = -1) {
            val i = Intent(context, FormPesananActivity::class.java)
            i.putExtra("kategoriId", kategoriId)
            i.putExtra("produkId", produkId)
            context.startActivity(i)
        }
    }

    // ===== Status form =====
    private var kategoriId = "sablon"
    private var layananNama = ""
    private var daftarProduk: List<ProdukKatalog> = emptyList()
    private var produk: ProdukKatalog? = null
    private var varian: VarianKatalog? = null
    private val pilihanSpek = LinkedHashMap<String, String>()
    private var warnaNama: String? = null
    private var warnaHex: String? = null
    private val jumlahUkuran = LinkedHashMap<String, Int>()
    private var sedangIsiOtomatis = false
    private var sedangKirim = false

    // ===== Status sablon / bordir =====
    private val sablon = PilihanSablon()
    private var sablonDisentuh = false

    // ===== Tampilan =====
    private lateinit var scrollForm: ScrollView
    private lateinit var tvFormSub: TextView
    private lateinit var edtNama: EditText
    private lateinit var tvPilihProduk: TextView
    private lateinit var bagianVarian: View
    private lateinit var wadahVarian: LinearLayout
    private lateinit var tvInfoMinimal: TextView
    private lateinit var bagianSpesifikasi: View
    private lateinit var wadahSpesifikasi: LinearLayout
    private lateinit var bagianLanjut: View
    private lateinit var wadahWarna: LinearLayout
    private lateinit var viewWarnaPreview: View
    private lateinit var edtWarnaHex: EditText
    private lateinit var tvWarnaError: TextView
    private lateinit var wadahUkuran: LinearLayout
    private lateinit var tvTotalJumlah: TextView
    private lateinit var tvEstimasiJudul: TextView
    private lateinit var tvEstimasiIsi: TextView
    private lateinit var edtCatatan: EditText
    private lateinit var tvTotalBawah: TextView
    private lateinit var btnInputPesanan: MaterialButton

    private lateinit var tvSablonJudul: TextView
    private lateinit var tvSablonSub: TextView
    private lateinit var wadahDengan: LinearLayout
    private lateinit var bagianSablonRinci: View
    private lateinit var wadahElemenSablon: LinearLayout
    private lateinit var wadahPosisiSablon: LinearLayout
    private lateinit var mockupSablon: MockupSablonView
    private lateinit var tvSablonInfo: TextView
    private lateinit var tvSablonError: TextView
    private lateinit var bagianBentrok: View
    private lateinit var tvBentrok: TextView
    private lateinit var btnHubungiAdminSablon: MaterialButton
    private lateinit var bagianCsv: View
    private lateinit var btnTemplateCsv: MaterialButton

    // ===== Kartu bagian dan lencana nomor =====
    private lateinit var cardPemesan: View
    private lateinit var cardProduk: View
    private lateinit var cardWarna: View
    private lateinit var cardUkuran: View
    private lateinit var cardSablon: View
    private lateinit var lencana: List<TextView>

    private val biru = 0xFF0D52DC.toInt()
    private val merah = 0xFFC62828.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_form_pesanan)

        kategoriId = intent.getStringExtra("kategoriId") ?: "sablon"
        val produkAwal = intent.getIntExtra("produkId", -1)

        scrollForm = findViewById(R.id.scrollForm)
        tvFormSub = findViewById(R.id.tvFormSub)
        edtNama = findViewById(R.id.edtNama)
        tvPilihProduk = findViewById(R.id.tvPilihProduk)
        bagianVarian = findViewById(R.id.bagianVarian)
        wadahVarian = findViewById(R.id.wadahVarian)
        tvInfoMinimal = findViewById(R.id.tvInfoMinimal)
        bagianSpesifikasi = findViewById(R.id.bagianSpesifikasi)
        wadahSpesifikasi = findViewById(R.id.wadahSpesifikasi)
        bagianLanjut = findViewById(R.id.bagianLanjut)
        wadahWarna = findViewById(R.id.wadahWarna)
        viewWarnaPreview = findViewById(R.id.viewWarnaPreview)
        edtWarnaHex = findViewById(R.id.edtWarnaHex)
        tvWarnaError = findViewById(R.id.tvWarnaError)
        wadahUkuran = findViewById(R.id.wadahUkuran)
        tvTotalJumlah = findViewById(R.id.tvTotalJumlah)
        tvEstimasiJudul = findViewById(R.id.tvEstimasiJudul)
        tvEstimasiIsi = findViewById(R.id.tvEstimasiIsi)
        edtCatatan = findViewById(R.id.edtCatatan)
        tvTotalBawah = findViewById(R.id.tvTotalBawah)
        btnInputPesanan = findViewById(R.id.btnInputPesanan)

        tvSablonJudul = findViewById(R.id.tvSablonJudul)
        tvSablonSub = findViewById(R.id.tvSablonSub)
        wadahDengan = findViewById(R.id.wadahDengan)
        bagianSablonRinci = findViewById(R.id.bagianSablonRinci)
        wadahElemenSablon = findViewById(R.id.wadahElemenSablon)
        wadahPosisiSablon = findViewById(R.id.wadahPosisiSablon)
        mockupSablon = findViewById(R.id.mockupSablon)
        tvSablonInfo = findViewById(R.id.tvSablonInfo)
        tvSablonError = findViewById(R.id.tvSablonError)
        bagianBentrok = findViewById(R.id.bagianBentrok)
        tvBentrok = findViewById(R.id.tvBentrok)
        btnHubungiAdminSablon = findViewById(R.id.btnHubungiAdminSablon)
        bagianCsv = findViewById(R.id.bagianCsv)
        btnTemplateCsv = findViewById(R.id.btnTemplateCsv)

        cardPemesan = findViewById(R.id.cardPemesan)
        cardProduk = findViewById(R.id.cardProduk)
        cardWarna = findViewById(R.id.cardWarna)
        cardUkuran = findViewById(R.id.cardUkuran)
        cardSablon = findViewById(R.id.cardSablon)
        lencana = listOf(
            findViewById(R.id.tvBadge1), findViewById(R.id.tvBadge2), findViewById(R.id.tvBadge3),
            findViewById(R.id.tvBadge4), findViewById(R.id.tvBadge5)
        )

        // ===== Inset status bar, navigasi, dan keyboard =====
        val header = findViewById<View>(R.id.headerForm)
        val areaBawah = findViewById<View>(R.id.areaBawah)
        val atasAwal = header.paddingTop
        val bawahAwal = areaBawah.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.rootForm)) { _, insets ->
            val bar = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            header.setPadding(
                header.paddingLeft, atasAwal + bar.top,
                header.paddingRight, header.paddingBottom
            )
            areaBawah.setPadding(
                areaBawah.paddingLeft, areaBawah.paddingTop,
                areaBawah.paddingRight, bawahAwal + maxOf(bar.bottom, ime.bottom)
            )
            insets
        }

        findViewById<View>(R.id.btnKembali).setOnClickListener { finish() }

        // ===== Persiapan tampilan =====
        siapkanUkuran()
        isiWarnaChip()
        setPreview(null)

        findViewById<View>(R.id.kotakProduk).setOnClickListener { dialogProduk() }

        edtNama.doAfterTextChanged { segarkanProgres() }

        edtWarnaHex.doAfterTextChanged { teks ->
            if (sedangIsiOtomatis) return@doAfterTextChanged
            // Chip warna hanya digambar ulang kalau sebelumnya ada chip yang aktif
            if (warnaNama != null) {
                warnaNama = null
                isiWarnaChip()
            }
            prosesHex(teks?.toString().orEmpty())
            segarkanProgres()
        }

        btnTemplateCsv.setOnClickListener { bagikanTemplate() }
        btnInputPesanan.setOnClickListener { kirim() }
        perbaruiEstimasi()

        // ===== Data =====
        lifecycleScope.launch {
            val kategori = KatalogRepository.ambilKategori().firstOrNull { it.id == kategoriId }
            layananNama = kategori?.nama ?: kategoriId.replaceFirstChar { it.uppercase() }
            tvFormSub.text = layananNama

            daftarProduk = KatalogRepository.ambilProdukLayanan(kategoriId)
            if (produkAwal > 0) {
                daftarProduk.firstOrNull { it.id == produkAwal }?.let { pilihProduk(it) }
            }
        }
    }

    // =====================================================
    // PROGRES BAGIAN (lencana nomor menjadi centang)
    // =====================================================
    private fun statusBagian(): List<Boolean> {
        val p = produk
        val v = varian
        val total = jumlahUkuran.values.sum()

        val pemesanOk = edtNama.text.toString().isNotBlank()
        val produkOk = p != null && v != null &&
                (!p.custom || p.spesifikasi.all { pilihanSpek[it.nama] != null })
        val warnaOk = warnaHex != null
        val ukuranOk = v != null && total > 0 && v.hitung(total) !is Estimasi.DiBawahMinimal
        val sablonOk = !sablon.dengan || sablon.lengkap()

        return listOf(pemesanOk, produkOk, warnaOk, ukuranOk, sablonOk)
    }

    private fun segarkanProgres() {
        if (!::lencana.isInitialized) return
        val status = statusBagian()
        for (i in status.indices) {
            val badge = lencana[i]
            if (status[i]) {
                badge.text = "✓"
                badge.setBackgroundResource(R.drawable.bg_lencana_selesai)
            } else {
                badge.text = (i + 1).toString()
                badge.setBackgroundResource(R.drawable.bg_lencana_nomor)
            }
        }
    }

    // Menggulir form sampai bagian yang kurang terlihat di atas
    private fun gulirKe(target: View) {
        scrollForm.post {
            val isi = scrollForm.getChildAt(0) ?: return@post
            var y = 0
            var v: View = target
            while (v !== isi) {
                y += v.top
                v = (v.parent as? View) ?: break
            }
            scrollForm.smoothScrollTo(0, maxOf(0, y - dp(8)))
        }
    }

    // =====================================================
    // PRODUK dan VARIAN
    // =====================================================
    private fun dialogProduk() {
        if (daftarProduk.isEmpty()) {
            pesan("Daftar produk belum dimuat")
            return
        }

        val dialog = BottomSheetDialog(this)
        val inflater = LayoutInflater.from(this)
        val tampilan = inflater.inflate(R.layout.dialog_pilih_produk, null)

        val tvSub = tampilan.findViewById<TextView>(R.id.tvSheetLayanan)
        val wadahFilter = tampilan.findViewById<LinearLayout>(R.id.wadahFilter)
        val scroll = tampilan.findViewById<ScrollView>(R.id.scrollProduk)
        val wadahProduk = tampilan.findViewById<LinearLayout>(R.id.wadahProduk)
        val tvKosong = tampilan.findViewById<TextView>(R.id.tvKosong)

        tvSub.text = layananNama

        val daftarFilter = listOf("Semua", "Standar", "Custom")
        var filterAktif = "Semua"
        val tinggiMaks = (resources.displayMetrics.heightPixels * 0.5).toInt()
        val lebarLayar = resources.displayMetrics.widthPixels

        fun isiDaftar() {
            wadahProduk.removeAllViews()
            val tampil = when (filterAktif) {
                "Standar" -> daftarProduk.filter { !it.custom }
                "Custom" -> daftarProduk.filter { it.custom }
                else -> daftarProduk
            }
            tvKosong.visibility = if (tampil.isEmpty()) View.VISIBLE else View.GONE

            for (p in tampil) {
                val kartu = inflater.inflate(R.layout.item_produk_pilihan, wadahProduk, false) as MaterialCardView
                val terpilih = produk?.id == p.id

                kartu.findViewById<TextView>(R.id.tvNamaProduk).text = p.nama
                kartu.findViewById<View>(R.id.tvLencanaCustom).visibility =
                    if (p.custom) View.VISIBLE else View.GONE
                kartu.findViewById<TextView>(R.id.tvHargaMulai).text = teksHargaMulai(p)
                kartu.findViewById<View>(R.id.tvCentang).visibility =
                    if (terpilih) View.VISIBLE else View.GONE

                if (terpilih) {
                    kartu.strokeWidth = dp(2)
                    kartu.strokeColor = biru
                }

                kartu.setOnClickListener {
                    dialog.dismiss()
                    pilihProduk(p)
                }
                wadahProduk.addView(kartu)
            }
            batasiTinggi(scroll, tinggiMaks, lebarLayar)
        }

        fun isiFilter() {
            isiChip(wadahFilter, daftarFilter, filterAktif) { pilih ->
                filterAktif = pilih
                isiFilter()
                isiDaftar()
            }
        }

        isiFilter()
        isiDaftar()

        dialog.setContentView(tampilan)
        // Latar bawaan sheet dibuat transparan supaya sudut membulat terlihat
        (tampilan.parent as? View)?.setBackgroundColor(Color.TRANSPARENT)
        dialog.behavior.skipCollapsed = true
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.show()
    }

    // Harga tingkat pertama termurah dari semua varian, atau konfirmasi admin
    private fun teksHargaMulai(p: ProdukKatalog): String {
        val termurah = p.varian.mapNotNull { it.tingkat.firstOrNull()?.harga }.minOrNull()
        val harga = if (termurah != null) "mulai ${termurah.keRupiah()}/pcs" else "Harga dikonfirmasi admin"
        return "$harga  •  ${p.varian.size} varian"
    }

    private fun pilihProduk(p: ProdukKatalog) {
        produk = p
        varian = null
        pilihanSpek.clear()

        tvPilihProduk.text = p.nama
        tvPilihProduk.setTextColor(0xFF1A1A1A.toInt())

        bagianVarian.visibility = View.VISIBLE
        bagianSpesifikasi.visibility = View.GONE
        bagianLanjut.visibility = View.GONE
        tvInfoMinimal.visibility = View.GONE

        tampilVarian()
        if (p.varian.size == 1) pilihVarian(p.varian[0])
        bangunSablon()
        perbaruiEstimasi()
    }

    private fun tampilVarian() {
        val p = produk ?: return
        isiChip(wadahVarian, p.varian.map { it.nama }, varian?.nama) { nama ->
            p.varian.firstOrNull { it.nama == nama }?.let { pilihVarian(it) }
        }
    }

    private fun pilihVarian(v: VarianKatalog) {
        varian = v
        tampilVarian()

        val minimal = v.minimalPesanan()
        if (minimal > 1) {
            tvInfoMinimal.text = "Minimal pemesanan $minimal pcs untuk varian ini."
            tvInfoMinimal.visibility = View.VISIBLE
        } else {
            tvInfoMinimal.visibility = View.GONE
        }

        bagianLanjut.visibility = View.VISIBLE
        bangunSpesifikasi()
        perbaruiEstimasi()
    }

    // =====================================================
    // SPESIFIKASI CUSTOM
    // =====================================================
    private fun bangunSpesifikasi() {
        wadahSpesifikasi.removeAllViews()
        val p = produk
        if (p == null || !p.custom) {
            bagianSpesifikasi.visibility = View.GONE
            return
        }
        bagianSpesifikasi.visibility = View.VISIBLE

        for (g in p.spesifikasi) {
            // Grup yang hanya punya satu pilihan langsung terisi
            if (g.opsi.size == 1 && pilihanSpek[g.nama] == null) {
                pilihanSpek[g.nama] = g.opsi[0]
            }

            val label = TextView(this)
            label.text = g.nama
            label.textSize = 13f
            label.setTypeface(label.typeface, Typeface.BOLD)
            label.setTextColor(0xFF1A1A1A.toInt())
            val lpLabel = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lpLabel.topMargin = dp(12)
            label.layoutParams = lpLabel

            val (scroll, baris) = buatBarisChip()
            val lpScroll = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lpScroll.topMargin = dp(6)
            scroll.layoutParams = lpScroll

            wadahSpesifikasi.addView(label)
            wadahSpesifikasi.addView(scroll)
            isiGrup(baris, g)
        }
    }

    private fun isiGrup(baris: LinearLayout, g: GrupSpesifikasi) {
        isiChip(baris, g.opsi, pilihanSpek[g.nama]) { pilih ->
            pilihanSpek[g.nama] = pilih
            isiGrup(baris, g)
            segarkanProgres()
        }
    }

    // =====================================================
    // WARNA
    // =====================================================
    private fun isiWarnaChip() {
        wadahWarna.removeAllViews()
        for (w in KatalogRepository.ambilWarnaUmum()) {
            val aktif = warnaNama == w.nama

            val chip = LinearLayout(this)
            chip.orientation = LinearLayout.HORIZONTAL
            chip.gravity = Gravity.CENTER_VERTICAL
            chip.setBackgroundResource(if (aktif) R.drawable.bg_pilihan_aktif else R.drawable.bg_pilihan)
            chip.setPadding(dp(12), dp(8), dp(14), dp(8))

            val titik = View(this)
            val bg = GradientDrawable()
            bg.shape = GradientDrawable.OVAL
            bg.setColor(Color.parseColor(w.hex))
            bg.setStroke(dp(1), 0xFFB8C2D1.toInt())
            titik.background = bg
            titik.layoutParams = LinearLayout.LayoutParams(dp(16), dp(16))

            val teks = TextView(this)
            teks.text = w.nama
            teks.textSize = 13f
            teks.setTypeface(teks.typeface, Typeface.BOLD)
            teks.setTextColor(if (aktif) Color.WHITE else biru)
            val lpTeks = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lpTeks.leftMargin = dp(8)
            teks.layoutParams = lpTeks

            chip.addView(titik)
            chip.addView(teks)

            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lp.rightMargin = dp(8)
            chip.layoutParams = lp
            chip.setOnClickListener { pilihWarna(w) }
            wadahWarna.addView(chip)
        }
    }

    private fun pilihWarna(w: WarnaUmum) {
        warnaNama = w.nama
        sedangIsiOtomatis = true
        edtWarnaHex.setText(w.hex)
        sedangIsiOtomatis = false
        prosesHex(w.hex)
        isiWarnaChip()
        segarkanProgres()
    }

    private fun prosesHex(masuk: String) {
        val bersih = masuk.trim()
        if (bersih.isEmpty()) {
            warnaHex = null
            tvWarnaError.visibility = View.GONE
            setPreview(null)
            return
        }
        val hex = normalisasiHex(bersih)
        if (hex == null) {
            warnaHex = null
            tvWarnaError.text = "Kode warna tidak valid"
            tvWarnaError.visibility = View.VISIBLE
            setPreview(null)
        } else {
            warnaHex = hex
            tvWarnaError.visibility = View.GONE
            setPreview(hex)
        }
    }

    // Menerima "#0D52DC", "0d52dc", atau "#F00", mengembalikan "#RRGGBB" huruf besar
    private fun normalisasiHex(masuk: String): String? {
        val t = masuk.trim().removePrefix("#")
        if (!Regex("^([0-9A-Fa-f]{3}|[0-9A-Fa-f]{6})$").matches(t)) return null
        val enam = if (t.length == 3) t.map { "$it$it" }.joinToString("") else t
        return "#" + enam.uppercase()
    }

    private fun setPreview(hex: String?) {
        val bg = GradientDrawable()
        bg.cornerRadius = dp(12).toFloat()
        bg.setStroke(dp(1), 0xFFD9E1EE.toInt())
        bg.setColor(if (hex != null) Color.parseColor(hex) else 0xFFF1F3F6.toInt())
        viewWarnaPreview.background = bg
    }

    // =====================================================
    // JUMLAH PER UKURAN
    // =====================================================
    private fun siapkanUkuran() {
        val inflater = LayoutInflater.from(this)
        for (u in KatalogRepository.ambilUkuranKatalog()) {
            jumlahUkuran[u] = 0
            val baris = inflater.inflate(R.layout.item_ukuran_qty, wadahUkuran, false)
            baris.findViewById<TextView>(R.id.tvUkuranNama).text = u

            val edt = baris.findViewById<EditText>(R.id.edtJumlahUkuran)
            edt.doAfterTextChanged {
                jumlahUkuran[u] = it?.toString()?.toIntOrNull() ?: 0
                perbaruiEstimasi()
            }
            baris.findViewById<View>(R.id.btnKurang).setOnClickListener {
                val sekarang = edt.text.toString().toIntOrNull() ?: 0
                edt.setText(maxOf(0, sekarang - 1).toString())
            }
            baris.findViewById<View>(R.id.btnTambah).setOnClickListener {
                val sekarang = edt.text.toString().toIntOrNull() ?: 0
                edt.setText(minOf(9999, sekarang + 1).toString())
            }
            wadahUkuran.addView(baris)
        }
    }

    // =====================================================
    // SABLON / BORDIR
    // =====================================================
    private fun teknikSekarang(): String {
        val p = produk ?: return "Sablon"
        return SablonHelper.teknik(p.layananId, p.nama)
    }

    private fun punyaLenganSekarang(): Boolean {
        val p = produk ?: return true
        return SablonHelper.punyaLengan(p.nama)
    }

    private fun bangunSablon() {
        val p = produk ?: return
        val teknik = SablonHelper.teknik(p.layananId, p.nama)
        val punyaLengan = SablonHelper.punyaLengan(p.nama)

        // Layanan Sablon default "Dengan", layanan Konveksi default "Tanpa"
        if (!sablonDisentuh) sablon.dengan = p.layananId == "sablon"
        // Produk tanpa lengan (Vest/Rompi) tidak bisa memakai posisi lengan
        if (!punyaLengan) sablon.lepasLengan()

        tvSablonJudul.text = teknik
        tvSablonSub.text = "$teknik sudah termasuk dalam harga produk. Ketentuan teknis dikonfirmasi admin."
        mockupSablon.setTampilLengan(punyaLengan)
        segarkanSablon()
    }

    private fun segarkanSablon() {
        if (produk == null) return
        segarkanProgres()
        val teknik = teknikSekarang()
        val tanpa = "Tanpa $teknik"
        val dengan = "Dengan $teknik"

        isiChip(wadahDengan, listOf(tanpa, dengan), if (sablon.dengan) dengan else tanpa) { pilih ->
            sablonDisentuh = true
            sablon.dengan = pilih == dengan
            segarkanSablon()
        }

        bagianSablonRinci.visibility = if (sablon.dengan) View.VISIBLE else View.GONE
        tvSablonError.visibility = View.GONE
        bagianBentrok.visibility = View.GONE
        bagianCsv.visibility = View.GONE
        if (!sablon.dengan) return

        isiChipElemen()
        bangunPosisi()
        mockupSablon.setPenanda(sablon.posisi)

        // Template CSV hanya muncul kalau ada posisi Nama yang dipilih
        if (SablonHelper.kolomNama(sablon).isNotEmpty()) bagianCsv.visibility = View.VISIBLE

        if (sablon.elemen.contains(ElemenSablon.LOGO) || sablon.elemen.contains(ElemenSablon.GAMBAR)) {
            tvSablonInfo.text = "File logo dan gambar dikirim lewat chat WhatsApp dengan menyebut kode pesanan."
            tvSablonInfo.visibility = View.VISIBLE
        } else {
            tvSablonInfo.visibility = View.GONE
        }
    }

    private fun isiChipElemen() {
        wadahElemenSablon.removeAllViews()
        for (e in ElemenSablon.values()) {
            val aktif = sablon.elemen.contains(e)
            val chip = chipKustom(
                e.label,
                if (aktif) e.warna else Color.WHITE,
                if (aktif) e.warna else 0xFFD9E1EE.toInt(),
                if (aktif) e.warnaTeks else biru
            )
            chip.setOnClickListener {
                sablon.toggleElemen(e)
                segarkanSablon()
            }
            wadahElemenSablon.addView(chip)
        }
    }

    private fun bangunPosisi() {
        wadahPosisiSablon.removeAllViews()
        val punyaLengan = punyaLenganSekarang()

        for (e in ElemenSablon.values()) {
            if (!sablon.elemen.contains(e)) continue

            val label = TextView(this)
            label.text = "Posisi ${e.label.lowercase()}"
            label.textSize = 13f
            label.setTypeface(label.typeface, Typeface.BOLD)
            label.setTextColor(0xFF1A1A1A.toInt())
            val lpLabel = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lpLabel.topMargin = dp(14)
            label.layoutParams = lpLabel

            val (scroll, baris) = buatBarisChip()
            val lpScroll = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lpScroll.topMargin = dp(6)
            scroll.layoutParams = lpScroll

            for (pos in SablonHelper.posisiBoleh(e, punyaLengan)) {
                val pemegang = sablon.posisi[pos]
                val chip = when {
                    pemegang == e -> chipKustom(pos.label, e.warna, e.warna, e.warnaTeks)
                    pemegang != null -> chipKustom(
                        "${pos.label} (dipakai ${pemegang.label})",
                        0xFFF1F3F6.toInt(), 0xFFE2E7EF.toInt(), 0xFF9AA3B2.toInt()
                    )
                    else -> chipKustom(pos.label, Color.WHITE, 0xFFD9E1EE.toInt(), biru)
                }
                chip.setOnClickListener {
                    if (sablon.togglePosisi(pos, e)) {
                        segarkanSablon()
                    } else if (pemegang != null) {
                        tampilBentrok(pos, pemegang, e)
                    }
                }
                baris.addView(chip)
            }

            wadahPosisiSablon.addView(label)
            wadahPosisiSablon.addView(scroll)
        }
    }

    private fun tampilBentrok(pos: PosisiSablon, pemegang: ElemenSablon, peminta: ElemenSablon) {
        tvBentrok.text = "Posisi ${pos.label.lowercase()} sudah dipakai ${pemegang.label.lowercase()}. " +
                "Lepas dulu ${pemegang.label.lowercase()} dari posisi itu, atau hubungi admin " +
                "kalau kamu butuh ${peminta.label.lowercase()} dan ${pemegang.label.lowercase()} di posisi yang sama."
        bagianBentrok.visibility = View.VISIBLE
        btnHubungiAdminSablon.setOnClickListener {
            WaHelper.buka(
                this,
                "Halo Points Indonesia, saya ingin menanyakan penempatan ${teknikSekarang().lowercase()}. " +
                        "Saya ingin menaruh ${peminta.label.lowercase()} dan ${pemegang.label.lowercase()} " +
                        "di posisi yang sama (${pos.label.lowercase()}). Produk: ${produk?.nama ?: "-"}."
            )
        }
    }

    private fun chipKustom(teks: String, warnaLatar: Int, warnaGaris: Int, warnaTeks: Int): TextView {
        val chip = TextView(this)
        chip.text = teks
        chip.textSize = 13f
        chip.setTypeface(chip.typeface, Typeface.BOLD)
        chip.setTextColor(warnaTeks)
        val bg = GradientDrawable()
        bg.cornerRadius = dp(20).toFloat()
        bg.setColor(warnaLatar)
        bg.setStroke(dp(1), warnaGaris)
        chip.background = bg
        chip.setPadding(dp(16), dp(10), dp(16), dp(10))
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.rightMargin = dp(8)
        chip.layoutParams = lp
        return chip
    }

    // =====================================================
    // TEMPLATE CSV
    // =====================================================
    private fun bagikanTemplate() {
        val p = produk ?: return
        val kolom = SablonHelper.kolomNama(sablon)
        if (kolom.isEmpty()) {
            pesan("Pilih posisi nama dulu")
            return
        }
        val ukuran = jumlahUkuran.filter { it.value > 0 }
        if (ukuran.isEmpty()) {
            pesan("Isi jumlah per ukuran dulu")
            return
        }

        val uri = TemplateCsv.buat(this, edtNama.text.toString().trim(), p.nama, ukuran, kolom)
        if (uri == null) {
            pesan("Template gagal dibuat")
            return
        }

        val kirimFile = Intent(Intent.ACTION_SEND)
        kirimFile.type = "text/csv"
        kirimFile.putExtra(Intent.EXTRA_STREAM, uri)
        kirimFile.putExtra(Intent.EXTRA_SUBJECT, "Template daftar nama - Points Indonesia")
        kirimFile.clipData = ClipData.newRawUri("", uri)
        kirimFile.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            startActivity(Intent.createChooser(kirimFile, "Bagikan template nama"))
        } catch (e: Exception) {
            pesan("Tidak ada aplikasi untuk membuka file")
        }
    }

    // =====================================================
    // ESTIMASI HARGA
    // =====================================================
    private fun rentang(t: TingkatHarga): String = when {
        t.max == null -> "> ${t.min - 1} pcs"
        t.min == t.max -> "${t.min} pcs"
        else -> "${t.min}–${t.max} pcs"
    }

    private fun perbaruiEstimasi() {
        segarkanProgres()

        val total = jumlahUkuran.values.sum()
        tvTotalJumlah.text = "Total: $total pcs"
        tvEstimasiJudul.setTextColor(biru)

        val v = varian
        if (v == null) {
            tvEstimasiJudul.text = "—"
            tvEstimasiIsi.text = "Pilih produk dan varian untuk melihat estimasi."
            tvTotalBawah.text = "—"
            return
        }
        if (total == 0) {
            tvEstimasiJudul.text = "—"
            tvEstimasiIsi.text = "Isi jumlah per ukuran untuk melihat estimasi."
            tvTotalBawah.text = "—"
            return
        }

        when (val e = v.hitung(total)) {
            is Estimasi.Normal -> {
                tvEstimasiJudul.text = e.total.keRupiah()
                tvEstimasiIsi.text =
                    "${e.hargaSatuan.keRupiah()}/pcs × $total pcs (tingkat ${rentang(e.tingkat)})"
                tvTotalBawah.text = e.total.keRupiah()
            }
            is Estimasi.DiBawahMinimal -> {
                tvEstimasiJudul.text = "Belum memenuhi minimal"
                tvEstimasiJudul.setTextColor(merah)
                tvEstimasiIsi.text = "Minimal pemesanan ${e.minimal} pcs untuk varian ini."
                tvTotalBawah.text = "—"
            }
            Estimasi.KonfirmasiAdmin -> {
                tvEstimasiJudul.text = "Dikonfirmasi admin"
                tvEstimasiIsi.text = "Harga untuk $total pcs dikonfirmasi admin lewat WhatsApp."
                tvTotalBawah.text = "Konfirmasi admin"
            }
            Estimasi.Kosong -> {
                tvEstimasiJudul.text = "—"
                tvEstimasiIsi.text = ""
                tvTotalBawah.text = "—"
            }
        }
    }

    // =====================================================
    // KIRIM PESANAN
    // =====================================================
    private fun kirim() {
        if (sedangKirim) return

        val nama = edtNama.text.toString().trim()
        val p = produk
        val v = varian

        if (nama.isEmpty()) {
            pesan("Isi nama pemesan dulu")
            edtNama.requestFocus()
            gulirKe(cardPemesan)
            return
        }
        if (p == null) {
            pesan("Pilih produk dulu")
            gulirKe(cardProduk)
            return
        }
        if (v == null) {
            pesan("Pilih jenis baju / bahan dulu")
            gulirKe(cardProduk)
            return
        }
        if (p.custom) {
            val kurang = p.spesifikasi.firstOrNull { pilihanSpek[it.nama] == null }
            if (kurang != null) {
                pesan("Pilih ${kurang.nama.lowercase()} dulu")
                gulirKe(cardProduk)
                return
            }
        }
        val hex = warnaHex
        if (hex == null) {
            if (edtWarnaHex.text.toString().isBlank()) {
                tvWarnaError.text = "Kode warna belum diisi"
            } else {
                tvWarnaError.text = "Kode warna tidak valid"
            }
            tvWarnaError.visibility = View.VISIBLE
            pesan("Isi kode warna yang valid (contoh: #0D52DC)")
            edtWarnaHex.requestFocus()
            gulirKe(cardWarna)
            return
        }
        val total = jumlahUkuran.values.sum()
        if (total <= 0) {
            pesan("Isi jumlah pesanan di salah satu ukuran")
            gulirKe(cardUkuran)
            return
        }
        val estimasi = v.hitung(total)
        if (estimasi is Estimasi.DiBawahMinimal) {
            dialogInfo("Jumlah belum cukup", "Minimal pemesanan ${estimasi.minimal} pcs untuk varian ini.")
            gulirKe(cardUkuran)
            return
        }
        if (sablon.dengan && !sablon.lengkap()) {
            tvSablonError.text = if (sablon.elemen.isEmpty()) {
                "Pilih minimal satu: nama, logo, atau gambar."
            } else {
                "Pilih posisi untuk setiap pilihan di atas."
            }
            tvSablonError.visibility = View.VISIBLE
            pesan("Lengkapi pilihan ${teknikSekarang().lowercase()} dulu")
            gulirKe(cardSablon)
            return
        }

        val ukuran = jumlahUkuran.filter { it.value > 0 }.map { UkuranJumlah(it.key, it.value) }
        val spek = if (p.custom) {
            p.spesifikasi.map { PilihanSpesifikasi(it.nama, pilihanSpek[it.nama] ?: "") }
        } else emptyList()
        val catatan = edtCatatan.text.toString().trim().ifEmpty { null }

        // ===== Data sablon / bordir =====
        val teknik = teknikSekarang()
        val ringkasSablon = if (sablon.dengan) SablonHelper.ringkas(sablon) else emptyList()
        val adaNama = sablon.dengan && sablon.elemen.contains(ElemenSablon.NAMA)
        val adaFile = sablon.dengan &&
                (sablon.elemen.contains(ElemenSablon.LOGO) || sablon.elemen.contains(ElemenSablon.GAMBAR))
        val blokSablon = if (sablon.dengan) SablonHelper.blokCatatan(teknik, sablon) else null

        // Blok sablon di depan, catatan pelanggan di belakang (server membatasi 1000 karakter)
        val catatanServer = listOfNotNull(blokSablon, catatan?.let { "Catatan pelanggan: $it" })
            .joinToString("\n")
            .ifEmpty { null }
            ?.take(1000)

        val data = DataPesanan(
            nama, p, v, warnaNama, hex, ukuran, spek, catatan, total, estimasi,
            teknik, ringkasSablon, adaNama, adaFile
        )
        val permintaan = PesananRequest(
            namaPemesan = nama,
            produkId = p.id,
            varianId = v.id,
            warnaNama = warnaNama,
            warnaHex = hex,
            ukuran = ukuran,
            spesifikasi = spek,
            catatan = catatanServer
        )

        dialogKonfirmasi(data) { prosesKirim(permintaan, data) }
    }

    private fun prosesKirim(permintaan: PesananRequest, data: DataPesanan) {
        setSedangKirim(true)
        lifecycleScope.launch {
            val hasil = kirimKeServer(permintaan)
            setSedangKirim(false)
            when (hasil) {
                is HasilKirim.Berhasil -> {
                    val kode = hasil.detail.kode
                    RiwayatLokal.simpan(this@FormPesananActivity, kode)
                    Toast.makeText(
                        this@FormPesananActivity,
                        "Pesanan tersimpan. Kode: $kode", Toast.LENGTH_LONG
                    ).show()
                    WaHelper.buka(this@FormPesananActivity, susunPesan(kode, data))
                    finish()
                }
                is HasilKirim.Ditolak -> {
                    dialogInfo("Pesanan belum bisa disimpan", hasil.pesan)
                }
                HasilKirim.TidakTerhubung -> {
                    AlertDialog.Builder(this@FormPesananActivity)
                        .setTitle("Server tidak terjangkau")
                        .setMessage("Pesanan belum tersimpan di riwayat. Tetap kirim lewat WhatsApp?")
                        .setPositiveButton("Kirim lewat WhatsApp") { _, _ ->
                            WaHelper.buka(this@FormPesananActivity, susunPesan(null, data))
                            finish()
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                }
            }
        }
    }

    private suspend fun kirimKeServer(req: PesananRequest): HasilKirim {
        // Data cadangan (server mati saat produk dimuat) tidak punya id varian dari server
        if (req.varianId <= 0 || req.produkId <= 0) return HasilKirim.TidakTerhubung

        return try {
            val res = ApiClient.service.kirimPesanan(req)
            val data = res.body()?.data
            if (res.isSuccessful && res.body()?.status == "ok" && data != null) {
                HasilKirim.Berhasil(data)
            } else if (res.code() == 429) {
                HasilKirim.Ditolak("Terlalu banyak percobaan. Tunggu sebentar lalu coba lagi.")
            } else if (res.code() in 400..499) {
                HasilKirim.Ditolak(bacaPesanGalat(res.errorBody()?.string()) ?: "Data pesanan tidak valid.")
            } else {
                HasilKirim.TidakTerhubung
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "kirim pesanan gagal: ${e.message}")
            HasilKirim.TidakTerhubung
        }
    }

    private fun bacaPesanGalat(json: String?): String? {
        if (json.isNullOrBlank()) return null
        return try {
            Gson().fromJson(json, ApiGalat::class.java)?.pesan
        } catch (e: Exception) {
            null
        }
    }

    private fun susunPesan(kode: String?, d: DataPesanan): String {
        val sb = StringBuilder()
        sb.append("Halo Points Indonesia, saya ingin memesan:\n\n")
        if (kode != null) sb.append("Kode pesanan: $kode\n")
        sb.append("Nama: ${d.nama}\n")
        sb.append("Layanan: $layananNama\n")
        sb.append("Produk: ${d.produk.nama}\n")
        sb.append("Jenis baju / bahan: ${d.varian.nama}\n")
        if (d.spesifikasi.isNotEmpty()) {
            sb.append("Spesifikasi:\n")
            for (s in d.spesifikasi) sb.append("- ${s.grup}: ${s.pilihan}\n")
        }
        val warna = if (d.warnaNama != null) "${d.warnaNama} (${d.warnaHex})" else d.warnaHex
        sb.append("Warna: $warna\n")
        sb.append("Jumlah: ${d.total} pcs\n")
        sb.append("Ukuran: " + d.ukuran.joinToString(", ") { "${it.ukuran} x${it.jumlah}" } + "\n")
        if (d.sablon.isNotEmpty()) {
            sb.append("${d.teknik}:\n")
            for (s in d.sablon) sb.append("- $s\n")
            if (d.adaNama) sb.append("(Daftar nama saya kirim lewat file CSV di chat ini)\n")
            if (d.adaFile) sb.append("(File logo/gambar saya kirim di chat ini)\n")
        }
        if (d.catatan != null) sb.append("Catatan: ${d.catatan}\n")
        sb.append("\n")
        val e = d.estimasi
        if (e is Estimasi.Normal) {
            sb.append("Estimasi harga: ${e.hargaSatuan.keRupiah()}/pcs x ${d.total} pcs = ${e.total.keRupiah()}\n")
        } else {
            sb.append("Estimasi harga: dikonfirmasi admin\n")
        }
        sb.append("\nMohon info selanjutnya. Terima kasih.")
        return sb.toString()
    }

    private fun setSedangKirim(ya: Boolean) {
        sedangKirim = ya
        btnInputPesanan.isEnabled = !ya
        btnInputPesanan.text = if (ya) "Menyimpan..." else "Input Pesanan"
    }

    // =====================================================
    // POPUP KONFIRMASI
    // =====================================================
    private fun dialogKonfirmasi(d: DataPesanan, lanjut: () -> Unit) {
        val tampilan = LayoutInflater.from(this).inflate(R.layout.dialog_konfirmasi_pesanan, null)
        val scroll = tampilan.findViewById<ScrollView>(R.id.scrollKonfirmasi)
        val wadah = tampilan.findViewById<LinearLayout>(R.id.wadahRingkasan)
        val tvTotal = tampilan.findViewById<TextView>(R.id.tvKonfirmasiTotal)
        val btnYa = tampilan.findViewById<View>(R.id.btnKonfirmasiYa)
        val btnPeriksa = tampilan.findViewById<View>(R.id.btnKonfirmasiPeriksa)

        // ===== Ringkasan =====
        tambahBaris(wadah, "Nama", d.nama)
        tambahBaris(wadah, "Produk", d.produk.nama)
        tambahBaris(wadah, "Bahan", d.varian.nama)
        for (s in d.spesifikasi) tambahBaris(wadah, s.grup, s.pilihan)
        val warna = if (d.warnaNama != null) "${d.warnaNama} (${d.warnaHex})" else d.warnaHex
        tambahBaris(wadah, "Warna", warna, d.warnaHex)
        tambahBaris(wadah, "Ukuran", d.ukuran.joinToString(", ") { "${it.ukuran} x${it.jumlah}" })
        tambahBaris(wadah, "Jumlah", "${d.total} pcs")
        d.sablon.forEachIndexed { i, s ->
            tambahBaris(wadah, if (i == 0) d.teknik else "", s)
        }

        val e = d.estimasi
        tvTotal.text = if (e is Estimasi.Normal) e.total.keRupiah() else "Dikonfirmasi admin"

        // ===== Dialog =====
        val dialog = AlertDialog.Builder(this).setView(tampilan).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnYa.setOnClickListener {
            dialog.dismiss()
            lanjut()
        }
        btnPeriksa.setOnClickListener { dialog.dismiss() }

        val lebarDialog = (resources.displayMetrics.widthPixels * 0.92).toInt()
        batasiTinggi(scroll, (resources.displayMetrics.heightPixels * 0.55).toInt(), lebarDialog - dp(40))

        dialog.show()
        dialog.window?.setLayout(lebarDialog, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    private fun tambahBaris(wadah: LinearLayout, label: String, nilai: String, hexTitik: String? = null) {
        val baris = LinearLayout(this)
        baris.orientation = LinearLayout.HORIZONTAL
        val lpBaris = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        if (wadah.childCount > 0) lpBaris.topMargin = dp(10)
        baris.layoutParams = lpBaris

        val tvLabel = TextView(this)
        tvLabel.text = label
        tvLabel.textSize = 12f
        tvLabel.setTextColor(0xFF8A94A6.toInt())
        tvLabel.layoutParams = LinearLayout.LayoutParams(dp(84), ViewGroup.LayoutParams.WRAP_CONTENT)

        val kolom = LinearLayout(this)
        kolom.orientation = LinearLayout.HORIZONTAL
        kolom.gravity = Gravity.CENTER_VERTICAL
        kolom.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)

        if (hexTitik != null) {
            val titik = View(this)
            val bg = GradientDrawable()
            bg.shape = GradientDrawable.OVAL
            bg.setColor(Color.parseColor(hexTitik))
            bg.setStroke(dp(1), 0xFFB8C2D1.toInt())
            titik.background = bg
            val lpTitik = LinearLayout.LayoutParams(dp(14), dp(14))
            lpTitik.rightMargin = dp(8)
            titik.layoutParams = lpTitik
            kolom.addView(titik)
        }

        val tvNilai = TextView(this)
        tvNilai.text = nilai
        tvNilai.textSize = 13f
        tvNilai.setTypeface(tvNilai.typeface, Typeface.BOLD)
        tvNilai.setTextColor(0xFF1A1A1A.toInt())
        kolom.addView(tvNilai, LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ))

        baris.addView(tvLabel)
        baris.addView(kolom)
        wadah.addView(baris)
    }

    // Membatasi tinggi ScrollView: kalau isinya lebih tinggi dari batas, bisa discroll
    private fun batasiTinggi(scroll: ScrollView, tinggiMaks: Int, lebarPx: Int) {
        val isi = scroll.getChildAt(0) ?: return
        isi.measure(
            View.MeasureSpec.makeMeasureSpec(lebarPx, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        val lp = scroll.layoutParams
        lp.height = if (isi.measuredHeight > tinggiMaks) tinggiMaks else ViewGroup.LayoutParams.WRAP_CONTENT
        scroll.layoutParams = lp
    }

    // =====================================================
    // PEMBANTU TAMPILAN
    // =====================================================
    private fun buatBarisChip(): Pair<HorizontalScrollView, LinearLayout> {
        val scroll = HorizontalScrollView(this)
        scroll.isHorizontalScrollBarEnabled = false
        val baris = LinearLayout(this)
        baris.orientation = LinearLayout.HORIZONTAL
        scroll.addView(baris)
        return Pair(scroll, baris)
    }

    private fun isiChip(
        wadah: LinearLayout,
        daftar: List<String>,
        terpilih: String?,
        onKlik: (String) -> Unit
    ) {
        wadah.removeAllViews()
        for (teks in daftar) {
            val aktif = teks == terpilih
            val chip = TextView(this)
            chip.text = teks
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
            chip.setOnClickListener { onKlik(teks) }
            wadah.addView(chip)
        }
    }

    private fun dialogInfo(judul: String, isi: String) {
        AlertDialog.Builder(this)
            .setTitle(judul)
            .setMessage(isi)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun pesan(teks: String) {
        Toast.makeText(this, teks, Toast.LENGTH_SHORT).show()
    }

    private fun dp(nilai: Int): Int = (nilai * resources.displayMetrics.density).toInt()
}

// ===== Pembantu di luar kelas =====
private data class DataPesanan(
    val nama: String,
    val produk: ProdukKatalog,
    val varian: VarianKatalog,
    val warnaNama: String?,
    val warnaHex: String,
    val ukuran: List<UkuranJumlah>,
    val spesifikasi: List<PilihanSpesifikasi>,
    val catatan: String?,
    val total: Int,
    val estimasi: Estimasi,
    val teknik: String,
    val sablon: List<String>,
    val adaNama: Boolean,
    val adaFile: Boolean
)

private sealed class HasilKirim {
    data class Berhasil(val detail: PesananDetail) : HasilKirim()
    data class Ditolak(val pesan: String) : HasilKirim()
    object TidakTerhubung : HasilKirim()
}