package com.Kuliahku.data

data class Ujian(
    val id: String,
    val matkul: String,
    val jenis: String,
    val tanggal: Long,
    val mulai: String,
    val selesai: String,
    val ruangan: String,
    val keterangan: String
)

data class Kelompok(
    val id: String,
    val nama: String,
    val matkul: String,
    val ketua: String,
    val anggota: List<String>,
    val deskripsi: String
)

data class Pengumuman(
    val id: String,
    val judul: String,
    val isi: String,
    val tanggal: Long,
    val pembuat: String,
    val terbit: Boolean
)

data class Materi(
    val id: String,
    val matkul: String,
    val pertemuan: Int,
    val judul: String,
    val deskripsi: String,
    val linkPdf: String,
    val linkDokumen: String,
    val linkVideo: String
)
