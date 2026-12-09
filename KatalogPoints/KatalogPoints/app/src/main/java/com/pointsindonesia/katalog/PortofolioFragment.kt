package com.pointsindonesia.katalog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.pointsindonesia.katalog.data.FotoPortofolio
import com.pointsindonesia.katalog.data.KatalogRepository
import kotlinx.coroutines.launch

class PortofolioFragment : Fragment() {

    companion object {
        private const val ARG_FILTER = "ARG_FILTER"
        private const val ARG_CARI = "ARG_CARI"

        // Membuat halaman dengan filter kategori dan/atau keyboard langsung aktif
        fun baru(filter: String?, fokusCari: Boolean): PortofolioFragment {
            val fragment = PortofolioFragment()
            val bundle = Bundle()
            bundle.putString(ARG_FILTER, filter)
            bundle.putBoolean(ARG_CARI, fokusCari)
            fragment.arguments = bundle
            return fragment
        }
    }

    private var semuaFoto: List<FotoPortofolio> = emptyList()
    private val gagal = mutableSetOf<String>() // foto yang tidak ada di server
    private var filterKategori: String? = null
    private var kataCari = ""
    private var adapter: FotoAdapter? = null
    private val semuaChip = mutableListOf<TextView>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_portofolio, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        filterKategori = arguments?.getString(ARG_FILTER)

        val rv = view.findViewById<RecyclerView>(R.id.rvFoto)
        rv.layoutManager = GridLayoutManager(requireContext(), 2)
        adapter = FotoAdapter(
            mutableListOf(),
            onKlik = { tampilkanPenuh(it) },
            onGagal = { foto ->
                gagal.add(foto.path)
                adapter?.hapus(foto)
                perbaruiInfo()
            }
        )
        rv.adapter = adapter

        buatChipFilter(
            view.findViewById(R.id.wadahChipPorto),
            view.findViewById(R.id.scrollChipPorto),
            KatalogRepository.ambilKategoriPortofolio()
        )

        val edtCari = view.findViewById<EditText>(R.id.edtCari)
        edtCari.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                kataCari = s.toString().trim().lowercase()
                terapkanFilter()
            }
        })

        // Datang dari kolom pencarian di Beranda: langsung aktifkan keyboard
        if (arguments?.getBoolean(ARG_CARI) == true) {
            edtCari.post {
                edtCari.requestFocus()
                val imm = requireContext()
                    .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(edtCari, InputMethodManager.SHOW_IMPLICIT)
            }
        }

        // Foto kini dimuat dari server, jadi beri tahu pengguna selama menunggu
        view.findViewById<TextView>(R.id.tvJumlahFoto).text = "Memuat foto..."

        viewLifecycleOwner.lifecycleScope.launch {
            semuaFoto = KatalogRepository.ambilPortofolio()
            terapkanFilter()
        }
    }

    override fun onDestroyView() {
        adapter = null
        semuaChip.clear()
        super.onDestroyView()
    }

    // Menyaring foto sesuai kategori dan kata pencarian
    private fun terapkanFilter() {
        val hasil = semuaFoto.filter { foto ->
            foto.path !in gagal &&
                    (filterKategori == null || foto.kategori == filterKategori) &&
                    (kataCari.isEmpty() || foto.kategori.lowercase().contains(kataCari))
        }
        adapter?.ganti(hasil)
        perbaruiInfo(hasil.size)
    }

    private var jumlahTampil = 0

    private fun perbaruiInfo(jumlah: Int = -1) {
        val root = view ?: return
        if (jumlah >= 0) jumlahTampil = jumlah else jumlahTampil = (jumlahTampil - 1).coerceAtLeast(0)
        root.findViewById<TextView>(R.id.tvJumlahFoto).text = "$jumlahTampil foto hasil produksi"
        root.findViewById<View>(R.id.tvKosong).visibility =
            if (jumlahTampil == 0 && semuaFoto.isNotEmpty()) View.VISIBLE else View.GONE
    }

    // ===== Chip filter =====
    private fun buatChipFilter(
        wadah: LinearLayout,
        scroll: HorizontalScrollView,
        daftar: List<String>
    ) {
        wadah.removeAllViews()
        semuaChip.clear()
        val d = resources.displayMetrics.density
        val aktif = filterKategori ?: "Semua"

        for (nama in listOf("Semua") + daftar) {
            val chip = TextView(requireContext())
            chip.text = nama
            chip.textSize = 13f
            chip.typeface = Typeface.DEFAULT_BOLD
            chip.isClickable = true
            chip.isFocusable = true
            gayaChip(chip, nama == aktif)

            chip.setOnClickListener {
                filterKategori = if (nama == "Semua") null else nama
                for (c in semuaChip) gayaChip(c, c.text.toString() == nama)
                terapkanFilter()
            }

            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.marginEnd = (10 * d).toInt()
            semuaChip.add(chip)
            wadah.addView(chip, lp)
        }

        // Chip terpilih digeser ke area terlihat (kalau datang dari chip Beranda)
        semuaChip.firstOrNull { it.text.toString() == aktif }?.let { chip ->
            scroll.post { scroll.scrollTo(maxOf(0, chip.left - (40 * d).toInt()), 0) }
        }
    }

    // Chip aktif kuning, chip lain putih
    private fun gayaChip(chip: TextView, aktif: Boolean) {
        val d = resources.displayMetrics.density
        chip.setBackgroundResource(if (aktif) R.drawable.bg_chip_kuning else R.drawable.bg_chip)
        chip.setTextColor(
            if (aktif) Color.parseColor("#1A1A1A")
            else ContextCompat.getColor(requireContext(), R.color.points_blue)
        )
        chip.setPadding((16 * d).toInt(), (9 * d).toInt(), (16 * d).toInt(), (9 * d).toInt())
    }

    // ===== Foto layar penuh =====
    private fun tampilkanPenuh(foto: FotoPortofolio) {
        val dialog = Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val d = resources.displayMetrics.density

        val wadah = FrameLayout(requireContext())
        wadah.setBackgroundColor(Color.BLACK)

        val gambar = ImageView(requireContext())
        gambar.scaleType = ImageView.ScaleType.FIT_CENTER
        Glide.with(this).load(KatalogRepository.urlFoto(foto.path, 1400)).into(gambar)
        wadah.addView(
            gambar,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val petunjuk = TextView(requireContext())
        petunjuk.text = foto.kategori + "  ·  Ketuk untuk menutup"
        petunjuk.setTextColor(Color.parseColor("#CCFFFFFF"))
        petunjuk.textSize = 12f
        val lp = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        )
        lp.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        lp.bottomMargin = (48 * d).toInt()
        wadah.addView(petunjuk, lp)

        wadah.setOnClickListener { dialog.dismiss() }
        dialog.setContentView(wadah)
        dialog.show()
    }
}