package com.pointsindonesia.katalog

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.pointsindonesia.katalog.data.AdminSesi
import com.pointsindonesia.katalog.data.KatalogRepository
import com.pointsindonesia.katalog.data.Profil
import kotlinx.coroutines.launch

class ProfilFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_profil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            val profil = KatalogRepository.ambilProfil()
            isiProfil(view, profil)
        }

        siapkanAdmin(view)
    }

    // ===== Admin: tamu melihat tautan masuk, admin melihat status dan tombol Keluar =====
    private fun siapkanAdmin(view: View) {
        val tombolMasuk = view.findViewById<TextView>(R.id.btnMasukAdmin)
        val bagianAdmin = view.findViewById<View>(R.id.bagianAdmin)

        if (AdminSesi.sesiAdminAktif(requireContext())) {
            tombolMasuk.visibility = View.GONE
            bagianAdmin.visibility = View.VISIBLE
            view.findViewById<TextView>(R.id.tvAdminEmail).text =
                AdminSesi.emailAdmin(requireContext()) ?: "-"
            view.findViewById<View>(R.id.btnPanelAdmin).setOnClickListener {
                PanelAdminActivity.buka(requireContext())
            }
            view.findViewById<View>(R.id.btnKeluarAdmin).setOnClickListener { dialogKeluar() }
        } else {
            bagianAdmin.visibility = View.GONE
            tombolMasuk.visibility = View.VISIBLE
            // Membuka pilihan peran: lanjut sebagai tamu, atau masuk sebagai admin
            tombolMasuk.setOnClickListener { PilihPeranActivity.buka(requireContext()) }
        }
    }

    private fun dialogKeluar() {
        AlertDialog.Builder(requireContext())
            .setTitle("Keluar dari mode admin?")
            .setMessage("Kamu akan kembali sebagai tamu.")
            .setPositiveButton("Keluar") { _, _ ->
                AdminSesi.keluar(requireContext())
                PilihPeranActivity.bukaBaru(requireContext())
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ===== Isi tampilan =====
    private fun isiProfil(view: View, p: Profil) {
        view.findViewById<TextView>(R.id.tvProfilNama).text = p.nama
        view.findViewById<TextView>(R.id.tvProfilDeskripsi).text = p.deskripsi
        view.findViewById<TextView>(R.id.tvProfilSejarah).text = p.sejarah
        view.findViewById<TextView>(R.id.tvProfilAlamat).text = p.alamat

        // ===== Jam operasional =====
        val wadahJam = view.findViewById<LinearLayout>(R.id.wadahJam)
        wadahJam.removeAllViews()
        for (j in p.jam) {
            val baris = LinearLayout(requireContext())
            baris.orientation = LinearLayout.HORIZONTAL
            baris.setPadding(0, dp(4), 0, dp(4))

            val tvHari = TextView(requireContext())
            tvHari.text = j.hari
            tvHari.textSize = 13f
            tvHari.setTextColor(0xFF1A1A1A.toInt())
            tvHari.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

            val tvJam = TextView(requireContext())
            tvJam.text = j.jam
            tvJam.textSize = 13f
            tvJam.setTextColor(0xFF0D52DC.toInt())
            tvJam.setTypeface(tvJam.typeface, android.graphics.Typeface.BOLD)

            baris.addView(tvHari)
            baris.addView(tvJam)
            wadahJam.addView(baris)
        }

        // ===== Tombol =====
        view.findViewById<View>(R.id.btnProfilArah).setOnClickListener {
            bukaTautan("https://www.google.com/maps?q=${p.latitude},${p.longitude}")
        }
        view.findViewById<View>(R.id.btnProfilAdmin1).setOnClickListener { bukaWa(p.wa1) }
        view.findViewById<View>(R.id.btnProfilAdmin2).setOnClickListener { bukaWa(p.wa2) }
        view.findViewById<View>(R.id.btnProfilInstagram).setOnClickListener { bukaTautan(p.instagram) }
        view.findViewById<View>(R.id.btnProfilTiktok).setOnClickListener { bukaTautan(p.tiktok) }
        view.findViewById<View>(R.id.btnProfilWebsite).setOnClickListener { bukaTautan(p.website) }
        view.findViewById<View>(R.id.btnProfilEmail).setOnClickListener { bukaEmail(p.email) }
    }

    // ===== Pembantu =====
    private fun bukaWa(nomor: String) {
        val pesan = Uri.encode("Halo Points Indonesia, saya ingin bertanya.")
        bukaTautan("https://wa.me/$nomor?text=$pesan")
    }

    private fun bukaTautan(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Tidak bisa membuka tautan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun bukaEmail(alamat: String) {
        try {
            startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$alamat")))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Tidak ada aplikasi email", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dp(nilai: Int): Int {
        return (nilai * resources.displayMetrics.density).toInt()
    }
}
