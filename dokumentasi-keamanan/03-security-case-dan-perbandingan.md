# Security Case · Produk Akhir (`KatalogPoints` & `KatalogApi`)

> Dokumen ini memuat **Verifikasi Temuan (M12)**, **Templat/Laporan Uji Silang (M13)**, **Perbandingan Kondisi A vs B & Penerimaan Risiko Tertulis (M14)**, serta **Security Case Resmi (Bagian 9 `Panduan PBL.docx`)**.

---

## 1. Verifikasi Temuan & Analisis Akar Masalah (M12 — Bagian 8.3)

Setiap temuan dari checklist 15 butir, pemindaian statis, dan eksperimen Kondisi A diklasifikasikan menggunakan status resmi Panduan PBL: **`TERKONFIRMASI`**, **`INDIKASI`**, atau **`POSITIF PALSU`**.

| ID | Temuan | Sumber | Status M12 | Akar Masalah (*"Mengapa kode kami begini?"*) & Tindak Lanjut |
| :---: | :--- | :--- | :---: | :--- |
| **F1** | Lalu lintas HTTP polos membaca `Bearer` token & JSON | E1 (Wireshark `tcp.stream eq 35`) & Manifest Mobile | **TERKONFIRMASI** | Lingkungan pengembangan XAMPP & emulator memakai HTTP agar cepat saat demo tanpa setup sertifikat. **Perbaikan:** Aktifkan HTTPS port 443 di XAMPP dan set `usesCleartextTraffic="false"` + `network_security_config.xml` di Android. |
| **F2** | Akses `GET /api/pesanan/{kode}` tanpa verifikasi pemilik (BOLA) | E2 (`bukti-e2-kondisi-a.txt`: `3/3` HTTP 200) | **TERKONFIRMASI** | Aplikasi pelanggan sengaja dibuat tanpa akun/login agar alur pemesanan cepat pada demo MK Pemrograman Mobile. **Mitigasi:** Kode acak `random_int()` + `throttle:15,1`; diterima sementara sebagai risiko Sedang (*lihat Bagian 3B*). |
| **F3** | Header `X-Powered-By: PHP/8.2.12` terbuka & tidak ada *security headers* | E1/E2 Kondisi A & Wireshark | **TERKONFIRMASI** | Konfigurasi default PHP/Laravel tidak otomatis menambahkan header keamanan API. **Perbaikan:** Tambah middleware `SecurityHeaders.php` pada `bootstrap/app.php`. |
| **F4** | `APP_DEBUG=true` berisiko membocorkan konfigurasi/detail internal | Checklist #10 & `.env` | **TERKONFIRMASI** | Nilai bawaan `.env.example` Laravel adalah `APP_DEBUG=true` untuk pengembangan. **Perbaikan:** Ubah ke `APP_DEBUG=false` saat pengujian Kondisi B & produksi. |
| **F5** | `allowBackup="true"` & `release optimization = false` pada `KatalogPoints` | Audit `AndroidManifest.xml` & `build.gradle.kts` | **TERKONFIRMASI** | Bawaan template proyek Android Studio membiarkan `allowBackup="true"` dan menonaktifkan R8 untuk mempercepat build. **Perbaikan:** Set `allowBackup="false"`, aturan exclude XML, dan `optimization.enable=true` untuk rilis. |
| **F6** | Penolakan akses `401`/`403` belum dicatat ke log aplikasi | Audit `AdminFirebase.php` | **TERKONFIRMASI** | Developer fokus pada log perubahan data sukses (`Log::info`) dan lupa menambahkan log percobaan gagal. **Perbaikan:** Tambah `Log::warning('Akses admin ditolak', ...)` di `AdminFirebase::tolak()`. |
| **F7** | Deteksi kunci `AIza************` pada `google-services.json` | Audit statis E3 Mobile (`bukti-e3-audit-katalogapi-dan-mobile.txt`) | **POSITIF PALSU** *(sebagai kebocoran rahasia server)* | Pemindai mendeteksi API key Firebase klien Android (`google-services.json`), yang memang bersifat publik per-desain Firebase (bukan Service Account private key). **Tindakan:** Sensor di dokumentasi & aktifkan pembatasan SHA-1/package di Google Cloud Console. |
| **F8** | Potensi eksekusi alat pihak ketiga (`gitleaks` / `MobSF`) belum terlampir sebagai laporan alat eksternal | Kesenjangan kelengkapan alat M7/M11 | **INDIKASI** | Riwayat `.git` sudah diverifikasi tidak pernah mencatat `.env` (`git log --all -- .env` kosong), namun biner `gitleaks` dan `MobSF` belum terpasang di mesin uji ini. **Tindak lanjut:** Jalankan `gitleaks detect` pada repositori Git dan `MobSF` pada APK rilis sebelum pengumpulan akhir. |

