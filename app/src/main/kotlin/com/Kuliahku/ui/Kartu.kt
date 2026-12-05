package com.Kuliahku.ui

data class Tautan(
    val label: String,
    val alamat: String
)

data class Kartu(
    val judul: String,
    val sub: String,
    val isi: String,
    val badge: String,
    val tautan: List<Tautan>
)
