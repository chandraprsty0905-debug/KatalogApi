package com.pointsindonesia.katalog.data

import java.text.NumberFormat
import java.util.Locale

// ===== Model =====
data class TingkatHarga(val min: Int, val max: Int?, val harga: Long?)

data class VarianKatalog(
    val kode: String,
    val nama: String,
    val tingkat: List<TingkatHarga>,
    val id: Int = 0
) {
    fun minimalPesanan(): Int = tingkat.first().min

    fun hitung(jumlah: Int): Estimasi {
        if (jumlah <= 0) return Estimasi.Kosong
        val awal = tingkat.first()
        if (jumlah < awal.min) return Estimasi.DiBawahMinimal(awal.min)
        val t = tingkat.firstOrNull { jumlah >= it.min && (it.max == null || jumlah <= it.max) }
            ?: return Estimasi.KonfirmasiAdmin
        val h = t.harga ?: return Estimasi.KonfirmasiAdmin
        return Estimasi.Normal(h, h * jumlah, t)
    }
}

sealed class Estimasi {
    object Kosong : Estimasi()
    object KonfirmasiAdmin : Estimasi()
    data class DiBawahMinimal(val minimal: Int) : Estimasi()
    data class Normal(val hargaSatuan: Long, val total: Long, val tingkat: TingkatHarga) : Estimasi()
}

data class GrupSpesifikasi(val nama: String, val opsi: List<String>)

data class ProdukKatalog(
    val id: Int,
    val layananId: String,
    val nama: String,
    val custom: Boolean,
    val varian: List<VarianKatalog>,
    val spesifikasi: List<GrupSpesifikasi>
)

data class WarnaUmum(val nama: String, val hex: String)

fun Long.keRupiah(): String =
    "Rp " + NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(this)

// ===== Data (sumber: produk.xlsx) =====
object DataKatalog {

    val UKURAN = listOf("S", "M", "L", "XL", "XXL", "XXXL", "Anak")

    val WARNA = listOf(
        WarnaUmum("Hitam", "#1A1A1A"),
        WarnaUmum("Putih", "#FFFFFF"),
        WarnaUmum("Navy", "#1F2A5C"),
        WarnaUmum("Biru", "#0D52DC"),
        WarnaUmum("Merah", "#D32F2F"),
        WarnaUmum("Maroon", "#7B1E2B"),
        WarnaUmum("Hijau", "#2E7D32"),
        WarnaUmum("Kuning", "#FFD600"),
        WarnaUmum("Oranye", "#F57C00"),
        WarnaUmum("Abu-abu", "#9E9E9E")
    )

    private val semua: List<ProdukKatalog> by lazy { bacaProduk() }

    fun produk(layananId: String): List<ProdukKatalog> =
        semua.filter { it.layananId == layananId }

    // Format varian : kode|layanan|produk|varian|min-max=harga;... (K = konfirmasi admin)
    // Format spesifikasi : produk|grup=opsi,opsi;grup=opsi,opsi
    private fun bacaProduk(): List<ProdukKatalog> {
        val spesifikasi = HashMap<String, List<GrupSpesifikasi>>()
        for (baris in DATA_SPESIFIKASI.lines()) {
            if (baris.isBlank()) continue
            val bagian = baris.trim().split("|")
            spesifikasi[bagian[0]] = bagian[1].split(";").map { g ->
                val kv = g.split("=")
                GrupSpesifikasi(kv[0], kv[1].split(","))
            }
        }

        val urut = LinkedHashMap<String, MutableList<VarianKatalog>>()
        for (baris in DATA_VARIAN.lines()) {
            if (baris.isBlank()) continue
            val p = baris.trim().split("|")
            val tingkat = p[4].split(";").map { t ->
                val kv = t.split("=")
                val rentang = kv[0].split("-")
                TingkatHarga(
                    min = rentang[0].toInt(),
                    max = rentang[1].toIntOrNull(),
                    harga = if (kv[1] == "K") null else kv[1].toLong()
                )
            }
            urut.getOrPut(p[1] + "|" + p[2]) { mutableListOf() }
                .add(VarianKatalog(p[0], p[3], tingkat))
        }

        var nomor = 0
        return urut.map { (kunci, varian) ->
            nomor++
            val k = kunci.split("|")
            val grup = spesifikasi[k[1]] ?: emptyList()
            ProdukKatalog(nomor, k[0], k[1], grup.isNotEmpty(), varian, grup)
        }
    }

