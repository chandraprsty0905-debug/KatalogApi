package com.pointsindonesia.katalog

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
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
import com.pointsindonesia.katalog.data.HasilCekAdmin
import com.pointsindonesia.katalog.data.HasilMasuk
import com.pointsindonesia.katalog.data.KatalogRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LoginAdminActivity : AppCompatActivity() {

    companion object {
        fun buka(context: Context) {
            context.startActivity(Intent(context, LoginAdminActivity::class.java))
        }
    }

    // ===== Tampilan =====
    private lateinit var cardLogin: View
    private lateinit var cardVerifikasi: View
    private lateinit var edtEmail: EditText
    private lateinit var edtPassword: EditText
    private lateinit var tvTampilPassword: TextView
    private lateinit var tvErrorLogin: TextView
    private lateinit var btnMasuk: MaterialButton
    private lateinit var tvLupa: TextView
    private lateinit var tvVerifikasiIsi: TextView
    private lateinit var tvVerifikasiPesan: TextView
    private lateinit var btnSudahVerifikasi: MaterialButton
    private lateinit var btnKirimUlang: MaterialButton
    private lateinit var btnKeluarVerifikasi: TextView

    // ===== Status =====
    private var sedangProses = false
    private var jedaAktif = false
    private var jobJeda: Job? = null
    private var passwordTampil = false

    private val merah = 0xFFC62828.toInt()
    private val hijau = 0xFF2E7D32.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_login_admin)

        cardLogin = findViewById(R.id.cardLogin)
        cardVerifikasi = findViewById(R.id.cardVerifikasi)
        edtEmail = findViewById(R.id.edtEmailAdmin)
        edtPassword = findViewById(R.id.edtPasswordAdmin)
        tvTampilPassword = findViewById(R.id.tvTampilPassword)
        tvErrorLogin = findViewById(R.id.tvErrorLogin)
        btnMasuk = findViewById(R.id.btnLoginMasuk)
        tvLupa = findViewById(R.id.tvLupaPassword)
        tvVerifikasiIsi = findViewById(R.id.tvVerifikasiIsi)
        tvVerifikasiPesan = findViewById(R.id.tvVerifikasiPesan)
        btnSudahVerifikasi = findViewById(R.id.btnSudahVerifikasi)
        btnKirimUlang = findViewById(R.id.btnKirimUlang)
        btnKeluarVerifikasi = findViewById(R.id.btnKeluarVerifikasi)

        // ===== Inset status bar, navigasi, dan keyboard =====
        val header = findViewById<View>(R.id.headerLogin)
        val isi = findViewById<View>(R.id.isiLogin)
        val atasAwal = header.paddingTop
        val bawahAwal = isi.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.rootLogin)) { _, insets ->
            val bar = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            header.setPadding(
                header.paddingLeft, atasAwal + bar.top,
                header.paddingRight, header.paddingBottom
            )
            isi.setPadding(
                isi.paddingLeft, isi.paddingTop,
                isi.paddingRight, bawahAwal + maxOf(bar.bottom, ime.bottom)
            )
            insets
        }

        findViewById<View>(R.id.btnKembaliLogin).setOnClickListener { finish() }

        // ===== Aksi =====
        tvTampilPassword.setOnClickListener { gantiTampilPassword() }
        btnMasuk.setOnClickListener { masukTekan() }
        edtPassword.setOnEditorActionListener { _, aksi, _ ->
            if (aksi == EditorInfo.IME_ACTION_DONE) {
                masukTekan()
                true
            } else false
        }
        tvLupa.setOnClickListener { lupaPasswordTekan() }
        btnSudahVerifikasi.setOnClickListener { sudahVerifikasiTekan() }
        btnKirimUlang.setOnClickListener { kirimUlangTekan() }
        btnKeluarVerifikasi.setOnClickListener {
            AdminSesi.keluar(this)
            tampilFormLogin()
        }

        // ===== Keadaan awal =====
        // Kalau masih ada sesi Firebase (misalnya aplikasi ditutup sebelum selesai), lanjutkan dari sana
        if (AdminSesi.sudahLoginFirebase()) {
            if (AdminSesi.emailTerverifikasi()) {
                lifecycleScope.launch { selesaikanMasuk() }
            } else {
                tampilVerifikasi(AdminSesi.emailFirebase().orEmpty())
            }
        }
    }

    // =====================================================
    // MASUK
    // =====================================================
    private fun masukTekan() {
        if (sedangProses) return

        val email = edtEmail.text.toString().trim().lowercase()
        val password = edtPassword.text.toString()
        tvErrorLogin.visibility = View.GONE

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tampilErrorLogin("Isi alamat email yang valid.")
            edtEmail.requestFocus()
            return
        }
        if (password.isEmpty()) {
            tampilErrorLogin("Isi password dulu.")
            edtPassword.requestFocus()
            return
        }

        setSibuk(true, "Memeriksa...")
        lifecycleScope.launch {
            when (val hasil = AdminSesi.masuk(email, password)) {
                is HasilMasuk.Berhasil -> {
                    if (hasil.terverifikasi) {
                        selesaikanMasuk()
                    } else {
                        // Pertama kali masuk: kirim email verifikasi otomatis
                        setSibuk(false)
                        tampilVerifikasi(email)
                        val galat = AdminSesi.kirimVerifikasi()
                        if (galat == null) {
                            mulaiJeda()
                            tampilPesanVerifikasi("Email verifikasi sudah dikirim ke $email.", false)
                        } else {
                            tampilPesanVerifikasi(galat, true)
                        }
                    }
                }
                HasilMasuk.SalahData -> {
                    setSibuk(false)
                    tampilErrorLogin("Email atau password salah.")
                }
                HasilMasuk.Dinonaktifkan -> {
                    setSibuk(false)
                    tampilErrorLogin("Akun ini dinonaktifkan. Hubungi pemilik aplikasi.")
                }
                HasilMasuk.TidakAdaJaringan -> {
                    setSibuk(false)
                    tampilErrorLogin("Tidak ada koneksi internet. Periksa jaringan HP lalu coba lagi.")
                }
                HasilMasuk.TerlaluBanyak -> {
                    setSibuk(false)
                    tampilErrorLogin("Terlalu banyak percobaan. Tunggu beberapa menit lalu coba lagi.")
                }
                is HasilMasuk.Gagal -> {
                    setSibuk(false)
                    tampilErrorLogin(hasil.pesan)
                }
            }
        }
    }

    // Dipanggil setelah email terverifikasi: minta token baru lalu periksa hak admin ke server
    private suspend fun selesaikanMasuk() {
        setSibuk(true, "Memeriksa akun...")

        AdminSesi.muatUlang()
        if (!AdminSesi.emailTerverifikasi()) {
            setSibuk(false)
            tampilVerifikasi(AdminSesi.emailFirebase().orEmpty())
            return
        }

        // Token lama bisa masih membawa status "belum terverifikasi", jadi diminta baru
        val token = AdminSesi.ambilToken(true)
        if (token == null) {
            setSibuk(false)
            tampilFormLogin()
            tampilErrorLogin("Tidak dapat mengambil sesi. Periksa koneksi internet lalu coba lagi.")
            return
        }

        when (val hasil = KatalogRepository.cekAdmin(token)) {
            is HasilCekAdmin.Admin -> {
                AdminSesi.tandaiAdmin(this, hasil.info.email)
                Toast.makeText(this, "Selamat datang, ${hasil.info.nama}", Toast.LENGTH_SHORT).show()
                val i = Intent(this, MainActivity::class.java)
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(i)
            }
            HasilCekAdmin.BukanAdmin -> {
                AdminSesi.keluar(this)
                setSibuk(false)
                tampilFormLogin()
                tampilErrorLogin("Email ini tidak terdaftar sebagai admin.")
            }
            HasilCekAdmin.BelumVerifikasi -> {
                setSibuk(false)
                tampilVerifikasi(AdminSesi.emailFirebase().orEmpty())
                tampilPesanVerifikasi(
                    "Server belum mengenali verifikasi emailmu. Tunggu sebentar lalu tekan \"Saya sudah verifikasi\".",
                    true
                )
            }
            HasilCekAdmin.TokenSalah -> {
                AdminSesi.keluar(this)
                setSibuk(false)
                tampilFormLogin()
                tampilErrorLogin("Sesi tidak valid. Silakan masuk lagi.")
            }
            HasilCekAdmin.TidakTerhubung -> {
                setSibuk(false)
                tampilFormLogin()
                tampilErrorLogin("Server tidak terjangkau. Pastikan server menyala, lalu coba masuk lagi.")
            }
        }
    }

    // =====================================================
    // VERIFIKASI EMAIL
    // =====================================================
    private fun sudahVerifikasiTekan() {
        if (sedangProses) return
        tvVerifikasiPesan.visibility = View.GONE
        lifecycleScope.launch {
            setSibuk(true, "Memeriksa...")
            AdminSesi.muatUlang()
            if (AdminSesi.emailTerverifikasi()) {
                selesaikanMasuk()
            } else {
                setSibuk(false)
                tampilPesanVerifikasi(
                    "Email belum terverifikasi. Buka email dari kami, tekan tautannya, lalu coba lagi.",
                    true
                )
            }
        }
    }

    private fun kirimUlangTekan() {
        if (sedangProses || jedaAktif) return
        tvVerifikasiPesan.visibility = View.GONE
        lifecycleScope.launch {
            val galat = AdminSesi.kirimVerifikasi()
            if (galat == null) {
                mulaiJeda()
                tampilPesanVerifikasi("Email verifikasi dikirim ulang. Cek juga folder spam.", false)
            } else {
                tampilPesanVerifikasi(galat, true)
            }
        }
    }

    // Tombol kirim ulang dikunci 60 detik supaya tidak dibanjiri permintaan
    private fun mulaiJeda() {
        jobJeda?.cancel()
        jedaAktif = true
        jobJeda = lifecycleScope.launch {
            for (detik in 60 downTo 1) {
                btnKirimUlang.isEnabled = false
                btnKirimUlang.text = "Kirim ulang email ($detik)"
                delay(1000)
            }
            jedaAktif = false
            btnKirimUlang.text = "Kirim ulang email"
            btnKirimUlang.isEnabled = !sedangProses
        }
    }

    // =====================================================
    // LUPA PASSWORD
    // =====================================================
    private fun lupaPasswordTekan() {
        if (sedangProses) return
        val email = edtEmail.text.toString().trim().lowercase()
        tvErrorLogin.visibility = View.GONE

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tampilErrorLogin("Isi emailmu dulu, lalu tekan Lupa password.")
            edtEmail.requestFocus()
            return
        }

        setSibuk(true, "Mengirim...")
        lifecycleScope.launch {
            val galat = AdminSesi.kirimResetPassword(email)
            setSibuk(false)
            if (galat == null) {
                dialogInfo(
                    "Cek emailmu",
                    "Kalau $email terdaftar, tautan untuk mengatur password sudah dikirim. " +
                            "Buka emailnya (cek juga folder spam), atur password baru, lalu masuk di sini."
                )
            } else {
                tampilErrorLogin(galat)
            }
        }
    }

    // =====================================================
    // TAMPILAN
    // =====================================================
    private fun tampilVerifikasi(email: String) {
        cardLogin.visibility = View.GONE
        cardVerifikasi.visibility = View.VISIBLE
        tvVerifikasiPesan.visibility = View.GONE
        tvVerifikasiIsi.text = "Kami mengirim tautan verifikasi ke $email. Buka email itu " +
                "(cek juga folder spam), tekan tautannya, lalu kembali ke sini dan tekan \"Saya sudah verifikasi\"."
    }

    private fun tampilFormLogin() {
        cardVerifikasi.visibility = View.GONE
        cardLogin.visibility = View.VISIBLE
    }

    private fun tampilErrorLogin(teks: String) {
        tvErrorLogin.text = teks
        tvErrorLogin.visibility = View.VISIBLE
    }

    private fun tampilPesanVerifikasi(teks: String, galat: Boolean) {
        tvVerifikasiPesan.text = teks
        tvVerifikasiPesan.setTextColor(if (galat) merah else hijau)
        tvVerifikasiPesan.visibility = View.VISIBLE
    }

    private fun setSibuk(ya: Boolean, teks: String = "Memproses...") {
        sedangProses = ya
        btnMasuk.isEnabled = !ya
        btnMasuk.text = if (ya) teks else "Masuk"
        btnSudahVerifikasi.isEnabled = !ya
        btnSudahVerifikasi.text = if (ya) teks else "Saya sudah verifikasi"
        btnKirimUlang.isEnabled = !ya && !jedaAktif
        tvLupa.isEnabled = !ya
    }

    private fun gantiTampilPassword() {
        passwordTampil = !passwordTampil
        edtPassword.transformationMethod = if (passwordTampil) {
            HideReturnsTransformationMethod.getInstance()
        } else {
            PasswordTransformationMethod.getInstance()
        }
        tvTampilPassword.text = if (passwordTampil) "Sembunyi" else "Lihat"
        edtPassword.setSelection(edtPassword.text.length)
    }

    private fun dialogInfo(judul: String, isi: String) {
        AlertDialog.Builder(this)
            .setTitle(judul)
            .setMessage(isi)
            .setPositiveButton("OK", null)
            .show()
    }
}