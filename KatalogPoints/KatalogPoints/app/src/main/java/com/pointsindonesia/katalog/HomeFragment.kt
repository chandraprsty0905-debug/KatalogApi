package com.pointsindonesia.katalog

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.RenderEffect
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.pointsindonesia.katalog.data.KatalogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeFragment : Fragment() {

    private val handler = Handler(Looper.getMainLooper())
    private var pager: ViewPager2? = null
    private var rvKlien: RecyclerView? = null
    private var jumlahBanner = 0

    // Banner bergeser otomatis tiap 3,5 detik
    private val geserOtomatis = object : Runnable {
        override fun run() {
            val vp = pager ?: return
            if (jumlahBanner > 1) {
                vp.currentItem = (vp.currentItem + 1) % jumlahBanner
            }
            handler.postDelayed(this, 3500)
        }
    }

    // Logo klien bergulir pelan terus-menerus
    private val gulirKlien = object : Runnable {
        override fun run() {
            rvKlien?.scrollBy(3, 0)
            handler.postDelayed(this, 20)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        siapkanHeader(view)
        buatChipKategori(view)
        siapkanBanner(view)
        siapkanKlien(view)
        siapkanFotoLebar(view)
        siapkanProduksi(view)
        siapkanLayanan(view)
        HomeBawah.pasang(this, view)

        // Tautan "Lihat seluruh portofolio" membuka tab Portofolio
        view.findViewById<TextView>(R.id.tvLihatPortofolio).setOnClickListener {
            (activity as? MainActivity)?.keMenu(3)
        }

        // Ikon Riwayat membuka daftar pesanan yang pernah dibuat
        view.findViewById<View>(R.id.btnRiwayat).setOnClickListener {
            RiwayatActivity.buka(requireContext())
        }

        // Kolom pencarian membuka Portofolio dengan keyboard aktif
        view.findViewById<View>(R.id.cardCari).setOnClickListener {
            (activity as? MainActivity)?.keMenu(3, null, true)
        }
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(geserOtomatis)
        handler.removeCallbacks(gulirKlien)
        handler.postDelayed(geserOtomatis, 3500)
        handler.postDelayed(gulirKlien, 20)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(geserOtomatis)
        handler.removeCallbacks(gulirKlien)
    }

    override fun onDestroyView() {
        handler.removeCallbacks(geserOtomatis)
        handler.removeCallbacks(gulirKlien)
        pager = null
        rvKlien = null
        super.onDestroyView()
    }

    // ===== Banner =====
    private fun siapkanBanner(view: View) {
        val vp = view.findViewById<ViewPager2>(R.id.vpBanner)
        val wadahDot = view.findViewById<LinearLayout>(R.id.wadahDot)
        pager = vp

        viewLifecycleOwner.lifecycleScope.launch {
            val daftar = KatalogRepository.ambilBanner()
            jumlahBanner = daftar.size

            vp.adapter = BannerAdapter(daftar) { banner ->
                WaHelper.buka(requireContext(), banner.pesanWa)
            }

            buatDot(wadahDot, daftar.size)
            pilihDot(wadahDot, 0)
            vp.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    pilihDot(wadahDot, position)
                }
            })
        }
    }

    private fun buatDot(wadah: LinearLayout, jumlah: Int) {
        wadah.removeAllViews()
        val d = resources.displayMetrics.density
        for (i in 0 until jumlah) {
            val dot = View(requireContext())
            val lp = LinearLayout.LayoutParams((8 * d).toInt(), (8 * d).toInt())
            lp.marginStart = (4 * d).toInt()
            lp.marginEnd = (4 * d).toInt()
            wadah.addView(dot, lp)
        }
    }

    private fun pilihDot(wadah: LinearLayout, aktif: Int) {
        val d = resources.displayMetrics.density
        for (i in 0 until wadah.childCount) {
            val dot = wadah.getChildAt(i)
            val lp = dot.layoutParams
            lp.width = if (i == aktif) (20 * d).toInt() else (8 * d).toInt()
            dot.layoutParams = lp
            dot.setBackgroundResource(
                if (i == aktif) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
            )
        }
    }

    // ===== Logo klien =====
    private fun siapkanKlien(view: View) {
        val rv = view.findViewById<RecyclerView>(R.id.rvKlien)
        rv.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rv.isNestedScrollingEnabled = false
        rvKlien = rv

        viewLifecycleOwner.lifecycleScope.launch {
            val daftar = KatalogRepository.ambilKlien()
            if (daftar.isEmpty()) return@launch
            rv.adapter = KlienAdapter(daftar)
            // Mulai dari tengah supaya bisa bergulir ke kiri maupun kanan
            val tengah = Int.MAX_VALUE / 2
            rv.scrollToPosition(tengah - (tengah % daftar.size))
        }
    }

    // ===== Foto lebar =====
    private fun siapkanFotoLebar(view: View) {
        val gambar = view.findViewById<ImageView>(R.id.imgFotoLebar)
        viewLifecycleOwner.lifecycleScope.launch {
            Glide.with(view).load(KatalogRepository.ambilFotoLebar()).centerCrop().into(gambar)
        }
    }

    // ===== Hasil produksi =====
    private fun siapkanProduksi(view: View) {
        val wadah = view.findViewById<LinearLayout>(R.id.wadahProduksi)
        viewLifecycleOwner.lifecycleScope.launch {
            val daftar = KatalogRepository.ambilFotoProduksi()
            wadah.removeAllViews()
            val inflater = LayoutInflater.from(requireContext())
            for (foto in daftar) {
                val item = inflater.inflate(R.layout.item_produksi, wadah, false)
                item.findViewById<TextView>(R.id.tvProduksiKat).text = foto.kategori
                Glide.with(item).load(foto.gambarUrl).centerCrop()
                    .into(item.findViewById<ImageView>(R.id.imgProduksi))
                item.setOnClickListener { (activity as? MainActivity)?.keMenu(3) }
                wadah.addView(item)
            }
        }
    }

    // ===== 3 kartu layanan =====
    private fun siapkanLayanan(view: View) {
        val wadah = view.findViewById<LinearLayout>(R.id.wadahLayanan)
        viewLifecycleOwner.lifecycleScope.launch {
            val daftar = KatalogRepository.ambilLayanan()
            wadah.removeAllViews()
            val inflater = LayoutInflater.from(requireContext())
            for (layanan in daftar) {
                val item = inflater.inflate(R.layout.item_layanan_home, wadah, false)
                item.findViewById<TextView>(R.id.tvLayananNama).text = layanan.nama
                item.findViewById<TextView>(R.id.tvLayananDesk).text = layanan.deskripsi

                // Kaos membuka detail Sablon, Jersey dan PDH/PDL membuka detail Konveksi
                val kategoriId = if (layanan.id == 1) "sablon" else "konveksi"
                item.setOnClickListener {
                    DetailLayananActivity.buka(requireContext(), kategoriId)
                }

                Glide.with(item).load(layanan.gambarUrl).centerCrop()
                    .into(item.findViewById<ImageView>(R.id.imgLayanan))
                item.findViewById<MaterialButton>(R.id.btnLayananPesan).setOnClickListener {
                    FormPesananActivity.buka(requireContext(), kategoriId)
                }
                wadah.addView(item)
            }
        }
    }

    // ===== Chip kategori: ketuk membuka Portofolio dengan filter =====
    private fun buatChipKategori(view: View) {
        val daftar = listOf(
            "Kaos", "Jersey", "PDH & PDL", "Jaket & Rompi",
            "Workshirt & Polo", "Merchandise", "Wisuda & Jas Lab"
        )
        val wadah = view.findViewById<LinearLayout>(R.id.wadahChip)
        val d = resources.displayMetrics.density

        for (nama in daftar) {
            val chip = TextView(requireContext())
            chip.text = nama
            chip.textSize = 13f
            chip.typeface = Typeface.DEFAULT_BOLD
            chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.points_blue))
            chip.setBackgroundResource(R.drawable.bg_chip)
            chip.setPadding((16 * d).toInt(), (9 * d).toInt(), (16 * d).toInt(), (9 * d).toInt())
            chip.setOnClickListener { (activity as? MainActivity)?.keMenu(3, nama) }

            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.marginEnd = (10 * d).toInt()
            wadah.addView(chip, lp)
        }
    }

    // ===== Header buram =====
    private fun siapkanHeader(view: View) {
        val imgHeader = view.findViewById<ImageView>(R.id.imgHeaderHome)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val radius = 6f * resources.displayMetrics.density
            imgHeader.setRenderEffect(
                RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP)
            )
        } else {
            val appContext = requireContext().applicationContext
            viewLifecycleOwner.lifecycleScope.launch {
                val bitmapBlur = withContext(Dispatchers.Default) {
                    buatBitmapHeaderBlur(appContext)
                }
                if (bitmapBlur != null) {
                    imgHeader.setImageBitmap(bitmapBlur)
                }
            }
        }
    }

    private fun buatBitmapHeaderBlur(context: android.content.Context): Bitmap? {
        val opsi = BitmapFactory.Options().apply {
            inSampleSize = 4
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val sumber = BitmapFactory.decodeResource(context.resources, R.drawable.gambarheader, opsi)
            ?: return null

        val w = sumber.width
        val h = sumber.height
        val src = IntArray(w * h)
        val tmp = IntArray(w * h)
        sumber.getPixels(src, 0, w, 0, 0, w, h)
        sumber.recycle()

        val r = 4
        val div = r * 2 + 1
        repeat(2) {
            for (y in 0 until h) {
                val row = y * w
                var sumR = 0
                var sumG = 0
                var sumB = 0
                for (i in -r..r) {
                    val p = src[row + i.coerceIn(0, w - 1)]
                    sumR += (p ushr 16) and 0xFF
                    sumG += (p ushr 8) and 0xFF
                    sumB += p and 0xFF
                }
                for (x in 0 until w) {
                    tmp[row + x] = (0xFF shl 24) or
                        ((sumR / div) shl 16) or
                        ((sumG / div) shl 8) or
                        (sumB / div)
                    if (x + 1 < w) {
                        val pAdd = src[row + (x + r + 1).coerceAtMost(w - 1)]
                        val pSub = src[row + (x - r).coerceAtLeast(0)]
                        sumR += ((pAdd ushr 16) and 0xFF) - ((pSub ushr 16) and 0xFF)
                        sumG += ((pAdd ushr 8) and 0xFF) - ((pSub ushr 8) and 0xFF)
                        sumB += (pAdd and 0xFF) - (pSub and 0xFF)
                    }
                }
            }

            for (x in 0 until w) {
                var sumR = 0
                var sumG = 0
                var sumB = 0
                for (i in -r..r) {
                    val p = tmp[i.coerceIn(0, h - 1) * w + x]
                    sumR += (p ushr 16) and 0xFF
                    sumG += (p ushr 8) and 0xFF
                    sumB += p and 0xFF
                }
                for (y in 0 until h) {
                    src[y * w + x] = (0xFF shl 24) or
                        ((sumR / div) shl 16) or
                        ((sumG / div) shl 8) or
                        (sumB / div)
                    if (y + 1 < h) {
                        val pAdd = tmp[(y + r + 1).coerceAtMost(h - 1) * w + x]
                        val pSub = tmp[(y - r).coerceAtLeast(0) * w + x]
                        sumR += ((pAdd ushr 16) and 0xFF) - ((pSub ushr 16) and 0xFF)
                        sumG += ((pAdd ushr 8) and 0xFF) - ((pSub ushr 8) and 0xFF)
                        sumB += (pAdd and 0xFF) - (pSub and 0xFF)
                    }
                }
            }
        }

        return Bitmap.createBitmap(src, w, h, Bitmap.Config.ARGB_8888)
    }
}