# Panduan Presentasi Final (9 Slide), Pembagian Peran Tim, & Skrip Demo Live

> Dokumen ini diselaraskan dengan desain baru **9 slide** pada [Presentasi-Akhir-Keamanan-KatalogApi.pptx](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/Presentasi-Akhir-Keamanan-KatalogApi.pptx) serta seluruh aspek penilaian [Lembar_Penilaian_PBL_OWASP.docx](file:///c:/xampp/htdocs/KatalogApi/Lembar_Penilaian_PBL_OWASP.docx) dan [Panduan PBL.docx](file:///c:/xampp/htdocs/KatalogApi/Panduan%20PBL.docx).

---

## 1. Pembagian Peran Tim (Raid, Mozad, Ray, & Chandra)

| No | NIM | Nama Anggota | Peran Siklus 3 | Slide yang Dibawakan (Total 8 Menit) |
| :---: | :--- | :--- | :--- | :--- |
| **1** | `47124067` | **Raid Zhafwanul Alief** | Analis Risiko & Dokumentasi | **Slide 1, 4, 5, & bagian kanan Slide 9** *(Pembukaan, Insiden Tea, Matriks `L × I`, Temuan `F1–F8`, & Simulasi Insiden UU PDP)* |
| **2** | `47124072` | **Mozad Jeremy Jordan** | Arsitek Keamanan | **Slide 2, 3, & bagian kiri Slide 9** *(Metodologi, DFD 4 Trust Boundary, Pemetaan OWASP Top 10, & Security Case)* |
| **3** | `47124058` | **Ray Dwi Putra** | Insinyur Keamanan | **Slide 6** *(12 Persyaratan Keamanan, RoE, & Implementasi Kontrol Kondisi B di Backend + Mobile)* |
| **4** | `47124060` | **Chandra Prasetyo** | Penguji | **Slide 7, 8, & Operator Live Demo** *(Eksperimen E1 Wireshark, E2 + Live Demo PowerShell/`laravel.log`, E3, R8, & PHPUnit)* |

### Manajemen Waktu (Target: 8 Menit)
- **0:00 – 2:00:** **Raid** (Slide 1) → **Mozad** (Slide 2 & Slide 3 — *fokus Poin 1 OWASP 25%*)
- **2:00 – 3:45:** **Raid** (Slide 4 & Slide 5 — *fokus Poin 3 Risiko `L × I` & `F1–F8` 25%*)
- **3:45 – 4:45:** **Ray** (Slide 6 — *fokus Poin 4 Mitigasi 15%*)
- **4:45 – 6:45:** **Chandra** (Slide 7, Slide 8 + **Live Demo Backend** — *fokus Poin 5 Bukti & Demo 10%*)
- **6:45 – 8:00:** **Mozad** (Kiri Slide 9 Security Case) → **Raid** (Kanan Slide 9 UU PDP & Penutup)

---

## 2. Narasi Belajar & Baca per Slide (Slide 1–9)

### Slide 1 — Security Case & OWASP Audit *(Raid · ~25 detik)*
> *"Selamat pagi/siang Bapak dan Ibu Dosen Penguji. Kami dari **Kelompok 6**, D4 Teknik Komputer dan Jaringan PNUP: saya **Raid Zhafwanul Alief**, bersama **Mozad Jeremy Jordan**, **Ray Dwi Putra**, dan **Chandra Prasetyo**. Hari ini kami mempresentasikan **Security Case dan Asesmen OWASP** untuk aplikasi mobile Android **KatalogPoints** dan backend REST API Laravel 12 **KatalogApi**, membandingkan **Kondisi A** (`e3bedf7`) sebelum pengamanan dengan **Kondisi B** pasca-hardening."*

### Slide 2 — Metodologi & Arsitektur *(Mozad · ~35 detik — Rubrik Poin 2 · 15%)*
> *"Proses asesmen kami berjalan melalui tiga tahapan: perencanaan dan threat modeling dengan DFD serta STRIDE 5×5, implementasi kontrol pada backend dan Android, serta pengujian terukur memakai Wireshark, PowerShell/`curl`, audit statis E3, build R8, dan PHPUnit. Pada DFD sebelah kanan, sistem terbagi dalam 4 batas kepercayaan (*Trust Boundary*) dari perangkat Android (`TB1`), jaringan transit (`TB2`), server Laravel + MySQL (`TB3`), hingga Firebase Auth (`TB4`), untuk melindungi 5 aset kritis **A1** sampai **A5**."*

### Slide 3 — Pemetaan & Pemahaman OWASP Top 10 *(Mozad · ~55 detik — Rubrik Poin 1 · 25%)*
> *"Untuk pemetaan **OWASP Mobile Top 10 (2024)** dan **OWASP API1:2023**:*
> - ***M1 (Credential Usage):** Mencegah kunci/rahasia di kode dan riwayat Git; `.env` terverifikasi 0 commit di Git dan kunci klien `google-services.json` (`AIza****`) dibatasi SHA-1.*
> - ***M3 & API1:2023 (Auth/Authz & BOLA):** Endpoint `/api/admin/*` memakai verifikasi JWT RS256 dan status `aktif` di database; untuk pelacakan pelanggan `/pesanan/{kode}` tanpa akun, risiko BOLA kami batasi dengan `random_int()` dan `throttle:15,1`.*
> - ***M4 (Input Validation):** Risiko manipulasi harga dari klien ditutup dengan `SimpanPesananRequest` dan perhitungan `hitungHarga()` 100% di server.*
> - ***M5 (Insecure Communication):** Risiko penyadapan `Bearer JWT` ditutup dengan HTTPS TLS dan `usesCleartextTraffic="false"`.*
> - ***M7 & M9 (Binary & Storage):** Risiko ekstraksi `SharedPreferences` dan dekompilasi APK ditutup dengan `allowBackup="false"`, `APP_DEBUG="false"`, dan R8 release optimization (`10.22 → 2.92 MB`).*
> - *Kategori checklist lain (**M2** dependensi, **M6** izin tunggal `INTERNET`, **M8** `exported="false"`, dan **M10** bebas `MD5/SHA-1/ECB`) seluruhnya terpenuhi."*

### Slide 4 — Insiden Cermin *Tea* & Matriks Risiko (`L × I`) *(Raid · ~50 detik — Rubrik Poin 3 · 25%)*
> *"Kami berkaca pada insiden aplikasi **Tea** (2025) yang membocorkan 72 ribu foto dari bucket Firebase terbuka dan 1,1 juta pesan akibat API tanpa BOLA—arsitektur yang serupa dengan `KatalogPoints` dan `KatalogApi`. Menggunakan rumus resmi matriks 5×5 Lampiran A (**Skor = Likelihood × Impact**), ancaman prioritas kami adalah:*
> - ***T1 (`L=4 × I=5 = 20 · Kritis`):** Penyadapan HTTP polos mencuri `Bearer Token` admin dan data pesanan (`M5`).*
> - ***T2 (`L=3 × I=5 = 15 · Kritis`):** Token palsu atau akun nonaktif mencoba akses `/api/admin/*` (`M3`).*
> - ***T4 (`L=3 × I=5 = 15 · Kritis`):** `APP_DEBUG=true`, header `X-Powered-By`, dan risiko kebocoran `.env` (`M1/M9`).*
> - ***T3 (`L=4 × I=3 = 12 · Tinggi`):** Pengintipan detail pesanan via `/pesanan/{kode}` (`API1 BOLA`), ditambah 4 ancaman **Sedang** (`T5–T8`) yang seluruhnya telah ditangani."*

### Slide 5 — Verifikasi Temuan (`F1–F8`) & Re-Scoring Risiko *(Raid · ~40 detik — Rubrik Poin 3 · 25%)*
> *"Seluruh 8 temuan kami verifikasi statusnya di M12 beserta skor ulang pasca-perbaikan:*
> - *Enam temuan berstatus **TERKONFIRMASI** dan langsung diperbaiki: `F1` HTTP polos (`20 → 3`), `F2` BOLA `/pesanan/{kode}` (`12 → 6` lewat `throttle:15,1`), `F3` `X-Powered-By` (`9 → 2`), `F4` `APP_DEBUG=true` (`15 → 3`), `F5` `allowBackup=true` & R8 nonaktif (`9 → 2`), dan `F6` ketiadaan log penolakan `401/403` (`6 → 2`).*
> - *Temuan `F7` (`google-services.json` `AIza****`) berstatus **POSITIF PALSU** sebagai kebocoran rahasia server karena sifatnya public client config.*
> - *Temuan `F8` berstatus **INDIKASI** untuk pemindaian alat eksternal `gitleaks`/`MobSF`, sedangkan riwayat `.git` sudah terverifikasi 0 commit `.env`."*

### Slide 6 — Persyaratan (`SEC-01`–`SEC-12`), RoE, & Mitigasi Kode *(Ray · ~55 detik — Rubrik Poin 4 · 15%)*
> *"Dari temuan tersebut kami menetapkan 12 persyaratan keamanan (`SEC-01` s.d. `SEC-12`) serta Rules of Engagement terisolasi dengan data dummy `PI-20261208-WYLZHC`. Pada panel kanan adalah kontrol aktual yang sudah kami pasang di **Kondisi B**:*
> - *Di **Backend `KatalogApi`**: `SecurityHeaders.php` (`nosniff`, `DENY`, `no-referrer`, `no-store`, hapus `X-Powered-By`), `Log::warning` di `AdminFirebase::tolak()`, `APP_DEBUG=false`, `throttle:15,1`, dan HTTPS Apache port 443.*
> - *Di **Mobile `KatalogPoints`**: `allowBackup="false"`, `usesCleartextTraffic="false"`, `network_security_config.xml` (pengecualian loopback `127.0.0.1` untuk `adb reverse`), serta R8 release aktif yang menyusutkan APK dari `10.22 MB` menjadi `2.92 MB`, dengan **0% gangguan** terhadap alur demo Mobile."*

### Slide 7 — Eksperimen E1: Penyadapan Jaringan (Wireshark) *(Chandra · ~35 detik — Rubrik Poin 5 · 10%)*
> *"Pada **Eksperimen E1** yang diulang 3 kali di Wireshark: pada **Kondisi A** (HTTP polos di kiri), `3/3` percobaan terbaca jelas termasuk `Bearer token.palsu.123` dan payload JSON pesanan. Pada **Kondisi B** (HTTPS di kanan), `0/3` terbaca polos karena seluruh paket terenkripsi sebagai `TLSv1.2`/`TLSv1.3 Application Data`. Hipotesis diterima."*

### Slide 8 — Eksperimen E2, E3, R8 & Live Demo *(Chandra · ~1 menit 25 detik — Rubrik Poin 5 · 10%)*
> *"Pada **Eksperimen E2**, `3/3` akses admin tanpa token dan token palsu ditolak `HTTP 401`, tercatat `6` entri `local.WARNING` di `laravel.log` tanpa membocorkan token, security headers aktif, dan enumerasi `/pesanan/{kode}` diblokir `HTTP 429` mulai request ke-15 sampai ke-18. Audit **E3** mengonfirmasi 0 rahasia server di repo, build rilis **R8** menghasilkan APK `2.92 MB`, dan `php artisan test` lulus `2 passed`. Sekarang saya demokan langsung di terminal."*

### Slide 9 — Security Case & Simulasi Insiden (UU PDP) *(Mozad & Raid · ~1 menit)*
> - **Mozad (Kiri):** *"Sebagai kesimpulan **Security Case**, kami mengklaim bahwa `KatalogPoints` dan `KatalogApi` **cukup aman untuk dipakai dalam demo lokal terisolasi dengan sisa risiko Sedang terkendali** yang seluruhnya didukung bukti eksperimen E1–E3. Sisa risiko **Sedang (skor 6)** pada BOLA `/pesanan/{kode}` dan pengecualian `127.0.0.1` `adb reverse` diterima sementara secara tertulis untuk demo dan akan ditutup dengan token per transaksi serta `https://` penuh sebelum produksi."*
> - **Raid (Kanan):** *"Untuk kesiapan insiden jika terjadi kebocoran token atau kode pesanan: kami menerapkan 4 tahap—**Deteksi** lewat `laravel.log`, **Penahanan** lewat penonaktifan akun (`aktif=false`) dan rotasi Firebase, **Pemulihan** data, serta **Komunikasi tertulis ≤ 3×24 jam** ke subjek data sesuai **Pasal 46 UU No. 27 Tahun 2022 (UU PDP)**. Sekian presentasi Kelompok 6, kami siap menerima pertanyaan."*

---

## 3. Skrip Perintah Live Demo (Chandra · Slide 8)

Pastikan Apache (Port `80, 443`) & MySQL di XAMPP **Running** sebelum maju:

```powershell
# 1. Uji Live Kondisi B (HTTP 401, Security Headers, & Rate Limit HTTP 429)
powershell -ExecutionPolicy Bypass -File .\dokumentasi-keamanan\jalankan-uji-kondisi-b.ps1

# 2. Tunjukkan log deteksi penolakan 401 (Log::warning) tanpa mencetak token
Get-Content .\storage\logs\laravel.log -Tail 8

# 3. Jalankan pengujian otomatis Laravel
php artisan test

# 4. Tunjukkan APK Release R8 (2.92 MB)
Get-Item .\KatalogPoints\KatalogPoints\app\build\outputs\apk\release\app-release-unsigned.apk | Select-Object Name, @{N='SizeMB';E={[math]::Round($_.Length/1MB,2)}}
```
