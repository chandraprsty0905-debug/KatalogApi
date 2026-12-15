# Siklus 1 · Merancang Aman — `KatalogPoints` & `KatalogApi`

> **Cakupan Sistem:** Aplikasi Mobile Android (`KatalogPoints`) yang berkomunikasi dengan backend REST API Laravel 12 (`KatalogApi`) serta autentikasi Firebase.  
> **Catatan Git & Status:** Seluruh analisis kode awal merujuk baseline commit `e3bedf7` sebelum kontrol tambahan dipasang pada Siklus 2 (`e79f209` → `545425c` + penguatan lanjutan).

---

## 0. Identitas Grup & Pembagian Peran Berotasi (Bagian 4 `Panduan PBL.docx`)

> **Kelompok 6 — D4 Teknik Komputer dan Jaringan, Jurusan TIK, Politeknik Negeri Ujung Pandang** *(rotasi peran mengikuti matriks resmi Panduan PBL; dapat disesuaikan bila ada pertukaran peran internal).*

| Anggota | Nama Mahasiswa & NIM | Siklus 1 (M2–M5) | Siklus 2 (M6–M10) | Siklus 3 (M11–M15) |
| :---: | :--- | :--- | :--- | :--- |
| **1** | **Ray Dwi Putra** (`47124058`) | Arsitek keamanan | Penguji | Insinyur keamanan |
| **2** | **Chandra Prasetyo** (`47124060`) | Insinyur keamanan | Analis risiko & dokumentasi | Penguji |
| **3** | **Raid Zhafwanul Alief** (`47124067`) | Penguji | Arsitek keamanan | Analis risiko & dokumentasi |
| **4** | **Mozad Jeremy Jordan** (`47124072`) | Analis risiko & dokumentasi | Insinyur keamanan | Arsitek keamanan |

---

## 1. Analisis Insiden Cermin & Kotak Kasus (M2–M3 · Bagian 6)

### A. Kotak Kasus 1 Halaman — Insiden Kebocoran Data Aplikasi Mobile *Tea* (2025)

| Komponen | Uraian |
| :--- | :--- |
| **Insiden Nyata Rujukan** | **Kebocoran Data Aplikasi Mobile *Tea* (Juli–Agustus 2025)** — aplikasi mobile populer yang mengalami dua paparan data beruntun akibat kesalahan konfigurasi kontrol akses pada layanan Firebase dan endpoint API tanpa autentikasi/otorisasi memadai. |
| **Garis Waktu (*Timeline*)** | • **2023 – Feb 2024:** Layanan menyimpan arsip foto verifikasi (swafoto & KTP/paspor) di bucket Firebase Storage lama tanpa aturan akses privat.<br>• **25 Jul 2025 (06.44):** Tautan bucket Firebase terbuka dipublikasikan di forum publik; ~72.000 gambar (±13.000 foto verifikasi & ±59.000 lampiran unggahan) diunduh tanpa autentikasi.<br>• **27 Jul 2025:** Pengembang merilis pernyataan awal bahwa sistem arsip lama terdampak.<br>• **28 Jul 2025:** Peneliti menemukan celah kedua: endpoint API/basis data tanpa otorisasi memadai yang mengekspos >1,1 juta pesan pribadi.<br>• **2–Akhir Agu 2025:** Sistem terdampak dimatikan dan notifikasi pelanggaran data dikirim ke regulator. |
| **Akar Masalah** | 1. Mengandalkan kerahasiaan URL/ID/kode acak (*security by obscurity*) tanpa verifikasi otorisasi di sisi server/cloud.<br>2. Tidak memisahkan akses data publik dengan data sensitif pengguna pada backend/BaaS.<br>3. Penyimpanan/retensi data sensitif dan kurangnya audit keamanan sebelum produk viral/digunakan luas. |
| **Kemiripan dengan `KatalogPoints` & `KatalogApi`** | Kedua sistem sama-sama menggunakan aplikasi mobile Android + layanan **Firebase** + API backend. Pada `KatalogApi`, endpoint `GET /api/pesanan/{kode}` dan `GET /api/riwayat-pesanan` mengembalikan detail pesanan (`namaPemesan`, `catatan`, `totalEstimasi`) hanya bermodal `kode` tanpa token kepemilikan (*BOLA / OWASP API1:2023*). |
| **3 Pelajaran Utama** | 1. **Kode acak tidak menggantikan otorisasi:** Sama seperti URL bucket yang dianggap "tersembunyi", kode `PI-YYYYMMDD-XXXXXX` tetap berisiko jika endpoint tidak memeriksa pemiliknya.<br>2. **Autentikasi admin saja belum cukup:** Walaupun `/api/admin/*` dilindungi JWT RS256 Firebase, celah pada endpoint publik atau lalu lintas HTTP tanpa TLS tetap membocorkan data.<br>3. **Pertahanan berlapis wajib dipasang di server dan mobile:** Validasi server-side, HTTPS/TLS, pembatasan laju (*rate limit*), *security headers*, `allowBackup=false`, dan audit konfigurasi Firebase (`google-services.json` & aturan akses). |

