package com.Kuliahku.data

data class Tugas(
    val id: String,
    val judul: String,
    val matkul: String,
    val deskripsi: String,
    val diberikan: Long,
    val deadline: Long,
    val linkFile: String,
    val linkKumpul: String
)

object StatusTugas {
    const val BELUM = 0
    const val SEDANG = 1
    const val SELESAI = 2
}
