package com.pointsindonesia.katalog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.pointsindonesia.katalog.data.KatalogRepository
import kotlinx.coroutines.launch

class ProdukFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_produk, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val wadah = view.findViewById<LinearLayout>(R.id.wadahKategori)

        viewLifecycleOwner.lifecycleScope.launch {
            // Hanya Sablon dan Konveksi (Merchandise tidak ditampilkan)
            val daftar = KatalogRepository.ambilKategori()
                .filter { it.id == "sablon" || it.id == "konveksi" }

            wadah.removeAllViews()
            val inflater = LayoutInflater.from(requireContext())

            for (k in daftar) {
                val item = inflater.inflate(R.layout.item_kategori, wadah, false)
                item.findViewById<TextView>(R.id.tvKategoriNama).text = k.nama
                item.findViewById<TextView>(R.id.tvKategoriDeskripsi).text = k.deskripsi
                Glide.with(item)
                    .load(k.gambarUrl)
                    .centerCrop()
                    .into(item.findViewById<ImageView>(R.id.imgKategori))
                item.setOnClickListener {
                    DetailLayananActivity.buka(requireContext(), k.id)
                }
                wadah.addView(item)
            }
        }
    }
}