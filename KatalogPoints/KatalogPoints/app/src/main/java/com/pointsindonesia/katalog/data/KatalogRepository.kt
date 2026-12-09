package com.pointsindonesia.katalog.data

// Satu pintu data. Sekarang data contoh/dari website mitra,
// nanti tiap fungsi diganti ke API tanpa mengubah halaman.
object KatalogRepository {

    private const val CLOUD = "https://res.cloudinary.com/wxjrbpho/image/upload/"

    // Foto diperkecil lewat Cloudinary supaya cepat dimuat
    private fun foto(lebar: Int, path: String) = CLOUD + "w_$lebar,f_auto,q_auto/" + path

    // ===== Banner iklan =====
    suspend fun ambilBanner(): List<Banner> = listOf(
        Banner(
            1, "Kaos Sablon", "Sablon custom, bahan terjamin",
            foto(900, "v1789403478/points-indonesia.jpg"),
            "Halo Points Indonesia, saya ingin pesan Sablon Kaos Custom."
        ),
        Banner(
            2, "Jersey", "Jersey printing, pengerjaan cepat",
            foto(900, "v1789468906/points-indonesia-1.jpg"),
            "Halo Points Indonesia, saya ingin pesan Jersey Printing Custom."
        ),
        Banner(
            3, "PDH & PDL", "Seragam rapi untuk instansi dan komunitas",
            foto(900, "v1789468906/points-indonesia-2.jpg"),
            "Halo Points Indonesia, saya ingin pesan Kemeja PDH/PDL."
        )
    )

    // ===== Logo klien (45 logo dari website mitra) =====
    // Angka = nomor versi file di server, dihitung sebagai 1789323000 + angka
    private val daftarKlien = listOf(
        899 to "bapenda", 900 to "bpn", 901 to "browcyl", 902 to "bumn",
        903 to "ciputra", 904 to "diavo", 905 to "golqi", 906 to "gsi",
        907 to "hadin", 908 to "huabao", 909 to "igip", 910 to "jamkrindo",
        911 to "jasa-raharja", 912 to "kaku", 913 to "kalla-friend",
        914 to "kalla-land", 916 to "kalla", 917 to "kampus-merdeka",
        918 to "kemenag", 919 to "kemenkes", 920 to "kpu", 921 to "malea",
        922 to "malindo", 923 to "mandiri", 924 to "ogud", 925 to "ojk",
        926 to "oto", 927 to "pelindo", 928 to "pln", 929 to "pokphand",
        930 to "polytron", 931 to "pu", 932 to "smbc", 933 to "STKIP",
        934 to "tiran", 935 to "trakindo", 936 to "uin", 937 to "uki",
        938 to "umi", 939 to "unhas", 940 to "unibos", 941 to "unimerz",
        942 to "unm", 943 to "vale", 944 to "yotta"
    )

    suspend fun ambilKlien(): List<Klien> =
        daftarKlien.mapIndexed { i, (versi, nama) ->
            Klien(i + 1, nama, foto(200, "v${1789323000 + versi}/mitra/$nama.webp"))
        }

    // ===== Foto lebar (pengganti video iklan) =====
    suspend fun ambilFotoLebar(): String =
        foto(1000, "v1789323862/portofolio/workshirt-polo/12.webp")

    // ===== Hasil produksi =====
    suspend fun ambilFotoProduksi(): List<FotoProduksi> = listOf(
        FotoProduksi(1, "Jaket & Rompi", foto(500, "v1789323747/portofolio/jaket-rompi/6.webp")),
        FotoProduksi(2, "Jersey", foto(500, "v1789323777/portofolio/jersey/2.webp")),
        FotoProduksi(3, "Wisuda & Jas Lab", foto(500, "v1789323857/portofolio/wisuda-jas-lab/wisuda5.webp")),
        FotoProduksi(4, "Merchandise", foto(500, "v1789323800/portofolio/merchandise/3.webp")),
        FotoProduksi(5, "PDH & PDL", foto(500, "v1789323834/portofolio/pdh-pdl/o.webp")),
        FotoProduksi(6, "Workshirt & Polo", foto(500, "v1789323862/portofolio/workshirt-polo/12.webp"))
    )

