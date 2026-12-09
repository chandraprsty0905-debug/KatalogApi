# Paket Final Kelengkapan `Panduan PBL.docx` — `KatalogApi`

Dokumen ini melengkapi seluruh butir yang diminta pada `Panduan PBL.docx` (Bagian 6, 8.3, 9, 10, 11, dan Lampiran C & F) agar siap dikumpulkan sebagai paket akhir bersama dokumen lainnya di folder `dokumentasi-keamanan\`.

---

## 1. Insiden Cermin Lengkap (Siklus 1 · Bagian 6)

### Konteks Insiden Rujukan
Banyak aplikasi mobile dan REST API mengalami kebocoran data pengguna akibat dua kesalahan klasik yang juga relevan dengan arsitektur `KatalogApi`:
1. **Broken Object Level Authorization (BOLA / OWASP API1:2023):** endpoint pengambilan detail transaksi/pesanan hanya memeriksa ID atau kode tanpa memverifikasi apakah peminta benar-benar pemilik data tersebut.
2. **Transmisi Tanpa Enkripsi (HTTP Cleartext) & Kurangnya Security Headers:** token autentikasi (`Bearer JWT`) dan data pelanggan dikirim tanpa TLS di jaringan lokal/terbuka.

### Kronologi Singkat & Jalur Serangan
1. **Pengintaian (Reconnaissance):** Penyerang mengamati pola endpoint API dari aplikasi mobile atau lalu lintas HTTP lokal (`GET /api/pesanan/{kode}`).
2. **Penyadapan / Pengumpulan Kode:** Pada jaringan tanpa TLS (HTTP), penyerang menyadap header `Authorization: Bearer ...` atau kode pesanan yang lewat.
3. **Eksploitasi BOLA / Akses Tanpa Otorisasi:** Penyerang memanggil endpoint detail data menggunakan kode yang diperoleh tanpa login pemilik.
4. **Dampak:** Data pemesan (`namaPemesan`, `catatan`, `totalEstimasi`, rincian ukuran) terekspos ke pihak tidak berwenang.

### Akar Masalah
1. Tidak adanya verifikasi kepemilikan objek pada endpoint pelacakan pesanan publik.
2. Lalu lintas API di lingkungan pengembangan/lokal masih menggunakan HTTP polos tanpa TLS.
3. Belum adanya *security headers* dan pembatasan laju (*rate limit*) yang cukup ketat pada endpoint pelacakan.

### Tiga Pelajaran untuk `KatalogApi`
1. **Autentikasi kuat saja tidak cukup:** Meskipun `/api/admin/*` sudah dilindungi JWT RS256 Firebase (`AdminFirebase.php`), endpoint publik `/api/pesanan/{kode}` tetap dapat membocorkan data jika tidak dibatasi.
2. **Enkripsi transit (HTTPS/TLS) wajib:** Tanpa TLS, token sekuat apa pun tetap bisa disadap di jaringan.
3. **Pertahanan berlapis (*Defense in Depth*):** Pengacakan kode (`random_int`), *rate limiting* (`throttle:15,1`), `APP_DEBUG=false`, dan *security headers* saling melengkapi untuk menekan risiko.

### Lima Pertanyaan Diskusi
1. Mengapa kode pesanan acak (`PI-YYYYMMDD-XXXXXX`) belum cukup menggantikan otorisasi kepemilikan (*BOLA*)?
2. Apa perbedaan dampak jika `Bearer Token` admin bocor dibanding bocornya satu kode pesanan pelanggan?
3. Bagaimana cara menyeimbangkan keamanan (wajib login/token) dengan kemudahan pengguna saat melacak pesanan pada demo aplikasi Mobile?
4. Mengapa `APP_DEBUG=true` berbahaya meskipun API sudah mengembalikan format error JSON?
5. Langkah apa yang harus dilakukan dalam 1×24 jam jika terjadi kebocoran data pemesan menurut prinsip UU PDP?

### Sumber Rujukan Kredibel (≥ 4 Sumber)
1. **OWASP API Security Top 10 (2023) — API1:2023 Broken Object Level Authorization** (https://owasp.org/API-Security/editions/2023/en/0xa1-broken-object-level-authorization/)
2. **OWASP Mobile Application Security Verification Standard (MASVS v2.1)** (https://mas.owasp.org/MASVS/)
3. **OWASP Mobile Top 10 (2024) — M3 Insecure Authentication/Authorization & M5 Insecure Communication** (https://owasp.org/www-project-mobile-top-10/)
4. **Undang-Undang Republik Indonesia Nomor 27 Tahun 2022 tentang Pelindungan Data Pribadi (UU PDP)**

---

## 2. Lembar Eksperimen Resmi (Template Lampiran C `Panduan PBL.docx`)

### Eksperimen E1 — Data dalam Perjalanan (HTTP vs HTTPS/TLS)
| Bagian | Isi |
| :--- | :--- |
| **ID & Judul** | **E1 — Penyadapan Lalu Lintas API (HTTP vs HTTPS/TLS)** |
| **Hipotesis** | Tanpa TLS (HTTP), header `Authorization: Bearer` dan payload JSON pesanan dapat dibaca di jaringan lokal; dengan TLS (HTTPS), lalu lintas terenkripsi dan tidak dapat dibaca. |
| **Kontrol yang Diuji** | Pengaktifan HTTPS/TLS pada Apache XAMPP (persyaratan `SEC-01`) |
| **Kondisi A** | Commit `e3bedf7` (akses via `http://localhost/KatalogApi/public/api`) |
| **Kondisi B** | Commit `e79f209` / `545425c` (akses via `https://localhost/KatalogApi/public/api`) |
| **Prosedur** | 1. Buka Wireshark pada *Adapter for loopback traffic capture*.<br>2. Pada Kondisi A, filter `http` dan jalankan skrip uji E2 (3× request). Buka *Follow → HTTP Stream*.<br>3. Pada Kondisi B, filter `tls` dan jalankan `.\jalankan-uji-kondisi-b.ps1 -KodeDummy "PI-20261208-WYLZHC"` lewat HTTPS.<br>4. Amati keterbacaan header `Authorization` dan payload JSON. |
| **Ukuran** | Kredensial/data terbaca polos (Ya/Tidak); protokol pada Wireshark (`HTTP` vs `TLSv1.2/TLSv1.3`). |
| **Pengulangan** | 3 kali per kondisi |
| **Hasil** | **Kondisi A:** `3/3` terbaca polos (`Authorization: Bearer token.palsu.123` & JSON terlihat di `tcp.stream eq 35`, lihat `bukti-e1-wireshark-kondisi-a.jpg`).<br>**Kondisi B:** `0/3` terbaca polos (seluruh paket terenkripsi sebagai `TLSv1.2`/`TLSv1.3 Application Data`, lihat `bukti-e1-wireshark-kondisi-b.jpg` dan `bukti-uji-kondisi-b.txt`). |
| **Kesimpulan** | **Hipotesis diterima.** TLS berhasil melindungi kerahasiaan data dalam perjalanan. *Keterbatasan:* aplikasi klien Mobile tetap harus diarahkan ke URL `https://` agar terlindungi *end-to-end*. |

### Eksperimen E2 — Autentikasi, Otorisasi, & Anti-Enumerasi
| Bagian | Isi |
| :--- | :--- |
| **ID & Judul** | **E2 — Uji Akses Admin, BOLA Pesanan, dan Rate Limit Anti-Enumerasi** |
| **Hipotesis** | Endpoint admin menolak token tidak sah (`401`), dan pembatasan laju (`throttle:15,1`) + *security headers* memblokir enumerasi cepat pada `/pesanan/{kode}` (`429`). |
| **Kontrol yang Diuji** | Middleware `AdminFirebase.php`, `SecurityHeaders.php`, `APP_DEBUG=false`, dan `throttle:15,1` (`SEC-03`, `SEC-04`, `SEC-08`, `SEC-11`) |
| **Kondisi A** | Commit `e3bedf7` (`throttle:60,1`, `APP_DEBUG=true`, tanpa `SecurityHeaders`) |
| **Kondisi B** | Commit `e79f209` / `545425c` (`throttle:15,1`, `APP_DEBUG=false`, `SecurityHeaders` aktif) |
| **Prosedur** | 1. Kirim 3× GET `/admin/pesanan` tanpa token.<br>2. Kirim 3× GET `/admin/pesanan` dengan token palsu.<br>3. Kirim 18× GET `/pesanan/PI-20261208-WYLZHC` berturut-turut dan catat status HTTP serta header respons. |
| **Ukuran** | Kode status HTTP (`401`, `200`, `429`), keberadaan `X-Content-Type-Options`, `X-Frame-Options`, dan hilangnya `X-Powered-By`. |
| **Pengulangan** | 3 kali (skenario admin) dan 18 request beruntun (skenario *rate limit*) |
| **Hasil** | **Kondisi A (`bukti-e2-kondisi-a.txt`):** Admin tanpa token `3/3` (`401`), token palsu `3/3` (`401`), BOLA `/pesanan/{kode}` `3/3` (`200`), header `X-Powered-By: PHP/8.2.12` masih muncul.<br>**Kondisi B (`bukti-uji-kondisi-b.txt`):** Admin `3/3` (`401`) dengan `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `X-Powered-By=''`; pada `/pesanan/{kode}`, request 1–9 (`200`) lalu request 10–18 diblokir **`HTTP 429`**. |
| **Kesimpulan** | **Hipotesis diterima sebagian.** Autentikasi admin, *security headers*, dan anti-enumerasi (`429`) terbukti bekerja. *Sisa risiko:* akses `/pesanan/{kode}` tanpa token pemilik masih mengembalikan `200` untuk menjaga kompatibilitas demo Mobile. |

### Eksperimen E3 — Rahasia Tersimpan di Repositori
| Bagian | Isi |
| :--- | :--- |
| **ID & Judul** | **E3 — Pemindaian Kredensial & File Sensitif di Repositori** |
| **Hipotesis** | Dengan `.gitignore` yang tepat dan tanpa *hardcoded secret*, tidak ada kunci API atau kredensial yang ikut tersimpan di repositori Git. |
| **Kontrol yang Diuji** | Konfigurasi `.gitignore` dan pemisahan rahasia ke `.env` (`SEC-02`) |
| **Kondisi A & B** | Commit `e3bedf7` (Kondisi A) dan `545425c` (Kondisi B) |
| **Prosedur** | 1. Pindai direktori `app/`, `bootstrap/`, `config/`, `database/`, `public/`, `resources/`, `routes/`, `tests/` untuk ekstensi `.env`, `.pem`, `.key`, `.p12`, `*firebase*.json`.<br>2. Pindai pola regex API key, private key, dan password *hardcoded* pada seluruh file `.php`. |
| **Ukuran** | Jumlah file sensitif dan jumlah *hardcoded secret* yang ditemukan. |
| **Pengulangan** | Dijalankan pada Kondisi A (`bukti-e3-dan-e2-admin-tanpa-token.txt`) dan diulang pada Kondisi B (`bukti-e3-dan-headers-kondisi-b.txt`). |
| **Hasil** | **Kondisi A:** 0 file sensitif, 0 *hardcoded secret*. **Kondisi B:** 0 file sensitif, 0 *hardcoded secret*. |
| **Kesimpulan** | **Hipotesis diterima.** Tidak ada kebocoran rahasia pada kode maupun repositori `KatalogApi`. |

---

## 3. Rencana Simulasi & Respons Insiden (Bagian 8.3 & 9)

**Skenario Simulasi:** *"Terdeteksi kebocoran kode pesanan atau penyalahgunaan Bearer Token admin pada `KatalogApi`."*

| Tahap | Tindakan Operasional Tim |
| :--- | :--- |
| **1. Deteksi** | Periksa log Laravel (`storage/logs/laravel.log`) untuk aktivitas `Status pesanan diubah` / `Status jenis bahan diubah` yang mencurigakan (email admin, waktu, lonjakan `401`/`429`). |
| **2. Penahanan (*Containment*)** | Nonaktifkan akun admin terdampak (`aktif = false` pada tabel `admin`), cabut/rotasi kredensial Firebase terkait, dan paksa seluruh trafik melalui HTTPS. |
| **3. Pemulihan (*Recovery*)** | Audit dan kembalikan status pesanan atau harga varian yang sempat diubah tidak sah; perketat *rate limit* atau aktifkan otorisasi kepemilikan pesanan. |
| **4. Komunikasi & UU PDP** | Laporkan insiden ke dosen/pemilik sistem; jika melibatkan kebocoran data pribadi pelanggan (`namaPemesan`, catatan pesanan), siapkan pemberitahuan tertulis maksimal **3×24 jam** kepada subjek data pribadi yang terdampak sesuai **Pasal 46 UU No. 27 Tahun 2022 (UU PDP)**. |

---

## 4. Template Bagian Individu (Diisi Tiap Anggota Sebelum Kumpul)

### A. Catatan Penggunaan AI (Maks. 1 Halaman per Siklus — Bagian 11)
- **Alat AI yang digunakan:** Antigravity AI Assistant.
- **Tujuan penggunaan:** Pemetaan DFD/STRIDE dari kode aktual `KatalogApi`, penyusunan skrip uji PowerShell (`jalankan-uji-e2-kondisi-a.ps1`, `jalankan-uji-kondisi-b.ps1`), implementasi middleware `SecurityHeaders.php`, dan penyusunan dokumentasi Security Case.
- **Verifikasi manual oleh tim:** Seluruh kode dijalankan dan diverifikasi langsung di XAMPP lokal (`https://localhost/...`), Wireshark, dan riwayat commit Git (`e3bedf7` → `545425c`).

### B. Refleksi Individu per Siklus (Lampiran F: *Apa? → Lalu apa? → Sekarang apa?*)
1. **Apa?** *(Ceritakan pengalaman nyata di siklus ini sebagai pembuat aplikasi maupun penguji, serta hasil yang di luar dugaan—misal ditemukannya header `X-Powered-By` dan celah BOLA di `/pesanan/{kode}`.)*
2. **Lalu apa?** *(Mengapa temuan tersebut penting, dan standar apa yang menjelaskannya—misal OWASP API1 BOLA, MASVS NETWORK/STORAGE, UU PDP.)*
3. **Sekarang apa?** *(Perubahan konkret yang akan diterapkan di proyek berikutnya sejak awal perancangan, misal selalu mengaktifkan HTTPS, *security headers*, dan token kepemilikan per transaksi.)*