#### Diagram Jalur Serangan Insiden Cermin (*Buatan Sendiri*)

![Diagram Jalur Serangan Insiden Cermin](diagram-jalur-serangan-tea.png)

```mermaid
flowchart LR
    P["Penyerang / Skrip Otomatis"] -->|"1. Pengintaian endpoint & bucket dari aplikasi mobile"| APP["Klien Mobile & Lalu Lintas API"]
    APP -->|"2. Temukan bucket Firebase tanpa rule privat / endpoint tanpa otorisasi"| CLOUD["Firebase Storage & Endpoint API"]
    CLOUD -->|"3. Akses langsung tanpa token / tanpa cek kepemilikan (BOLA)"| LEAK["72.000 Foto & 1,1 Juta Pesan Terunduh"]
    LEAK -->|"4. Dampak"| IMPACT["Kebocoran Data Pribadi Massal & Kewajiban Notifikasi Hukum"]
```

#### Lima Pertanyaan Diskusi
1. Mengapa kode pesanan acak (`PI-YYYYMMDD-XXXXXX`) atau URL yang panjang belum cukup menggantikan kontrol otorisasi kepemilikan (*Broken Object Level Authorization / BOLA*)?
2. Apa kesamaan akar masalah antara terbukanya bucket Firebase pada insiden *Tea* dengan risiko paparan endpoint `GET /api/pesanan/{kode}` pada `KatalogApi`?
3. Apa perbedaan dampak risiko apabila `Bearer Token` admin bocor dibandingkan bocornya satu kode pesanan pelanggan?
4. Bagaimana strategi menyeimbangkan kemudahan demo Mobile (melacak pesanan tanpa akun pelanggan) dengan pengurangan risiko enumerasi dan kebocoran data?
5. Jika kebocoran data pemesan (`namaPemesan`, `catatan`) terjadi di Indonesia, kewajiban apa yang berlaku dalam **3×24 jam** menurut **Pasal 46 UU No. 27 Tahun 2022 (UU PDP)**?

### B. Analisis Mendalam Insiden Cermin (Keterkaitan Teknis dengan Produk Kami)

Pada arsitektur mobile modern, tim pengembang sering memfokuskan kontrol login hanya pada halaman administratif, sementara endpoint pengambilan data transaksi atau berkas dianggap aman karena "hanya dipanggil dari aplikasi resmi". Insiden *Tea* membuktikan dua kegagalan klasik tersebut terjadi bersamaan: (1) infrastruktur Firebase yang terbuka secara default tanpa kebijakan akses ketat, dan (2) endpoint API yang tidak memvalidasi hak akses per objek (*object-level authorization*).

