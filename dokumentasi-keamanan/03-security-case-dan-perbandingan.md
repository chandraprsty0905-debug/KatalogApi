# Security Case · Produk Akhir (`KatalogApi`)

## 1. Perbandingan Kondisi A vs Kondisi B

| Aspek | Kondisi A (Commit `e3bedf7`) | Kondisi B (Setelah Kontrol Aman) | Dampak ke Demo Mobile |
| :--- | :--- | :--- | :--- |
| **Security HTTP Headers** | Tidak ada; header `X-Powered-By: PHP/8.2.12` terbuka | `SecurityHeaders` aktif (`nosniff`, `DENY`, `no-referrer`, `no-store`) | **Aman (0% gangguan)** |
| **Mode Debug (`APP_DEBUG`)** | `true` (berisiko membocorkan detail internal) | `false` (respons error tetap JSON bersih) | **Aman (0% gangguan)** |
| **Rate Limit Pelacakan Pesanan** | `throttle:60,1` pada `/pesanan/{kode}` & `/riwayat-pesanan` | Diperketat menjadi `throttle:15,1` | **Aman (0% gangguan)** |
| **Transmisi TLS (`E1`)** | HTTP polos (`Bearer` token & JSON terbaca di Wireshark) | Uji melalui HTTPS (`https://localhost/...`) di XAMPP | **Aman** (HTTP demo tetap jalan) |
| **Rahasia di Repo (`E3`)** | `.env` di-ignore; 0 secret hardcoded | Tetap 0 secret hardcoded & `.env` terproteksi | **Aman (0% gangguan)** |

---

## 2. Struktur Security Case (Klaim · Argumen · Bukti · Sisa Risiko)

### 1) Klaim (*Apa yang Dijamin*)
1. Endpoint administratif `/api/admin/*` hanya dapat diakses oleh admin terdaftar yang terautentikasi melalui Firebase ID Token yang sah.
2. Seluruh respons API dilengkapi *security headers* standar dan tidak membocorkan *stack trace* debug maupun versi PHP melalui aplikasi.
3. Repositori Git `KatalogApi` tidak menyimpan kredensial, kunci privat, atau file `.env`.
4. Perhitungan harga pesanan sepenuhnya dikendalikan oleh server (`hitungHarga()`), serta enumerasi cepat kode pesanan dibatasi oleh *rate limiter*.

### 2) Argumen (*Kontrol yang Dipasang*)
- **Autentikasi & Otorisasi Admin:** Middleware [AdminFirebase.php](file:///c:/xampp/htdocs/KatalogApi/app/Http/Middleware/AdminFirebase.php) memverifikasi JWT `RS256` terhadap kunci publik Google x509, `aud`, `iss`, `sub`, `email_verified`, dan status `aktif` pada tabel `admin`.
- **Security Headers:** Middleware [SecurityHeaders.php](file:///c:/xampp/htdocs/KatalogApi/app/Http/Middleware/SecurityHeaders.php) yang didaftarkan di [bootstrap/app.php](file:///c:/xampp/htdocs/KatalogApi/bootstrap/app.php) menambahkan `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, `Cache-Control: no-store` untuk data sensitif, serta menghapus `X-Powered-By`.
- **Hardening & Anti-Enumerasi:** `APP_DEBUG=false` pada `.env` dan pembatasan `throttle:15,1` pada [routes/api.php](file:///c:/xampp/htdocs/KatalogApi/routes/api.php) untuk `GET /api/pesanan/{kode}` dan `GET /api/riwayat-pesanan`.
- **Perlindungan Rahasia:** `.gitignore` mengecualikan `.env`, `/vendor`, dan `/storage/*.key`.

### 3) Bukti (*Hasil Eksperimen Terukur*)
- **E1 (Kondisi A):** Tangkapan Wireshark (`tcp.stream eq 35` pada [bukti-e1-wireshark-kondisi-a.jpg](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e1-wireshark-kondisi-a.jpg)) membuktikan header `Authorization: Bearer token.palsu.123` dan payload JSON terbaca polos di HTTP. *(Lengkapi dengan screenshot Wireshark HTTPS untuk E1 Kondisi B setelah menjalankan `jalankan-uji-kondisi-b.ps1`.)*
- **E2 (Kondisi A — [bukti-e2-kondisi-a.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e2-kondisi-a.txt)):**
  - `/admin/pesanan` tanpa token: `3/3` ditolak `HTTP 401` (`belum_login`).
  - `/admin/pesanan` token palsu: `3/3` ditolak `HTTP 401` (`token_salah`).
  - `GET /pesanan/PI-20261208-WYLZHC` tanpa kepemilikan: `3/3` berhasil `HTTP 200` (temuan BOLA).
- **E2 & Headers (Kondisi B — [bukti-e3-dan-headers-kondisi-b.txt](file:///c:/xampp/htdocs/KatalogApi/dokumentasi-keamanan/bukti-e3-dan-headers-kondisi-b.txt)):**
  - `/admin/pesanan` tanpa token: `3/3` ditolak `HTTP 401` dengan header `X-Content-Type-Options=nosniff`, `X-Frame-Options=DENY`, dan `Cache-Control` `no-store`.
- **E3 (Kondisi A & B):** Pemindaian statis menghasilkan **0** file sensitif (`.pem`, `.key`, `.p12`, `*firebase*.json`) dan **0** secret *hardcoded* pada file PHP.

### 4) Sisa Risiko (*Residual Risk*)
| Risiko Tersisa | Tingkat | Alasan & Mitigasi Lanjutan |
| :--- | :---: | :--- |
| **Akses `GET /pesanan/{kode}` tanpa token pemilik (BOLA)** | **Sedang** | Sengaja dipertahankan agar kompatibel dengan aplikasi Mobile sebelum demo selesai; dimitigasi sementara dengan `random_int()` (`32^6` kombinasi/hari) dan `throttle:15,1`. Rencana jangka panjang: tambahkan token akses pesanan per transaksi / autentikasi pelanggan. |
| **Lalu lintas HTTP jika klien Mobile belum diarahkan ke HTTPS** | **Sedang** | Server XAMPP mendukung port 443 (HTTPS), namun jika URL di aplikasi Mobile masih `http://`, trafik lokal belum terenkripsi sampai base URL klien diubah ke `https://`. |

---

## 3. Kerangka Presentasi 8 Menit + Demo Sebelum/Sesudah

1. **Menit 0–1,5:** Ringkasan produk `KatalogApi`, DFD, dan 3 risiko tertinggi dari Siklus 1.
2. **Menit 1,5–4:** Demo **Kondisi A** (`git log` commit `e3bedf7`, screenshot Wireshark HTTP polos `bukti-e1-wireshark-kondisi-a.jpg`, hasil `bukti-e2-kondisi-a.txt`).
3. **Menit 4–6,5:** Demo **Kondisi B** (tunjukkan `SecurityHeaders.php`, `APP_DEBUG=false`, `throttle:15,1`, hasil uji ulang `bukti-uji-kondisi-b.txt` & Wireshark HTTPS).
4. **Menit 6,5–8:** Paparkan **Security Case** (Klaim, Argumen, Bukti, dan Sisa Risiko BOLA yang terdokumentasi objektif).