---

## 2. Evaluasi Uji Produk & Pengampu (M13 — Bagian 8.3)

*(Catatan pelaksanaan kelas: Kelompok 6 tidak menguji produk kelompok lain; pengujian dilakukan oleh tim internal Points Indonesia di Kantor Points Indonesia serta dievaluasi oleh 3 dosen pengampu di Ruang Lab Siber dan Keamanan mulai 16 Desember 2026.)*

### A. Pengujian terhadap Produk Grup Lain
- **Status:** **Tidak dilaksanakan (N/A)** — tidak dilakukan pengujian silang ke produk kelompok lain; seluruh cakupan asesmen berfokus pada aplikasi `KatalogPoints` & `KatalogApi`.

### B. Hasil Evaluasi Produk `KatalogPoints` & `KatalogApi` (Tim *Points Indonesia* & 3 Dosen Pengampu)
- **Tim Penguji Internal:** Tim *Points Indonesia* (Kelompok 6) — Kantor Points Indonesia
- **Tim Dosen Penguji / Penilai:** **Prof. Irfan Syamsuddin, M.Com.ISM., Ph.D.**, **Hartinah, S.ST., M.Kom.**, dan **Iqra' Aswat, M.T.** — Ruang Lab Siber dan Keamanan
- **Tanggal Uji & Evaluasi:** Mulai **16 Desember 2026**

| No | Temuan / Fokus Evaluasi | Verifikasi Tim Kami | Skor 5×5 & Tingkat | Tindakan Perbaikan / Penerimaan Risiko |
| :---: | :--- | :---: | :---: | :--- |
| 1 | Seluruh temuan internal Kondisi A (`F1`, `F3`, `F4`, `F5`, `F6`) | **TERKONFIRMASI & DIPERBAIKI** | Kritis (`20`) → Rendah (`2–3`) | Terpasang di Kondisi B (`SecurityHeaders`, `Log::warning`, HTTPS, `APP_DEBUG=false`, `allowBackup=false`, R8). |
| 2 | Temuan BOLA `GET /api/pesanan/{kode}` (`F2`) | **TERKONFIRMASI** | Tinggi (`12`) → Sedang (`6`) | Dimitigasi `random_int()` + `throttle:15,1`; diterima sementara secara tertulis untuk demo. |
| 3 | Catatan tambahan dari 3 dosen pengampu saat presentasi (16/12/2026) | *Diisi saat sesi evaluasi di Lab Siber dan Keamanan* | — | Tindak lanjut dicatat setelah sesi presentasi/demo. |

---

## 3. Perbandingan Kondisi A vs Kondisi B & Penerimaan Risiko (M14)

### A. Ringkasan Perbandingan Kondisi A vs Kondisi B

| Aspek | Kondisi A (Commit `e3bedf7`) | Kondisi B (Terkini: `545425c` + Penguatan Akhir) | Dampak ke Demo Mobile |
| :--- | :--- | :--- | :--- |
| **Security HTTP Headers** | Tidak ada; header `X-Powered-By: PHP/8.2.12` terbuka | `SecurityHeaders` aktif (`nosniff`, `DENY`, `no-referrer`, `no-store`, hapus `X-Powered-By`) | **Aman (0% gangguan)** |
| **Mode Debug (`APP_DEBUG`)** | `true` (berisiko membocorkan informasi internal) | `false` (respons error tetap JSON bersih) | **Aman (0% gangguan)** |
| **Deteksi Log (`AdminFirebase`)** | Hanya mencatat aksi admin sukses (`Log::info`) | Menambah `Log::warning` setiap akses `401`/`403` ditolak (status, kode, path, IP) | **Aman (0% gangguan)** |
| **Rate Limit Pelacakan** | `throttle:60,1` pada `/pesanan/{kode}` & `/riwayat-pesanan` | Diperketat menjadi `throttle:15,1` *(diblokir `HTTP 429` mulai request ke-15 pada `bukti-uji-kondisi-b.txt`)* | **Aman (0% gangguan)** |
| **Transmisi TLS (`E1`)** | HTTP polos (`Bearer` token & JSON terbaca di Wireshark) & Android `usesCleartextTraffic="true"` | HTTPS XAMPP (`TLSv1.2`/`TLSv1.3` di Wireshark) + Android `usesCleartextTraffic="false"` & `network_security_config.xml` | **Aman** (`adb reverse 127.0.0.1` tetap berjalan) |
| **Hardening Android (`KatalogPoints`)** | `allowBackup="true"`, release `optimization = false` | `allowBackup="false"`, aturan exclude XML, release `optimization = true` (R8) + keep rules | **Aman (0% gangguan)** |
| **Rahasia di Repo (`E3`)** | `.env` di-ignore; 0 secret PHP | 0 secret hardcoded PHP/Kotlin; `google-services.json` teridentifikasi & disensor (`AIza************`) | **Aman (0% gangguan)** |