Pada produk kami (`KatalogPoints` + `KatalogApi`), hasil inspeksi kode menunjukkan pemisahan tanggung jawab yang cukup baik untuk panel admin: endpoint `/api/admin/*` dilindungi oleh middleware `AdminFirebase.php` yang memverifikasi tanda tangan JWT `RS256`, klaim `aud`, `iss`, `sub`, `email_verified`, serta pencocokan tabel `admin` (`aktif = true`). Namun, pada sisi pelanggan dan lingkungan demo lokal, muncul empat titik kerentanan cermin:
1. **Transit tanpa TLS:** Base URL lokal di `ApiClient` (`http://127.0.0.1:8000/api/`) maupun pengujian XAMPP HTTP polos memungkinkan penyadapan `Authorization: Bearer ...` dan payload JSON di jaringan.
2. **BOLA pada pelacakan pesanan:** `GET /api/pesanan/{kode}` dan `GET /api/riwayat-pesanan` belum mengikat kepemilikan sesi/token pelanggan.
3. **Konfigurasi bawaan klien Android & debug server:** Di `KatalogPoints` kondisi awal, `android:allowBackup="true"`, `android:usesCleartextTraffic="true"`, dan `release optimization = false` masih aktif; di server `KatalogApi`, `APP_DEBUG=true` dan belum adanya `SecurityHeaders` mengekspos detail framework (`X-Powered-By`).
4. **Ketiadaan log penolakan akses (`401`/`403`):** `AdminFirebase.php` mengembalikan respons JSON saat token ditolak, tetapi awalnya belum mencatat kejadian penolakan ke `laravel.log` untuk kebutuhan deteksi insiden.

