package com.pointsindonesia.katalog.data

// Bentuk data. Nanti nama kolom JSON dari API dibuat sama dengan nama field ini.
data class Klien(
    val id: Int,
    val nama: String,
    val logoUrl: String
)

data class Layanan(
    val id: Int,
    val nama: String,
    val deskripsi: String,
    val gambarUrl: String,
    val pesanWa: String
)

data class FotoProduksi(
    val id: Int,
    val kategori: String,
    val gambarUrl: String
)

data class Keunggulan(
    val id: Int,
    val judul: String,
    val ikon: String
)

data class LangkahOrder(
    val nomor: Int,
    val judul: String,
    val deskripsi: String
)

data class InfoLokasi(
    val alamat: String,
    val mapsUrl: String,
    val bukaSenSab: Int,
    val bukaMinggu: Int,
    val tutup: Int
)


data class Kategori(
    val id: String,
    val nama: String,
    val deskripsi: String,
    val gambarUrl: String,
    val pricelistUrl: String,
    val pesanWa: String
)

data class ProdukHarga(
    val id: Int,
    val nama: String,
    val keterangan: String,
    val hargaSatuan: Long,
    val hargaLusin: Long
)

data class DetailKategori(
    val kategori: Kategori,
    val produk: List<ProdukHarga>,
    val labelBahan: String,
    val bahan: List<String>,
    val ukuran: List<String>
)


data class FotoPortofolio(
    val id: Int,
    val kategori: String,
    val path: String
)