package com.pointsindonesia.katalog.data

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// ===== Hasil masuk ke Firebase =====
sealed class HasilMasuk {
    data class Berhasil(val terverifikasi: Boolean) : HasilMasuk()
    object SalahData : HasilMasuk()
    object Dinonaktifkan : HasilMasuk()
    object TidakAdaJaringan : HasilMasuk()
    object TerlaluBanyak : HasilMasuk()
    data class Gagal(val pesan: String) : HasilMasuk()
}

// ===== Hasil pemeriksaan hak admin ke server Laravel =====
sealed class HasilCekAdmin {
    data class Admin(val info: AdminInfo) : HasilCekAdmin()
    object BukanAdmin : HasilCekAdmin()
    object BelumVerifikasi : HasilCekAdmin()
    object TokenSalah : HasilCekAdmin()
    object TidakTerhubung : HasilCekAdmin()
}

// Pembantu sesi admin: masuk, keluar, verifikasi email, dan token
object AdminSesi {

    private const val BERKAS = "admin_sesi"
    private const val KUNCI_EMAIL = "email_admin"

    private fun auth(): FirebaseAuth = FirebaseAuth.getInstance()

    // ===== Status =====
    fun sudahLoginFirebase(): Boolean = try {
        auth().currentUser != null
    } catch (e: Exception) {
        false
    }

    fun emailFirebase(): String? = try {
        auth().currentUser?.email
    } catch (e: Exception) {
        null
    }

    fun emailTerverifikasi(): Boolean = try {
        auth().currentUser?.isEmailVerified == true
    } catch (e: Exception) {
        false
    }

    // Sesi admin aktif = login Firebase, email terverifikasi, dan sudah pernah dikonfirmasi server
    fun sesiAdminAktif(context: Context): Boolean {
        return try {
            val user = auth().currentUser ?: return false
            if (!user.isEmailVerified) return false
            val tanda = emailAdmin(context) ?: return false
            tanda.equals(user.email, ignoreCase = true)
        } catch (e: Exception) {
            false
        }
    }

    fun emailAdmin(context: Context): String? =
        context.getSharedPreferences(BERKAS, Context.MODE_PRIVATE).getString(KUNCI_EMAIL, null)

    fun tandaiAdmin(context: Context, email: String) {
        context.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)
            .edit().putString(KUNCI_EMAIL, email.lowercase()).apply()
    }

    fun keluar(context: Context) {
        try {
            auth().signOut()
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "keluar gagal: ${e.message}")
        }
        context.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)
            .edit().remove(KUNCI_EMAIL).apply()
    }

    // ===== Masuk =====
    suspend fun masuk(email: String, password: String): HasilMasuk {
        return try {
            val hasil = auth().signInWithEmailAndPassword(email, password).tunggu()
            val user = hasil.user ?: return HasilMasuk.Gagal("Akun tidak ditemukan.")
            HasilMasuk.Berhasil(user.isEmailVerified)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthInvalidUserException) {
            if (e.errorCode == "ERROR_USER_DISABLED") HasilMasuk.Dinonaktifkan else HasilMasuk.SalahData
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            HasilMasuk.SalahData
        } catch (e: FirebaseNetworkException) {
            HasilMasuk.TidakAdaJaringan
        } catch (e: FirebaseTooManyRequestsException) {
            HasilMasuk.TerlaluBanyak
        } catch (e: FirebaseAuthException) {
            android.util.Log.d("KatalogAPI", "masuk gagal: ${e.errorCode}")
            HasilMasuk.Gagal("Masuk gagal (${e.errorCode}).")
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "masuk gagal: ${e.message}")
            HasilMasuk.Gagal("Masuk gagal. Coba lagi.")
        }
    }

    // ===== Verifikasi email =====
    // Mengembalikan null kalau berhasil, atau pesan galat
    suspend fun kirimVerifikasi(): String? {
        val user = auth().currentUser ?: return "Sesi habis. Silakan masuk lagi."
        return try {
            user.sendEmailVerification().tunggu()
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseTooManyRequestsException) {
            "Terlalu banyak permintaan. Tunggu beberapa menit lalu coba lagi."
        } catch (e: FirebaseNetworkException) {
            "Tidak ada koneksi internet."
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "kirim verifikasi gagal: ${e.message}")
            "Gagal mengirim email. Coba lagi."
        }
    }

    // Memuat ulang data akun supaya status verifikasi terbaru terbaca
    suspend fun muatUlang(): Boolean {
        return try {
            auth().currentUser?.reload()?.tunggu()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "muat ulang akun gagal: ${e.message}")
            false
        }
    }

    // Token yang dikirim ke server. "paksa" = minta token baru, bukan yang tersimpan
    suspend fun ambilToken(paksa: Boolean): String? {
        return try {
            auth().currentUser?.getIdToken(paksa)?.tunggu()?.token
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "ambil token gagal: ${e.message}")
            null
        }
    }

    // ===== Lupa password =====
    // Mengembalikan null kalau berhasil. Email tidak terdaftar sengaja tidak dibedakan
    suspend fun kirimResetPassword(email: String): String? {
        return try {
            auth().sendPasswordResetEmail(email).tunggu()
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthInvalidUserException) {
            null
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            "Format email tidak valid."
        } catch (e: FirebaseTooManyRequestsException) {
            "Terlalu banyak permintaan. Tunggu beberapa menit lalu coba lagi."
        } catch (e: FirebaseNetworkException) {
            "Tidak ada koneksi internet."
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "reset password gagal: ${e.message}")
            "Gagal mengirim email. Coba lagi."
        }
    }
}

// Mengubah Task bawaan Google menjadi fungsi suspend tanpa pustaka tambahan
private suspend fun <T> Task<T>.tunggu(): T = suspendCancellableCoroutine { lanjut ->
    addOnCompleteListener { tugas ->
        if (tugas.isSuccessful) {
            lanjut.resume(tugas.result)
        } else {
            lanjut.resumeWithException(tugas.exception ?: RuntimeException("Tugas gagal"))
        }
    }
}