### C. Sumber Rujukan Kredibel (≥ 4 Sumber)
1. **OWASP API Security Top 10 (2023) — API1:2023 Broken Object Level Authorization** (https://owasp.org/API-Security/editions/2023/en/0xa1-broken-object-level-authorization/)
2. **OWASP Mobile Application Security Verification Standard (MASVS v2.1)** (https://mas.owasp.org/MASVS/)
3. **OWASP Mobile Top 10 (2024) — M3 Insecure Authentication/Authorization & M5 Insecure Communication** (https://owasp.org/www-project-mobile-top-10/)
4. **Laporan Insiden Kebocoran Data Aplikasi *Tea* (Juli–Agustus 2025):** DataBreach.com (*Tea App Data Breach Timeline & Second API Vulnerability*), Sentra.io / Cyber Defense Magazine (*Unsecured Firebase Storage Bucket Analysis*), Security.org (*Tea App Breach Report*).
5. **Undang-Undang Republik Indonesia Nomor 27 Tahun 2022 tentang Pelindungan Data Pribadi (UU PDP), Pasal 46.**

---

## 2. Arsitektur, DFD dengan *Trust Boundary*, dan Aset Produk (M3)

### A. Data Flow Diagram (DFD Level 1) & Batas Kepercayaan (*Trust Boundary*)

![DFD Level 1 & Batas Kepercayaan](diagram-dfd-trust-boundary.png)

```mermaid
flowchart LR
    subgraph TB1["Trust Boundary 1: Perangkat Klien (Android KatalogPoints)"]
        P["Pelanggan (Mobile UI)"]
        A["Admin (Mobile UI)"]
        SP["SharedPreferences: riwayat_pesanan & admin_sesi"]
    end

    subgraph TB2["Trust Boundary 2: Jaringan Transit (Lab / Internet)"]
        NET["Jalur HTTP / HTTPS TLS"]
    end

    subgraph TB3["Trust Boundary 3: Server Terpercaya (KatalogApi Laravel 12 + MySQL)"]
        API["REST API (Routes + SecurityHeaders + AdminFirebase)"]
        DB[("Database MySQL: pesanan, produk, varian, harga_tingkat, admin")]
        LOG[("Audit & Security Log: storage/logs/laravel.log")]
    end

    subgraph TB4["Trust Boundary 4: Layanan Eksternal (Google / Firebase)"]
        FB["Firebase Auth & Endpoint Kunci Publik x509"]
    end

    P -->|"1. GET katalog & POST /api/pesanan"| NET
    P -->|"2. GET /api/pesanan/{kode} & /riwayat-pesanan"| NET
    P <-->|"Simpan kode pesanan lokal"| SP
    A -->|"3. Login email/password -> ID Token (JWT RS256)"| FB
    A -->|"4. Request /api/admin/* + Bearer JWT"| NET
    NET -->|"5. Validasi input, rate limit, & header keamanan"| API
    API -->|"6. Ambil kunci publik x509 (Cache 3600s)"| FB
    API <-->|"7. Baca/tulis data bisnis & cek admin aktif"| DB
    API -->|"8. Catat perubahan & penolakan 401/403"| LOG
```

### B. Inventaris Aset Kritis

| ID Aset | Nama Aset | Lokasi / Sumber di `KatalogPoints` & `KatalogApi` | Dampak Jika Bocor / Dimanipulasi |
| :---: | :--- | :--- | :--- |
| **A1** | **Firebase ID Token (Bearer JWT)** | Header `Authorization` pada `/api/admin/*` ([AdminFirebase.php](file:///c:/xampp/htdocs/KatalogApi/app/Http/Middleware/AdminFirebase.php)) & sesi Firebase di [AdminSesi.kt](file:///c:/xampp/htdocs/KatalogApi/KatalogPoints/KatalogPoints/app/src/main/java/com/pointsindonesia/katalog/data/AdminSesi.kt) | Penyerang dapat menyamar sebagai admin dan mengubah status pesanan, varian bahan, atau harga selama masa berlaku token. |
| **A2** | **Data Pesanan & Pelanggan** | Tabel `pesanan`, `pesanan_ukuran`, `pesanan_spesifikasi` (`nama_pemesan`, `catatan`, `total_estimasi`, `kode`) | Kebocoran data pribadi/pesanan pelanggan via `/api/pesanan/{kode}` atau `/api/riwayat-pesanan`. |
| **A3** | **Data Katalog, Harga, & Daftar Admin** | Tabel `produk`, `varian`, `harga_tingkat`, `admin` ([AdminKatalogController.php](file:///c:/xampp/htdocs/KatalogApi/app/Http/Controllers/Api/AdminKatalogController.php)) | Manipulasi harga/varian aktif jika kontrol akses admin gagal atau integritas bisnis terganggu. |
| **A4** | **Konfigurasi & Rahasia Server** | File `.env` (`APP_KEY`, kredensial DB, `FIREBASE_PROJECT_ID`) dan repositori Git | Akses tidak sah ke basis data, pemalsuan sesi/enkripsi aplikasi, atau kebocoran stack trace saat `APP_DEBUG=true`. |
| **A5** | **Konfigurasi & Penyimpanan Lokal Mobile** | [AndroidManifest.xml](file:///c:/xampp/htdocs/KatalogApi/KatalogPoints/KatalogPoints/app/src/main/AndroidManifest.xml), [google-services.json](file:///c:/xampp/htdocs/KatalogApi/KatalogPoints/KatalogPoints/app/google-services.json), `SharedPreferences` | Kebocoran data lokal melalui backup Android (`allowBackup=true`), penyadapan HTTP, atau *reverse engineering* APK tanpa obfuscation. |

---

## 3. Analisis Ancaman STRIDE & Matriks Risiko 5×5 (M4 · Lampiran A)

Skala Risiko Resmi **Lampiran A `Panduan PBL.docx`**:  
**Skor = Kemungkinan (1–5) × Dampak (1–5)**  
*(**1–4 Rendah · 5–9 Sedang · 10–14 Tinggi · 15–25 Kritis**)*

| ID | Elemen DFD Terkait | Kategori STRIDE | Ancaman pada `KatalogPoints` & `KatalogApi` | Aset | L | I | Skor | Tingkat (Lampiran A) |
| :---: | :--- | :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| **T1** | Aliran Data (TB1 ↔ TB2 ↔ TB3) | **Information Disclosure** | Penyadapan lalu lintas HTTP tanpa TLS mencuri `Authorization: Bearer` token admin maupun data pesanan saat transit. | A1, A2 | 4 | 5 | **20** | **Kritis** |
| **T2** | Proses API (`AdminFirebase.php`) | **Spoofing & Elevation of Privilege** | Penyamaran admin dengan token palsu/kedaluwarsa, salah `aud`/`iss`, atau akun email belum terverifikasi/nonaktif untuk mengakses `/api/admin/*`. | A1, A3 | 3 | 5 | **15** | **Kritis** |
| **T3** | Aliran Data & Proses (`GET /pesanan/{kode}`) | **Information Disclosure (BOLA)** | Pihak luar membaca detail pesanan pelanggan lain pada `/pesanan/{kode}` atau `/riwayat-pesanan` karena belum ada verifikasi kepemilikan. | A2 | 4 | 3 | **12** | **Tinggi** |
| **T4** | Data Store & Konfigurasi (`.env` / `APP_DEBUG`) | **Information Disclosure** | Kebocoran `.env`/rahasia di repositori Git atau bocornya detail internal server akibat `APP_DEBUG=true` dan header `X-Powered-By`. | A4 | 3 | 5 | **15** | **Kritis** |
| **T5** | Proses (`POST /api/pesanan` & Admin Katalog) | **Tampering** | Manipulasi harga satuan/total estimasi dari sisi klien atau injeksi input tidak valid ke pesanan/varian. | A2, A3 | 2 | 4 | **8** | **Sedang** |
| **T6** | Proses API Publik (`POST /pesanan`, `GET /riwayat-pesanan`) | **Denial of Service** | Pengiriman request berulang/enumerasi massal kode pesanan (`PI-YYYYMMDD-XXXXXX`) untuk membebani database. | A2, A3 | 3 | 3 | **9** | **Sedang** |
| **T7** | Proses Admin & Log (`laravel.log`) | **Repudiation** | Perubahan status/harga oleh admin atau percobaan akses ilegal (`401`/`403`) tidak memiliki jejak audit memadai untuk investigasi insiden. | A1, A3 | 3 | 2 | **6** | **Sedang** |
| **T8** | Entitas & Penyimpanan Lokal Mobile (`KatalogPoints`) | **Spoofing / Information Disclosure** | Ekstraksi data `SharedPreferences` lewat `allowBackup=true`, lalu lintas HTTP ke host luar (`usesCleartextTraffic=true`), atau dekompilasi APK rilis tanpa minifikasi. | A5 | 3 | 3 | **9** | **Sedang** |

---

## 4. Daftar Persyaratan Keamanan & Cara Verifikasi (M4 · Lampiran E)

| Kode | Persyaratan Keamanan | Target Kontrol | Prioritas | Cara Verifikasi (Lampiran E) |
| :--- | :--- | :--- | :---: | :--- |
| **SEC-01** | Seluruh komunikasi API luar-perangkat wajib menggunakan **HTTPS / TLS**; aplikasi Mobile memblokir *cleartext* secara global. | Apache XAMPP SSL & `network_security_config.xml` | Kritis | **Eksperimen E1** (capture Wireshark HTTP vs TLS) + inspeksi `AndroidManifest.xml` |
| **SEC-02** | Tidak ada file `.env`, kunci privat, atau kredensial rahasia di repositori Git; kunci klien Firebase dibatasi penggunaannya. | `.gitignore` & repositori Git | Kritis | **Eksperimen E3** (audit statis & `gitleaks` pada repositori) |
| **SEC-03** | Mode debug (`APP_DEBUG`) bernilai `false` di luar dev agar detail error internal tidak bocor. | `.env` & `bootstrap/app.php` | Kritis | **Eksperimen E2** (uji respons error JSON tanpa stack trace) & inspeksi `.env` |
| **SEC-04** | Semua endpoint `/api/admin/*` wajib memverifikasi JWT `RS256` Google, `aud`, `iss`, `sub`, `email_verified`, dan status `aktif` admin. | `AdminFirebase.php` | Kritis | **Eksperimen E2** (3× tanpa token & 3× token palsu → `HTTP 401/403`) |
| **SEC-05** | Pelacakan `/api/pesanan/{kode}` dan `/api/riwayat-pesanan` harus dilindungi dari enumerasi cepat dan direncanakan penambahan token kepemilikan pasca-demo. | `PesananController.php` & `routes/api.php` | Tinggi | **Eksperimen E2** (`throttle:15,1` → `HTTP 429`) + uji BOLA & dokumentasi sisa risiko |
| **SEC-06** | Harga satuan & total estimasi pesanan dihitung 100% di server berdasarkan database, mengabaikan input harga klien. | `PesananController.php` (`hitungHarga`) | Tinggi | Inspeksi kode `hitungHarga()` & uji payload manipulasi harga pada `POST /api/pesanan` |
| **SEC-07** | Seluruh input request (pesanan, ubah status, tambah/ubah varian) divalidasi ketat tipe, panjang, dan rentangnya. | `SimpanPesananRequest.php` & Controller | Tinggi | Uji input tidak valid (`422`) & inspeksi aturan validasi |
| **SEC-08** | Endpoint publik dan admin menerapkan *rate limiting* (`throttle`) untuk mencegah *brute-force* dan spam. | `routes/api.php` | Sedang | **Eksperimen E2** (kirim >15 request beruntun dalam 1 menit → `HTTP 429`) |
| **SEC-09** | Sesi admin di mobile tidak menyimpan password/JWT mentah di plain storage, dihapus saat logout, dan terlindungi dari backup cloud/ADB. | `AdminSesi.kt`, `AndroidManifest.xml`, `backup_rules.xml` | Tinggi | Inspeksi `AdminSesi.keluar()`, cek `allowBackup="false"`, & checklist MASVS #2, #4, #11 |
| **SEC-10** | Aktivitas sensitif admin **dan penolakan akses (`401`/`403`)** dicatat dalam log audit beserta email/IP/path dan waktu kejadian. | `AdminPesananController`, `AdminKatalogController`, `AdminFirebase.php` | Sedang | Uji akses `401` & aksi admin lalu periksa entri pada `storage/logs/laravel.log` |
| **SEC-11** | Header keamanan HTTP (`X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy`, `Cache-Control: no-store`) aktif dan `X-Powered-By` dihapus. | `SecurityHeaders.php` & `bootstrap/app.php` | Sedang | **Eksperimen E2** (`curl -i` cek header respons Kondisi A vs Kondisi B) |
| **SEC-12** | Build rilis Android mengaktifkan optimasi/minifikasi kode (`R8`) dan pengujian hanya dijalankan di lab terisolasi sesuai RoE. | `app/build.gradle.kts` & prosedur RoE | Wajib | Inspeksi `build.gradle.kts` (`optimization.enable = true`) & pemeriksaan RoE |

---

## 5. Review Rancangan Silang (M5) & Kerangka Presentasi 5 Menit

### A. Catatan Review Rancangan (M5) & Masuk Backlog
*(Catatan: pada pelaksanaan mata kuliah ini tidak dilakukan tukar-review antar-kelompok mahasiswa lain; penelaahan rancangan dilakukan oleh tim internal Points Indonesia bersama evaluasi dosen pengampu.)*
- **Penelaah / Penguji:** Tim Internal Kelompok 6 (*Points Indonesia*) & Evaluasi 3 Dosen Pengampu (*Prof. Irfan Syamsuddin, M.Com.ISM., Ph.D.*, *Hartinah, S.ST., M.Kom.*, *Iqra' Aswat, M.T.*)
- **Kritik / Masukan Utama terhadap Model Ancaman:** Penegasan batas kepercayaan (`TB1`–`TB4`) antara klien Android `KatalogPoints` dan backend `KatalogApi`, identifikasi risiko BOLA pada `GET /api/pesanan/{kode}` (`T3`), serta penyesuaian skala risiko matriks 5×5 Lampiran A (`T1`, `T2`, `T4` Kritis).
- **Tindak Lanjut Perbaikan & Backlog:** Persyaratan `SEC-01` s.d. `SEC-12` dimasukkan ke backlog produk dan diimplementasikan bertahap pada Siklus 2.

### B. Kerangka Presentasi 5 Menit (Siklus 1 · M5)
1. **Menit 0–1 (Insiden Cermin *Tea* 2025):** Garis waktu paparan Firebase & endpoint tanpa otorisasi serta pelajarannya bagi `KatalogPoints` + `KatalogApi`.
2. **Menit 1–2 (DFD & Aset):** Tampilkan DFD 4 *Trust Boundary* dan 5 aset kritis (A1–A5).
3. **Menit 2–3,5 (STRIDE & Matriks 5×5):** Sorot ancaman **Kritis** (`T1` skor 20, `T2` skor 15, `T4` skor 15) dan **Tinggi** (`T3` BOLA skor 12).
4. **Menit 3,5–5 (Persyaratan & Rencana Siklus 2):** Paparkan `SEC-01` s.d. `SEC-12` lengkap dengan cara verifikasinya.
