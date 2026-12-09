package com.pointsindonesia.katalog

// ===== Elemen yang bisa dipasang =====
enum class ElemenSablon(val label: String, val warna: Int, val warnaTeks: Int) {
    NAMA("Nama", 0xFF0D52DC.toInt(), 0xFFFFFFFF.toInt()),
    LOGO("Logo", 0xFFFFD600.toInt(), 0xFF1A1A1A.toInt()),
    GAMBAR("Gambar", 0xFF2E7D32.toInt(), 0xFFFFFFFF.toInt())
}

// ===== Posisi (kiri/kanan dilihat dari sudut pandang pemakai baju) =====
enum class PosisiSablon(val label: String, val pendek: String) {
    DADA_KIRI("Dada kiri", "Kiri"),
    DADA_KANAN("Dada kanan", "Kanan"),
    DEPAN_TENGAH("Depan tengah", "Tengah"),
    LENGAN_KIRI("Lengan atas kiri", "Atas"),
    LENGAN_KANAN("Lengan atas kanan", "Atas"),
    BELAKANG_ATAS("Belakang atas", "Atas"),
    BELAKANG_TENGAH("Belakang tengah", "Tengah"),
    BELAKANG_BAWAH("Belakang bawah", "Bawah")
}

// ===== Pilihan user: satu posisi hanya boleh dipakai satu elemen =====
class PilihanSablon {
    var dengan = false
    val elemen = LinkedHashSet<ElemenSablon>()
    val posisi = LinkedHashMap<PosisiSablon, ElemenSablon>()

    fun toggleElemen(e: ElemenSablon) {
        if (elemen.contains(e)) {
            elemen.remove(e)
            posisi.entries.removeAll { it.value == e }
        } else {
            elemen.add(e)
        }
    }

    // true = berhasil dipilih/dilepas, false = posisi sedang dipakai elemen lain
    fun togglePosisi(p: PosisiSablon, e: ElemenSablon): Boolean {
        val pemegang = posisi[p]
        if (pemegang == null) {
            posisi[p] = e
            return true
        }
        if (pemegang == e) {
            posisi.remove(p)
            return true
        }
        return false
    }

    fun lepasLengan() {
        posisi.entries.removeAll {
            it.key == PosisiSablon.LENGAN_KIRI || it.key == PosisiSablon.LENGAN_KANAN
        }
    }

    // Minimal satu elemen, dan setiap elemen punya minimal satu posisi
    fun lengkap(): Boolean = elemen.isNotEmpty() && elemen.all { e -> posisi.containsValue(e) }
}

object SablonHelper {

    // Layanan Sablon dan semua produk Jersey = sablon, sisanya bordir
    fun teknik(layananId: String, namaProduk: String): String =
        if (layananId == "sablon" || namaProduk.trim().startsWith("Jersey", ignoreCase = true)) "Sablon"
        else "Bordir"

    // Vest/Rompi tidak punya lengan
    fun punyaLengan(namaProduk: String): Boolean =
        !(namaProduk.contains("Vest", ignoreCase = true) || namaProduk.contains("Rompi", ignoreCase = true))

    fun posisiBoleh(e: ElemenSablon, punyaLengan: Boolean): List<PosisiSablon> {
        val daftar = when (e) {
            ElemenSablon.NAMA -> listOf(
                PosisiSablon.DADA_KIRI, PosisiSablon.DADA_KANAN,
                PosisiSablon.BELAKANG_ATAS, PosisiSablon.BELAKANG_TENGAH, PosisiSablon.BELAKANG_BAWAH
            )
            ElemenSablon.LOGO -> listOf(
                PosisiSablon.DADA_KIRI, PosisiSablon.DADA_KANAN,
                PosisiSablon.LENGAN_KIRI, PosisiSablon.LENGAN_KANAN
            )
            ElemenSablon.GAMBAR -> listOf(
                PosisiSablon.DEPAN_TENGAH, PosisiSablon.BELAKANG_TENGAH
            )
        }
        return if (punyaLengan) daftar
        else daftar.filter { it != PosisiSablon.LENGAN_KIRI && it != PosisiSablon.LENGAN_KANAN }
    }

    // Satu baris per elemen, contoh: "Nama: Dada kiri, Belakang tengah"
    fun ringkas(p: PilihanSablon): List<String> {
        val hasil = mutableListOf<String>()
        for (e in ElemenSablon.values()) {
            val daftar = PosisiSablon.values().filter { p.posisi[it] == e }.map { it.label }
            if (daftar.isNotEmpty()) hasil.add("${e.label}: ${daftar.joinToString(", ")}")
        }
        return hasil
    }

    // Judul kolom template CSV untuk setiap posisi Nama
    fun kolomNama(p: PilihanSablon): List<String> =
        PosisiSablon.values()
            .filter { p.posisi[it] == ElemenSablon.NAMA }
            .map { if (it == PosisiSablon.BELAKANG_TENGAH) "Nama/Nomor ${it.label}" else "Nama ${it.label}" }

    // Blok teks yang disimpan di depan kolom catatan (selalu jauh di bawah 1000 karakter)
    fun blokCatatan(teknik: String, p: PilihanSablon): String {
        val sb = StringBuilder()
        sb.append("[${teknik.uppercase()}] ").append(ringkas(p).joinToString(" | "))
        if (p.elemen.contains(ElemenSablon.NAMA)) {
            sb.append("\nDaftar nama dikirim via CSV lewat chat WhatsApp.")
        }
        if (p.elemen.contains(ElemenSablon.LOGO) || p.elemen.contains(ElemenSablon.GAMBAR)) {
            sb.append("\nFile logo/gambar dikirim lewat chat WhatsApp.")
        }
        return sb.toString()
    }
}