# Siklus 2 & 3 · RoE, Checklist 15 Butir, dan Uji Kondisi A (`KatalogApi`)

> Seluruh langkah pada dokumen ini bersifat **non-destruktif (hanya baca/uji)** dan **tidak mengubah satu baris pun kode `KatalogApi`**, sehingga aplikasi tetap 100% siap untuk demo MK Pemrograman Mobile.

---

## 1. Lembar Kesepakatan Uji (*Rules of Engagement* / RoE)

| Item | Ketentuan |
| :--- | :--- |
| **Objek Uji Tunggal** | Aplikasi REST API Laravel `KatalogApi` (baseline commit `e3bedf7`) |
| **Lingkungan Uji** | Server lokal XAMPP / jaringan lab terisolasi (`http://localhost/...` atau `http://127.0.0.1/...`) |
| **Data & Akun** | Hanya menggunakan **data pesanan *dummy*** dan **akun admin uji** |
| **Larangan Keras** | Dilarang menguji server publik, API produksi Firebase/Google secara langsung, layanan pihak ketiga, atau jaringan kampus |
| **Penanganan Rahasia** | Jika ditemukan kunci/kredensial/token, wajib **disensor** pada laporan dan **dirotasi**, serta temuan hanya untuk pemilik produk dan dosen |
| **Penghentian Uji** | Pengujian dihentikan segera jika terjadi pelanggaran ruang lingkup atau gangguan di luar lingkungan lab |

---

## 2. Hasil Eksperimen E3 · Rahasia Tersimpan (Kondisi A)

Pemindaian statis dilakukan terhadap seluruh file di direktori `app/`, `bootstrap/`, `config/`, `database/`, `public/`, `resources/`, `routes/`, dan `tests/`:

- **File sensitif / Service Account JSON:** **0 ditemukan** (tidak ada file `.pem`, `.key`, `.p12`, atau `firebase*.json` di repositori).
- **Hardcoded API Key / Private Key / Password:** **0 ditemukan** pada seluruh file `.php`.
- **Pengecualian `.gitignore`:** File `.env` sudah dikecualikan dari Git sehingga tidak ikut masuk ke commit `e3bedf7`.

---

## 3. Checklist Keamanan 15 Butir (Baseline Kondisi A)

| No | Butir Pemeriksaan | Status Kondisi A | Keterangan Objektif di `KatalogApi` |
| :---: | :--- | :---: | :--- |
| 1 | Tidak ada rahasia/kredensial di repositori Git | **Memenuhi** | `.env` di-ignore di `.gitignore`; 0 secret hardcoded di `.php` |
| 2 | Komunikasi API menggunakan HTTPS / TLS | **Belum** | `APP_URL=http://localhost` (HTTP polos di XAMPP lokal) |
| 3 | Endpoint admin wajib autentikasi kuat | **Memenuhi** | Middleware `admin.firebase` verifikasi JWT RS256 Google x509 |
| 4 | Verifikasi klaim token (`aud`, `iss`, `sub`, `email_verified`) | **Memenuhi** | Dicek lengkap di `AdminFirebase.php` |
| 5 | Otorisasi peran admin dicek di server | **Memenuhi** | Dicek via `Admin::where('email', $email)->where('aktif', true)` |
| 6 | Otorisasi kepemilikan data pesanan (anti-BOLA) | **Belum** | `GET /api/pesanan/{kode}` & `/riwayat-pesanan` belum cek pemilik |
| 7 | Perhitungan harga dilakukan di server | **Memenuhi** | Dihitung server via `hitungHarga()` di `PesananController.php` |
| 8 | Validasi input ketat (tipe, panjang, format) | **Memenuhi** | Menggunakan `SimpanPesananRequest` & `$request->validate()` |
| 9 | Pembatasan laju request (*rate limiting*) | **Memenuhi** | `throttle:20,1` & `throttle:60,1` aktif di `routes/api.php` |
| 10 | Mode debug dimatikan pada lingkungan non-dev | **Belum** | `.env` masih memakai `APP_ENV=local` dan `APP_DEBUG=true` |
| 11 | Security HTTP Headers (`nosniff`, `X-Frame-Options`, dll.) | **Belum** | Belum ada middleware security headers di `bootstrap/app.php` |
| 12 | Jejak audit aktivitas sensitif admin | **Memenuhi** | `Log::info` mencatat email admin pada ubah status & varian |
| 13 | Error API tidak membocorkan HTML/stack trace | **Sebagian** | Error API dikembalikan JSON, namun `APP_DEBUG=true` tetap berisiko |
| 14 | Kode pesanan acak kriptografis | **Memenuhi** | Menggunakan `random_int()` (`PI-YYYYMMDD-XXXXXX`) |
| 15 | Penyimpanan token aman di aplikasi klien (Mobile) | **Perlu Cek Mobile** | Diverifikasi pada sisi klien aplikasi Mobile |