    // ===== 3 layanan utama (teks WhatsApp dari website mitra) =====
    suspend fun ambilLayanan(): List<Layanan> = listOf(
        Layanan(
            1, "Kaos Sablon", "Sablon kaos custom untuk event, komunitas, dan seragam.",
            foto(500, "v1789323795/portofolio/kaos/5.webp"),
            "Halo Points Indonesia, saya ingin pesan Sablon Kaos Custom."
        ),
        Layanan(
            2, "Jersey", "Jersey printing custom untuk tim dan komunitas.",
            foto(500, "v1789323785/portofolio/jersey/5.webp"),
            "Halo Points Indonesia, saya ingin pesan Jersey Printing Custom."
        ),
        Layanan(
            3, "PDH & PDL", "Kemeja PDH/PDL rapi untuk instansi dan organisasi.",
            foto(500, "v1789323844/portofolio/pdh-pdl/y.webp"),
            "Halo Points Indonesia, saya ingin pesan Kemeja PDH/PDL."
        )
    )


    // ===== Keunggulan (judul asli dari website mitra) =====
    suspend fun ambilKeunggulan(): List<Keunggulan> = listOf(
        Keunggulan(1, "Bahan Baku yang Premium", "bahan"),
        Keunggulan(2, "Proses Produksi yang Cepat", "cepat"),
        Keunggulan(3, "Garansi Produk", "garansi"),
        Keunggulan(4, "Harga yang Kompetitif untuk Berbagai Kalangan", "harga"),
        Keunggulan(5, "Free Pengerjaan Desain Sesuai Custom Klien", "desain"),
        Keunggulan(6, "Layanan Konsultasi Gratis", "konsultasi")
    )

    // ===== Cara order 5 langkah (teks asli dari website mitra) =====
    suspend fun ambilLangkahOrder(): List<LangkahOrder> = listOf(
        LangkahOrder(
            1, "Siapkan Desain",
            "Siapkan desain Kamu dengan format JPG/PNG/CDR/PSD. Jika belum punya, kami bisa membantu untuk proses desain."
        ),
        LangkahOrder(
            2, "Kirim Desain",
            "Kirim desain melalui email atau WhatsApp. Bisa juga desain dibawakan langsung ke toko kami."
        ),
        LangkahOrder(
            3, "Pembayaran",
            "Lakukan pembayaran uang muka minimal 50% dari total harga. Pelunasan dapat dilakukan setelah orderan selesai."
        ),
        LangkahOrder(
            4, "Proses Produksi",
            "Waktu produksi berkisar antara 1-2 minggu. Pemesanan jumlah banyak, waktu produksi dibicarakan kembali."
        ),
        LangkahOrder(
            5, "Pengiriman",
            "Orderan yang telah selesai dikirim menggunakan jasa pengiriman, atau Kamu bisa datang langsung ke toko."
        )
    )

    // ===== Lokasi dan jam operasional =====
    suspend fun ambilLokasi(): InfoLokasi = InfoLokasi(
        alamat = "Ruko HCC, Jl. Perintis Kemerdekaan Blk. C No.5, Tamalanrea Indah, Kec. Tamalanrea, Kota Makassar, Sulawesi Selatan 90245",
        mapsUrl = "https://www.google.com/maps?q=-5.1406291,119.4855465,21",
        bukaSenSab = 9,
        bukaMinggu = 11,
        tutup = 18
    )


    // ===== Produk & Layanan =====
    // SEMENTARA: harga masih contoh. Ganti ke false setelah pricelist resmi dimasukkan.
    const val HARGA_CONTOH = true

    fun formatRupiah(angka: Long): String =
        "Rp " + java.text.NumberFormat
            .getNumberInstance(java.util.Locale("in", "ID")).format(angka)