### B. Penilaian Ulang Risiko & Pernyataan Penerimaan Risiko Tertulis (M14)

Panduan PBL (M14) mewajibkan setiap temuan berisiko **Sedang ke atas** untuk diperbaiki atau **diterima risikonya secara tertulis beserta alasannya**.
- **Perhitungan Ulang Risiko T3 (BOLA `GET /api/pesanan/{kode}`):**
  - *Kondisi A (Tinggi — 12):* `Kemungkinan (L) = 4` × `Dampak (I) = 3` = **12 (Tinggi)**.
  - *Kondisi B (Sedang — 6):* Setelah pemakaian kode acak kriptografis `random_int()` (`32^6` kombinasi/hari) dan pengetatan `throttle:15,1`, peluang enumerasi paksa turun menjadi `Kemungkinan (L) = 2` × `Dampak (I) = 3` = **6 (Sedang)**.
- **Pernyataan Penerimaan Risiko Sementara (*Risk Acceptance*):**
  > Tim pengembang menyatakan **menerima sementara sisa risiko Sedang (skor 6)** pada endpoint `GET /api/pesanan/{kode}` dan pengecualian cleartext lokal `127.0.0.1` di `network_security_config.xml` **hanya selama masa evaluasi/demo lokal terisolasi MK Pemrograman Mobile**, dengan alasan menjaga kompatibilitas fitur pelacakan tanpa login pelanggan dan koneksi USB `adb reverse`. Sebelum rilis produksi publik, tim berkomitmen menambahkan **token akses per transaksi** dan menghapus pengecualian `127.0.0.1` agar seluruh klien memakai `https://`.

---

## 4. Security Case Lengkap (Bagian 9 `Panduan PBL.docx`)

### A. Klaim Utama (*Main Claim*)
> **"Produk sistem terintegrasi `KatalogPoints` (Android) dan `KatalogApi` (Laravel 12 REST API) cukup aman untuk dipakai oleh pelanggan dan admin percetakan dalam konteks demo dan uji coba pada lingkungan lokal terisolasi, dengan sisa risiko Sedang yang terkendali dan terdokumentasi."**

### B. Matriks Sub-Klaim → Argumen → Bukti → Risiko Residual & Asumsi

| Sub-Klaim | Argumen (*Kontrol yang Dipasang*) | Bukti Terukur | Risiko Residual & Asumsi |
| :--- | :--- | :--- | :--- |
| **1. Data admin & aksi pengelolaan hanya dapat diakses admin sah** | Middleware `AdminFirebase.php` verifikasi JWT `RS256`, `aud`, `iss`, `sub`, `email_verified`, status `aktif` di tabel `admin`, serta `Log::warning` saat `401`/`403`. | **E2 Kondisi A & B:** `3/3` tanpa token & `3/3` token palsu ditolak `HTTP 401` (`belum_login` / `token_salah`); `php -l` lulus 0 syntax error. | **Rendah (3):** Bergantung pada keamanan akun Google/Firebase admin dan tidak dibagikannya kredensial perangkat admin. |
| **2. Data dalam perjalanan terlindungi dari penyadapan jaringan** | HTTPS/TLS pada Apache XAMPP + `usesCleartextTraffic="false"` dan `network_security_config.xml` pada Android. | **E1 Kondisi A vs B:** Wireshark HTTP (`tcp.stream eq 35`) membaca polos `Bearer token.palsu.123`; Wireshark HTTPS menampilkan `0/3` paket terbaca polos (`TLSv1.2`/`TLSv1.3`). | **Sedang (6):** Diasumsikan klien rilis diarahkan ke URL `https://` (pengecualian `127.0.0.1` hanya untuk `adb reverse` USB). |
| **3. Permukaan serangan API & integritas harga terjaga** | `SecurityHeaders.php`, `APP_DEBUG=false`, validasi `SimpanPesananRequest`, perhitungan harga server `hitungHarga()`, serta `throttle:15,1` pada pelacakan pesanan. | **E2 Kondisi B ([bukti-uji-kondisi-b.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-uji-kondisi-b.txt) & [bukti-e2-dan-log-warning-kondisi-b.png](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e2-dan-log-warning-kondisi-b.png)):** Header `nosniff`, `DENY`, `X-Powered-By=''` aktif; enumerasi `/pesanan/{kode}` diblokir `HTTP 429` mulai request ke-15; `hitungHarga()` mengabaikan harga klien; `php artisan test` lulus `2 passed`. | **Sedang (6):** `GET /pesanan/{kode}` masih dapat diakses jika kode valid diketahui (BOLA tanpa token pemilik); diterima sementara hingga pasca-demo. |
| **4. Rahasia server & data lokal mobile terlindungi** | `.env` dikecualikan `.gitignore`, 0 secret PHP/Kotlin, `allowBackup="false"`, `backup_rules.xml`, `AdminSesi.keluar()` hapus sesi, dan R8 `optimization.enable=true`. | **E3 ([bukti-e3-audit-katalogapi-dan-mobile.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e3-audit-katalogapi-dan-mobile.txt) & [bukti-build-apk-release-r8.png](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-build-apk-release-r8.png)):** `0` file `.env`/`.pem`/`.key` di repo kode, `.env` `0` commit di Git, `google-services.json` (`AIza************`), serta build APK R8 menyusut dari `10.22 MB` → `2.92 MB` dengan `allowBackup="false"`. | **Sedang (5):** Diasumsikan kunci klien Firebase di Google Cloud Console dibatasi ke *package name + SHA-1* rilis dan `gitleaks`/`MobSF` dijalankan sebagai pemindaian alat eksternal. |

