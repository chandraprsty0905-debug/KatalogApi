package com.pointsindonesia.katalog.data

// Hasil panggilan ke server untuk fitur admin
sealed class HasilAdminApi<out T> {
    data class Berhasil<T>(val data: T) : HasilAdminApi<T>()
    object SesiBerakhir : HasilAdminApi<Nothing>()
    data class Ditolak(val pesan: String) : HasilAdminApi<Nothing>()
    object TidakTerhubung : HasilAdminApi<Nothing>()
}