    suspend fun ambilKategori(): List<Kategori> {
        return try {
            val hasil = ApiClient.service.ambilLayanan()
            val data = hasil.data
            if (hasil.status == "ok" && !data.isNullOrEmpty()) {
                android.util.Log.d("KatalogAPI", "layanan: dari API")
                data
            } else {
                kategoriCadangan()
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "layanan: cadangan (${e.message})")
            kategoriCadangan()
        }
    }

    // Data cadangan kalau server tidak bisa dihubungi
    private fun kategoriCadangan(): List<Kategori> = listOf(
        Kategori(
            "sablon", "Kaos Sablon",
            "Sablon kaos custom untuk event, komunitas, dan seragam.",
            foto(700, "v1789323795/portofolio/kaos/5.webp"),
            "https://pointsindonesia.com/pricelist/sablon/",
            "Halo Points Indonesia, saya ingin memesan layanan Kaos Sablon."
        ),
        Kategori(
            "konveksi", "Konveksi",
            "PDH, PDL, jersey, rompi, jaket, workshirt, dan polo.",
            foto(700, "v1789323844/portofolio/pdh-pdl/y.webp"),
            "https://pointsindonesia.com/pricelist/konveksi/",
            "Halo Points Indonesia, saya ingin memesan layanan Konveksi."
        ),
        Kategori(
            "merchandise", "Merchandise",
            "Merchandise custom untuk promosi dan suvenir.",
            foto(700, "v1789323800/portofolio/merchandise/3.webp"),
            "https://pointsindonesia.com/pricelist/merchandise/",
            "Halo Points Indonesia, saya ingin memesan layanan Merchandise."
        )
    )

    suspend fun ambilDetailKategori(id: String): DetailKategori? {
        val kategori = ambilKategori().firstOrNull { it.id == id } ?: return null
        val ukuranBaju = listOf("S", "M", "L", "XL", "XXL", "XXXL")

        return when (id) {
            "sablon" -> DetailKategori(
                kategori,
                listOf(
                    ProdukHarga(1, "Kaos Cotton Combed 30s", "Sablon 1 warna", 85000, 960000),
                    ProdukHarga(2, "Kaos Cotton Combed 24s", "Sablon 1 warna", 95000, 1080000),
                    ProdukHarga(3, "Kaos Lengan Panjang", "Sablon 1 warna", 110000, 1260000),
                    ProdukHarga(4, "Polo Shirt Sablon", "Bordir atau sablon dada", 125000, 1440000),
                    ProdukHarga(5, "Jersey Printing", "Full print", 150000, 1740000)
                ),
                "Jenis baju / bahan",
                listOf("Cotton Combed 20s", "Cotton Combed 24s", "Cotton Combed 30s", "Polyester"),
                ukuranBaju + "Anak"
            )
            "konveksi" -> DetailKategori(
                kategori,
                listOf(
                    ProdukHarga(1, "Kemeja PDH", "Lengan panjang atau pendek", 185000, 2160000),
                    ProdukHarga(2, "Kemeja PDL", "Lengan panjang atau pendek", 195000, 2280000),
                    ProdukHarga(3, "Rompi Angkatan", "Bordir logo", 165000, 1920000),
                    ProdukHarga(4, "Jaket Custom", "Sablon atau bordir", 230000, 2700000),
                    ProdukHarga(5, "Workshirt", "Seragam kerja", 210000, 2460000)
                ),
                "Jenis baju / bahan",
                listOf("American Drill", "Toyobo", "Katun Twill", "Dryfit"),
                ukuranBaju
            )
            else -> DetailKategori(
                kategori,
                listOf(
                    ProdukHarga(1, "Tote Bag Custom", "Sablon 1 sisi", 35000, 400000),
                    ProdukHarga(2, "Mug Custom", "Cetak full wrap", 30000, 348000),
                    ProdukHarga(3, "Topi Custom", "Bordir logo", 55000, 636000),
                    ProdukHarga(4, "Lanyard Custom", "Cetak dua sisi", 15000, 168000),
                    ProdukHarga(5, "Gantungan Kunci Custom", "Akrilik", 12000, 132000)
                ),
                "Jenis produk",
                listOf("Tote Bag", "Mug", "Topi", "Lanyard", "Gantungan Kunci"),
                listOf("Standar", "Custom sesuai kebutuhan")
            )


        }
    }


