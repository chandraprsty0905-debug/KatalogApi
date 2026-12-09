# Siklus 1 · Merancang Aman — KatalogApi

> **Status Kode Aplikasi:** Pada Siklus 1 ini, **tidak ada perubahan kode** yang dilakukan pada `KatalogApi` sehingga aplikasi tetap aman dan siap untuk **demo MK Pemrograman Mobile** terlebih dahulu. Seluruh analisis di bawah disusun berdasarkan arsitektur aktual pada `routes/api.php`, `PesananController.php`, `AdminFirebase.php`, dan `composer.json`.

---

## 1. Kotak Kasus Insiden Cermin (*Mengalami & Merefleksi*)

| Komponen | Uraian |
| :--- | :--- |
| **Insiden Nyata Rujukan** | Kebocoran data pesanan & penyalahgunaan API pada layanan *e-commerce*/pemesanan berbasis REST API akibat transmisi tanpa enkripsi (HTTP) dan endpoint pengambilan detail transaksi yang hanya bergantung pada kode/ID tanpa verifikasi kepemilikan (*Broken Object Level Authorization / BOLA - OWASP API1*). |
| **Kemiripan dengan `KatalogApi`** | `KatalogApi` melayani pembuatan dan pelacakan pesanan publik (`POST /api/pesanan`, `GET /api/pesanan/{kode}`, `GET /api/riwayat-pesanan`) serta manajemen katalog/pesanan admin (`/api/admin/*`) menggunakan Firebase Bearer Token di lingkungan lokal/XAMPP. |
| **Akar Masalah** | 1. Lalu lintas API tanpa TLS (HTTP) memungkinkan penyadapan *Bearer Token* admin maupun kode pesanan (`PI-YYYYMMDD-XXXXXX`).<br>2. Endpoint `GET /api/pesanan/{kode}` dan `GET /api/riwayat-pesanan` tidak memverifikasi kepemilikan pengguna.<br>3. Risiko kebocoran konfigurasi/rahasia (`.env`, kunci API, atau informasi debug) jika tidak dikelola ketat. |

---

## 2. Arsitektur, DFD, dan Aset Produk (*Merefleksi*)

### A. Data Flow Diagram (DFD Level 1)

```mermaid
flowchart LR
    P["Pelanggan (Aplikasi Mobile)"]
    A["Admin (Aplikasi Mobile)"]
    FB["Firebase Auth / Google x509"]
    API["KatalogApi (Laravel 12 / XAMPP)"]
    DB[("Database MySQL")]

    P -->|"1. GET /layanan, /produk, /promo, /portofolio, /profil"| API
    P -->|"2. POST /api/pesanan (data pemesan, ukuran, spek)"| API
    P -->|"3. GET /api/pesanan/{kode} & /riwayat-pesanan"| API
    A -->|"4. Login & ambil ID Token (JWT RS256)"| FB
    A -->|"5. Request /api/admin/* + Authorization: Bearer JWT"| API
    API -->|"6. Ambil kunci publik x509 (Cache 3600s)"| FB
    API <-->|"7. Baca/tulis katalog, pesanan, daftar admin"| DB
```

### B. Inventaris Aset Kritis

| ID Aset | Nama Aset | Lokasi / Sumber di `KatalogApi` | Dampak Jika Bocor / Dimanipulasi |
| :--- | :--- | :--- | :--- |
| **A1** | **Firebase ID Token (Bearer JWT)** | Header `Authorization` pada request `/api/admin/*` (`AdminFirebase.php`) | Penyerang dapat menyamar sebagai admin dan mengubah status pesanan atau data varian/harga selama token masih berlaku. |
| **A2** | **Data Pesanan & Pelanggan** | Tabel `pesanan`, `pesanan_ukuran`, `pesanan_spesifikasi` (`nama_pemesan`, `catatan`, `total_estimasi`, `kode`) | Kebocoran data pemesan dan detail pesanan melalui `/api/pesanan/{kode}` atau `/api/riwayat-pesanan`. |
| **A3** | **Data Katalog, Harga, & Daftar Admin** | Tabel `produk`, `varian`, `harga_tingkat`, `admin` | Manipulasi harga/varian aktif jika akses admin jebol, atau gangguan integritas bisnis. |
| **A4** | **Konfigurasi & Rahasia Server** | File `.env` (`APP_KEY`, kredensial DB, `FIREBASE_PROJECT_ID`) dan repositori Git | Akses penuh ke database atau konfigurasi aplikasi jika `.env` / rahasia terunggah ke Git atau terbaca publik. |

---

## 3. Analisis Ancaman STRIDE & Matriks Risiko 5×5 (*Mengonseptualisasi*)

Skala Risiko 5×5: **Skor = Kemungkinan (1–5) × Dampak (1–5)**  
*(Rendah: 1–4 · Sedang: 5–9 · Tinggi: 10–16 · Kritis: 17–25)*