### C. Kelengkapan Paket Produk Akhir (Bagian 9)
- **Produk versi diperkuat:** Siap diberi tag rilis (misal `v1.0-hardened-pbl`) pada repositori Git utama tim setelah commit perbaikan terakhir disinkronkan.
- **Lampiran Dokumen Lengkap di `dokumentasi-keamanan\`:**
  1. Analisis Siklus 1, DFD *Trust Boundary*, STRIDE, & Persyaratan: [01-siklus-1-merancang-aman.md](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/01-siklus-1-merancang-aman.md)
  2. RoE (Lampiran B), Kontrol Wajib, & Checklist 15 Butir MASVS (Lampiran D): [02-roe-dan-checklist-15-butir.md](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/02-roe-dan-checklist-15-butir.md)
  3. Verifikasi M12, Uji Silang M13, & Security Case (Dokumen ini): [03-security-case-dan-perbandingan.md](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/03-security-case-dan-perbandingan.md)
  4. Lembar Eksperimen E1–E3 (Lampiran C), Simulasi Insiden UU PDP, Catatan AI, Logbook, & Refleksi: [04-paket-final-pbl-keamanan.md](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/04-paket-final-pbl-keamanan.md)
  5. Bukti Mentah & Skrip: `bukti-e1-wireshark-*.jpg`, `Screenshot 2026-12-09 123035.png`, `bukti-e2-dan-log-warning-kondisi-b.png`, `bukti-php-artisan-test.png`, `bukti-build-apk-release-r8.png`, `bukti-e3-audit-dan-git-history.png`, `bukti-e2-kondisi-a.txt`, `bukti-uji-kondisi-b.txt`, `bukti-e3-*.txt`, `jalankan-uji-*.ps1`
  6. Presentasi Akhir: [Presentasi-Akhir-Keamanan-KatalogApi.pptx](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/Presentasi-Akhir-Keamanan-KatalogApi.pptx)

---

## 5. Kerangka Presentasi 8 Menit + Demo Sebelum/Sesudah (M15)

1. **Menit 0–1,5:** Profil singkat `KatalogPoints` + `KatalogApi`, pelajaran insiden cermin *Tea* (2025), DFD *Trust Boundary*, & risiko Kritis/Tinggi.
2. **Menit 1,5–4:** Demo **Kondisi A** (commit `e3bedf7`, screenshot Wireshark HTTP polos `bukti-e1-wireshark-kondisi-a.jpg`, log `bukti-e2-kondisi-a.txt`, dan temuan `allowBackup=true` / tanpa headers).
3. **Menit 4–6,5:** Demo **Kondisi B** (`SecurityHeaders.php`, `Log::warning` di `AdminFirebase.php`, `APP_DEBUG=false`, `throttle:15,1`, hardening `KatalogPoints`, bukti `bukti-uji-kondisi-b.txt` & Wireshark TLS `bukti-e1-wireshark-kondisi-b.jpg`).
4. **Menit 6,5–8:** Paparkan **Security Case** (Klaim Utama, Sub-Klaim, Bukti, Sisa Risiko BOLA yang diterima tertulis sementara) dan **Simulasi Respons Insiden UU PDP (3×24 jam)**.
