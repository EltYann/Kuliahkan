package com.Kuliahku.ui

data class Tautan(
    val label: String,
    val alamat: String,
    val ikon: Int = 0
)

data class Kartu(
    val judul: String,
    val sub: String,
    val isi: String,
    val badge: String,
    val tautan: List<Tautan>,
    val ikon: Int = 0,
    val warna: Int = 0
)
