# Paket Lengkap Lampiran PBL Keamanan Informasi — `KatalogPoints` & `KatalogApi`

> Dokumen ini memuat **Lembar Eksperimen Resmi (Lampiran C)**, **Simulasi Respons Insiden (Bagian 8.3)**, **Catatan Penggunaan AI per Siklus (Bagian 11)**, dan **Refleksi Kelompok per Siklus (Lampiran F)**.

---

## 1. Lembar Eksperimen Resmi (Template Lampiran C `Panduan PBL.docx`)

### Eksperimen E1 — Data dalam Perjalanan (HTTP vs HTTPS/TLS)
| Bagian | Isi |
| :--- | :--- |
| **ID & Judul** | **E1 — Penyadapan Lalu Lintas API (HTTP vs HTTPS/TLS)** |
| **Hipotesis** | Tanpa TLS (HTTP), header `Authorization: Bearer` dan payload JSON pesanan dapat dibaca di jaringan lokal; dengan TLS (HTTPS), lalu lintas terenkripsi dan tidak dapat dibaca. |
| **Kontrol yang Diuji** | Pengaktifan HTTPS/TLS pada Apache XAMPP + `usesCleartextTraffic="false"` & `network_security_config.xml` di Android (`SEC-01`) |
| **Kondisi A** | Commit `e3bedf7` (HTTP `http://localhost/KatalogApi/public/api` & Android `usesCleartextTraffic="true"`) |
| **Kondisi B** | Commit `e79f209` / `545425c` + hardening Mobile (HTTPS `https://localhost/KatalogApi/public/api` & `usesCleartextTraffic="false"`) |
| **Prosedur** | 1. Buka Wireshark pada *Adapter for loopback traffic capture*.<br>2. Pada Kondisi A, filter `http` dan jalankan [jalankan-uji-e2-kondisi-a.ps1](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/jalankan-uji-e2-kondisi-a.ps1) (3× request admin + 3× BOLA), lalu buka *Follow → HTTP Stream*.<br>3. Pada Kondisi B, filter `tls` dan jalankan [jalankan-uji-kondisi-b.ps1](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/jalankan-uji-kondisi-b.ps1) melalui HTTPS.<br>4. Amati keterbacaan header `Authorization` dan payload JSON respons. |
| **Ukuran** | Kredensial/payload terbaca polos (Ya/Tidak); protokol yang tertangkap pada Wireshark (`HTTP` vs `TLSv1.2`/`TLSv1.3`). |
| **Pengulangan** | 3 kali per kondisi |
| **Hasil** | **Kondisi A:** `3/3` terbaca polos (`Authorization: Bearer token.palsu.123` & JSON pesanan terlihat di `tcp.stream eq 35` pada [bukti-e1-wireshark-kondisi-a.jpg](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e1-wireshark-kondisi-a.jpg) serta [Screenshot 2026-12-09 123035.png](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/Screenshot%202026-12-09%20123035.png)).<br>**Kondisi B:** `0/3` terbaca polos (seluruh lalu lintas terenkripsi sebagai `TLSv1.2`/`TLSv1.3 Application Data` pada [bukti-e1-wireshark-kondisi-b.jpg](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e1-wireshark-kondisi-b.jpg) dan log [bukti-uji-kondisi-b.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-uji-kondisi-b.txt)). |
| **Kesimpulan** | **Hipotesis diterima.** HTTPS/TLS berhasil mencegah penyadapan kredensial dan data saat transit. *Keterbatasan:* Pada `KatalogPoints`, pengecualian `127.0.0.1`/`localhost` masih diizinkan untuk `adb reverse` USB dan wajib diarahkan ke `https://` sebelum rilis publik. |