    // ===== Portofolio =====
    // Alamat foto dari path (lebar diatur lewat Cloudinary supaya cepat dimuat)
    fun urlFoto(path: String, lebar: Int): String =
        CLOUD + "w_$lebar,f_auto,q_auto/" + path

    // Kategori sama dengan website mitra dan chip di Beranda
    fun ambilKategoriPortofolio(): List<String> = listOf(
        "Kaos", "Jersey", "PDH & PDL", "Jaket & Rompi",
        "Workshirt & Polo", "Merchandise", "Wisuda & Jas Lab"
    )

    // Foto dari server (tabel portofolio). Urutan diacak dengan pola tetap supaya tampilan "Semua"
    // bervariasi tapi tidak berubah-ubah. Kalau server tidak terjangkau, dipakai daftar cadangan
    suspend fun ambilPortofolio(): List<FotoPortofolio> {
        return try {
            val hasil = ApiClient.service.ambilPortofolio()
            val data = hasil.data
            if (hasil.status == "ok" && !data.isNullOrEmpty()) {
                android.util.Log.d("KatalogAPI", "portofolio: dari API (${data.size})")
                data.shuffled(kotlin.random.Random(7))
            } else {
                portofolioCadangan()
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "portofolio: cadangan (${e.message})")
            portofolioCadangan()
        }
    }

