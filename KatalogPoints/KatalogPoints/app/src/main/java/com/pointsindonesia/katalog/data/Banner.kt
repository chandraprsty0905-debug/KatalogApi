package com.pointsindonesia.katalog.data

// Bentuk data banner. Nanti kolom JSON dari API memakai nama yang sama.
data class Banner(
    val id: Int,
    val judul: String,
    val subjudul: String,
    val gambarUrl: String,
    val pesanWa: String
)