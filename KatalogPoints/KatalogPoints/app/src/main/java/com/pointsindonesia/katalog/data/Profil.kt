package com.pointsindonesia.katalog.data

data class JamOperasional(
    val hari: String,
    val jam: String
)

data class Profil(
    val nama: String,
    val deskripsi: String,
    val sejarah: String,
    val alamat: String,
    val latitude: Double,
    val longitude: Double,
    val jam: List<JamOperasional>,
    val wa1: String,
    val wa2: String,
    val instagram: String,
    val tiktok: String,
    val website: String,
    val email: String
)