    // Data cadangan kalau server tidak bisa dihubungi
    private fun portofolioCadangan(): List<FotoPortofolio> {
        // Nama file TERKONFIRMASI (terlihat di website mitra)
        val pasti = listOf(
            "Jaket & Rompi" to "v1789323722/portofolio/jaket-rompi/1.webp",
            "Jaket & Rompi" to "v1789323735/portofolio/jaket-rompi/2.webp",
            "Jaket & Rompi" to "v1789323744/portofolio/jaket-rompi/3.webp",
            "Jaket & Rompi" to "v1789323745/portofolio/jaket-rompi/4.webp",
            "Jaket & Rompi" to "v1789323746/portofolio/jaket-rompi/5.webp",
            "Jaket & Rompi" to "v1789323747/portofolio/jaket-rompi/6.webp",
            "Jaket & Rompi" to "v1789323748/portofolio/jaket-rompi/7.webp",
            "Jaket & Rompi" to "v1789323749/portofolio/jaket-rompi/8.webp",
            "Jaket & Rompi" to "v1789323750/portofolio/jaket-rompi/9.webp",
            "Jaket & Rompi" to "v1789323723/portofolio/jaket-rompi/10.webp",
            "Jaket & Rompi" to "v1789323725/portofolio/jaket-rompi/11.webp",
            "Jaket & Rompi" to "v1789323727/portofolio/jaket-rompi/12.webp",
            "Jaket & Rompi" to "v1789323730/portofolio/jaket-rompi/15.webp",
            "Jersey" to "v1789323777/portofolio/jersey/2.webp",
            "Jersey" to "v1789323785/portofolio/jersey/5.webp",
            "Kaos" to "v1789323795/portofolio/kaos/5.webp",
            "Merchandise" to "v1789323800/portofolio/merchandise/3.webp",
            "PDH & PDL" to "v1789323844/portofolio/pdh-pdl/y.webp",
            "PDH & PDL" to "v1789323834/portofolio/pdh-pdl/o.webp",
            "Wisuda & Jas Lab" to "v1789323857/portofolio/wisuda-jas-lab/wisuda5.webp",
            "Workshirt & Polo" to "v1789323862/portofolio/workshirt-polo/12.webp",
            "Workshirt & Polo" to "v1789323898/portofolio/workshirt-polo/p.webp"
        )

        // Nama file DUGAAN dari pola penamaan. Yang tidak ada akan hilang otomatis dari galeri.
        fun dugaan(kategori: String, folder: String, nama: List<String>) =
            nama.map { kategori to "portofolio/$folder/$it.webp" }

        val tebakan =
            dugaan("Jersey", "jersey", listOf("1", "3", "4", "6", "7", "8")) +
                    dugaan("Kaos", "kaos", listOf("1", "2", "3", "4", "6", "7", "8")) +
                    dugaan("Merchandise", "merchandise", listOf("1", "2", "4", "5", "6")) +
                    dugaan("PDH & PDL", "pdh-pdl", listOf("a", "b", "c", "d", "e", "f", "g", "h")) +
                    dugaan("Wisuda & Jas Lab", "wisuda-jas-lab", listOf("wisuda1", "wisuda2", "wisuda3", "wisuda4", "wisuda6")) +
                    dugaan("Workshirt & Polo", "workshirt-polo", listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11"))

        // Diacak dengan pola tetap supaya tampilan "Semua" bervariasi tapi tidak berubah-ubah
        return (pasti + tebakan)
            .shuffled(kotlin.random.Random(7))
            .mapIndexed { i, (kategori, path) -> FotoPortofolio(i + 1, kategori, path) }
    }

    // ===== Katalog produk (sumber: produk.xlsx) =====
    suspend fun ambilProdukLayanan(layananId: String): List<ProdukKatalog> {
        return try {
            val hasil = ApiClient.service.ambilProdukLayanan(layananId)
            val data = hasil.data
            if (hasil.status == "ok" && !data.isNullOrEmpty()) {
                android.util.Log.d("KatalogAPI", "produk $layananId: dari API (${data.size})")
                data
            } else {
                DataKatalog.produk(layananId)
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "produk $layananId: cadangan (${e.message})")
            DataKatalog.produk(layananId)
        }
    }

    // ===== Riwayat pesanan =====
    // Mengembalikan null kalau server tidak terjangkau, supaya layar tetap menampilkan data di HP
    suspend fun ambilRiwayat(kode: List<String>): List<PesananDetail>? {
        if (kode.isEmpty()) return emptyList()
        return try {
            val hasil = ApiClient.service.ambilRiwayat(kode.joinToString(","))
            val data = hasil.data
            if (hasil.status == "ok" && data != null) {
                android.util.Log.d("KatalogAPI", "riwayat: dari API (${data.size})")
                data
            } else {
                null
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "riwayat: gagal (${e.message})")
            null
        }
    }

    // ===== Admin =====
    // Memeriksa token Firebase ke server: apakah pemiliknya admin aktif dengan email terverifikasi
    suspend fun cekAdmin(token: String): HasilCekAdmin {
        return try {
            val res = ApiClient.service.adminSaya("Bearer $token")
            val info = res.body()?.data
            if (res.isSuccessful && res.body()?.status == "ok" && info != null) {
                android.util.Log.d("KatalogAPI", "admin: dikenali server")
                HasilCekAdmin.Admin(info)
            } else {
                val kode = try {
                    com.google.gson.Gson()
                        .fromJson(res.errorBody()?.string(), ApiGalat::class.java)?.kode
                } catch (e: Exception) {
                    null
                }
                android.util.Log.d("KatalogAPI", "admin: ditolak ${res.code()} ($kode)")
                when {
                    res.code() == 403 && kode == "belum_verifikasi" -> HasilCekAdmin.BelumVerifikasi
                    res.code() == 403 -> HasilCekAdmin.BukanAdmin
                    res.code() == 401 -> HasilCekAdmin.TokenSalah
                    else -> HasilCekAdmin.TidakTerhubung
                }
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "admin: gagal (${e.message})")
            HasilCekAdmin.TidakTerhubung
        }
    }

    // ===== Admin: pesanan =====
    suspend fun adminAmbilPesanan(): HasilAdminApi<List<PesananDetail>> =
        panggilAdmin { ApiClient.service.adminPesanan(it) }

    suspend fun adminUbahStatus(kode: String, status: String): HasilAdminApi<PesananDetail> =
        panggilAdmin { ApiClient.service.adminUbahStatus(it, kode, UbahStatusRequest(status)) }

    // ===== Admin: produk, bahan, dan harga =====
    suspend fun adminAmbilProduk(): HasilAdminApi<List<ProdukAdmin>> =
        panggilAdmin { ApiClient.service.adminProduk(it) }

    suspend fun adminAmbilVarian(produkId: Int): HasilAdminApi<List<VarianAdmin>> =
        panggilAdmin { ApiClient.service.adminVarian(it, produkId) }

    suspend fun adminUbahAktifVarian(varianId: Int, aktif: Boolean): HasilAdminApi<VarianAdmin> =
        panggilAdmin { ApiClient.service.adminUbahAktifVarian(it, varianId, UbahAktifRequest(aktif)) }

    // Pembungkus semua panggilan admin: memasang token, lalu menyeragamkan hasilnya
    private suspend fun <T> panggilAdmin(
        blok: suspend (String) -> retrofit2.Response<ApiRespons<T>>
    ): HasilAdminApi<T> {
        val token = AdminSesi.ambilToken(false) ?: return HasilAdminApi.SesiBerakhir
        return try {
            val res = blok("Bearer $token")
            val data = res.body()?.data
            if (res.isSuccessful && res.body()?.status == "ok" && data != null) {
                HasilAdminApi.Berhasil(data)
            } else {
                val galat = try {
                    com.google.gson.Gson()
                        .fromJson(res.errorBody()?.string(), ApiGalat::class.java)
                } catch (e: Exception) {
                    null
                }
                android.util.Log.d("KatalogAPI", "admin api: ditolak ${res.code()} (${galat?.kode})")
                when {
                    res.code() == 401 || res.code() == 403 -> HasilAdminApi.SesiBerakhir
                    res.code() == 429 ->
                        HasilAdminApi.Ditolak("Terlalu banyak permintaan. Tunggu sebentar lalu coba lagi.")
                    res.code() in 400..499 ->
                        HasilAdminApi.Ditolak(galat?.pesan ?: "Permintaan ditolak server.")
                    else -> HasilAdminApi.TidakTerhubung
                }
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.d("KatalogAPI", "admin api: gagal (${e.message})")
            HasilAdminApi.TidakTerhubung
        }
    }

    fun ambilUkuranKatalog(): List<String> = DataKatalog.UKURAN

    fun ambilWarnaUmum(): List<WarnaUmum> = DataKatalog.WARNA

    // ===== Profil =====
    suspend fun ambilProfil(): Profil = Profil(
        nama = "CV. Points Sukses Indonesia",
        deskripsi = "Points Indonesia adalah percetakan apparel yang melayani sablon, konveksi, dan merchandise dengan semangat \"Easy on Us, Easy on Points!!\".",
        sejarah = "Points Indonesia berdiri sejak 2019 di Makassar dan terus melayani kebutuhan apparel serta merchandise untuk brand lokal maupun nasional.",
        alamat = "Ruko HCC, Jl. Perintis Kemerdekaan Blk. C No.5, Tamalanrea Indah, Kec. Tamalanrea, Kota Makassar, Sulawesi Selatan 90245",
        latitude = -5.1406291,
        longitude = 119.4855465,
        jam = listOf(
            JamOperasional("Senin – Sabtu", "09.00 – 18.00 WITA"),
            JamOperasional("Minggu", "11.00 – 18.00 WITA")
        ),
        wa1 = "6282128787270",
        wa2 = "6282355534970",
        instagram = "https://instagram.com/points.indonesia",
        tiktok = "https://tiktok.com/@points.indonesia",
        website = "https://pointsindonesia.com/",
        email = "Points.indonesiaa@gmail.com"
    )
}