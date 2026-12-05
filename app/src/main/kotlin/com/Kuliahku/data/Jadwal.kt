package com.Kuliahku.data

data class Jadwal(
    val id: String,
    val matkul: String,
    val dosen: String,
    val hari: Int,
    val mulai: String,
    val selesai: String,
    val ruangan: String,
    val keterangan: String
)
