# Siklus 2 & 3 · RoE, Kontrol Wajib, Checklist 15 Butir (Lampiran D), & Audit E3

> Dokumen ini menyatukan **Lembar Kesepakatan Uji (Lampiran B)**, **Kontrol Wajib & Trade-Off Siklus 2 (M6–M10)**, **Checklist Dasar 15 Butir OWASP MASVS v2.1 / Mobile Top 10 2024 (Lampiran D)** untuk Kondisi A vs Kondisi B, serta hasil pemindaian statis **E3**.

---

## 1. Lembar Kesepakatan Uji (*Rules of Engagement* / RoE — Lampiran B `Panduan PBL.docx`)

| Bagian RoE | Ketentuan Pengujian |
| :--- | :--- |
| **Produk & Versi / Commit** | Sistem terintegrasi `KatalogPoints` (Android) + `KatalogApi` (Laravel 12 REST API)<br>• **Kondisi A (Baseline):** commit `e3bedf7`<br>• **Kondisi B (Diperkuat):** commit `e79f209` → `545425c` + penguatan lanjutan (`AdminFirebase.php` & hardening `KatalogPoints`) |
| **Pemilik Produk (Grup)** | **Kelompok 6** (D4 Teknik Komputer dan Jaringan · PNUP): Ray Dwi Putra (`47124058`), Chandra Prasetyo (`47124060`), Raid Zhafwanul Alief (`47124067`), Mozad Jeremy Jordan (`47124072`) |
| **Grup Penguji** | **Tim *Points Indonesia* (Kelompok 6)** & Evaluasi 3 Dosen Pengampu MK Keamanan Informasi (*Prof. Irfan Syamsuddin, M.Com.ISM., Ph.D.*, *Hartinah, S.ST., M.Kom.*, *Iqra' Aswat, M.T.*) *(tidak menguji grup lain)* |
| **Ruang Lingkup** | • **Aplikasi Mobile:** `KatalogPoints` (`com.pointsindonesia.katalog`) pada emulator/perangkat uji via `adb reverse`<br>• **Backend API Milik Grup:** `KatalogApi` pada XAMPP lokal (`http://localhost/KatalogApi/public/api` dan `https://localhost/KatalogApi/public/api`) |
| **Di Luar Lingkup** | Server/API produksi milik pihak ketiga (layanan Firebase/Google secara langsung, WhatsApp/situs eksternal), jaringan kampus, data pelanggan asli, dan perangkat pribadi di luar kesepakatan. |
| **Lokasi & Jaringan** | • **Asesmen / Presentasi Dosen:** Ruang Lab Siber dan Keamanan<br>• **Pengujian Produk Internal:** Kantor Points Indonesia<br>*(Jaringan lokal terisolasi / loopback `127.0.0.1` & `::1`)* |
| **Periode** | Mulai **16 Desember 2026** *(evaluasi & demo final; verifikasi teknis awal tercatat 9–15 Desember 2026)* |
| **Akun & Data Uji** | • **Data Pesanan Dummy:** Kode `PI-20261208-WYLZHC` (pemesan dummy `chandra`) dan data dummy lokal.<br>• **Akun Uji:** Akun admin uji Firebase dan token simulasi invalid (`token.palsu.123`). |
| **Keselamatan & Penanganan Rahasia** | Pengujian non-destruktif; beban hanya sebatas verifikasi *rate limit* (`throttle:15,1`). Kunci/rahasia yang ditemukan disensor (maks. 4 karakter pertama, mis. `AIza************`) dan hanya dibagikan ke pemilik produk dan dosen. |
| **Tanda Tangan** | **Pemilik:** `______________` &nbsp;&nbsp; **Penguji:** `______________` &nbsp;&nbsp; **Dosen:** `______________` |

---

## 2. Rekap Kontrol Wajib Siklus 2 & Kompromi (*Trade-Off* — Bagian 7)

### A. Pemenuhan Kontrol Wajib (Backend `KatalogApi` & Mobile `KatalogPoints`)

| Area | Kewajiban Panduan PBL | Implementasi Aktual di Produk Kami | Bukti / Lokasi Kode |
| :--- | :--- | :--- | :--- |
| **Rahasia** | Tidak ada kunci/kata sandi di kode atau repositori | `.env` di-ignore pada `.gitignore`; 0 password/service-account di PHP & Kotlin; `google-services.json` hanya berisi API key klien Firebase (bukan private key admin). | [`.gitignore`](file:///c:/xampp/htdocs/KatalogApi/.gitignore), [bukti-e3-audit-katalogapi-dan-mobile.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e3-audit-katalogapi-dan-mobile.txt) |
| **Autentikasi** | Otorisasi dicek di server | Middleware `admin.firebase` memverifikasi JWT `RS256`, `aud`, `iss`, `sub`, `email_verified`, dan tabel `admin` (`aktif=true`); harga dihitung server (`hitungHarga`). | [AdminFirebase.php](file:///c:/xampp/htdocs/KatalogApi/app/Http/Middleware/AdminFirebase.php), [PesananController.php](file:///c:/xampp/htdocs/KatalogApi/app/Http/Controllers/Api/PesananController.php) |
| **Komunikasi** | HTTPS saja | Apache XAMPP port 443 (HTTPS) aktif untuk Kondisi B (`https://localhost/...`); di Android `usesCleartextTraffic="false"` dengan pengecualian lokal `127.0.0.1`/`localhost` via `network_security_config.xml`. | [bukti-e1-wireshark-kondisi-b.jpg](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e1-wireshark-kondisi-b.jpg), [network_security_config.xml](file:///c:/xampp/htdocs/KatalogApi/KatalogPoints/KatalogPoints/app/src/main/res/xml/network_security_config.xml) |
| **Penyimpanan** | Token terlindungi & dihapus saat logout; `allowBackup` aman | Firebase SDK mengelola sesi token internal; `AdminSesi.keluar()` memanggil `auth().signOut()` dan menghapus `email_admin`; `android:allowBackup="false"` + aturan pengecualian XML. | [AdminSesi.kt](file:///c:/xampp/htdocs/KatalogApi/KatalogPoints/KatalogPoints/app/src/main/java/com/pointsindonesia/katalog/data/AdminSesi.kt), [AndroidManifest.xml](file:///c:/xampp/htdocs/KatalogApi/KatalogPoints/KatalogPoints/app/src/main/AndroidManifest.xml) |
| **Permukaan Serangan** | Izin minimal; komponen aman; build rilis tidak debuggable/teroptimasi; security headers | Android hanya memakai izin `INTERNET`; seluruh activity selain `SplashActivity` dan `FileProvider` `exported="false"`; release `optimization.enable=true`; API memakai `SecurityHeaders` & `APP_DEBUG=false`. | [AndroidManifest.xml](file:///c:/xampp/htdocs/KatalogApi/KatalogPoints/KatalogPoints/app/src/main/AndroidManifest.xml), [build.gradle.kts](file:///c:/xampp/htdocs/KatalogApi/KatalogPoints/KatalogPoints/app/build.gradle.kts), [SecurityHeaders.php](file:///c:/xampp/htdocs/KatalogApi/app/Http/Middleware/SecurityHeaders.php) |
| **Pembaruan** | Dependensi terbaru & terjaga | Laravel 12 (`firebase/php-jwt: ^7.2`) dan Android Gradle `agp = 9.3.3`, `firebase-bom:34.17.0`, `retrofit:2.11.0`. | [composer.json](file:///c:/xampp/htdocs/KatalogApi/composer.json), [libs.versions.toml](file:///c:/xampp/htdocs/KatalogApi/KatalogPoints/KatalogPoints/gradle/libs.versions.toml) |
| **Deteksi** | Log login gagal dan akses ditolak | Aksi admin (ubah status/varian) dicatat dengan `Log::info`; penolakan akses `401`/`403` pada `AdminFirebase::tolak()` dicatat dengan `Log::warning` (status, kode, method, path, IP — tanpa mencetak token). | [AdminFirebase.php](file:///c:/xampp/htdocs/KatalogApi/app/Http/Middleware/AdminFirebase.php#L126-L145), [AdminPesananController.php](file:///c:/xampp/htdocs/KatalogApi/app/Http/Controllers/Api/AdminPesananController.php#L47-L52) |

### B. Catatan Review Kode Silang & Kompromi (*Trade-Off* — M7)
1. **Trade-Off #1 — Pengecualian Cleartext `127.0.0.1`/`localhost` di Mobile:**  
   - *Kompromi:* `ApiClient.BASE_URL` di aplikasi Android memakai `http://127.0.0.1:8000/api/` agar demo perangkat melalui kabel USB (`adb reverse tcp:8000 tcp:8000`) berjalan mulus tanpa kendala sertifikat *self-signed*.  
   - *Pengamanan:* `usesCleartextTraffic="false"` tetap dipasang sebagai bawaan global di `network_security_config.xml` sehingga koneksi HTTP polos ke host eksternal/jaringan publik tetap diblokir Android.
2. **Trade-Off #2 — Pelacakan Pesanan Publik (`GET /api/pesanan/{kode}`) vs Kompatibilitas Demo:**  
   - *Kompromi:* Endpoint tidak mewajibkan login pelanggan agar pelanggan di demo Mobile bisa langsung melacak pesanan menggunakan kode transaksi.  
   - *Pengamanan sementara:* Kode digenerasi acak kriptografis (`random_int()`, `32^6` kombinasi/hari) dan diperketat dengan `throttle:15,1`.
3. **Catatan Review Kode Internal & Evaluasi (M7):**  
   - **Penelaah Kode:** Tim Internal *Points Indonesia* (Kelompok 6 — tanpa tukar review grup lain)  
   - **Temuan Review Kode & Tindak Lanjut:** Penambahan `Log::warning` pada penolakan `401`/`403` di `AdminFirebase.php`, pemasangan `SecurityHeaders.php`, `APP_DEBUG=false`, `throttle:15,1`, pengubahan `allowBackup="false"` & `usesCleartextTraffic="false"` (`network_security_config.xml`), serta pengaktifan R8 release optimization di `build.gradle.kts`.

---

## 3. Checklist Dasar 15 Butir Resmi (Lampiran D `Panduan PBL.docx`) — Kondisi A vs Kondisi B

Tabel berikut mengikuti **15 butir standar Aplikasi Mobile (OWASP MASVS v2.1 / Mobile Top 10 2024)** dari Lampiran D `Panduan PBL.docx`, mencakup pemeriksaan pada klien `KatalogPoints` sekaligus sisi server `KatalogApi`:

| # | Pemeriksaan (Lampiran D) | MASVS | Top 10 | Kondisi A (Baseline) | Kondisi B (Setelah Kontrol) | Bukti & Keterangan Objektif |
| :---: | :--- | :--- | :---: | :---: | :---: | :--- |
| **1** | Kunci/kata sandi tertanam di kode atau riwayat Git | `CRYPTO/STORAGE` | **M1** | **Sebagian** | **Memenuhi (dengan catatan)** | 0 *hardcoded* password/private key di PHP & Kotlin; `.env` di-ignore. Terdeteksi `google-services.json` (`AIza************`) yang merupakan *client API key* Firebase (wajib dibatasi *package + SHA-1* di Google Cloud Console; riwayat Git perlu diverifikasi `gitleaks` pada repo lengkap). |
| **2** | Data sensitif tersimpan tanpa perlindungan | `STORAGE` | **M9** | **Sebagian** | **Memenuhi (untuk aset admin)** | Tidak ada password atau raw JWT disimpan di `SharedPreferences`; `admin_sesi` hanya menyimpan `email_admin` dan `riwayat_pesanan` hanya menyimpan daftar kode pesanan (`PI-...`). |
| **3** | Data sensitif di Logcat | `STORAGE` | **M9** | **Memenuhi** | **Memenuhi** | Audit `Log.d` di seluruh `.kt` hanya mencatat tag `"KatalogAPI"` / `"AdminVarianAPI"` berisi status ringkas (`kode`, `e.message`), tidak mencetak password atau Bearer token. |
| **4** | `allowBackup` | `STORAGE` | **M9** | **Belum** | **Memenuhi** | Pada Kondisi A `android:allowBackup="true"`. Pada Kondisi B diubah menjadi `android:allowBackup="false"` dan ditambah `<exclude>` pada `backup_rules.xml` & `data_extraction_rules.xml`. |
| **5** | Lalu lintas cleartext | `NETWORK` | **M5** | **Belum** | **Memenuhi (dengan pengecualian lokal)** | Kondisi A memakai HTTP polos di XAMPP dan `usesCleartextTraffic="true"` di Android. Kondisi B mengaktifkan HTTPS di XAMPP (`bukti-e1-wireshark-kondisi-b.jpg`) dan `usesCleartextTraffic="false"` + `network_security_config.xml` (hanya mengizinkan `127.0.0.1`/`localhost` untuk `adb reverse`). |
| **6** | Validasi sertifikat TLS | `NETWORK` | **M5** | **Memenuhi (Default OS)** | **Memenuhi (Default OS)** | OkHttp & Android menggunakan TrustManager standar sistem (tidak ada `TrustAllCerts` atau `HostnameVerifier` yang di-bypass pada kode `Api.kt`). |
| **7** | Komponen `exported` tanpa perlindungan | `PLATFORM` | **M8** | **Memenuhi** | **Memenuhi** | Audit `AndroidManifest.xml`: hanya `SplashActivity` (launcher) yang `exported="true"`; 10 activity lain dan `FileProvider` seluruhnya `exported="false"`. |
| **8** | Konfigurasi WebView | `PLATFORM` | **M4** | **N/A (Aman)** | **N/A (Aman)** | Hasil pemindaian statis menunjukkan **0** penggunaan komponen `WebView` / `addJavascriptInterface` di `KatalogPoints`. |
| **9** | Izin berlebihan | `PRIVACY` | **M6** | **Memenuhi** | **Memenuhi** | `AndroidManifest.xml` hanya meminta 1 izin: `android.permission.INTERNET` (prinsip *least privilege*). |
| **10** | Otorisasi di server; aturan database tertutup | `AUTH` | **M3** | **Sebagian** | **Sebagian (Sisa Risiko Terdokumentasi)** | `/api/admin/*` dilindungi JWT RS256 + tabel `admin` di server, dan harga dihitung server (`hitungHarga()`). Namun `GET /api/pesanan/{kode}` & `/riwayat-pesanan` belum mengecek kepemilikan (BOLA — dimitigasi sementara dengan `random_int()` + `throttle:15,1`). |
| **11** | Token disimpan aman; dihapus saat logout | `AUTH/STORAGE` | **M3** | **Memenuhi** | **Memenuhi** | Token Firebase dikelola SDK Firebase; `AdminSesi.keluar()` memanggil `FirebaseAuth.signOut()` serta menghapus `email_admin` dari `SharedPreferences`. |
| **12** | Validasi input | `CODE` | **M4** | **Memenuhi** | **Memenuhi** | Server memakai `SimpanPesananRequest` & `$request->validate()` (regex warna hex, enum status, rentang harga bertingkat `validasiTingkat`); klien memvalidasi format email/password dan input form. |
| **13** | Dependensi usang | `CODE` | **M2** | **Memenuhi** | **Memenuhi** | Menggunakan Laravel 12, `firebase/php-jwt ^7.2`, `agp 9.3.3`, `firebase-bom 34.17.0`, `retrofit 2.11.0` (perlu pembaruan berkala). |
| **14** | Kriptografi lemah | `CRYPTO` | **M10** | **Memenuhi** | **Memenuhi** | Pemindaian statis menghasilkan **0** pemakaian `MD5`, `SHA-1`, atau `AES/ECB`. Verifikasi JWT server memakai `RS256` dan kode pesanan memakai `random_int()`. |
| **15** | Build rilis: `debuggable=false`, `minify` | `RESILIENCE` | **M7** | **Belum** | **Memenuhi** | Kondisi A memiliki `optimization { enable = false }` pada `buildTypes.release`. Kondisi B mengaktifkan `optimization { enable = true }` + keep rules Gson di [rules.keep](file:///c:/xampp/htdocs/KatalogApi/KatalogPoints/KatalogPoints/app/src/main/keepRules/rules.keep) (dan `APP_DEBUG=false` di `.env` server). |

### Pelengkap Pemeriksaan Khusus Backend REST API (`KatalogApi`)
| Pemeriksaan Tambahan Backend | Kondisi A (`e3bedf7`) | Kondisi B (Terkini) | Bukti |
| :--- | :---: | :---: | :--- |
| Security HTTP Headers (`nosniff`, `DENY`, `no-referrer`, `no-store`) & hapus `X-Powered-By` | **Belum** | **Memenuhi** | [SecurityHeaders.php](file:///c:/xampp/htdocs/KatalogApi/app/Http/Middleware/SecurityHeaders.php), [bukti-uji-kondisi-b.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-uji-kondisi-b.txt) |
| Rate Limiting enumerasi kode pesanan (`GET /pesanan/{kode}`) | `throttle:60,1` | `throttle:15,1` (**Memenuhi**) | [routes/api.php](file:///c:/xampp/htdocs/KatalogApi/routes/api.php#L31-L36), `HTTP 429` pada `bukti-uji-kondisi-b.txt` |
| Log deteksi penolakan akses (`401`/`403`) & audit log admin | Sebagian (aksi sukses saja) | **Memenuhi** | `Log::warning` di [AdminFirebase.php](file:///c:/xampp/htdocs/KatalogApi/app/Http/Middleware/AdminFirebase.php#L126-L145) |

---

## 4. Ringkasan Hasil E3 Terbaru (Backend + Mobile)

Pemindaian statis terbaru pada [bukti-e3-audit-katalogapi-dan-mobile.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e3-audit-katalogapi-dan-mobile.txt) terhadap seluruh kode PHP, Kotlin, XML, dan JSON menghasilkan:
- **File sensitif backend (`.env`, `.pem`, `.key`, `.p12`, `*firebase*.json`):** `0` ditemukan di direktori kode `KatalogApi`.
- **Konfigurasi klien Firebase Mobile:** Ditemukan 1 file [google-services.json](file:///c:/xampp/htdocs/KatalogApi/KatalogPoints/KatalogPoints/app/google-services.json) berisi *client API key* `AIza************` (disensor 4 karakter pertama). Secara arsitektur Firebase Android, kunci ini bukan kredensial admin/service account, namun disarankan pembatasan aplikasi (*Android package name + SHA-1 certificate restriction*) di Google Cloud Console.
- **Hardcoded password / private key, kriptografi lemah (`MD5`/`SHA-1`/`ECB`), & WebView:** `0` ditemukan pada seluruh proyek.