    private const val DATA_VARIAN = """
P001|sablon|Kaos + Sablon|Lengan Pendek 30s|1-11=79000;12-50=73000;51-150=66000;151-350=62000;351-=K
P002|sablon|Kaos + Sablon|Lengan Pendek 24s|1-11=83000;12-50=77000;51-150=70000;151-350=66000;351-=K
P003|konveksi|Jersey Bola|Dryfit Milano|1-11=79000;12-50=73000;51-150=66000;151-350=62000;351-=K
P004|konveksi|Jersey Futsal|Dryfit Milano|1-11=79000;12-50=73000;51-150=66000;151-350=62000;351-=K
P005|konveksi|Jersey Esport|Dryfit Milano|1-11=79000;12-50=73000;51-150=66000;151-350=62000;351-=K
P006|konveksi|Jersey Komunitas|Dryfit Milano|1-11=79000;12-50=73000;51-150=66000;151-350=62000;351-=K
P007|konveksi|Jersey Polo|Dryfit Milano|1-11=79000;12-50=73000;51-150=66000;151-350=62000;351-=K
P008|konveksi|Jersey Custom|Dryfit Milano|1-11=79000;12-50=73000;51-150=66000;151-350=62000;351-=K
P009|konveksi|PDH/PDL|American Drill|1-11=199000;12-24=169000;25-100=164000;101-250=159000;251-350=145000
P010|konveksi|PDH/PDL|Ribstop|1-11=214000;12-24=184000;25-100=179000;101-250=174000;251-350=159000
P011|konveksi|PDH/PDL|Proff|12-24=215000;25-100=205000;101-250=199000;251-350=185000
P012|konveksi|Vest/Rompi|Drill Standar|1-11=140000;12-24=135000;25-100=129000;101-150=125000;151-250=119000
P013|konveksi|Vest/Rompi|Drill Cargo|1-11=150000;12-24=145000;25-100=139000;101-150=135000;151-250=129000
P014|konveksi|Vest/Rompi|Ribstop|1-11=170000;12-24=165000;25-100=159000;101-150=155000;151-250=149000
P015|konveksi|Vest/Rompi|American Drill|12-24=169000;25-50=164000;51-150=159000;151-250=145000
P016|konveksi|Vest/Rompi|Custom|12-24=K;25-50=K;51-150=K;151-250=K
P017|konveksi|Polo/Wangky|Polo Nylon|1-12=169000;13-24=159000;25-75=154000;76-150=149000;151-250=144000
P018|konveksi|Polo/Wangky|Lacoste Standar|1-12=89000;13-24=84000;25-75=79000;76-150=74000;151-250=69000
P019|konveksi|Polo/Wangky|Cotton Pique NSA|1-12=145000;13-24=140000;25-75=135000;76-150=130000;151-250=125000
P020|konveksi|Polo/Wangky|CVC Pique Hexagon|13-24=134000;25-75=129000;76-150=124000;151-250=119000
P021|konveksi|Kemeja|Lengan Pendek|12-24=179000;25-75=171000;76-150=164000;151-250=156000
P022|konveksi|Kemeja|Lengan Panjang|12-24=189000;25-75=181000;76-150=174000;151-250=166000
P023|konveksi|Hoodie|Fleece CVC|1-12=145000;13-24=140000;25-50=133000
P024|konveksi|Hoodie|NSA|1-12=195000;13-24=189000;25-50=184000
P025|konveksi|Bomber|NSA|1-12=249000;13-24=239000;25-50=234000
P026|konveksi|Bomber|Taslan|13-24=200000;25-50=195000
P027|konveksi|Varsity|Cotton Fleece|1-12=180000;13-24=175000;25-50=170000
P028|konveksi|Crewneck|NSA|1-12=160000;13-24=154000;25-50=149000
P029|konveksi|Parasut|JN Jasper|1-12=195000;13-24=189000;25-50=184000
P030|konveksi|Almamater|American Drill|12-24=174000;25-50=169000;51-150=164000;151-250=154000
P031|konveksi|Almamater|Japan Drill|12-24=184000;25-50=179000;51-150=174000;151-250=162000
P032|konveksi|Almamater|Proff|12-24=215000;25-50=205000;51-150=199000;151-250=184000
P033|konveksi|Wearpack|Drill|1-12=260000;13-50=255000;51-150=248000;151-250=243000
P034|konveksi|Wearpack|American Drill|13-50=289000;51-150=284000;151-250=279000
P035|sablon|Kaos + Sablon Custom|Lengan Pendek 30s|1-11=79000;12-50=73000;51-150=66000;151-350=62000
P036|sablon|Kaos + Sablon Custom|Lengan Pendek 24s|1-11=83000;12-50=77000;51-150=70000;151-350=66000
P037|konveksi|PDH/PDL Custom|American Drill|1-11=199000;12-24=169000;25-100=164000;101-250=159000;251-350=145000
P038|konveksi|PDH/PDL Custom|Ribstop|1-11=214000;12-24=184000;25-100=179000;101-250=174000;251-350=159000
P039|konveksi|PDH/PDL Custom|Proff|12-24=215000;25-100=205000;101-250=199000;251-350=185000
P040|konveksi|Jacket Custom|Hoodie - Fleece CVC|1-12=145000;13-24=140000;25-50=133000
P041|konveksi|Jacket Custom|Hoodie - NSA|1-12=195000;13-24=189000;25-50=184000
P042|konveksi|Jacket Custom|Bomber - NSA|1-12=249000;13-24=239000;25-50=234000
P043|konveksi|Jacket Custom|Bomber - Taslan|13-24=200000;25-50=195000
P044|konveksi|Jacket Custom|Varsity - Cotton Fleece|1-12=180000;13-24=175000;25-50=170000
P045|konveksi|Jacket Custom|Crewneck - NSA|1-12=160000;13-24=154000;25-50=149000
P046|konveksi|Jacket Custom|Parasut - JN Jasper|1-12=195000;13-24=189000;25-50=184000
"""