| ID | Kategori STRIDE | Ancaman pada `KatalogApi` | Aset Terkait | Kemungkinan (L) | Dampak (I) | Skor (L×I) | Tingkat |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| **T1** | **Information Disclosure** | Penyadapan jaringan (HTTP tanpa TLS) mencuri Firebase Bearer Token admin atau kode pesanan saat transit. | A1, A2 | 4 | 5 | **20** | **Kritis** |
| **T2** | **Elevation of Privilege** | Bypass autentikasi/otorisasi pada `/api/admin/*` (misal token kedaluwarsa, salah `aud`/`iss`, atau email tidak aktif/terverifikasi). | A1, A3 | 3 | 5 | **15** | **Tinggi** |
| **T3** | **Information Disclosure (BOLA)** | Akses data pesanan orang lain pada `GET /api/pesanan/{kode}` atau `GET /api/riwayat-pesanan` karena tidak ada cek kepemilikan. | A2 | 4 | 3 | **12** | **Tinggi** |
| **T4** | **Information Disclosure** | Kebocoran rahasia (`.env`, kunci API, kredensial DB) di repositori Git atau melalui `APP_DEBUG=true` saat terjadi error. | A4 | 3 | 5 | **15** | **Tinggi** |
| **T5** | **Tampering** | Manipulasi harga atau kuantitas pada `POST /api/pesanan` dari sisi klien (sudah dimitigasi di server via `hitungHarga`, perlu verifikasi uji). | A2, A3 | 2 | 4 | **8** | **Sedang** |
| **T6** | **Denial of Service** | Spam request pada `POST /api/pesanan` atau `GET /api/riwayat-pesanan` (parameter `kode` hingga 50 item) untuk membebani DB. | A2, A3 | 3 | 3 | **9** | **Sedang** |
| **T7** | **Repudiation** | Perubahan status pesanan atau varian oleh admin pada `/api/admin/*` tanpa jejak audit (*audit log*) yang mencatat siapa dan kapan mengubahnya. | A3 | 3 | 2 | **6** | **Sedang** |

---

## 4. Daftar Persyaratan Keamanan (≥ 10 Persyaratan untuk Backlog)

| Kode | Persyaratan Keamanan | Target di `KatalogApi` | Prioritas |
| :--- | :--- | :--- | :--- |
| **SEC-01** | Seluruh komunikasi antara aplikasi mobile dan `KatalogApi` wajib menggunakan **HTTPS / TLS** di lingkungan uji/produksi. | Konfigurasi Web Server / XAMPP SSL | Kritis |
| **SEC-02** | Tidak ada rahasia, kredensial DB, atau file `.env` yang tersimpan di riwayat repositori Git (diverifikasi dengan `gitleaks`). | Repositori Git & `.gitignore` | Kritis |
| **SEC-03** | Mode debug (`APP_DEBUG`) wajib bernilai `false` di luar pengembangan agar *stack trace* dan variabel lingkungan tidak bocor. | Konfigurasi `.env` / error handler | Tinggi |
| **SEC-04** | Semua endpoint `/api/admin/*` wajib memverifikasi tanda tangan JWT RS256, `aud`, `iss`, `sub`, `email_verified`, dan status `aktif` admin di server. | `app/Http/Middleware/AdminFirebase.php` | Kritis |
| **SEC-05** | Akses `GET /api/pesanan/{kode}` dan `GET /api/riwayat-pesanan` harus memiliki mekanisme pembatasan akses/kepemilikan atau proteksi tambahan agar tidak mudah disalahgunakan. | `app/Http/Controllers/Api/PesananController.php` | Tinggi |
| **SEC-06** | Perhitungan harga satuan dan total estimasi pesanan wajib 100% dihitung di server berdasarkan database, mengabaikan input harga dari klien. | `PesananController.php` (`hitungHarga`) | Tinggi |
| **SEC-07** | Semua input request (pembuatan pesanan, ubah status, tambah/ubah varian) wajib melewati validasi ketat tipe, panjang, dan rentang nilai. | FormRequest & Controller API | Tinggi |
| **SEC-08** | Endpoint publik dan admin wajib menerapkan *rate limiting* (`throttle`) untuk mencegah *brute-force* kode pesanan dan spam transaksi. | `routes/api.php` | Sedang |
| **SEC-09** | Token Firebase di aplikasi mobile harus disimpan menggunakan penyimpanan aman (*secure storage*), bukan *plain SharedPreferences* atau hardcoded. | Aplikasi Mobile (Klien) | Tinggi |
| **SEC-10** | Aktivitas sensitif admin (ubah status pesanan, tambah/ubah varian & harga) dicatat dalam log audit beserta identitas admin dan waktu kejadian. | `AdminPesananController` & `AdminKatalogController` | Sedang |
| **SEC-11** | Header keamanan HTTP dasar (seperti `X-Content-Type-Options: nosniff`, `X-Frame-Options`, dan kebijakan CORS yang spesifik) diterapkan pada respons API. | Middleware / Konfigurasi CORS | Sedang |
| **SEC-12** | Pengujian keamanan hanya dilakukan pada lingkungan lab terisolasi dengan data *dummy* sesuai lembar kesepakatan uji (RoE). | Prosedur Uji Tim | Wajib |

---

## 5. Kerangka Presentasi 5 Menit (Siklus 1)

1. **Menit 0–1 (Pembuka & Insiden Cermin):** Jelaskan skenario "jika `KatalogApi` diretas besok, data pesanan pelanggan & akses admin bocor" serta hubungannya dengan insiden nyata BOLA / HTTP tanpa TLS.
2. **Menit 1–2 (DFD & Aset):** Tampilkan diagram DFD `KatalogApi` (Pelanggan, Admin, Laravel API, MySQL, Firebase) dan sebutkan 4 aset utama (A1–A4).
3. **Menit 2–3,5 (STRIDE & Matriks Risiko):** Sorot 3 risiko tertinggi: **T1** (Penyadapan HTTP / pencurian token), **T2/T3** (Otorisasi admin & akses kode pesanan), dan **T4** (Kebocoran rahasia di repo/konfigurasi).
4. **Menit 3,5–5 (Persyaratan & Rencana Siklus 2):** Paparkan 12 persyaratan keamanan (`SEC-01` s.d. `SEC-12`) yang siap masuk backlog untuk dieksekusi setelah demo aplikasi mobile selesai.
