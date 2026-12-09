package com.pointsindonesia.katalog

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.pointsindonesia.katalog.data.AdminSesi

class SplashActivity : AppCompatActivity() {

    private val DURASI_SPLASH = 2500L // 2,5 detik

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Animasi: logo muncul pelan (fade) sambil membesar (scale)
        val wadahLogo = findViewById<LinearLayout>(R.id.wadahLogo)
        wadahLogo.alpha = 0f
        wadahLogo.scaleX = 0.8f
        wadahLogo.scaleY = 0.8f
        wadahLogo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(900)
            .start()

        // Sesi admin masih aktif: langsung ke Beranda. Selain itu: layar Pilih Peran
        Handler(Looper.getMainLooper()).postDelayed({
            val tujuan = if (AdminSesi.sesiAdminAktif(this)) {
                MainActivity::class.java
            } else {
                PilihPeranActivity::class.java
            }
            startActivity(Intent(this, tujuan))
            finish() // supaya tombol back tidak kembali ke splash
        }, DURASI_SPLASH)
    }
}