    private const val DATA_SPESIFIKASI = """
Jersey Custom|Kerah=Crew Neck,V-Neck,Polo Collar,Shanghai/Mandarin Collar,Baseball Collar,Raglan Style,Half Zip Collar,Overlap Collar;Lengan=Pendek,Panjang,Singlet,3/4;Cutting=Regular Fit,Oversize Fit,Boxy Fit
Kaos + Sablon Custom|Kerah=O-Neck,V-Neck,Rib/Ringer Neck,Henley Neck,Polo Collar,Shanghai/Mandarin Collar,Baseball Collar,Raglan Style;Kantong=Tanpa,Kanan,Kiri,Kanan dan kiri;Lengan=Pendek,Panjang;Cutting=Standard Fit,Boxy Fit
PDH/PDL Custom|Kerah=Standard Collar,Semi Spread Collar,Button Down Collar,Shanghai/Mandarin Collar;Kantong=Tanpa,Kanan,Kiri,Kanan dan kiri;Lengan=Pendek,Panjang,Lepas pasang;Cutting=Standard Fit;Penutup=Kancing,Zipper
Jacket Custom|Kerah=Bomber Collar,Stand Collar,Hoodie Collar,High Neck Collar,Varsity Collar,Shanghai/Mandarin Collar,Spread Collar,Rib Collar + Half Zip;Kantong=Tanpa,Side Pocket,Kangaroo Pocket,Zipper Pocket;Lengan=Panjang,Pendek;Penutup=Open Front,Kancing,Full Zipper,Snap Button
"""
}