### Eksperimen E2 — Autentikasi, Otorisasi, Security Headers, & Anti-Enumerasi
| Bagian | Isi |
| :--- | :--- |
| **ID & Judul** | **E2 — Uji Akses Admin, BOLA Pesanan, Security Headers, & Rate Limit** |
| **Hipotesis** | Endpoint admin menolak token tidak sah (`401`), sedangkan pada Kondisi B `SecurityHeaders`, `APP_DEBUG=false`, dan `throttle:15,1` memblokir enumerasi cepat (`/pesanan/{kode}`) dengan `HTTP 429`. |
| **Kontrol yang Diuji** | `AdminFirebase.php` (termasuk `Log::warning`), `SecurityHeaders.php`, `APP_DEBUG=false`, `throttle:15,1` (`SEC-03`, `SEC-04`, `SEC-08`, `SEC-10`, `SEC-11`) |
| **Kondisi A** | Commit `e3bedf7` (`throttle:60,1`, `APP_DEBUG=true`, tanpa `SecurityHeaders`, tanpa log `401`/`403`) |
| **Kondisi B** | Commit `e79f209` / `545425c` + penguatan (`throttle:15,1`, `APP_DEBUG=false`, `SecurityHeaders` aktif, `Log::warning` pada penolakan) |
| **Prosedur** | 1. Kirim 3× `GET /api/admin/pesanan` tanpa header `Authorization`.<br>2. Kirim 3× `GET /api/admin/pesanan` dengan token palsu (`Bearer token.palsu.123`).<br>3. Kirim 3× (Kondisi A) lalu 18× beruntun (Kondisi B) `GET /api/pesanan/PI-20261208-WYLZHC` tanpa token kepemilikan dan catat status HTTP serta header respons. |
| **Ukuran** | Status HTTP (`401`, `200`, `429`), keberadaan `X-Content-Type-Options`, `X-Frame-Options`, dan hilangnya `X-Powered-By`. |
| **Pengulangan** | 3 kali (skenario admin) & 18 request beruntun (uji batas laju) |
| **Hasil** | **Kondisi A ([bukti-e2-kondisi-a.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e2-kondisi-a.txt)):** Admin tanpa token `3/3` (`401`), token palsu `3/3` (`401`), BOLA `/pesanan/{kode}` `3/3` (`200`), header `X-Powered-By: PHP/8.2.12` terbuka.<br>**Kondisi B ([bukti-uji-kondisi-b.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-uji-kondisi-b.txt) & [bukti-e2-dan-log-warning-kondisi-b.png](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e2-dan-log-warning-kondisi-b.png)):** Admin tanpa token & token palsu `3/3` (`401`) tercatat `local.WARNING` di `laravel.log`, disertai `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `X-Powered-By=''`; pada `/pesanan/{kode}`, request 1–14 (`200`) lalu request 15–18 diblokir **`HTTP 429`**. |
| **Kesimpulan** | **Hipotesis diterima sebagian.** Autentikasi admin, *security headers*, penghapusan `X-Powered-By`, dan *rate limit* (`429`) terbukti bekerja. *Sisa risiko:* akses tunggal `/pesanan/{kode}` tanpa token pemilik tetap mengembalikan `200` demi kompatibilitas demo Mobile dan telah diterima sementara secara tertulis. |

### Eksperimen E3 — Rahasia Tersimpan di Repositori & Aplikasi Mobile
| Bagian | Isi |
| :--- | :--- |
| **ID & Judul** | **E3 — Pemindaian Kredensial, Konfigurasi Sensitif, & Kriptografi** |
| **Hipotesis** | Dengan `.gitignore` yang tepat dan pemisahan konfigurasi ke `.env`, tidak ada kredensial rahasia server/private key yang tersimpan di kode `KatalogApi` maupun `KatalogPoints`. |
| **Kontrol yang Diuji** | `.gitignore`, pemisahan `.env`, bebas kriptografi lemah (`SEC-02`) |
| **Kondisi A & B** | Baseline `e3bedf7` vs Kondisi B + audit penuh kode `KatalogApi` & `KatalogPoints` |
| **Prosedur** | 1. Pindai direktori kerja `KatalogApi` dan `KatalogPoints` terhadap ekstensi `.env`, `.pem`, `.key`, `.p12`, `.jks`, `.keystore`, `*firebase*.json`, `google-services.json`.<br>2. Pindai pola regex private key, API key, hardcoded password, `MD5`/`SHA-1`/`AES-ECB`, dan `WebView` pada seluruh file `.php`, `.kt`, `.java`, `.xml`, `.json`, `.kts`. |
| **Ukuran** | Jumlah file sensitif, jumlah *hardcoded secret* (disensor 4 karakter pertama bila ditemukan), dan jumlah temuan kriptografi lemah. |
| **Pengulangan** | Kondisi A ([bukti-e3-dan-e2-admin-tanpa-token.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e3-dan-e2-admin-tanpa-token.txt)), Kondisi B backend ([bukti-e3-dan-headers-kondisi-b.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e3-dan-headers-kondisi-b.txt)), dan audit gabungan terbaru ([bukti-e3-audit-katalogapi-dan-mobile.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e3-audit-katalogapi-dan-mobile.txt)). |
| **Hasil** | **Backend `KatalogApi`:** `0` file sensitif, `0` *hardcoded secret*, `0` kriptografi lemah.<br>**Mobile `KatalogPoints`:** `0` *hardcoded password/private key*, `0` kriptografi lemah, `0` `WebView`; ditemukan 1 file `google-services.json` berisi *client API key* `AIza************` (bukan rahasia admin server). |
| **Kesimpulan** | **Hipotesis diterima.** Tidak ada kebocoran rahasia server pada kode. *Tindak lanjut wajib sebelum pengumpulan repo akhir:* jalankan `gitleaks detect` pada direktori `.git` penuh serta batasi API key Firebase Android di Google Cloud Console. |

---

## 2. Simulasi & Rencana Respons Insiden (Bagian 8.3 · M14)

**Skenario Simulasi:** *"Terdeteksi kebocoran kode pesanan atau penyalahgunaan Bearer Token admin pada `KatalogApi`."*

| Tahap | Tindakan Operasional Tim |
| :--- | :--- |
| **1. Deteksi** | Periksa `storage/logs/laravel.log` untuk lonjakan entri `Akses admin ditolak` (`status: 401/403`, IP, path) serta aktivitas perubahan data (`Status pesanan diubah`, `Status jenis bahan diubah`) yang tidak sesuai jam operasional admin. |
| **2. Penahanan (*Containment*)** | Nonaktifkan akun admin terdampak pada tabel `admin` (`aktif = false`), cabut/rotasi sesi atau kredensial di Firebase Console, perketat sementara *rate limiter* API, dan pastikan seluruh lalu lintas hanya dilayani melalui HTTPS. |
| **3. Pemulihan (*Recovery*)** | Audit dan pulihkan status pesanan atau tingkat harga varian yang sempat diubah tidak sah; aktifkan otorisasi kepemilikan per transaksi untuk menutup celah BOLA `/pesanan/{kode}`. |
| **4. Komunikasi & UU PDP** | Laporkan insiden ke pemilik sistem dan dosen pengampu. Jika kebocoran menyangkut data pribadi pelanggan (`namaPemesan`, catatan pesanan), sampaikan pemberitahuan tertulis paling lambat **3×24 jam** kepada subjek data pribadi yang terdampak sesuai **Pasal 46 UU No. 27 Tahun 2022 (UU PDP)**. |

---

## 3. Catatan Penggunaan AI per Siklus (Maks. 1 Halaman/Siklus — Bagian 11)

> *Sesuai Bagian 11 Panduan PBL: AI dipakai sebagai alat bantu kerja, bukan sumber bukti. Tidak ada rahasia produksi (`.env` asli atau service account) yang dikirim ke layanan AI publik.*

| Siklus | Alat AI | Tujuan Penggunaan | Verifikasi Manual oleh Tim |
| :--- | :--- | :--- | :--- |
| **Siklus 1 (M2–M5)** | Antigravity AI Assistant | Membantu memetakan DFD Level 1 dari arsitektur aktual `KatalogApi` + `KatalogPoints`, menyusun tabel STRIDE, dan memeriksa kesesuaian daftar persyaratan dengan standar OWASP. | Tim memverifikasi langsung ke `routes/api.php`, `PesananController.php`, `AdminFirebase.php`, dan sumber insiden nyata *Tea* (2025). |
| **Siklus 2 (M6–M10)** | Antigravity AI Assistant | Membantu penyusunan middleware `SecurityHeaders.php`, penambahan `Log::warning` pada `AdminFirebase.php`, hardening `AndroidManifest.xml`/`network_security_config.xml`/`build.gradle.kts`, serta skrip uji PowerShell. | Tim menjalankan `php -l`, validasi XML, dan menguji langsung respons API di XAMPP lokal agar tidak mengganggu demo Mobile. |
| **Siklus 3 (M11–M15)** | Antigravity AI Assistant | Membantu merapikan struktur Security Case, pemetaan checklist 15 butir Lampiran D, skrip audit statis E3, dan pembaruan slide presentasi akhir. | Seluruh klaim diverifikasi langsung dari hasil tangkapan Wireshark, log `bukti-e2-kondisi-a.txt`, `bukti-uji-kondisi-b.txt`, dan `bukti-e3-audit-katalogapi-dan-mobile.txt`. |

---

## 4. Refleksi Kelompok per Siklus (Lampiran F — `Kelompok 6`)

> *Mengikuti alur **Apa? → Lalu apa? → Sekarang apa?** (Lampiran F) yang memotret dua sisi pengalaman tim: sebagai **pembuat aplikasi** yang kodenya memiliki celah dan sebagai **penguji** yang menemukan serta memverifikasi perbaikan celah tersebut.*

### Refleksi Siklus 1 (Merancang Aman) — Kelompok 6
- **Apa?** Tim mempelajari insiden nyata kebocoran data aplikasi mobile *Tea* (2025), memetakan arsitektur `KatalogPoints`–`KatalogApi` ke dalam DFD 4 *Trust Boundary*, serta melakukan pemetaan STRIDE 5×5. Dari sisi pengembang, kami menyadari bahwa saat fokus mengejar fungsionalitas antarmuka di MK Pemrograman Mobile, kontrol otorisasi pada endpoint pelanggan (`/pesanan/{kode}`) serta pengamanan lalu lintas HTTP lokal mudah terlewat.
- **Lalu apa?** Ancaman `Information Disclosure` (HTTP polos dan BOLA berdasarkan OWASP `API1:2023` & `MASVS-NETWORK`) memiliki skor risiko tertinggi (Kritis `20` dan Tinggi `12`). Tanpa memetakan batas kepercayaan sejak tahap desain, pengamanan hanya menumpuk di sisi admin dan meninggalkan celah di jalur pelanggan.
- **Sekarang apa?** Pada siklus perancangan berikutnya maupun proyek baru, tim membiasakan pemetaan DFD *Trust Boundary* dan daftar persyaratan keamanan yang dapat diuji (`SEC-01` s.d. `SEC-12`) sebelum mulai menulis kode fitur.

### Refleksi Siklus 2 (Membangun Aman) — Kelompok 6
- **Apa?** Tim memasang kontrol keamanan secara bertahap tanpa mengganggu alur demo Mobile: `SecurityHeaders.php`, `APP_DEBUG=false`, `throttle:15,1`, `Log::warning` pada penolakan `401`/`403` di `AdminFirebase.php`, serta hardening `KatalogPoints` (`allowBackup="false"`, `usesCleartextTraffic="false"`, `network_security_config.xml`, dan R8 release optimization). Di luar dugaan, templat bawaan proyek Android Studio ternyata masih mengaktifkan `allowBackup="true"` dan menonaktifkan optimasi R8 secara default.
- **Lalu apa?** Pertahanan berlapis (*defense-in-depth*) dan pencatatan *trade-off* yang jujur sangat penting: pengecualian cleartext khusus `127.0.0.1` tetap memungkinkan demo USB `adb reverse`, sementara koneksi ke host eksternal tetap diblokir.
- **Sekarang apa?** Sejak inisiasi repositori proyek mendatang, tim akan langsung mengonfigurasi `.gitignore`, *security headers*, logging penolakan akses, `allowBackup="false"`, serta R8 release build sejak commit awal.

### Refleksi Siklus 3 (Menguji & Membuktikan) — Kelompok 6
- **Apa?** Saat berperan sebagai penguji, tim membuktikan langsung lewat Wireshark bagaimana header `Authorization: Bearer token.palsu.123` dan payload JSON terbaca polos pada Kondisi A lalu terenkripsi TLS pada Kondisi B (`0/3` terbaca), melihat skrip PowerShell memblokir enumerasi dengan `HTTP 429` mulai request ke-15 serta mencatat 6 `local.WARNING` di `laravel.log`, dan melihat ukuran APK menyusut dari `10.22 MB` menjadi `2.92 MB` dengan R8.
- **Lalu apa?** Pengisian *checklist* di atas kertas saja tidak cukup; bukti eksperimen berulang sebelum/sesudah (Kondisi A vs B) memberikan argumen yang terukur untuk Security Case, sekaligus menegaskan pentingnya mengakui sisa risiko (`F2` BOLA) secara jujur dan menyiapkan prosedur notifikasi **3×24 jam UU PDP**.
- **Sekarang apa?** Pasca-evaluasi demo lokal, tim berkomitmen menutup celah BOLA `/pesanan/{kode}` dengan token kepemilikan per transaksi, mengarahkan seluruh klien ke `https://` penuh, serta membiasakan pemindaian statis (`gitleaks`/`MobSF`) sebelum rilis publik.
